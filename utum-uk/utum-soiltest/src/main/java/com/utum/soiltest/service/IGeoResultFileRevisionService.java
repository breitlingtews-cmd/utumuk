package com.utum.soiltest.service;

import java.util.List;
import com.utum.soiltest.domain.GeoResultFileRevision;
import org.springframework.web.multipart.MultipartFile;

/**
 * 成果文件修订历史Service接口
 * 
 * @author utum
 * @date 2026-03-10
 */
public interface IGeoResultFileRevisionService {

    /**
     * 上传修订文件
     * 
     * @param approvalId 审批记录ID
     * @param businessType 业务类型
     * @param zkCode 钻孔编号（兼容旧调用，当前按项目级版本忽略）
     * @param sampCode 取样编号（兼容旧调用，当前按项目级版本忽略）
     * @param file 上传的文件
     * @param remark 修订说明
     * @param uploaderId 上传人ID
     * @param uploaderName 上传人名称
     * @return 新版本号
     */
    int uploadRevision(String approvalId, String businessType,
                       String zkCode, String sampCode,
                       MultipartFile file, String remark,
                       Long uploaderId, String uploaderName);

    /**
     * 恢复到某个历史版本，并新增一条最新修订记录。
     *
     * @param approvalId 审批记录ID
     * @param businessType 业务类型
     * @param revisionId 需要恢复的历史修订记录ID
     * @param remark 恢复说明
     * @param uploaderId 操作人ID
     * @param uploaderName 操作人名称
     * @return 新版本号
     */
    int restoreRevision(String approvalId, String businessType, String revisionId, String remark,
                        Long uploaderId, String uploaderName);

    /**
     * 查询修订历史列表
     * 
     * @param approvalId 审批记录ID
     * @param businessType 业务类型
     * @param zkCode 钻孔编号（兼容旧调用，当前按项目级版本忽略）
     * @param sampCode 取样编号（兼容旧调用，当前按项目级版本忽略）
     * @return 修订历史集合（按版本号倒序）
     */
    List<GeoResultFileRevision> listRevisions(String approvalId, String businessType,
                                               String zkCode, String sampCode);

    /**
     * 查询某文件是否有修订记录
     * 
     * @param approvalId 审批记录ID
     * @param businessType 业务类型
     * @param zkCode 钻孔编号（兼容旧调用，当前按项目级版本忽略）
     * @param sampCode 取样编号（兼容旧调用，当前按项目级版本忽略）
     * @return 是否有修订记录
     */
    boolean hasRevisions(String approvalId, String businessType,
                         String zkCode, String sampCode);
}
