package com.utum.borehole.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.borehole.domain.StrataRecoveryRateInfo;
import com.utum.borehole.domain.UkStandardStratumQuery;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.domain.dto.ZkStratumDescriptionQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 地层描述Mapper接口
 *
 * @author cq
 * @date 2024-04-22
 */
@Mapper
public interface ZkStratumDescriptionMapper extends BaseMapper<ZkStratumDescription> {

    /**
     * 查询地层描述列表
     *
     * @param zkStratumDescriptionQuery 地层描述
     * @return 地层描述集合
     */
    List<ZkStratumDescription> selectZkStratumDescriptionList(ZkStratumDescriptionQuery zkStratumDescriptionQuery);

    /**
     * 查询项目地层描述列表根据地层编号查询
     *
     * @param zkStratumDescriptionQuery 地层描述
     * @return 地层描述集合
     */
    List<ZkStratumDescription> selectProjectStratumDescriptionListByStratumCode(ZkStratumDescriptionQuery zkStratumDescriptionQuery);


    /**
     * 查询项目地层描述列表中的采取率、rqd信息
     *
     * @param boreholeId 钻孔id
     * @return 地层描述集合
     */
    @Select("select id,stratum_bottom_depth as stratumBottomDepth,rock_rqd as rockRqd,recovery_ratio as recoveryRatio  from zk_stratum_description where borehole_id = #{boreholeId} order by stratum_bottom_depth asc ")
    List<StrataRecoveryRateInfo> selectRecoveryRateInfo(@Param("boreholeId") String boreholeId);

    @Select("select * from uk_standard_stratum where layer_code = #{layerCode} and belong_project_id = #{belongProjectId} order by update_time desc, create_time desc, id asc limit 1")
    UkStandardStratumQuery getStandardStratumByLayerCodeAndProjectId(UkStandardStratumQuery query);

    @Select("select * from uk_standard_stratum where layer_code = #{layerCode} and belong_project_id = #{belongProjectId} order by update_time desc, create_time desc, id asc")
    List<UkStandardStratumQuery> listStandardStratumByLayerCodeAndProjectId(UkStandardStratumQuery query);
}
