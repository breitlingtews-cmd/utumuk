package com.utum.soiltest.service.impl;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpServletResponse;
import com.utum.soiltest.mapper.GeoResultApprovalMapper;
import com.utum.soiltest.mapper.GeoResultFileRevisionMapper;
import com.utum.soiltest.mapper.ZkTemporarySamplingMapper;
import com.utum.common.exception.ServiceException;
import com.utum.soiltest.domain.GeoResultApproval;
import com.utum.soiltest.domain.GeoResultFileRevision;
import com.utum.soiltest.service.IGeoResultApprovalService;
import com.utum.soiltest.util.CropWeixinMessageHelper;
import com.utum.common.config.UtumConfig;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.utils.file.FileUtils;
import com.alibaba.fastjson2.JSON;
import java.util.Arrays;
import java.util.Date;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 成果审批流程Service业务层处理
 * 
 * @author utum
 * @date 2026-01-13
 */
@Service
public class GeoResultApprovalServiceImpl implements IGeoResultApprovalService {
    
    private static final Logger log = LoggerFactory.getLogger(GeoResultApprovalServiceImpl.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    @Autowired
    private GeoResultApprovalMapper geoResultApprovalMapper;

    @Autowired
    private GeoResultFileRevisionMapper geoResultFileRevisionMapper;
    
    @Autowired
    private GeoResultReportGenerator geoResultReportGenerator;
    
    @Autowired
    private RockUniaxialResultReportGenerator rockUniaxialResultReportGenerator;
    
    @Autowired
    private RockPointLoadResultReportGenerator rockPointLoadResultReportGenerator;
    
    @Autowired
    private GeoWaterCorrosionResultReportGenerator geoWaterCorrosionResultReportGenerator;
    
    @Autowired
    private GeoSoilSolubleSaltResultReportGenerator geoSoilSolubleSaltResultReportGenerator;
    
    @Autowired
    private CropWeixinMessageHelper cropWeixinMessageHelper;

    @Autowired
    private ExcelPdfConvertService excelPdfConvertService;

    @Autowired
    private CurvePdfSignService curvePdfSignService;

    @Autowired
    private ZkTemporarySamplingMapper temporarySamplingMapper;

    /** 试验子角色：业务类型 -> 角色权限字符串 */
    private static final String ROLE_SOIL_TESTER = "soil_tester";   // 土工试验：业务类型1、6、7
    private static final String ROLE_ROCK_TESTER = "rock_tester";   // 岩石试验：业务类型2、3
    private static final String ROLE_WATER_TESTER = "water_tester"; // 水工试验：业务类型4、5
    private static final String RESPONSIBLE_LEADER_SITE = "site";
    private static final String RESPONSIBLE_LEADER_SPECIALTY = "specialty";
    private static final String ROLE_APPROVER = "approve";

    /**
     * 根据业务类型（逗号分隔）解析出本次审批需要确认的试验子角色集合（去重、保持稳定顺序）。
     * 映射规则：1/6/7->土工试验, 2/3->岩石试验, 4/5->水工试验。
     */
    private java.util.List<String> getRequiredTesterRoles(String businessType) {
        java.util.LinkedHashSet<String> roles = new java.util.LinkedHashSet<>();
        if (businessType == null || businessType.trim().isEmpty()) {
            return new java.util.ArrayList<>(roles);
        }
        for (String bt : businessType.split(",")) {
            switch (bt.trim()) {
                case "1": roles.add(ROLE_SOIL_TESTER); break;
                case "6":
                case "7": roles.add(ROLE_SOIL_TESTER); break;
                case "2":
                case "3": roles.add(ROLE_ROCK_TESTER); break;
                case "4":
                case "5": roles.add(ROLE_WATER_TESTER); break;
                default: break;
            }
        }
        return new java.util.ArrayList<>(roles);
    }

    /**
     * 获取试验子角色对应的确认人ID。
     */
    private Long getTesterIdByRole(GeoResultApproval approval, String role) {
        if (approval == null) {
            return null;
        }
        switch (role) {
            case ROLE_SOIL_TESTER: return approval.getSoilTesterId();
            case ROLE_ROCK_TESTER: return approval.getRockTesterId();
            case ROLE_WATER_TESTER: return approval.getWaterTesterId();
            default: return null;
        }
    }

    /**
     * 判断第一节点所有「必需的试验子角色」是否都已确认。
     * 仅依据 businessType 推导的角色集合判断，未选中的试验类别不要求确认。
     */
    private boolean allTestersConfirmed(GeoResultApproval approval) {
        if (approval == null) {
            return false;
        }
        java.util.List<String> requiredRoles = getRequiredTesterRoles(approval.getBusinessType());
        if (requiredRoles.isEmpty()) {
            return false;
        }
        for (String role : requiredRoles) {
            if (getTesterIdByRole(approval, role) == null) {
                return false;
            }
        }
        return true;
    }

    /**
     * 查询成果审批流程
     * 
     * @param id 主键
     * @return 成果审批流程
     */
    @Override
    public GeoResultApproval selectGeoResultApprovalById(String id) {
        return geoResultApprovalMapper.selectGeoResultApprovalById(id);
    }

    /**
     * 查询成果审批流程列表
     * 
     * @param geoResultApproval 成果审批流程
     * @return 成果审批流程
     */
    @Override
    public List<GeoResultApproval> selectGeoResultApprovalList(GeoResultApproval geoResultApproval) {
        return geoResultApprovalMapper.selectGeoResultApprovalList(geoResultApproval);
    }

    /**
     * 根据项目ID查询
     * 
     * @param projectId 项目ID
     * @return 成果审批流程集合
     */
    @Override
    public List<GeoResultApproval> selectByProjectId(String projectId) {
        return geoResultApprovalMapper.selectByProjectId(projectId);
    }

    /**
     * 根据业务ID查询
     * 
     * @param businessId 业务ID
     * @return 成果审批流程
     */
    @Override
    public GeoResultApproval selectByBusinessId(String businessId) {
        return geoResultApprovalMapper.selectByBusinessId(businessId);
    }

    /**
     * 新增成果审批流程
     * 
     * @param geoResultApproval 成果审批流程
     * @return 结果
     */
    @Override
    public int insertGeoResultApproval(GeoResultApproval geoResultApproval) {
        if (geoResultApproval.getAuditStatus() != null && geoResultApproval.getAuditStatus() > 0) {
            validateNoPendingTemporarySampling(geoResultApproval);
        }
        initProjectResponsibleNodes(geoResultApproval);

        validateCurvePdfInputs(geoResultApproval);

        // 解析 generateType JSON，遍历各业务类型，对auto类型自动生成成果
        autoGenerateReportsOnInsert(geoResultApproval);
        
        // 自动流转逻辑：如果是第一级节点(状态为1)且试验(按类别)、校对、审核都已确认，自动流转到状态2
        if (geoResultApproval.getAuditStatus() != null && geoResultApproval.getAuditStatus() == 1) {
            Long checkerId = geoResultApproval.getCheckerId();
            Long auditorId = geoResultApproval.getAuditorId();

            // 如果试验(所有必需子角色)、校对、审核都已确认，自动流转到下一节点(状态2)
            if (allTestersConfirmed(geoResultApproval) && checkerId != null && auditorId != null) {
                log.info("新建审批时试验、校对、审核都已确认，自动流转到状态2");
                geoResultApproval.setAuditStatus(2);
                ensureStatusTwoAutoProjectLeader(geoResultApproval, null);
            }
        }

        int result = geoResultApprovalMapper.insertGeoResultApproval(geoResultApproval);

        // 推送企业微信消息
        if (result > 0) {
            try {
                // insertGeoResultApproval 时 projectName 非数据库字段，前端不传，需重新查询获取
                GeoResultApproval inserted = geoResultApprovalMapper.selectGeoResultApprovalById(geoResultApproval.getId());
                String projName = (inserted != null && inserted.getProjectName() != null) ? inserted.getProjectName() : "";
                GeoResultApproval noticeApproval = inserted != null ? inserted : geoResultApproval;
                if (geoResultApproval.getAuditStatus() != null && geoResultApproval.getAuditStatus() == 2) {
                    ensureStatusTwoAutoProjectLeader(noticeApproval);
                    sendStatusTwoNotice(noticeApproval, projName);
                } else if (geoResultApproval.getAuditStatus() != null && geoResultApproval.getAuditStatus() == 1) {
                    sendFirstNodeNotice(noticeApproval, projName);
                }
            } catch (Exception e) {
                log.warn("企业微信消息推送失败（不影响审批流程）", e);
            }
        }

        return result;
    }
    
    /**
     * 新建审批时，根据 generateType JSON 遍历各业务类型
     * 对 auto 类型调用对应生成器，将路径合并到 resultFilePath JSON
     */
    private void autoGenerateReportsOnInsert(GeoResultApproval approval) {
        String generateTypeStr = approval.getGenerateType();
        String projectId = approval.getProjectId();
        if (generateTypeStr == null || generateTypeStr.isEmpty()) {
            return;
        }
        
        try {
            List<String> businessTypes = parseBusinessTypes(approval.getBusinessType());
            Map<String, String> generateTypeMap = parseGenerateTypeMap(approval, businessTypes);
            Map<String, String> resultFilePathMap = parseResultFilePathMap(approval, businessTypes);

            for (String bizType : businessTypes) {
                String genType = generateTypeMap.getOrDefault(bizType, "auto");

                // 曲线成果只能由前端上传PDF，类型6/7不调用Excel成果生成器。
                if (isCurveBusinessType(bizType)) {
                    continue;
                }
                
                if ("auto".equals(genType)) {
                    try {
                        String filePath = generateReportByBusinessType(bizType, projectId, approval);
                        if (filePath != null) {
                            resultFilePathMap.put(bizType, filePath);
                            log.info("业务类型{}成果表自动生成成功: {}", bizType, filePath);
                        }
                    } catch (Exception e) {
                        log.warn("业务类型{}成果表自动生成失败，跳过: {}", bizType, e.getMessage());
                    }
                }
                // manual 类型的路径已由前端传入 resultFilePathMap 中
            }
            
            // 将合并后的路径JSON写回
            approval.setResultFilePath(objectMapper.writeValueAsString(resultFilePathMap));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            log.error("解析 generateType JSON 失败", e);
            throw new RuntimeException("generateType JSON 解析失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 根据业务类型调用对应的报告生成器
     */
    private String generateReportByBusinessType(String bizType, String projectId, GeoResultApproval approval) {
        switch (bizType) {
            case "1": // 岩土试验 - 按项目生成
                return geoResultReportGenerator.generateReport(projectId);
            case "2": // 岩石单轴
                return rockUniaxialResultReportGenerator.generateReport(projectId);
            case "3": // 岩石点荷载
                return rockPointLoadResultReportGenerator.generateReport(projectId);
            case "4": // 水腐蚀性 — 按项目生成一个多页Excel
                return geoWaterCorrosionResultReportGenerator.generateProjectReport(projectId, approval);
            case "5": // 土可溶盐 — 按项目生成一个多页Excel
                return geoSoilSolubleSaltResultReportGenerator.generateProjectReport(projectId, approval);
            default:
                log.warn("未知的业务类型: {}", bizType);
                return null;
        }
    }
    
    private String getBusinessTypeName(String bizType) {
        switch (bizType) {
            case "1": return "岩土试验";
            case "2": return "岩石单轴";
            case "3": return "岩石点荷载";
            case "4": return "水腐蚀性";
            case "5": return "土可溶盐";
            case "6": return "抗剪曲线";
            case "7": return "e-P/e-logP曲线";
            default: return "未知";
        }
    }

    private boolean isCurveBusinessType(String businessType) {
        return "6".equals(businessType) || "7".equals(businessType);
    }

    /** 类型6/7必须携带一个PDF附件；类型7不拆分为两个附件。 */
    private void validateCurvePdfInputs(GeoResultApproval approval) {
        if (approval == null) return;
        List<String> businessTypes = parseBusinessTypes(approval.getBusinessType());
        Map<String, String> paths = parseResultFilePathMap(approval, businessTypes);
        for (String type : businessTypes) {
            if (!isCurveBusinessType(type)) continue;
            String path = paths.get(type);
            if (path == null || path.trim().isEmpty() || !isPdfPath(path)) {
                throw new ServiceException("业务类型" + type + "必须上传PDF成果文件");
            }
        }
    }

    /**
     * 修改成果审批流程
     * 
     * @param geoResultApproval 成果审批流程
     * @return 结果
     */
    @Override
    public int updateGeoResultApproval(GeoResultApproval geoResultApproval) {
        GeoResultApproval originalRecord = geoResultApproval.getId() == null
            ? null
            : geoResultApprovalMapper.selectGeoResultApprovalById(geoResultApproval.getId());

        // 驳回处理逻辑：如果设置了returnFromStatus且状态为1，说明是驳回操作
        // 需要显式清空状态1的三个角色确认信息
        if (geoResultApproval.getReturnFromStatus() != null && geoResultApproval.getAuditStatus() != null
            && geoResultApproval.getAuditStatus() == 1) {
            log.info("检测到驳回操作，清空状态1的确认信息，直接更新不执行自动流转");
            // 显式设置为null以便更新到数据库
            geoResultApproval.setTesterId(null);
            geoResultApproval.setTesterTime(null);
            geoResultApproval.setSoilTesterId(null);
            geoResultApproval.setSoilTesterTime(null);
            geoResultApproval.setRockTesterId(null);
            geoResultApproval.setRockTesterTime(null);
            geoResultApproval.setWaterTesterId(null);
            geoResultApproval.setWaterTesterTime(null);
            geoResultApproval.setCheckerId(null);
            geoResultApproval.setCheckerTime(null);
            geoResultApproval.setAuditorId(null);
            geoResultApproval.setAuditorTime(null);
            if (Integer.valueOf(2).equals(geoResultApproval.getReturnFromStatus())) {
                geoResultApproval.setResponsibleLeaderTime(null);
            }

            int ret = geoResultApprovalMapper.updateGeoResultApproval(geoResultApproval);
            // 驳回后通知提交人
            GeoResultApproval orig = geoResultApprovalMapper.selectGeoResultApprovalById(geoResultApproval.getId());
            if (orig != null && orig.getSubmitterId() != null) {
                try {
                    String projName = orig.getProjectName() != null ? orig.getProjectName() : "";
                    cropWeixinMessageHelper.sendToUser(orig.getSubmitterId(), "成果审批已驳回",
                        "项目：" + projName + "\n您提交的成果审批已被驳回，请修改后重新提交", orig.getId());
                } catch (Exception e) {
                    log.warn("企业微信消息推送失败（不影响审批流程）", e);
                }
            }
            return ret;
        }

        boolean submitterConfirmed = originalRecord != null
            && Integer.valueOf(0).equals(originalRecord.getAuditStatus())
            && Integer.valueOf(1).equals(geoResultApproval.getAuditStatus());
        if (submitterConfirmed) {
            validateNoPendingTemporarySampling(originalRecord);
        }
        
        // 第一节点自动流转逻辑：如果是第一级节点(状态为1)，检查三个角色是否都已确认
        if (geoResultApproval.getAuditStatus() != null && geoResultApproval.getAuditStatus() == 1) {
            // 从数据库查询最新的记录，以获取完整的字段信息
            GeoResultApproval currentRecord = originalRecord != null ? originalRecord : geoResultApprovalMapper.selectGeoResultApprovalById(geoResultApproval.getId());
            
            if (currentRecord != null) {
                // 合并增量更新与库中记录，构造用于流转判断的试验确认快照
                GeoResultApproval merged = new GeoResultApproval();
                merged.setBusinessType(currentRecord.getBusinessType());
                merged.setTesterId(geoResultApproval.getTesterId() != null ? geoResultApproval.getTesterId() : currentRecord.getTesterId());
                merged.setSoilTesterId(geoResultApproval.getSoilTesterId() != null ? geoResultApproval.getSoilTesterId() : currentRecord.getSoilTesterId());
                merged.setRockTesterId(geoResultApproval.getRockTesterId() != null ? geoResultApproval.getRockTesterId() : currentRecord.getRockTesterId());
                merged.setWaterTesterId(geoResultApproval.getWaterTesterId() != null ? geoResultApproval.getWaterTesterId() : currentRecord.getWaterTesterId());

                // 检查校对、审核是否已确认（使用更新后的值）
                Long checkerId = geoResultApproval.getCheckerId() != null ? geoResultApproval.getCheckerId() : currentRecord.getCheckerId();
                Long auditorId = geoResultApproval.getAuditorId() != null ? geoResultApproval.getAuditorId() : currentRecord.getAuditorId();

                // 如果试验(所有必需子角色)、校对、审核都已确认，根据退回来源状态决定流转目标
                if (allTestersConfirmed(merged) && checkerId != null && auditorId != null) {
                    Integer returnFrom = currentRecord.getReturnFromStatus();

                    if (returnFrom != null && returnFrom == 3) {
                        log.info("第一级节点试验、校对、审核都已确认，从状态3退回，直接流转到状态3");
                        geoResultApproval.setAuditStatus(3);
                        geoResultApproval.setReturnFromStatus(null);
                    } else {
                        log.info("第一级节点试验、校对、审核都已确认，流转到状态2");
                        geoResultApproval.setAuditStatus(2);
                        ensureStatusTwoAutoProjectLeader(geoResultApproval, currentRecord);
                        if (returnFrom != null) {
                            geoResultApproval.setReturnFromStatus(null);
                        }
                        try {
                            String projName = currentRecord.getProjectName() != null ? currentRecord.getProjectName() : "";
                            sendStatusTwoNotice(currentRecord, projName);
                        } catch (Exception e) {
                            log.warn("企业微信消息推送失败（不影响审批流程）", e);
                        }
                    }
                }
            }
        }
        
        // 第二节点自动流转逻辑：项目负责人自动通过，现场/专业负责人和审定角色都确认后进入批准
        if (geoResultApproval.getAuditStatus() != null && geoResultApproval.getAuditStatus() == 2) {
            GeoResultApproval currentRecord = geoResultApprovalMapper.selectGeoResultApprovalById(geoResultApproval.getId());
            
            if (currentRecord != null) {
                ensureStatusTwoAutoProjectLeader(geoResultApproval, currentRecord);

                Long reviewerId = geoResultApproval.getReviewerId() != null ?
                    geoResultApproval.getReviewerId() : currentRecord.getReviewerId();

                Long responsibleLeaderId = geoResultApproval.getResponsibleLeaderId() != null ?
                    geoResultApproval.getResponsibleLeaderId() : currentRecord.getResponsibleLeaderId();

                Date responsibleLeaderTime = geoResultApproval.getResponsibleLeaderTime() != null ?
                    geoResultApproval.getResponsibleLeaderTime() : currentRecord.getResponsibleLeaderTime();

                // 检查审定角色是否已确认
                Long authorizeId = geoResultApproval.getAuthorizeId() != null ? 
                    geoResultApproval.getAuthorizeId() : currentRecord.getAuthorizeId();
                
                // 项目负责人自动通过、现场/专业负责人已确认、审定角色已确认，自动流转到批准节点
                if (reviewerId != null && responsibleLeaderId != null && responsibleLeaderTime != null && authorizeId != null) {
                    log.info("第二级节点项目负责人自动通过、现场/专业负责人和审定角色都已确认，自动流转到批准节点");
                    geoResultApproval.setAuditStatus(3);
                }
            }
        }
        
        // 第三节点自动流转逻辑：进入批准节点后，使用第一个批准角色人员自动通过并流转到状态4
        if (geoResultApproval.getAuditStatus() != null && geoResultApproval.getAuditStatus() == 3) {
            GeoResultApproval currentRecord = geoResultApprovalMapper.selectGeoResultApprovalById(geoResultApproval.getId());
            
            if (currentRecord != null) {
                ensureAutoApprover(geoResultApproval, currentRecord);

                Long approverId = geoResultApproval.getApproverId() != null ?
                    geoResultApproval.getApproverId() : currentRecord.getApproverId();
                
                if (approverId != null) {
                    log.info("批准节点系统自动审批通过，流转到状态4");
                    geoResultApproval.setAuditStatus(4);

                    // 1. 先执行数据库更新，保存人员ID等信息
                    geoResultApprovalMapper.updateGeoResultApproval(geoResultApproval);

                    // 2. 通过审批ID重新查询完整记录（包含JOIN获取的人员名称）
                    GeoResultApproval fullApproval = geoResultApprovalMapper.selectGeoResultApprovalById(geoResultApproval.getId());

                    // 3. 审批最终通过，在已有文件上填充人员签名
                    try {
                        String newFilePath = signExistingReports(fullApproval);
                        if (newFilePath != null) {
                            // 更新文件路径
                            GeoResultApproval updatePath = new GeoResultApproval();
                            updatePath.setId(geoResultApproval.getId());
                            updatePath.setResultFilePath(newFilePath);
                            geoResultApprovalMapper.updateGeoResultApproval(updatePath);
                            log.info("审批通过，成果文件人员签名填充完成: {}", newFilePath);
                        }
                    } catch (Exception e) {
                        log.error("审批通过后填充人员签名失败", e);
                        // 不阻塞审批流程，仅记录日志
                    }

                    // 4. 通知提交人审批已通过
                    if (fullApproval != null && fullApproval.getSubmitterId() != null) {
                        try {
                            String projName = fullApproval.getProjectName() != null ? fullApproval.getProjectName() : "";
                            cropWeixinMessageHelper.sendToUser(
                                fullApproval.getSubmitterId(), "成果审批已通过",
                                "项目：" + projName + "\n您提交的成果审批已全部通过，成果数据已生成，请前往查看",
                                fullApproval.getId());
                        } catch (Exception e) {
                            log.warn("企业微信消息推送失败（不影响审批流程）", e);
                        }
                    }

                    // 已经更新过数据库，直接返回
                    return 1;
                }
            }
        }
        
        int result = geoResultApprovalMapper.updateGeoResultApproval(geoResultApproval);
        if (result > 0 && submitterConfirmed && Integer.valueOf(1).equals(geoResultApproval.getAuditStatus())) {
            try {
                GeoResultApproval latest = geoResultApprovalMapper.selectGeoResultApprovalById(geoResultApproval.getId());
                String projName = latest != null && latest.getProjectName() != null ? latest.getProjectName() : "";
                sendFirstNodeNotice(latest != null ? latest : originalRecord, projName);
            } catch (Exception e) {
                log.warn("企业微信消息推送失败（不影响审批流程）", e);
            }
        }
        return result;
    }

    private void validateNoPendingTemporarySampling(GeoResultApproval approval) {
        if (approval == null || approval.getProjectId() == null || approval.getBusinessType() == null) {
            return;
        }
        java.util.Set<String> businessTypes = new java.util.HashSet<>(
                Arrays.asList(approval.getBusinessType().split(",")));
        if (businessTypes.contains("4")
                && temporarySamplingMapper.countPendingWaterProcess(approval.getProjectId()) > 0) {
            throw new ServiceException("水腐蚀过程数据中存在待转正式临时取样，请补全后再提交成果审批");
        }
        if (businessTypes.contains("5")
                && temporarySamplingMapper.countPendingSoilProcess(approval.getProjectId()) > 0) {
            throw new ServiceException("土易溶盐过程数据中存在待转正式临时取样，请补全后再提交成果审批");
        }
    }

    /**
     * 通知第一节点待处理人：试验子角色 + 校对 + 审核。
     * 提交人二次确认时不向提交人本人推送企业微信消息。
     */
    private void sendFirstNodeNotice(GeoResultApproval approval, String projName) {
        if (approval == null) {
            return;
        }
        java.util.List<String> firstNodeRoles = new java.util.ArrayList<>(
            getRequiredTesterRoles(approval.getBusinessType()));
        firstNodeRoles.add("verification");
        firstNodeRoles.add("checker");
        cropWeixinMessageHelper.sendToRolesExcludeUsers(
            firstNodeRoles,
            approval.getSubmitterId() == null
                ? java.util.Collections.emptyList()
                : java.util.Collections.singletonList(approval.getSubmitterId()),
            "成果审批待确认",
            "项目：" + (projName != null ? projName : "") + "\n有新的成果审批需要您确认，请及时处理",
            approval.getId());
    }

    /**
     * 通知第二节点待处理人：现场/专业负责人 + 审定角色。
     */
    private void sendStatusTwoNotice(GeoResultApproval approval, String projName) {
        if (approval == null) {
            return;
        }
        String safeProjName = projName != null ? projName : "";
        try {
            sendResponsibleLeaderNotice(approval, safeProjName);
        } catch (Exception e) {
            log.warn("企业微信现场/专业负责人消息推送失败（不影响审批流程）", e);
        }

        try {
            cropWeixinMessageHelper.sendToRoles(
                Arrays.asList("authorize"),
                "成果审批待审定",
                "项目：" + safeProjName + "\n项目成果已完成同级审批，请及时进行审定处理",
                approval.getId());
        } catch (Exception e) {
            log.warn("企业微信审定消息推送失败（不影响审批流程）", e);
        }
    }

    /**
     * 初始化现场/专业负责人审批目标；项目负责人自动通过在流转到第二级时执行。
     */
    private void initProjectResponsibleNodes(GeoResultApproval approval) {
        if (approval == null || approval.getProjectId() == null || approval.getProjectId().trim().isEmpty()) {
            throw new RuntimeException("审批项目不能为空");
        }

        Long professionalLeaderId = geoResultApprovalMapper.selectProfessionalLeaderId(approval.getProjectId());
        if (professionalLeaderId == null) {
            throw new RuntimeException("项目负责人不能为空");
        }

        GeoResultApproval responsibleTarget = geoResultApprovalMapper.selectResponsibleLeaderTarget(approval.getProjectId());
        if (responsibleTarget == null || responsibleTarget.getResponsibleLeaderId() == null) {
            throw new RuntimeException("项目专业负责人和现场负责人不能同时为空");
        }
        approval.setResponsibleLeaderId(responsibleTarget.getResponsibleLeaderId());
        approval.setResponsibleLeaderType(responsibleTarget.getResponsibleLeaderType());
    }

    private void ensureStatusTwoAutoProjectLeader(GeoResultApproval approval) {
        if (approval == null) {
            return;
        }
        GeoResultApproval currentRecord = approval.getId() == null ? null : geoResultApprovalMapper.selectGeoResultApprovalById(approval.getId());
        ensureStatusTwoAutoProjectLeader(approval, currentRecord);
    }

    private void ensureStatusTwoAutoProjectLeader(GeoResultApproval approval, GeoResultApproval currentRecord) {
        if (approval == null) {
            return;
        }
        String projectId = approval.getProjectId();
        if ((projectId == null || projectId.trim().isEmpty()) && currentRecord != null) {
            projectId = currentRecord.getProjectId();
        }
        if (projectId == null || projectId.trim().isEmpty()) {
            throw new RuntimeException("审批项目不能为空");
        }

        if (approval.getReviewerId() == null && (currentRecord == null || currentRecord.getReviewerId() == null)) {
            Long professionalLeaderId = geoResultApprovalMapper.selectProfessionalLeaderId(projectId);
            if (professionalLeaderId == null) {
                throw new RuntimeException("项目负责人不能为空");
            }
            approval.setReviewerId(professionalLeaderId);
            approval.setReviewerTime(new Date());
        }

        if (approval.getResponsibleLeaderId() == null && (currentRecord == null || currentRecord.getResponsibleLeaderId() == null)) {
            GeoResultApproval responsibleTarget = geoResultApprovalMapper.selectResponsibleLeaderTarget(projectId);
            if (responsibleTarget == null || responsibleTarget.getResponsibleLeaderId() == null) {
                throw new RuntimeException("项目专业负责人和现场负责人不能同时为空");
            }
            approval.setResponsibleLeaderId(responsibleTarget.getResponsibleLeaderId());
            approval.setResponsibleLeaderType(responsibleTarget.getResponsibleLeaderType());
        }
    }

    private void ensureAutoApprover(GeoResultApproval approval, GeoResultApproval currentRecord) {
        if (approval == null) {
            return;
        }
        Long existingApproverId = approval.getApproverId() != null
            ? approval.getApproverId()
            : (currentRecord == null ? null : currentRecord.getApproverId());
        if (existingApproverId != null) {
            return;
        }

        Long approverId = geoResultApprovalMapper.selectFirstUserIdByRoleKey(ROLE_APPROVER);
        if (approverId == null) {
            throw new RuntimeException("未配置批准角色人员，无法自动批准");
        }
        approval.setApproverId(approverId);
        approval.setApproverTime(new Date());
    }

    private void sendResponsibleLeaderNotice(GeoResultApproval approval, String projName) {
        if (approval.getResponsibleLeaderId() == null) {
            log.info("成果审批现场/专业负责人通知跳过：审批{}未配置负责人", approval.getId());
            return;
        }
        String leaderLabel = getResponsibleLeaderTypeLabel(approval.getResponsibleLeaderType());
        cropWeixinMessageHelper.sendToUser(
            approval.getResponsibleLeaderId(),
            "成果审批待" + leaderLabel + "审批",
            "项目：" + projName + "\n项目成果已完成同级审批，请及时进行" + leaderLabel + "审批处理",
            approval.getId());
    }

    private String getResponsibleLeaderTypeLabel(String leaderType) {
        if (RESPONSIBLE_LEADER_SITE.equals(leaderType)) {
            return "现场负责人";
        }
        if (RESPONSIBLE_LEADER_SPECIALTY.equals(leaderType)) {
            return "专业负责人";
        }
        return "负责人";
    }

    /**
     * 批量删除成果审批流程
     *
     * @param ids 需要删除的数据主键
     * @return 结果
     */
    @Override
    public int deleteGeoResultApprovalByIds(String[] ids) {
        for (String id : ids) {
            deleteResultFiles(id);
        }
        return geoResultApprovalMapper.deleteGeoResultApprovalByIds(ids);
    }

    /**
     * 删除成果审批流程信息
     *
     * @param id 主键
     * @return 结果
     */
    @Override
    public int deleteGeoResultApprovalById(String id) {
        deleteResultFiles(id);
        return geoResultApprovalMapper.deleteGeoResultApprovalById(id);
    }

    /**
     * 将自动生成的Excel或手动上传的PDF导出为最终签章PDF。
     * 类型6/7在此处执行底部人员OCR和电子签名叠加。
     */
    @Override
    public String exportResultPdf(String approvalId, String businessType, String zkCode, String sampCode) {
        GeoResultApproval approval = geoResultApprovalMapper.selectGeoResultApprovalById(approvalId);
        if (approval == null) {
            throw new RuntimeException("审批记录不存在");
        }
        String resultPath = resolveResultExcelPath(approval, businessType, zkCode, sampCode);
        if (isExcelPath(resultPath)) {
            return excelPdfConvertService.convertProfileExcelToPdf(resultPath, businessType);
        }
        if (isPdfPath(resultPath)) {
            if (!Integer.valueOf(4).equals(approval.getAuditStatus())) {
                throw new RuntimeException("成果审批通过后才能预览签章PDF");
            }
            if (isCurveBusinessType(businessType)) {
                return curvePdfSignService.signAndStamp(resultPath, businessType);
            }
            String stampedPath = excelPdfConvertService.stampProfilePdf(resultPath, businessType);
            return stampedPath;
        }
        throw new RuntimeException("当前成果文件不是Excel或PDF，无法导出PDF");
    }

    /**
     * 批量下载全部原始Excel成果文件。
     */
    @Override
    public void downloadAllResultExcel(String approvalId, HttpServletResponse response) {
        try {
            GeoResultApproval approval = getApprovalOrThrow(approvalId);
            List<ResultDownloadItem> items = collectResultDownloadItems(approval, false);
            if (items.isEmpty()) {
                throw new RuntimeException("暂无可下载的Excel成果文件");
            }
            writeResultZip(response, buildZipFileName(approval, "全部原始Excel"), items);
        } catch (Exception e) {
            log.error("批量下载成果Excel失败: approvalId={}", approvalId, e);
            writeDownloadError(response, "批量下载Excel失败: " + e.getMessage());
        }
    }

    /**
     * 批量下载全部签章PDF成果文件。
     */
    @Override
    public void downloadAllResultPdf(String approvalId, HttpServletResponse response) {
        try {
            GeoResultApproval approval = getApprovalOrThrow(approvalId);
            if (approval.getAuditStatus() == null || approval.getAuditStatus() != 4) {
                throw new RuntimeException("成果审批通过后才能下载签章PDF");
            }
            List<ResultDownloadItem> items = collectResultDownloadItems(approval, true);
            if (items.isEmpty()) {
                throw new RuntimeException("暂无可下载的签章PDF成果文件");
            }
            writeResultZip(response, buildZipFileName(approval, "全部签章PDF"), items);
        } catch (Exception e) {
            log.error("批量下载成果PDF失败: approvalId={}", approvalId, e);
            writeDownloadError(response, "批量下载签章PDF失败: " + e.getMessage());
        }
    }

    private GeoResultApproval getApprovalOrThrow(String approvalId) {
        GeoResultApproval approval = geoResultApprovalMapper.selectGeoResultApprovalById(approvalId);
        if (approval == null) {
            throw new RuntimeException("审批记录不存在");
        }
        return approval;
    }

    private List<ResultDownloadItem> collectResultDownloadItems(GeoResultApproval approval, boolean asPdf) {
        List<ResultDownloadItem> items = new java.util.ArrayList<>();
        Map<String, Integer> entryNameCounter = new HashMap<>();
        for (String businessType : parseBusinessTypes(approval.getBusinessType())) {
            String sourcePath;
            try {
                sourcePath = resolveResultExcelPath(approval, businessType, null, null);
            } catch (Exception e) {
                log.warn("业务类型{}暂无成果文件，跳过批量下载: {}", businessType, e.getMessage());
                continue;
            }

            String downloadPath = sourcePath;
            if (asPdf && isCurveBusinessType(businessType) && !isPdfPath(sourcePath)) {
                log.warn("业务类型{}只支持PDF成果，跳过非PDF文件: {}", businessType, sourcePath);
                continue;
            } else if (asPdf && isExcelPath(sourcePath)) {
                downloadPath = excelPdfConvertService.convertProfileExcelToPdf(sourcePath, businessType);
            } else if (asPdf && isPdfPath(sourcePath)) {
                downloadPath = isCurveBusinessType(businessType)
                    ? curvePdfSignService.signAndStamp(sourcePath, businessType)
                    : excelPdfConvertService.stampProfilePdf(sourcePath, businessType);
            } else if (asPdf && !isPdfPath(sourcePath)) {
                log.warn("业务类型{}成果文件不是Excel/PDF，跳过签章PDF批量下载: {}", businessType, sourcePath);
                continue;
            } else if (!asPdf && !isExcelPath(sourcePath)) {
                log.warn("业务类型{}成果文件不是Excel，跳过原始Excel批量下载: {}", businessType, sourcePath);
                continue;
            }

            File file = resolveProfileDownloadFile(downloadPath);
            if (!file.exists() || !file.isFile()) {
                log.warn("业务类型{}成果物理文件不存在，跳过批量下载: {}", businessType, downloadPath);
                continue;
            }

            String entryName = buildZipEntryName(businessType, file, asPdf, entryNameCounter);
            items.add(new ResultDownloadItem(file, entryName));
        }
        return items;
    }

    private List<String> parseBusinessTypes(String businessType) {
        List<String> types = new java.util.ArrayList<>();
        if (businessType == null || businessType.trim().isEmpty()) {
            return types;
        }
        for (String type : businessType.split(",")) {
            String trimmed = type.trim();
            if (!trimmed.isEmpty() && !types.contains(trimmed)) {
                types.add(trimmed);
            }
        }
        return types;
    }

    private Map<String, String> parseGenerateTypeMap(GeoResultApproval approval, List<String> businessTypes) {
        Map<String, String> map = new HashMap<>();
        if (approval == null || approval.getGenerateType() == null || approval.getGenerateType().trim().isEmpty()) {
            return map;
        }
        String raw = approval.getGenerateType().trim();
        if (isJsonObjectString(raw)) {
            try {
                Map<String, Object> parsed = objectMapper.readValue(raw, new TypeReference<Map<String, Object>>() {});
                for (Map.Entry<String, Object> entry : parsed.entrySet()) {
                    map.put(entry.getKey(), normalizeGenerateTypeValue(String.valueOf(entry.getValue())));
                }
            } catch (Exception e) {
                log.warn("解析 generateType JSON 失败: {}", e.getMessage());
            }
            return map;
        }

        String normalized = normalizeGenerateTypeValue(raw);
        for (String businessType : businessTypes) {
            map.put(businessType, normalized);
        }
        return map;
    }

    private String normalizeGenerateTypeValue(String value) {
        if (value == null) {
            return "auto";
        }
        String trimmed = value.trim();
        if ("1".equals(trimmed)) {
            return "manual";
        }
        if ("0".equals(trimmed)) {
            return "auto";
        }
        if ("manual".equalsIgnoreCase(trimmed)) {
            return "manual";
        }
        return "auto";
    }

    private Map<String, String> parseResultFilePathMap(GeoResultApproval approval, List<String> businessTypes) {
        Map<String, String> map = new HashMap<>();
        if (approval == null || approval.getResultFilePath() == null || approval.getResultFilePath().trim().isEmpty()) {
            return map;
        }
        String raw = approval.getResultFilePath().trim();
        if (isJsonObjectString(raw)) {
            try {
                Map<String, Object> parsed = objectMapper.readValue(raw, new TypeReference<Map<String, Object>>() {});
                for (Map.Entry<String, Object> entry : parsed.entrySet()) {
                    Object value = entry.getValue();
                    map.put(entry.getKey(), value == null ? "" : String.valueOf(value));
                }
            } catch (Exception e) {
                log.warn("解析 resultFilePath JSON 失败: {}", e.getMessage());
            }
            return map;
        }

        if (raw.startsWith("/profile/") && !businessTypes.isEmpty()) {
            map.put(businessTypes.get(0), raw);
        }
        return map;
    }

    private boolean isJsonObjectString(String text) {
        return text != null && text.trim().startsWith("{") && text.trim().endsWith("}");
    }

    private File resolveProfileDownloadFile(String profilePath) {
        if (profilePath == null || profilePath.trim().isEmpty()) {
            throw new RuntimeException("成果文件路径为空");
        }
        if (!profilePath.startsWith("/profile/")) {
            throw new RuntimeException("只支持下载/profile目录下的成果文件");
        }
        return new File(UtumConfig.getProfile(), profilePath.substring("/profile/".length()));
    }

    private boolean isExcelPath(String path) {
        String ext = getLowerExtension(path);
        return "xls".equals(ext) || "xlsx".equals(ext) || "xlsm".equals(ext);
    }

    private boolean isPdfPath(String path) {
        return "pdf".equals(getLowerExtension(path));
    }

    private String getLowerExtension(String path) {
        if (path == null) {
            return "";
        }
        int queryIndex = path.indexOf('?');
        String cleanPath = queryIndex >= 0 ? path.substring(0, queryIndex) : path;
        int dotIndex = cleanPath.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == cleanPath.length() - 1) {
            return "";
        }
        return cleanPath.substring(dotIndex + 1).toLowerCase(java.util.Locale.ROOT);
    }

    private String buildZipEntryName(String businessType, File file, boolean asPdf, Map<String, Integer> counter) {
        String ext = asPdf ? "pdf" : getLowerExtension(file.getName());
        if (ext.isEmpty()) {
            ext = asPdf ? "pdf" : "xlsx";
        }
        String baseName = sanitizeZipName(getBusinessTypeName(businessType));
        String entryName = baseName + "." + ext;
        Integer count = counter.get(entryName);
        if (count == null) {
            counter.put(entryName, 1);
            return entryName;
        }
        counter.put(entryName, count + 1);
        return baseName + "(" + (count + 1) + ")." + ext;
    }

    private String sanitizeZipName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "成果文件";
        }
        return name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
    }

    private String buildZipFileName(GeoResultApproval approval, String suffix) {
        String projectName = sanitizeZipName(approval.getProjectName());
        if (projectName == null || projectName.isEmpty()) {
            projectName = "成果数据";
        }
        return projectName + "-" + suffix + ".zip";
    }

    private void writeResultZip(HttpServletResponse response, String zipFileName, List<ResultDownloadItem> items)
        throws IOException {
        response.reset();
        response.setContentType("application/zip");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        FileUtils.setAttachmentResponseHeader(response, zipFileName);

        try (ZipOutputStream zip = new ZipOutputStream(response.getOutputStream(), StandardCharsets.UTF_8)) {
            for (ResultDownloadItem item : items) {
                zip.putNextEntry(new ZipEntry(item.getEntryName()));
                Files.copy(item.getFile().toPath(), zip);
                zip.closeEntry();
            }
            zip.finish();
        }
    }

    private void writeDownloadError(HttpServletResponse response, String message) {
        if (response.isCommitted()) {
            return;
        }
        try {
            response.reset();
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JSON.toJSONString(AjaxResult.error(message)));
        } catch (Exception ex) {
            log.error("写入批量下载错误响应失败", ex);
        }
    }

