package com.utum.soiltest.service.impl;

import java.util.List;
import java.io.File;
import com.utum.soiltest.util.SoilResultPrintLayout;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.utum.common.config.UtumConfig;
import com.utum.common.utils.file.FileUploadUtils;
import com.utum.soiltest.domain.GeoResultApproval;
import com.utum.soiltest.domain.GeoResultFileRevision;
import com.utum.soiltest.mapper.GeoResultApprovalMapper;
import com.utum.soiltest.mapper.GeoResultFileRevisionMapper;
import com.utum.soiltest.service.IGeoResultFileRevisionService;

/**
 * 成果文件修订历史Service业务层处理
 * 
 * @author utum
 * @date 2026-03-10
 */
@Service
public class GeoResultFileRevisionServiceImpl implements IGeoResultFileRevisionService {

    private static final Logger log = LoggerFactory.getLogger(GeoResultFileRevisionServiceImpl.class);

    @Autowired
    private GeoResultFileRevisionMapper revisionMapper;

    @Autowired
    private GeoResultApprovalMapper approvalMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 上传修订文件
     */
    @Override
    @Transactional
    public int uploadRevision(String approvalId, String businessType,
                              String zkCode, String sampCode,
                              MultipartFile file, String remark,
                              Long uploaderId, String uploaderName) {
        try {
            zkCode = null;
            sampCode = null;
            // 1. 查询审批记录
            GeoResultApproval approval = approvalMapper.selectGeoResultApprovalById(approvalId);
            if (approval == null) {
                throw new RuntimeException("审批记录不存在: " + approvalId);
            }

            // 2. 如果是首次修订，先将当前文件保存为V1
            int existingCount = revisionMapper.countRevisions(approvalId, businessType, zkCode, sampCode);
            if (existingCount == 0) {
                // 获取当前文件路径
                String currentFilePath = getCurrentFilePath(approval, businessType, zkCode, sampCode);
                if (currentFilePath != null && !currentFilePath.isEmpty()) {
                    GeoResultFileRevision v1 = new GeoResultFileRevision();
                    v1.setApprovalId(approvalId);
                    v1.setBusinessType(businessType);
                    v1.setZkCode(zkCode);
                    v1.setSampCode(sampCode);
                    v1.setVersion(1);
                    v1.setFilePath(currentFilePath);
                    v1.setFileName("原始版本");
                    v1.setUploaderName("系统");
                    v1.setRemark("原始版本（自动生成）");
                    revisionMapper.insertRevision(v1);
                }
            }

            // 3. 上传文件到服务器
            String uploadPath = UtumConfig.getUploadPath() + "/soiltest/revision";
            String savedPath = FileUploadUtils.upload(uploadPath, file);
            if ("1".equals(businessType.trim())) {
                File uploaded = new File(UtumConfig.getProfile() + savedPath.substring("/profile".length()));
                SoilResultPrintLayout.normalizeRevisionFile(uploaded);
            }

            // 4. 计算新版本号
            Integer maxVersion = revisionMapper.selectMaxVersion(approvalId, businessType, zkCode, sampCode);
            int newVersion = (maxVersion != null ? maxVersion : 0) + 1;

            // 5. 存入修订记录
            GeoResultFileRevision revision = new GeoResultFileRevision();
            revision.setApprovalId(approvalId);
            revision.setBusinessType(businessType);
            revision.setZkCode(zkCode);
            revision.setSampCode(sampCode);
            revision.setVersion(newVersion);
            revision.setFilePath(savedPath);
            revision.setFileName(file.getOriginalFilename());
            revision.setUploaderId(uploaderId);
            revision.setUploaderName(uploaderName);
            revision.setRemark(remark);
            revisionMapper.insertRevision(revision);

            // 6. 更新主表 resultFilePath 为新文件
            updateApprovalFilePath(approval, businessType, zkCode, sampCode, savedPath);

            return newVersion;
        } catch (Exception e) {
            log.error("上传修订文件失败", e);
            throw new RuntimeException("上传修订文件失败: " + e.getMessage(), e);
        }
    }

