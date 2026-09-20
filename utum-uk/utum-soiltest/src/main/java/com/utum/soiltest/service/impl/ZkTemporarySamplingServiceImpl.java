package com.utum.soiltest.service.impl;

import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkSampling;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.borehole.service.IZkSamplingService;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.ZkTemporarySampling;
import com.utum.soiltest.mapper.ZkTemporarySamplingMapper;
import com.utum.soiltest.service.IZkTemporarySamplingService;
import com.utum.soiltest.util.CropWeixinMessageHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.Resource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class ZkTemporarySamplingServiceImpl implements IZkTemporarySamplingService {
    private static final String PENDING = "PENDING";
    private static final String VOIDED = "VOIDED";
    private static final String WATER = "WATER_CORROSION";
    private static final String SOIL = "SOIL_SOLUBLE_SALT";
    private final ZkTemporarySamplingMapper temporarySamplingMapper;
    private final IZkSamplingService samplingService;
    private final ZkDesignMapper designMapper;
    private final CropWeixinMessageHelper messageHelper;

    @Resource(name = "threadPoolTaskExecutor")
    private TaskExecutor notificationExecutor;

    @Override
    public ZkTemporarySampling getById(String id) {
        ZkTemporarySampling sampling = temporarySamplingMapper.selectById(id);
        if (sampling == null) {
            throw new ServiceException("临时取样不存在");
        }
        return sampling;
    }

    @Override
    public List<ZkTemporarySampling> list(ZkTemporarySampling query) {
        if (query == null || StringUtils.isEmpty(query.getProjectId())) {
            throw new ServiceException("项目ID不能为空");
        }
        return temporarySamplingMapper.selectList(query);
    }

    @Override
    public Map<String, Object> pendingCount(String projectId) {
        if (StringUtils.isEmpty(projectId)) {
            throw new ServiceException("项目ID不能为空");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", temporarySamplingMapper.countPending(projectId));
        result.put("water", temporarySamplingMapper.countPendingBySource(projectId, WATER));
        result.put("soil", temporarySamplingMapper.countPendingBySource(projectId, SOIL));
        result.put("waterProcess", temporarySamplingMapper.countPendingWaterProcess(projectId));
        result.put("soilProcess", temporarySamplingMapper.countPendingSoilProcess(projectId));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZkTemporarySampling create(ZkTemporarySampling sampling) {
        validateProject(sampling);
        sampling.setId(IdUtils.fastSimpleUUID());
        sampling.setTemporaryCode(normalizeCode(sampling.getTemporaryCode()));
        if (StringUtils.isEmpty(sampling.getTemporaryCode())) {
            sampling.setTemporaryCode(generateTemporaryCode());
        }
        validateSourceBusinessType(sampling.getSourceBusinessType());
        validateSamplingType(sampling.getSamplingType());
        ensureCodeUnique(sampling.getProjectId(), sampling.getTemporaryCode(), null);
        validateOptionalBorehole(sampling.getProjectId(), sampling.getBoreholeId());
        sampling.setStatus(PENDING);
        sampling.setVersion(0);
        sampling.setCreateBy(SecurityUtils.getUsername());
        sampling.setUpdateBy(SecurityUtils.getUsername());
        temporarySamplingMapper.insert(sampling);
        notifyProjectLeader(sampling);
        return temporarySamplingMapper.selectById(sampling.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZkTemporarySampling update(ZkTemporarySampling input) {
        if (input == null || StringUtils.isEmpty(input.getId())) {
            throw new ServiceException("临时取样ID不能为空");
        }
        ZkTemporarySampling current = lockPending(input.getId());
        if (input.getVersion() == null || !input.getVersion().equals(current.getVersion())) {
            throw new ServiceException("临时取样已被其他用户修改，请刷新后重试");
        }
        mergeEditableFields(current, input);
        current.setTemporaryCode(normalizeCode(current.getTemporaryCode()));
        if (StringUtils.isEmpty(current.getTemporaryCode())) {
            throw new ServiceException("临时编号不能为空");
        }
        validateSamplingType(current.getSamplingType());
        validateOptionalBorehole(current.getProjectId(), current.getBoreholeId());
        ensureCodeUnique(current.getProjectId(), current.getTemporaryCode(), current.getId());
        current.setUpdateBy(SecurityUtils.getUsername());
        if (temporarySamplingMapper.update(current) != 1) {
            throw new ServiceException("临时取样已被修改，请刷新后重试");
        }
        temporarySamplingMapper.syncWaterProcessSampleNo(current.getId(), current.getTemporaryCode());
        temporarySamplingMapper.syncSoilProcessSampleNo(current.getId(), current.getTemporaryCode());
        return temporarySamplingMapper.selectById(current.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void voidSampling(String id, Integer version) {
        ZkTemporarySampling current = lockPending(id);
        assertVersion(current, version);
        if (temporarySamplingMapper.countProcessData(id) > 0) {
            throw new ServiceException("该临时取样已录入过程数据，请先删除过程数据后再作废");
        }
        if (temporarySamplingMapper.updateStatus(id, PENDING, VOIDED, version, SecurityUtils.getUsername()) != 1) {
            throw new ServiceException("临时取样状态已变化，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restore(String id, Integer version) {
        ZkTemporarySampling current = temporarySamplingMapper.selectByIdForUpdate(id);
        if (current == null || !VOIDED.equals(current.getStatus())) {
            throw new ServiceException("只有已作废的临时取样可以恢复");
        }
        assertVersion(current, version);
        if (temporarySamplingMapper.updateStatus(id, VOIDED, PENDING, version, SecurityUtils.getUsername()) != 1) {
            throw new ServiceException("临时取样状态已变化，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id, Integer version) {
        ZkTemporarySampling current = temporarySamplingMapper.selectByIdForUpdate(id);
        if (current == null) {
            throw new ServiceException("临时取样不存在");
        }
        if (!PENDING.equals(current.getStatus()) && !VOIDED.equals(current.getStatus())) {
            throw new ServiceException("已转正式的取样不能删除");
        }
        assertVersion(current, version);
        if (temporarySamplingMapper.countProcessData(id) > 0) {
            throw new ServiceException("该临时取样已录入过程数据，请先删除过程数据后再删除临时取样");
        }
        if (temporarySamplingMapper.logicalDelete(id, version, SecurityUtils.getUsername()) != 1) {
            throw new ServiceException("临时取样已被修改，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZkTemporarySampling convert(String id, ZkTemporarySampling input) {
        ZkTemporarySampling current = lockPending(id);
        assertVersion(current, input == null ? null : input.getVersion());
        mergeEditableFields(current, input);
        validateFormalSampling(current);
        current.setSamplingCode(current.getSamplingCode().trim());

        ZkSampling formal = new ZkSampling();
        formal.setId(current.getId());
        formal.setBoreholeId(current.getBoreholeId());
        formal.setSamplingType(current.getSamplingType());
        formal.setSamplingCode(current.getSamplingCode());
        formal.setTopDepth(current.getTopDepth().doubleValue());
        formal.setBottomDepth(current.getBottomDepth().doubleValue());
        formal.setSamplingTime(current.getSamplingTime());
        formal.setSoilSampleType(current.getSoilSampleType());
        formal.setWaterSampleType(current.getWaterSampleType());
        formal.setStratumName(current.getStratumName());
        formal.setDescription(current.getDescription());
        formal.setSampleRqCode(current.getSampleRqCode());
        formal.setSamplingTool(current.getSamplingTool());
        formal.setImageUrl(current.getImageUrl());
        samplingService.saveSampling(formal);

        String username = SecurityUtils.getUsername();
        if (temporarySamplingMapper.markConverted(current, username) != 1) {
            throw new ServiceException("临时取样状态已变化，请刷新后重试");
        }
        temporarySamplingMapper.syncWaterProcessSampleNo(id, formal.getSamplingCode());
        temporarySamplingMapper.syncSoilProcessSampleNo(id, formal.getSamplingCode());
        notifyTesterConverted(current);
        return temporarySamplingMapper.selectById(id);
    }

    private ZkTemporarySampling lockPending(String id) {
        ZkTemporarySampling current = temporarySamplingMapper.selectByIdForUpdate(id);
        if (current == null) {
            throw new ServiceException("临时取样不存在");
        }
        if (!PENDING.equals(current.getStatus())) {
            throw new ServiceException("只有待转正式的临时取样可以执行该操作");
        }
        return current;
    }

    private void validateProject(ZkTemporarySampling sampling) {
        if (sampling == null || StringUtils.isEmpty(sampling.getProjectId())) {
            throw new ServiceException("项目ID不能为空");
        }
    }

    private void validateSourceBusinessType(String sourceBusinessType) {
        if (!WATER.equals(sourceBusinessType) && !SOIL.equals(sourceBusinessType)) {
            throw new ServiceException("临时取样只能从水腐蚀或土易溶盐页面创建");
        }
    }

    private void validateSamplingType(String samplingType) {
        if (!"水样".equals(samplingType) && !"土样".equals(samplingType)) {
            throw new ServiceException("临时取样类型只能是水样或土样");
        }
    }

    private void validateOptionalBorehole(String projectId, String boreholeId) {
        if (StringUtils.isEmpty(boreholeId)) {
            return;
        }
        ZkDesign design = designMapper.selectById(boreholeId);
        if (design == null || !projectId.equals(design.getBelongProjectId())) {
            throw new ServiceException("所选钻孔不属于当前项目");
        }
    }

    private void validateFormalSampling(ZkTemporarySampling sampling) {
        validateSamplingType(sampling.getSamplingType());
        if (StringUtils.isEmpty(sampling.getBoreholeId())) {
            throw new ServiceException("请选择所属钻孔");
        }
        validateOptionalBorehole(sampling.getProjectId(), sampling.getBoreholeId());
        if (StringUtils.isEmpty(sampling.getSamplingCode())) {
            throw new ServiceException("正式取样编号不能为空");
        }
        BigDecimal top = sampling.getTopDepth();
        BigDecimal bottom = sampling.getBottomDepth();
        if (top == null || bottom == null) {
            throw new ServiceException("取样顶深和底深不能为空");
        }
        if (top.signum() < 0 || bottom.signum() < 0 || bottom.compareTo(top) <= 0) {
            throw new ServiceException("取样深度不正确，底深必须大于顶深");
        }
        if (sampling.getSamplingTime() == null) {
            throw new ServiceException("取样日期不能为空");
        }
    }

    private void ensureCodeUnique(String projectId, String temporaryCode, String excludeId) {
        if (temporarySamplingMapper.countByProjectAndCode(projectId, temporaryCode, excludeId) > 0) {
            throw new ServiceException("当前项目已存在相同临时编号");
        }
    }

    private void assertVersion(ZkTemporarySampling current, Integer version) {
        if (version == null || !version.equals(current.getVersion())) {
            throw new ServiceException("临时取样已被其他用户修改，请刷新后重试");
        }
    }

    private String normalizeCode(String value) {
        return value == null ? null : value.trim();
    }

    private String generateTemporaryCode() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss", Locale.ROOT));
        return "LS-" + time + '-' + ThreadLocalRandom.current().nextInt(100, 1000);
    }

    private void mergeEditableFields(ZkTemporarySampling target, ZkTemporarySampling source) {
        if (source == null) return;
        if (source.getTemporaryCode() != null) target.setTemporaryCode(source.getTemporaryCode());
        if (source.getSamplingType() != null) target.setSamplingType(source.getSamplingType());
        target.setBoreholeId(source.getBoreholeId());
        target.setBoreholeHint(source.getBoreholeHint());
        target.setSamplingCode(source.getSamplingCode());
        target.setTopDepth(source.getTopDepth());
        target.setBottomDepth(source.getBottomDepth());
        target.setSamplingTime(source.getSamplingTime());
        target.setSoilSampleType(source.getSoilSampleType());
        target.setWaterSampleType(source.getWaterSampleType());
        target.setStratumName(source.getStratumName());
        target.setDescription(source.getDescription());
        target.setSampleRqCode(source.getSampleRqCode());
        target.setSamplingTool(source.getSamplingTool());
        target.setImageUrl(source.getImageUrl());
        target.setRemark(source.getRemark());
    }

    private void notifyProjectLeader(ZkTemporarySampling sampling) {
        try {
            Long leader = temporarySamplingMapper.selectProjectLeader(sampling.getProjectId());
            String content = buildNotificationContent("新增临时取样待补全", sampling,
                    "请进入项目待转正式列表核对并补全为正式取样。");
            dispatchAfterCommit(() -> messageHelper.sendMarkdownToUser(leader, content));
        } catch (Exception ex) {
            log.warn("临时取样{}通知项目负责人失败，不影响创建", sampling.getId(), ex);
        }
    }

    private void notifyTesterConverted(ZkTemporarySampling sampling) {
        try {
            List<Long> testerIds = temporarySamplingMapper.selectProcessTesterIds(sampling.getId());
            if (testerIds == null || testerIds.isEmpty()) {
                return;
            }
            String content = buildNotificationContent("临时取样已转正式", sampling,
                    "正式编号：" + notificationValue(sampling.getSamplingCode(), "未填写")
                            + "\n已由项目人员补全，可继续后续试验或委托处理。");
            dispatchAfterCommit(() -> testerIds.forEach(testerId ->
                    messageHelper.sendMarkdownToUser(testerId, content)));
        } catch (Exception ex) {
            log.warn("临时取样{}转正式后通知试验人员失败，不影响转正式", sampling.getId(), ex);
        }
    }

    private String buildNotificationContent(String title, ZkTemporarySampling sampling, String footer) {
        String projectName = temporarySamplingMapper.selectProjectName(sampling.getProjectId());
        String boreholeCode = null;
        if (StringUtils.isNotEmpty(sampling.getBoreholeId())) {
            ZkDesign design = designMapper.selectById(sampling.getBoreholeId());
            if (design != null) {
                boreholeCode = design.getBoreholeCode();
            }
        }
        return "### " + title + "\n"
                + "> 所属项目：" + notificationValue(projectName, "未命名项目") + "\n"
                + "> 临时编号：" + notificationValue(sampling.getTemporaryCode(), "未生成") + "\n"
                + "> 取样类型：" + notificationValue(sampling.getSamplingType(), "未填写") + "\n"
                + "> 所属钻孔：" + notificationValue(boreholeCode, "未关联钻孔") + "\n"
                + "> 孔号备注：" + notificationValue(sampling.getBoreholeHint(), "无") + "\n\n"
                + footer;
    }

    private String notificationValue(String value, String fallback) {
        String result = StringUtils.isEmpty(value) ? fallback : value.trim();
        return result.replace("\r", " ")
                .replace("\n", " ")
                .replace("\\", "\\\\")
                .replace("*", "\\*")
                .replace("[", "\\[")
                .replace("]", "\\]")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private void dispatchAfterCommit(Runnable task) {
        Runnable asyncTask = () -> {
            try {
                notificationExecutor.execute(task);
            } catch (Exception ex) {
                log.warn("提交企业微信异步通知失败", ex);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    asyncTask.run();
                }
            });
        } else {
            asyncTask.run();
        }
    }
}
