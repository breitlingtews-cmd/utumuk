package com.utum.soiltest.mapper;

import java.util.List;
import com.utum.common.annotation.UUID;
import com.utum.soiltest.domain.GeoResultFileRevision;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 成果文件修订历史Mapper接口
 * 
 * @author utum
 * @date 2026-03-10
 */
@Mapper
public interface GeoResultFileRevisionMapper {

    /**
     * 查询修订历史列表
     * 
     * @param revision 查询条件
     * @return 修订历史集合
     */
    List<GeoResultFileRevision> selectRevisionList(GeoResultFileRevision revision);

    /**
     * 根据ID查询修订记录。
     *
     * @param id 修订记录ID
     * @return 修订记录，无记录返回null
     */
    GeoResultFileRevision selectRevisionById(@Param("id") String id);

    /**
     * 查询最新修订版本。
     *
     * @param approvalId 审批ID
     * @param businessType 业务类型
     * @param zkCode 钻孔编号（可选）
     * @param sampCode 取样编号（可选）
     * @return 最新修订记录，无记录返回null
     */
    GeoResultFileRevision selectLatestRevision(@Param("approvalId") String approvalId,
                                               @Param("businessType") String businessType,
                                               @Param("zkCode") String zkCode,
                                               @Param("sampCode") String sampCode);

    /**
     * 查询当前最大版本号
     * 
     * @param approvalId 审批ID
     * @param businessType 业务类型
     * @param zkCode 钻孔编号（可选）
     * @param sampCode 取样编号（可选）
     * @return 最大版本号，无记录返回null
     */
    Integer selectMaxVersion(@Param("approvalId") String approvalId,
                             @Param("businessType") String businessType,
                             @Param("zkCode") String zkCode,
                             @Param("sampCode") String sampCode);

    /**
     * 新增修订记录
     * 
     * @param revision 修订记录
     * @return 结果
     */
    @UUID
    int insertRevision(GeoResultFileRevision revision);

    /**
     * 根据审批ID查询修订记录数
     * 
     * @param approvalId 审批ID
     * @param businessType 业务类型
     * @param zkCode 钻孔编号（可选）
     * @param sampCode 取样编号（可选）
     * @return 记录数
     */
    int countRevisions(@Param("approvalId") String approvalId,
                       @Param("businessType") String businessType,
                       @Param("zkCode") String zkCode,
                       @Param("sampCode") String sampCode);
}
