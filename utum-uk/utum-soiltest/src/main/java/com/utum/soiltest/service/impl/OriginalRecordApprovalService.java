package com.utum.soiltest.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.utum.common.core.domain.entity.SysUser;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.OriginalRecordApproval;
import com.utum.soiltest.domain.OriginalRecordApproval.*;
import com.utum.soiltest.mapper.OriginalRecordApprovalMapper;
import com.utum.soiltest.util.CropWeixinMessageHelper;
import com.utum.soiltest.util.PersonnelSignHelper;
import com.utum.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.nio.file.Files;
import java.io.ByteArrayInputStream;
import java.io.FileOutputStream;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.commons.codec.digest.DigestUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class OriginalRecordApprovalService {
    private final OriginalRecordApprovalMapper mapper;
    private final OriginalRecordSourceService sources;
    private final OriginalRecordArchiveService archive;
    private final ExcelPdfConvertService converter;
    private final SysUserMapper users;
    private final CropWeixinMessageHelper messages;
    private final PlatformTransactionManager transactionManager;
    @Resource(name = "threadPoolTaskExecutor") private TaskExecutor executor;
    @Resource(name = "originalRecordNoticeExecutor") private TaskExecutor noticeExecutor;
    @Value("${soiltest.original-record.approval-url:https://kcy.gdadri.com:8090/wxwork/original-approval}")
    private String approvalUrl;

    public Map<String, Object> metadata(String projectId) {
        requireProject(projectId);
        SysUser actor = activeUser(SecurityUtils.getUserId());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("projectName", mapper.projectName(projectId));
        result.put("submitterId", actor.getUserId()); result.put("submitterName", actor.getNickName());
        result.put("signature", actor.getUserSign()); result.put("canSubmit", canSubmit(projectId, actor.getUserId()));
        result.put("exportDefaults", sources.exportDefaults(projectId));
        result.put("reviewerRoleKey", OriginalRecordApproval.REVIEWER_ROLE_KEY);
        result.put("reviewerRoleName", OriginalRecordApproval.REVIEWER_ROLE_NAME);
        List<Reviewer> reviewers = mapper.reviewerCandidates(actor.getUserId());
        result.put("reviewerCandidates", reviewers);
        if (reviewers.isEmpty()) result.put("configurationError", "请为 verification 角色配置至少一名有效校核人员（发起者本人除外）");
        return result;
    }

    public List<Candidate> candidates(Query query) {
        requireProject(query.getProjectId());
        return sources.candidates(query);
    }

    public List<OriginalRecordApproval> list(Query query) {
        Long userId = SecurityUtils.getUserId();
        if (hasText(query.getProjectId())) requireProject(query.getProjectId());
        boolean reviewerAccess = isRoleReviewer(userId);
        boolean allProjects = SecurityUtils.isAdmin(userId) || reviewerAccess;
        List<OriginalRecordApproval> records = mapper.list(query, userId, allProjects, reviewerAccess);
        records.forEach(record -> record.setCanDelete(canDelete(record, userId)));
        return records;
    }

    public int pendingCount(String projectId) {
        Long userId = SecurityUtils.getUserId();
        if (!isRoleReviewer(userId)) return 0;
        if (hasText(projectId)) requireProject(projectId);
        return mapper.pendingCount(projectId, userId);
    }

    public OriginalRecordApproval detail(String id) {
        OriginalRecordApproval record = requireRecord(id);
        record.setItems(mapper.items(id)); record.setActions(mapper.actions(id));
        boolean changed = false;
        for (Item item : record.getItems()) {
            boolean different = isChanged(record, item);
            item.setSourceChanged(different); changed |= different;
        }
        record.setSourceChanged(changed);
        Long userId = SecurityUtils.getUserId();
        boolean own = userId.equals(record.getSubmitterId());
        record.setCanWithdraw(own && ("GENERATING".equals(record.getStatus()) || "PENDING".equals(record.getStatus())));
        record.setCanReview(canReview(record, userId));
        record.setCanRetry((own || userId.equals(record.getReviewerId()))
                && ("GENERATING".equals(record.getStatus()) || "PENDING".equals(record.getStatus()))
                && ("FAILED".equals(record.getFileStatus()) || isAbandoned(record)));
        record.setCanResubmit(own && ("REJECTED".equals(record.getStatus()) || "WITHDRAWN".equals(record.getStatus())
                || ("APPROVED".equals(record.getStatus()) && changed)));
        record.setCanNotify(canNotify(record, userId));
        record.setCanDelete(canDelete(record, userId));
        record.setHasPendingFile(hasText(record.getPendingFile())); record.setHasFinalFile(hasText(record.getFinalFile()));
        if (record.getReviewerId() == null) record.setReviewerCandidates(mapper.reviewerCandidates(record.getSubmitterId()));
        return record;
    }

    public List<Item> preflight(Submit input) {
        requireSubmit(input);
        return prepareItems(input, false);
    }

    public String existingSubmission(Submit input) {
        if (input == null || !hasText(input.getRequestKey())) return null;
        OriginalRecordApproval record = mapper.findRequest(SecurityUtils.getUserId(), input.getRequestKey());
        if (record == null) return null;
        if (!Objects.equals(record.getProjectId(), input.getProjectId()) || !Objects.equals(record.getBusinessType(), input.getBusinessType())) {
            throw new ServiceException("提交标识已用于其他项目或试验类型，请重新打开提交页面");
        }
        return record.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public String submit(Submit input) {
        requireSubmit(input);
        if (!hasText(input.getRequestKey()) || input.getRequestKey().length() > 64) throw new ServiceException("缺少提交请求标识，请重新打开提交页面");
        if (mapper.lockProject(input.getProjectId()) == null) throw new ServiceException("项目不存在");
        String duplicate = existingSubmission(input);
        if (duplicate != null) return duplicate;
        List<Item> items = prepareItems(input, true);
        SysUser actor = activeUser(SecurityUtils.getUserId());
        OriginalRecordApproval record = new OriginalRecordApproval();
        record.setId(IdUtils.fastSimpleUUID()); record.setProjectId(input.getProjectId());
        record.setProjectName(mapper.projectName(input.getProjectId())); record.setBusinessType(input.getBusinessType());
        record.setTitle(hasText(input.getTitle()) ? input.getTitle().trim() : typeName(input.getBusinessType()) + "原始记录校核");
        if (record.getTitle().length() > 200) throw new ServiceException("批次名称不能超过200字");
        record.setSubmitterId(actor.getUserId()); record.setSubmitterName(actor.getNickName());
        record.setStatus("GENERATING"); record.setFileStatus("QUEUED"); record.setVersion(1);
        record.setRequestKey(input.getRequestKey()); record.setSampleCount(items.size());
        if (hasText(input.getPreviousId())) {
            OriginalRecordApproval previous = requireRecord(input.getPreviousId());
            if (!actor.getUserId().equals(previous.getSubmitterId()) || !input.getProjectId().equals(previous.getProjectId())
                    || !input.getBusinessType().equals(previous.getBusinessType())
                    || !Arrays.asList("REJECTED", "WITHDRAWN", "APPROVED").contains(previous.getStatus())) {
                throw new ServiceException("该批次不能作为重新提交的原版本");
            }
            record.setPreviousId(previous.getId()); record.setVersion(previous.getVersion() + 1);
        }
        JSONObject options = new JSONObject();
        options.put("includeWeatheringDegree", Boolean.TRUE.equals(input.getIncludeWeatheringDegree()));
        if (hasText(input.getExecutionStandard())) {
            if (!Arrays.asList("GB_T_50266_2013", "JTG_E41_2005", "TB_10115_2014", "SL_T_264_2020", "OTHER")
                    .contains(input.getExecutionStandard())) throw new ServiceException("执行标准选项无效");
            options.put("executionStandard", input.getExecutionStandard());
        }
        if (input.getInstrumentChecked() != null) options.put("instrumentChecked", input.getInstrumentChecked());
        record.setExportOptions(options.toJSONString());
        try {
            record.setTesterSignFile(archive.copySign(record.getId(), actor.getUserSign(), "tester.png"));
            mapper.insert(record);
            for (Item item : items) {
                item.setId(IdUtils.fastSimpleUUID()); item.setApprovalId(record.getId());
                item.setSourceFile("source-" + item.getSortOrder() + ".xls");
                File sourceFile = archive.file(record.getId(), item.getSourceFile());
                sources.writeSnapshot(JSON.parseObject(item.getSnapshotJson()), options, sourceFile);
                try (HSSFWorkbook workbook = new HSSFWorkbook(new ByteArrayInputStream(Files.readAllBytes(sourceFile.toPath())))) {
                    workbook.getSheetAt(0).getFooter().setRight("&9第 " + item.getSortOrder() + " 页，共 " + items.size() + " 页");
                    try (FileOutputStream output = new FileOutputStream(sourceFile)) { workbook.write(output); }
                }
                item.setSourceHash(DigestUtils.sha256Hex(Files.readAllBytes(sourceFile.toPath())));
                mapper.insertItem(item);
            }
        } catch (IOException e) { throw new ServiceException("生成原始记录快照失败：" + e.getMessage()); }
        logAction(record, "SUBMIT", actor.getUserId(), actor.getNickName(), "提交" + items.size() + "个样品，试验者为发起者");
        enqueue(record);
        return record.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void operate(String id, String operation, Integer version, String opinion) {
        OriginalRecordApproval visible = requireRecord(id);
        mapper.lockProject(visible.getProjectId());
        OriginalRecordApproval record = mapper.lock(id);
        if (!Objects.equals(version, record.getVersion())) throw new ServiceException("批次版本已变化，请刷新");
        Long actorId = SecurityUtils.getUserId();
        SysUser actor = activeUser(actorId);
        String actorName = hasText(actor.getNickName()) ? actor.getNickName() : actor.getUserName();
        if ("withdraw".equals(operation)) {
            if (!actorId.equals(record.getSubmitterId()) || !Arrays.asList("GENERATING", "PENDING").contains(record.getStatus())) {
                throw new ServiceException("只有发起者可以撤回未完成校核的批次");
            }
            record.setStatus("WITHDRAWN"); record.setJobToken(null);
            record.setFileStatus(hasText(record.getPendingFile()) ? "READY" : "FAILED");
            record.setErrorMessage(null);
        } else if ("reject".equals(operation) || "approve".equals(operation)) {
            if (!canReview(record, actorId)) {
                throw new ServiceException("当前批次已被处理，或您不属于 verification 校核角色（不可校核本人发起的记录）");
            }
            if ("reject".equals(operation)) {
                if (!hasText(opinion)) throw new ServiceException("请填写退回原因");
                record.setStatus("REJECTED"); record.setJobToken(null); record.setFileStatus("READY");
            } else {
                requireUnchanged(record);
                requireSignature(actor);
                try {
                    record.setReviewerSignFile(archive.copySign(id, actor.getUserSign(), "reviewer-" + IdUtils.fastSimpleUUID() + ".png"));
                } catch (IOException e) { throw new ServiceException("保存校核者签名失败"); }
                record.setFileStatus("QUEUED");
            }
            record.setReviewerId(actorId); record.setReviewerName(actorName);
        } else if ("retry".equals(operation)) {
            if ((!actorId.equals(record.getSubmitterId()) && !actorId.equals(record.getReviewerId()))
                    || !Arrays.asList("GENERATING", "PENDING").contains(record.getStatus())
                    || !("FAILED".equals(record.getFileStatus()) || isAbandoned(record))) throw new ServiceException("当前文件任务不可重试");
            if ("PENDING".equals(record.getStatus())) requireUnchanged(record);
            record.setFileStatus("QUEUED");
        } else throw new ServiceException("不支持的校核操作");
        if (opinion != null && opinion.length() > 1000) throw new ServiceException("意见不能超过1000字");
        if (!"retry".equals(operation)) record.setOpinion(opinion);
        record.setErrorMessage(null); mapper.update(record);
        logAction(record, operation.toUpperCase(Locale.ROOT), actorId, actorName, opinion);
        if ("approve".equals(operation) || "retry".equals(operation)) enqueue(record);
        else afterCommit(() -> dispatchNotice(record.getId()));
    }

    public File document(String id, String kind) {
        if (!Arrays.asList("pending", "final").contains(kind)) throw new ServiceException("无效的归档文件类型");
        OriginalRecordApproval record = requireRecord(id);
        String name = "pending".equals(kind) ? record.getPendingFile() : record.getFinalFile();
        if (!hasText(name)) throw new ServiceException("文件尚未生成");
        File file = archive.file(id, name);
        if (!file.isFile()) throw new ServiceException("归档文件不存在，请联系管理员");
        return file;
    }

    public File sourceDocument(String id, String itemId) {
        requireRecord(id);
        Item selected = null;
        for (Item item : mapper.items(id)) {
            if (Objects.equals(item.getId(), itemId)) { selected = item; break; }
        }
        if (selected == null) throw new ServiceException("该批次中不存在指定样品");
        String name = selected.getSourceFile();
        if (!hasText(name)) throw new ServiceException("归档源文件尚未生成");
        if (!name.toLowerCase(Locale.ROOT).endsWith(".xls")) throw new ServiceException("归档源文件格式无效");
        File file = archive.file(id, name);
        if (!file.isFile()) throw new ServiceException("归档源文件不存在，请联系管理员");
        try {
            if (!Objects.equals(selected.getSourceHash(), DigestUtils.sha256Hex(Files.readAllBytes(file.toPath())))) {
                throw new ServiceException("归档源文件完整性校验失败");
            }
        } catch (IOException e) { throw new ServiceException("读取归档源文件失败，请联系管理员"); }
        return file;
    }

    public void notifyAgain(String id) {
        OriginalRecordApproval record = requireRecord(id);
        Long userId = SecurityUtils.getUserId();
        if (!canNotify(record, userId)) throw new ServiceException("当前记录不可重新通知，或您没有通知权限");
        dispatchNotice(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        OriginalRecordApproval visible = requireRecord(id);
        mapper.lockProject(visible.getProjectId());
        OriginalRecordApproval record = mapper.lock(id);
        if (record == null) throw new ServiceException("原始记录校核批次不存在");
        Long userId = SecurityUtils.getUserId();
        if (!SecurityUtils.isAdmin(userId) && !userId.equals(record.getSubmitterId())) {
            throw new ServiceException("只有管理员或发起者可以删除该校核记录");
        }
        if (isBusy(record)) {
            throw new ServiceException("归档文件正在生成，请稍后再删除");
        }
        mapper.deleteActions(id);
        mapper.deleteItems(id);
        if (mapper.delete(id) != 1) throw new ServiceException("原始记录校核批次删除失败");
        afterCommit(() -> {
            try {
                archive.deleteDirectory(id);
            } catch (Exception e) {
                log.error("原始记录校核归档目录删除失败 {}", id, e);
            }
        });
    }

    private List<Item> prepareItems(Submit input, boolean confirmHashes) {
        List<String> keys = input.getSampleKeys();
        if (keys == null || keys.isEmpty()) throw new ServiceException("请至少选择一个已录入的样品");
        if (new HashSet<>(keys).size() != keys.size()) throw new ServiceException("样品选择存在重复，请刷新后重试");
        if (confirmHashes && (input.getDataHashes() == null || input.getDataHashes().size() != keys.size())) {
            throw new ServiceException("请先确认样品清单后提交");
        }
        List<Item> result = new ArrayList<>();
        for (int index = 0; index < keys.size(); index++) {
            String key = keys.get(index);
            if (!hasText(key) || key.length() > 200) throw new ServiceException("无效的样品标识");
            JSONObject snapshot = sources.snapshot(input.getProjectId(), input.getBusinessType(), key);
            Candidate state = new Candidate(); state.setSampleKey(key); state.setDataHash(sources.hash(snapshot));
            sources.applyState(state, input.getProjectId(), input.getBusinessType());
            if (!state.isSelectable()) throw new ServiceException("样品" + key + "：" + state.getReason());
            if (confirmHashes && !state.getDataHash().equals(input.getDataHashes().get(index))) {
                throw new ServiceException("样品" + key + "在确认后发生修改，请刷新清单重新确认");
            }
            Item item = new Item(); item.setSampleKey(key); item.setDataHash(state.getDataHash());
            item.setSnapshotJson(snapshot.toJSONString()); item.setSortOrder(index + 1);
            JSONObject basic = "3".equals(input.getBusinessType()) ? snapshot.getJSONArray("points").getJSONObject(0) : snapshot.getJSONObject("sampling");
            item.setSampleNo("3".equals(input.getBusinessType()) ? basic.getString("sampleNo") : basic.getString("sampingCode"));
            item.setBoreholeCode("3".equals(input.getBusinessType()) ? basic.getString("drillHoleNo") : basic.getString("zkCode"));
            item.setSampleDepth("3".equals(input.getBusinessType()) ? basic.getString("sampleDepth") : basic.getString("sampingDepth"));
            result.add(item);
        }
        return result;
    }

    private void enqueue(OriginalRecordApproval record) {
        String token = IdUtils.fastSimpleUUID(); record.setJobToken(token); record.setFileStatus("QUEUED"); mapper.update(record);
        afterCommit(() -> {
            try { executor.execute(() -> generate(record.getId(), token)); }
            catch (RuntimeException e) { failJob(record.getId(), token, "文件任务未启动，请重试"); }
        });
    }

    private void generate(String id, String token) {
        OriginalRecordApproval record = newTransaction().execute(tx -> {
            OriginalRecordApproval current = mapper.lock(id);
            if (!token.equals(current.getJobToken())) return null;
            current.setFileStatus("RUNNING"); mapper.update(current); return current;
        });
        if (record == null) return;
        try {
            boolean reviewing = "PENDING".equals(record.getStatus());
            File output = archive.file(id, (reviewing ? "final-" : "pending-") + token + ".pdf");
            if (reviewing) {
                archive.sign(archive.file(id, record.getPendingFile()), archive.file(id, record.getReviewerSignFile()), output, true);
            } else {
                List<File> pages = new ArrayList<>();
                for (Item item : mapper.items(id)) {
                    File source = archive.file(id, item.getSourceFile());
                    if (!Objects.equals(item.getSourceHash(), DigestUtils.sha256Hex(Files.readAllBytes(source.toPath())))) {
                        throw new ServiceException("归档源文件完整性校验失败：" + item.getSampleNo());
                    }
                    File pdf = archive.file(id, "page-" + item.getSortOrder() + "-" + token + ".pdf");
                    converter.convertOriginalArchive(source, pdf, "3".equals(record.getBusinessType()));
                    archive.requireSinglePage(pdf, item.getSampleNo());
                    pages.add(pdf);
                    Boolean active = newTransaction().execute(tx -> {
                        OriginalRecordApproval current = mapper.lock(id);
                        if (!token.equals(current.getJobToken())) return false;
                        mapper.update(current); return true;
                    });
                    if (!Boolean.TRUE.equals(active)) return;
                }
                File merged = archive.file(id, "unsigned-" + token + ".pdf");
                archive.merge(pages, merged);
                archive.sign(merged, archive.file(id, record.getTesterSignFile()), output, false);
            }
            Boolean completed = newTransaction().execute(tx -> {
                mapper.lockProject(record.getProjectId());
                OriginalRecordApproval current = mapper.lock(id);
                if (!token.equals(current.getJobToken())) return false;
                if (reviewing) requireUnchanged(current);
                if (reviewing) { current.setFinalFile(output.getName()); current.setStatus("APPROVED"); }
                else { current.setPendingFile(output.getName()); current.setStatus("PENDING"); }
                current.setFileStatus("READY"); current.setErrorMessage(null); current.setJobToken(null); mapper.update(current);
                logAction(current, reviewing ? "APPROVED" : "PDF_READY", null, "系统", reviewing ? "双签名PDF已归档" : "试验者签名PDF已生成");
                return true;
            });
            if (Boolean.TRUE.equals(completed)) dispatchNotice(id);
        } catch (Exception e) {
            log.error("原始记录校核文件生成失败 {}", id, e);
            failJob(id, token, Objects.toString(e.getMessage(), "文件生成失败"));
        }
    }

    private void failJob(String id, String token, String error) {
        newTransaction().execute(tx -> {
            OriginalRecordApproval record = mapper.lock(id);
            if (record != null && token.equals(record.getJobToken())) {
                record.setFileStatus("FAILED"); record.setErrorMessage(limit(error, 1000)); record.setJobToken(null); mapper.update(record);
                logAction(record, "FILE_FAILED", null, "系统", limit(error, 1000));
            }
            return null;
        });
    }

    private void dispatchNotice(String id) {
        try { noticeExecutor.execute(() -> notifyRecord(id)); }
        catch (RuntimeException e) {
            log.warn("原始记录校核通知任务未启动 {}", id, e);
            OriginalRecordApproval record = new OriginalRecordApproval(); record.setId(id);
            logNotice(record, "NOTICE_FAILED", "通知任务未启动：" + e.getMessage());
        }
    }

    private void notifyRecord(String id) {
        OriginalRecordApproval record = null;
        try {
            record = mapper.find(id);
            if (record == null || !hasText(record.getPendingFile())) return;
            boolean roleRecipients = "PENDING".equals(record.getStatus()) || "WITHDRAWN".equals(record.getStatus());
            if ("PENDING".equals(record.getStatus()) && !isWaitingForReview(record)) return;
            if (!roleRecipients && !Arrays.asList("APPROVED", "REJECTED").contains(record.getStatus())) return;
            Map<Long, String> recipients = new LinkedHashMap<>();
            if (roleRecipients) {
                for (Reviewer reviewer : mapper.reviewerCandidates(record.getSubmitterId())) {
                    recipients.put(reviewer.getUserId(), reviewer.getUserName());
                }
            } else recipients.put(record.getSubmitterId(), record.getSubmitterName());
            if (recipients.isEmpty()) {
                logNotice(record, "NOTICE_FAILED", "verification 角色下没有可接收通知的有效校核人员（发起者本人除外）");
                return;
            }
            String status = "PENDING".equals(record.getStatus()) ? "待校核" : "APPROVED".equals(record.getStatus()) ? "已通过" : "REJECTED".equals(record.getStatus()) ? "已退回" : "已撤回";
            String desc = "项目：" + escape(record.getProjectName()) + "<br/>试验：" + typeName(record.getBusinessType())
                    + "<br/>批次：" + escape(record.getTitle()) + "<br/>样品：" + record.getSampleCount()
                    + "个<br/>发起人：" + escape(record.getSubmitterName()) + "<br/>状态：" + status
                    + (hasText(record.getReviewerName()) ? "<br/>校核人：" + escape(record.getReviewerName()) : "<br/>校核角色：verification")
                    + (hasText(record.getOpinion()) ? "<br/>意见：" + escape(record.getOpinion()) : "");
            for (Map.Entry<Long, String> recipient : recipients.entrySet()) {
                try {
                    OriginalRecordApproval current = mapper.find(id);
                    if (current == null || !Objects.equals(record.getStatus(), current.getStatus())
                            || !Objects.equals(record.getReviewerId(), current.getReviewerId())) return;
                    if (roleRecipients && !isRoleReviewer(recipient.getKey())) continue;
                    messages.sendRequiredNotice(recipient.getKey(), "原始记录校核" + status, desc, approvalUrl + "?id=" + id);
                    logNotice(record, "NOTICE", "企业微信通知发送成功，接收人：" + recipient.getValue() + "（ID：" + recipient.getKey() + "）");
                } catch (Exception e) {
                    log.warn("原始记录校核通知失败 {} 接收人 {}", id, recipient.getKey(), e);
                    logNotice(record, "NOTICE_FAILED", "接收人：" + recipient.getValue() + "（ID：" + recipient.getKey() + "），" + e.getMessage());
                }
            }
        } catch (Exception e) {
            log.warn("原始记录校核通知失败 {}", id, e);
            if (record != null) logNotice(record, "NOTICE_FAILED", e.getMessage());
        }
    }

    private void logNotice(OriginalRecordApproval record, String action, String opinion) {
        try { logAction(record, action, null, "系统", limit(opinion, 1000)); }
        catch (Exception e) { log.warn("原始记录校核通知日志保存失败 {}", record.getId(), e); }
    }

    private void requireSubmit(Submit input) {
        if (input == null) throw new ServiceException("提交内容不能为空");
        requireProject(input.getProjectId()); sources.requireType(input.getBusinessType());
        if (!canSubmit(input.getProjectId(), SecurityUtils.getUserId())) throw new ServiceException("只有当前项目成员可以发起原始记录校核");
        requireSignature(activeUser(SecurityUtils.getUserId()));
        if (mapper.reviewerCandidates(SecurityUtils.getUserId()).isEmpty()) {
            throw new ServiceException("请为 verification 角色配置至少一名有效校核人员（发起者本人除外）");
        }
    }

    private boolean canSubmit(String projectId, Long userId) {
        return SecurityUtils.isAdmin(userId) || mapper.isMember(projectId, userId) > 0;
    }

    private void requireProject(String projectId) {
        if (!hasText(projectId) || mapper.projectName(projectId) == null) throw new ServiceException("请先选择有效项目");
        Long userId = SecurityUtils.getUserId();
        boolean reviewer = isRoleReviewer(userId);
        if (!SecurityUtils.isAdmin(userId) && mapper.isMember(projectId, userId) == 0
                && !reviewer) throw new ServiceException("没有该项目的原始记录校核权限");
    }

    private OriginalRecordApproval requireRecord(String id) {
        OriginalRecordApproval record = mapper.find(id);
        if (record == null) throw new ServiceException("原始记录校核批次不存在");
        Long userId = SecurityUtils.getUserId();
        if (!userId.equals(record.getSubmitterId()) && !userId.equals(record.getReviewerId())) requireProject(record.getProjectId());
        return record;
    }

    private boolean isRoleReviewer(Long userId) {
        return userId != null && mapper.isReviewer(userId) > 0;
    }

    private boolean isWaitingForReview(OriginalRecordApproval record) {
        return "PENDING".equals(record.getStatus()) && record.getReviewerId() == null
                && "READY".equals(record.getFileStatus()) && hasText(record.getPendingFile());
    }

    private boolean canReview(OriginalRecordApproval record, Long userId) {
        return isWaitingForReview(record) && !userId.equals(record.getSubmitterId()) && isRoleReviewer(userId);
    }

    private boolean canNotify(OriginalRecordApproval record, Long userId) {
        if (!hasText(record.getPendingFile()) || isBusy(record)
                || ("PENDING".equals(record.getStatus()) && !isWaitingForReview(record))) return false;
        return userId.equals(record.getSubmitterId()) || userId.equals(record.getReviewerId()) || canReview(record, userId);
    }

    private boolean canDelete(OriginalRecordApproval record, Long userId) {
        return (SecurityUtils.isAdmin(userId) || userId.equals(record.getSubmitterId()))
                && !isBusy(record);
    }

    private SysUser activeUser(Long id) {
        SysUser user = users.selectUserById(id);
        if (user == null || !"0".equals(user.getStatus()) || "2".equals(user.getDelFlag())) throw new ServiceException("人员账号不存在或已停用");
        return user;
    }

    private void requireSignature(SysUser user) {
        String path = PersonnelSignHelper.resolveSignPath(user.getUserSign());
        if (path == null || !new File(path).isFile()) throw new ServiceException(user.getNickName() + "尚未配置有效签名，请先维护个人签名");
    }

    private boolean isChanged(OriginalRecordApproval record, Item item) {
        try { return !item.getDataHash().equals(sources.hash(sources.snapshot(record.getProjectId(), record.getBusinessType(), item.getSampleKey()))); }
        catch (ServiceException e) { return true; }
    }

    private void requireUnchanged(OriginalRecordApproval record) {
        for (Item item : mapper.items(record.getId())) if (isChanged(record, item)) {
            throw new ServiceException("样品" + item.getSampleNo() + "或表头配置已变化，请撤回后重新提交");
        }
    }

    private boolean isAbandoned(OriginalRecordApproval record) {
        return Arrays.asList("QUEUED", "RUNNING").contains(record.getFileStatus()) && record.getUpdateTime() != null
                && System.currentTimeMillis() - record.getUpdateTime().getTime() > 30 * 60 * 1000L;
    }
    private boolean isBusy(OriginalRecordApproval record) {
        return Arrays.asList("QUEUED", "RUNNING").contains(record.getFileStatus()) && !isAbandoned(record);
    }
    private void logAction(OriginalRecordApproval record, String action, Long userId, String userName, String opinion) {
        Action entry = new Action(); entry.setId(IdUtils.fastSimpleUUID()); entry.setApprovalId(record.getId());
        entry.setAction(action); entry.setUserId(userId); entry.setUserName(userName); entry.setOpinion(opinion); mapper.insertAction(entry);
    }
    private void afterCommit(Runnable task) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) { task.run(); return; }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { task.run(); }
        });
    }
    private TransactionTemplate newTransaction() {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return template;
    }
    private String escape(String value) { return Objects.toString(value, "").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }
    private String limit(String value, int length) { return value == null ? "" : value.substring(0, Math.min(value.length(), length)); }
    private boolean hasText(String value) { return value != null && !value.trim().isEmpty(); }
    public static String typeName(String type) { return "3".equals(type) ? "岩石点荷载" : "4".equals(type) ? "水腐蚀性" : "土易溶盐"; }
}