    private static class ResultDownloadItem {
        private final File file;
        private final String entryName;

        private ResultDownloadItem(File file, String entryName) {
            this.file = file;
            this.entryName = entryName;
        }

        private File getFile() {
            return file;
        }

        private String getEntryName() {
            return entryName;
        }
    }

    /**
     * 删除审批记录对应的所有成果物理文件
     */
    private void deleteResultFiles(String id) {
        GeoResultApproval approval = geoResultApprovalMapper.selectGeoResultApprovalById(id);
        if (approval == null || approval.getResultFilePath() == null || approval.getResultFilePath().isEmpty()) {
            return;
        }
        try {
            Map<String, Object> pathMap = objectMapper.readValue(
                approval.getResultFilePath(), new TypeReference<Map<String, Object>>() {});
            for (Object value : pathMap.values()) {
                deleteFileValue(value);
            }
        } catch (Exception e) {
            log.warn("解析 resultFilePath 失败，跳过文件删除: {}", e.getMessage());
        }
    }

    /**
     * 递归删除文件值（支持字符串路径、JSON字符串嵌套 Map、Map 对象）
     */
    @SuppressWarnings("unchecked")
    private void deleteFileValue(Object value) {
        if (value instanceof String) {
            String str = (String) value;
            // bt=4/5：值是序列化后的 JSON 字符串 {"zkCode":{"sampCode":"/profile/..."}}
            if (str.startsWith("{")) {
                try {
                    Map<String, Object> nested = objectMapper.readValue(str, new TypeReference<Map<String, Object>>() {});
                    for (Object v : nested.values()) {
                        deleteFileValue(v);
                    }
                } catch (Exception e) {
                    log.warn("解析嵌套文件路径JSON失败: {}", e.getMessage());
                }
            } else {
                deletePhysicalFile(str);
            }
        } else if (value instanceof Map) {
            for (Object v : ((Map<?, ?>) value).values()) {
                deleteFileValue(v);
            }
        }
    }