    /**
     * 恢复到某个历史版本。恢复不会覆盖历史记录，而是新增一条指向目标版本文件的最新版本记录。
     */
    @Override
    @Transactional
    public int restoreRevision(String approvalId, String businessType, String revisionId, String remark,
                               Long uploaderId, String uploaderName) {
        try {
            GeoResultApproval approval = approvalMapper.selectGeoResultApprovalById(approvalId);
            if (approval == null) {
                throw new RuntimeException("审批记录不存在: " + approvalId);
            }

            GeoResultFileRevision target = revisionMapper.selectRevisionById(revisionId);
            if (target == null) {
                throw new RuntimeException("需要恢复的修订版本不存在");
            }
            if (!approvalId.equals(target.getApprovalId()) || !businessType.equals(target.getBusinessType())) {
                throw new RuntimeException("需要恢复的修订版本与当前审批记录不匹配");
            }

            String zkCode = null;
            String sampCode = null;
            Integer maxVersion = revisionMapper.selectMaxVersion(approvalId, businessType, zkCode, sampCode);
            int newVersion = (maxVersion != null ? maxVersion : 0) + 1;

            GeoResultFileRevision revision = new GeoResultFileRevision();
            revision.setApprovalId(approvalId);
            revision.setBusinessType(businessType);
            revision.setZkCode(zkCode);
            revision.setSampCode(sampCode);
            revision.setVersion(newVersion);
            revision.setFilePath(target.getFilePath());
            revision.setFileName(target.getFileName());
            revision.setUploaderId(uploaderId);
            revision.setUploaderName(uploaderName);
            revision.setRemark(buildRestoreRemark(target, remark));
            revisionMapper.insertRevision(revision);

            updateApprovalFilePath(approval, businessType, zkCode, sampCode, target.getFilePath());
            return newVersion;
        } catch (Exception e) {
            log.error("恢复修订版本失败", e);
            throw new RuntimeException("恢复修订版本失败: " + e.getMessage(), e);
        }
    }

    /**
     * 查询修订历史列表
     */
    @Override
    public List<GeoResultFileRevision> listRevisions(String approvalId, String businessType,
                                                      String zkCode, String sampCode) {
        GeoResultFileRevision query = new GeoResultFileRevision();
        query.setApprovalId(approvalId);
        query.setBusinessType(businessType);
        query.setZkCode(null);
        query.setSampCode(null);
        return revisionMapper.selectRevisionList(query);
    }

    /**
     * 查询某文件是否有修订记录
     */
    @Override
    public boolean hasRevisions(String approvalId, String businessType,
                                String zkCode, String sampCode) {
        return revisionMapper.countRevisions(approvalId, businessType, null, null) > 0;
    }

    private String buildRestoreRemark(GeoResultFileRevision target, String remark) {
        StringBuilder builder = new StringBuilder();
        builder.append("恢复至 V").append(target.getVersion());
        if (target.getRemark() != null && !target.getRemark().trim().isEmpty()) {
            builder.append("：").append(target.getRemark().trim());
        }
        if (remark != null && !remark.trim().isEmpty()) {
            builder.append("；").append(remark.trim());
        }
        return builder.toString();
    }

    /**
     * 获取当前文件路径（从审批记录的 resultFilePath JSON 中解析）
     */
    private String getCurrentFilePath(GeoResultApproval approval, String businessType,
                                      String zkCode, String sampCode) {
        try {
            if (approval.getResultFilePath() == null || approval.getResultFilePath().isEmpty()) {
                return null;
            }
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> paths = objectMapper.readValue(approval.getResultFilePath(), java.util.Map.class);
            Object val = paths.get(businessType);
            if (val == null) return null;

            String valStr = val.toString();
            return valStr;
        } catch (Exception e) {
            log.warn("解析当前文件路径失败", e);
            return null;
        }
    }

    /**
     * 更新审批记录的 resultFilePath（将某业务类型的文件路径替换为新路径）
     */
    @SuppressWarnings("unchecked")
    private void updateApprovalFilePath(GeoResultApproval approval, String businessType,
                                         String zkCode, String sampCode, String newPath) {
        try {
            java.util.Map<String, Object> paths;
            if (approval.getResultFilePath() != null && !approval.getResultFilePath().isEmpty()) {
                paths = objectMapper.readValue(approval.getResultFilePath(), java.util.Map.class);
            } else {
                paths = new java.util.LinkedHashMap<>();
            }

            paths.put(businessType, newPath);

            // 更新审批记录
            GeoResultApproval updateObj = new GeoResultApproval();
            updateObj.setId(approval.getId());
            updateObj.setResultFilePath(objectMapper.writeValueAsString(paths));
            approvalMapper.updateGeoResultApproval(updateObj);
        } catch (Exception e) {
            log.error("更新审批文件路径失败", e);
            throw new RuntimeException("更新审批文件路径失败: " + e.getMessage(), e);
        }
    }
}
