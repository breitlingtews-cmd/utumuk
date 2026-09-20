package com.utum.soiltest.service;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import com.utum.soiltest.domain.GeoResultApproval;

/**
 * 成果审批流程Service接口
 * 
 * @author utum
 * @date 2026-01-13
 */
public interface IGeoResultApprovalService {
    
    /**
     * 查询成果审批流程
     * 
     * @param id 主键
     * @return 成果审批流程
     */
    GeoResultApproval selectGeoResultApprovalById(String id);

    /**
     * 查询成果审批流程列表
     * 
     * @param geoResultApproval 成果审批流程
     * @return 成果审批流程集合
     */
    List<GeoResultApproval> selectGeoResultApprovalList(GeoResultApproval geoResultApproval);

    /**
     * 根据项目ID查询
     * 
     * @param projectId 项目ID
     * @return 成果审批流程集合
     */
    List<GeoResultApproval> selectByProjectId(String projectId);

    /**
     * 根据业务ID查询
     * 
     * @param businessId 业务ID
     * @return 成果审批流程
     */
    GeoResultApproval selectByBusinessId(String businessId);

    /**
     * 新增成果审批流程
     * 
     * @param geoResultApproval 成果审批流程
     * @return 结果
     */
    int insertGeoResultApproval(GeoResultApproval geoResultApproval);

    /**
     * 修改成果审批流程
     * 
     * @param geoResultApproval 成果审批流程
     * @return 结果
     */
    int updateGeoResultApproval(GeoResultApproval geoResultApproval);

    /**
     * 批量删除成果审批流程
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteGeoResultApprovalByIds(String[] ids);

    /**
     * 删除成果审批流程信息
     * 
     * @param id 主键
     * @return 结果
     */
    int deleteGeoResultApprovalById(String id);

    /**
     * 将成果 Excel 导出为 PDF
     *
     * @param approvalId 审批ID
     * @param businessType 业务类型
     * @param zkCode 钻孔编号（多文件成果可选）
     * @param sampCode 取样编号（多文件成果可选）
     * @return PDF 的 /profile 路径
     */
    String exportResultPdf(String approvalId, String businessType, String zkCode, String sampCode);

    /**
     * 批量下载成果原始 Excel 文件。
     *
     * @param approvalId 审批ID
     * @param response 响应对象
     */
    void downloadAllResultExcel(String approvalId, HttpServletResponse response);

    /**
     * 批量下载成果签章 PDF 文件。
     *
     * @param approvalId 审批ID
     * @param response 响应对象
     */
    void downloadAllResultPdf(String approvalId, HttpServletResponse response);
}