    /**
     * 删除单个物理文件（路径格式：/profile/soiltest/result/xxx）
     */
    private void deletePhysicalFile(String profilePath) {
        if (profilePath == null || profilePath.isEmpty()) return;
        try {
            String realPath = com.utum.common.config.UtumConfig.getProfile()
                + profilePath.replace("/profile", "");
            File file = new File(realPath);
            if (file.exists() && file.isFile()) {
                boolean deleted = file.delete();
                if (deleted) {
                    log.info("成果文件已删除: {}", realPath);
                } else {
                    log.warn("成果文件删除失败: {}", realPath);
                }
            }
        } catch (Exception e) {
            log.warn("删除成果文件异常: {}", e.getMessage());
        }
    }
    
    /**
     * 生成成果表（公开方法，可手动调用）
     * 
     * @param approvalId 审批ID
     * @return 生成的文件路径
     */
    public String generateAndSaveReport(String approvalId) {
        GeoResultApproval approval = geoResultApprovalMapper.selectGeoResultApprovalById(approvalId);
        if (approval == null) {
            throw new RuntimeException("审批记录不存在: " + approvalId);
        }
        
        // 重新执行自动生成逻辑
        autoGenerateReportsOnInsert(approval);
        geoResultApprovalMapper.updateGeoResultApproval(approval);
        
        return approval.getResultFilePath();
    }

