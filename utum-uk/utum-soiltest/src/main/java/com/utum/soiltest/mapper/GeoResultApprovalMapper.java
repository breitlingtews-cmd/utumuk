package com.utum.soiltest.mapper;

import java.util.List;
import com.utum.common.annotation.UUID;
import com.utum.soiltest.domain.GeoResultApproval;
import com.utum.soiltest.domain.vo.ReportPersonnelInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 成果审批流程Mapper接口
 * 
 * @author utum
 * @date 2026-01-13
 */
@Mapper
public interface GeoResultApprovalMapper {
    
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
    List<GeoResultApproval> selectByProjectId(@Param("projectId") String projectId);

    /**
     * 根据业务ID查询
     * 
     * @param businessId 业务ID
     * @return 成果审批流程
     */
    GeoResultApproval selectByBusinessId(@Param("businessId") String businessId);

    /**
     * 新增成果审批流程
     * 
     * @param geoResultApproval 成果审批流程
     * @return 结果
     */
    @UUID
    int insertGeoResultApproval(GeoResultApproval geoResultApproval);

    /**
     * 修改成果审批流程
     * 
     * @param geoResultApproval 成果审批流程
     * @return 结果
     */
    int updateGeoResultApproval(GeoResultApproval geoResultApproval);

    /**
     * 删除成果审批流程
     * 
     * @param id 主键
     * @return 结果
     */
    int deleteGeoResultApprovalById(String id);

    /**
     * 批量删除成果审批流程
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteGeoResultApprovalByIds(String[] ids);
    
    /**
     * 根据业务ID查询人员信息
     * 
     * @param businessId 业务ID（委托ID或样品ID）
     * @return 人员信息
     */
    @Select("SELECT t.nick_name as testerName, c.nick_name as checkerName, " +
            "a.nick_name as auditorName, az.nick_name as authorizeName, " +
            "r.nick_name as reviewerName, p.nick_name as approverName " +
            "FROM geo_result_approval ga " +
            "LEFT JOIN sys_user t ON ga.tester_id = t.user_id " +
            "LEFT JOIN sys_user c ON ga.checker_id = c.user_id " +
            "LEFT JOIN sys_user a ON ga.auditor_id = a.user_id " +
            "LEFT JOIN sys_user az ON ga.authorize_id = az.user_id " +
            "LEFT JOIN sys_user r ON ga.reviewer_id = r.user_id " +
            "LEFT JOIN sys_user p ON ga.approver_id = p.user_id " +
            "WHERE ga.business_id = #{businessId} AND ga.del_flag = '0' " +
            "ORDER BY ga.create_time DESC LIMIT 1")
    ReportPersonnelInfo selectPersonnelByBusinessId(@Param("businessId") String businessId);

    /**
     * 查询项目负责人（创建/修改项目弹窗中的“项目负责人”，审批流中自动通过）。
     */
    @Select("SELECT professional_leader FROM uk_project WHERE id = #{projectId}")
    Long selectProfessionalLeaderId(@Param("projectId") String projectId);

    /**
     * 查询成果审批现场/专业负责人目标，优先现场负责人，否则专业负责人。
     */
    @Select("SELECT " +
            "CASE WHEN site_leader IS NOT NULL THEN site_leader ELSE specialty_leader END AS responsible_leader_id, " +
            "CASE WHEN site_leader IS NOT NULL THEN 'site' WHEN specialty_leader IS NOT NULL THEN 'specialty' ELSE NULL END AS responsible_leader_type " +
            "FROM uk_project WHERE id = #{projectId}")
    GeoResultApproval selectResponsibleLeaderTarget(@Param("projectId") String projectId);

    /**
     * 查询指定角色下第一个正常系统用户。
     */
    @Select("SELECT u.user_id " +
            "FROM sys_user u " +
            "INNER JOIN sys_user_role ur ON u.user_id = ur.user_id " +
            "INNER JOIN sys_role r ON ur.role_id = r.role_id " +
            "WHERE r.role_key = #{roleKey} " +
            "AND u.del_flag = '0' " +
            "AND u.status = '0' " +
            "AND r.del_flag = '0' " +
            "AND r.status = '0' " +
            "ORDER BY u.user_id ASC " +
            "LIMIT 1")
    Long selectFirstUserIdByRoleKey(@Param("roleKey") String roleKey);
}
