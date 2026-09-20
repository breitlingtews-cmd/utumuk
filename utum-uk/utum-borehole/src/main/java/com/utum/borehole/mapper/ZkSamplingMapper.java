package com.utum.borehole.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.borehole.domain.EntrustSampingUpdate;
import com.utum.borehole.domain.ZkSampling;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.domain.dto.ZkSamplingQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 取样记录Mapper接口
 *
 * @author cq
 * @date 2024-04-22
 */
@Mapper
public interface ZkSamplingMapper extends BaseMapper<ZkSampling> {

    /**
     * 查询取样记录列表
     *
     * @param zkSamplingQuery 取样记录
     * @return 取样记录集合
     */
    List<ZkSampling> selectZkSamplingList(ZkSamplingQuery zkSamplingQuery);

    List<ZkSampling> getNoEntrustSamplingByProject(@Param("type") String type, @Param("projectId") String projectId);


    List<ZkSampling> getEntrustSamplingByType(@Param("entrustId")String entrustId);

    /**
     *  匹配地层名称对应的地层层号
     * @param zkSampling 参数
     * @return  层号
     */
    @Select("select max(stratum_code) as stratumCode,max(stratum_color) as stratumColor ,max(stratum_status) as stratumstatus  from zk_stratum_description where borehole_id = #{boreholeId} and stratum_name = #{stratumName} and  stratum_top_depth<=#{topDepth} and stratum_bottom_depth>=#{bottomDepth}")
    ZkStratumDescription getStratumCodeByStratumNameAndDepth(ZkSampling zkSampling);


    @Select("SELECT\n" +
            "\tzk_sampling.ID,\n" +
            "\tzk_sampling.borehole_id,\n" +
            "\tzk_sampling.sampling_type,\n" +
            "\tzk_sampling.sampling_code,\n" +
            "\tzk_sampling.top_depth,\n" +
            "\tzk_sampling.bottom_depth,\n" +
            "\tzk_sampling.soil_sample_type,\n" +
            "\tzk_sampling.water_sample_type,\n" +
            "\tzk_sampling.stratum_name,\n" +
            "\tzk_sampling.description,\n" +
            "\tzk_sampling.sample_rq_code,\n" +
            "\tzk_sampling.sampling_tool,\n" +
            "\tzk_sampling.image_url,\n" +
            "\tzk_sampling.create_time,\n" +
            "\tzk_sampling.update_time \n" +
            "FROM\n" +
            "\tzk_sampling\n" +
            "\tLEFT JOIN zk_design ON zk_design.ID = zk_sampling.borehole_id \n" +
            "\tLEFT JOIN zk_stratum_description on zk_stratum_description.borehole_id = zk_sampling.borehole_id \n" +
            "WHERE\n" +
            "\tzk_sampling.sampling_type = '岩样' \n" +
            "\tAND zk_stratum_description.weathering_degree = '强风化'\n" +
            "\tAND zk_design.belong_project_id = #{projectId} \n" +
            "\tAND NOT EXISTS ( SELECT 1 FROM zk_entrust_samping WHERE zk_entrust_samping.samping_id = zk_sampling.ID )")
    List<ZkSampling> getNoEntrustStrongWeatheringSamplingByProject(@Param("projectId") String projectId);

    /**
     * 查询样品是否已经属于某个委托
     * @param sampingId 样品id
     * @return 记录数
     */
    @Select("select count(*) from zk_entrust_samping where samping_id = #{sampingId}")
    Long hasZkEntrustSamping(@Param("sampingId") String sampingId);

    @Update("update zk_entrust_samping set color = #{color} ,status = #{status},stratum_code = #{stratumCode},samping_depth = #{sampingDepth},sampling_time = #{samplingTime},samping_code = #{sampingCode},samping_name = #{sampingName},smaping_type = #{smapingType}  where samping_id = #{sampingId} ")
    void updateZkEntrustSampingStratumKey(EntrustSampingUpdate zkEntrustSamping);
}