    private String resolveResultExcelPath(GeoResultApproval approval, String businessType, String zkCode, String sampCode) {
        if (businessType == null || businessType.trim().isEmpty()) {
            throw new RuntimeException("业务类型不能为空");
        }
        if (approval.getResultFilePath() == null || approval.getResultFilePath().trim().isEmpty()) {
            throw new RuntimeException("暂无成果文件");
        }

        String bt = businessType.trim();
        String latestRevisionPath = resolveLatestRevisionPath(approval.getId(), bt);
        if (latestRevisionPath != null && !latestRevisionPath.trim().isEmpty()) {
            return latestRevisionPath;
        }

        String value;
        try {
            Map<String, String> resultFilePathMap = objectMapper.readValue(
                approval.getResultFilePath(), new TypeReference<Map<String, String>>() {});
            value = resultFilePathMap.get(bt);
        } catch (Exception e) {
            if (approval.getResultFilePath().startsWith("/profile/")) {
                value = approval.getResultFilePath();
            } else {
                throw new RuntimeException("成果文件路径解析失败");
            }
        }

        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException("当前业务类型暂无成果文件");
        }

        return value;
    }

    private String resolveLatestRevisionPath(String approvalId, String businessType) {
        GeoResultFileRevision latest = geoResultFileRevisionMapper.selectLatestRevision(
            approvalId,
            businessType,
            null,
            null
        );
        if (latest == null || latest.getFilePath() == null || latest.getFilePath().trim().isEmpty()) {
            return null;
        }
        log.info("导出PDF使用最新修订成果: approvalId={}, businessType={}, version={}, path={}",
            approvalId, businessType, latest.getVersion(), latest.getFilePath());
        return latest.getFilePath();
    }
    
    /**
     * 审批最终通过时，在已生成的自动成果文件上填充人员签名。
     * 手动上传PDF保留原始文件，机构电子签章仅在导出PDF时生成。
     * 
     * @param approval 审批记录（包含完整人员信息）
     * @return 合并后的 resultFilePath JSON
     */
    private String signExistingReports(GeoResultApproval approval) {
        if (approval == null || approval.getBusinessType() == null) {
            return null;
        }
        
        List<String> bizTypes = parseBusinessTypes(approval.getBusinessType());
        Map<String, String> generateTypeMap = parseGenerateTypeMap(approval, bizTypes);
        Map<String, String> resultFilePathMap = parseResultFilePathMap(approval, bizTypes);

        for (String bizType : bizTypes) {
            String genType = generateTypeMap.getOrDefault(bizType, "auto");
            
            if ("auto".equals(genType)) {
                try {
                    String existingPath = resultFilePathMap.get(bizType);
                    if (existingPath == null || existingPath.isEmpty()) {
                        log.warn("业务类型{}的文件路径为空，跳过人员签名填充", bizType);
                        continue;
                    }
                    String signedPath = signExistingReportByType(bizType, existingPath, approval);
                    if (signedPath != null) {
                        resultFilePathMap.put(bizType, signedPath);
                    }
                } catch (Exception e) {
                    log.error("业务类型{}人员签名填充失败", bizType, e);
                }
            } else if ("manual".equals(genType)) {
                log.info("业务类型{}为手动上传成果，审批完成保留原始PDF，导出PDF时再进行机构电子签章", bizType);
            }
        }
        
        try {
            return objectMapper.writeValueAsString(resultFilePathMap);
        } catch (Exception e) {
            log.error("序列化 resultFilePath JSON 失败", e);
            return null;
        }
    }
    
    /**
     * 根据单个业务类型在已有文件上填充人员签名
     */
    private String signExistingReportByType(String bizType, String existingPath, GeoResultApproval approval) {
        switch (bizType) {
            case "1": // 岩土试验 — 单个文件路径
                return geoResultReportGenerator.signExistingReport(existingPath, approval);
            case "2": // 岩石单轴 — 单个文件路径
                return rockUniaxialResultReportGenerator.signExistingReport(existingPath, approval);
            case "3": // 岩石点荷载 — 单个文件路径
                return rockPointLoadResultReportGenerator.signExistingReport(existingPath, approval);
            case "4": // 水腐蚀性 — 单个项目级多页Excel
                return geoWaterCorrosionResultReportGenerator.signExistingReport(existingPath, approval);
            case "5": // 土可溶盐 — 单个项目级多页Excel
                return geoSoilSolubleSaltResultReportGenerator.signExistingReport(existingPath, approval);
            default:
                log.warn("未知的业务类型: {}", bizType);
                return null;
        }
    }
}


