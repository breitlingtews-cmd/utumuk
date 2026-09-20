package com.utum.soiltest.mapper;

import com.utum.soiltest.domain.ZkEntrustSamping;
import com.utum.soiltest.domain.vo.RockOrSolidTestVo;
import com.utum.soiltest.domain.vo.ZkEntrustSampingQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


/**
 * 【请填写功能名称】Mapper接口
 * 
 * @author huangboran
 * @date 2024-06-14
 */
@Mapper
public interface ZkEntrustSampingMapper 
{
    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    public ZkEntrustSamping selectZkEntrustSampingById(String id);

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param zkEntrustSamping 【请填写功能名称】
     * @return 【请填写功能名称】集合
     */
    public List<ZkEntrustSamping> selectZkEntrustSampingList(ZkEntrustSamping zkEntrustSamping);

    /**
     * 新增【请填写功能名称】
     * 
     * @param zkEntrustSamping 【请填写功能名称】
     * @return 结果
     */
    public int insertZkEntrustSamping(ZkEntrustSamping zkEntrustSamping);

    /**
     * 修改【请填写功能名称】
     * 
     * @param zkEntrustSamping 【请填写功能名称】
     * @return 结果
     */
    public int updateZkEntrustSamping(ZkEntrustSamping zkEntrustSamping);

    /**
     * 删除【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    public int deleteZkEntrustSampingById(String id);

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteZkEntrustSampingByIds(ArrayList<String> ids);

    int deleteByEntrustId(String entrustId);

    int saveBatch( @Param("zkEntrustSampings") List<ZkEntrustSamping> zkEntrustSampings);

    List<ZkEntrustSamping> selectZkEntrustSampingListByProjectId(ZkEntrustSampingQuery zkEntrustSampingQuery);

    /**
     * 按ID查询取样信息（直接查 zk_sampling + zk_design，不依赖委托）
     *
     * @param id 取样ID（zk_sampling.id）
     * @return 取样信息
     */
    ZkEntrustSamping selectSamplingById(@Param("id") String id);

    /** 按ID查询待转正式临时取样，供过程数据预览和导出回退使用。 */
    ZkEntrustSamping selectTemporarySamplingById(@Param("id") String id);

    /**
     * 查询项目下所有钻孔取样（直接查 zk_sampling + zk_design，不依赖委托）
     *
     * @param projectId 项目ID
     * @return 取样列表
     */
    List<ZkEntrustSamping> selectAllSamplingByProjectId(@Param("projectId") String projectId,
                                                        @Param("includeTemporary") boolean includeTemporary);


    @Select("select max(receiving_time) from  zk_entrust_samping where smaping_status = 1 and entrust_id = #{entrustId}")
    String getLatestSampingDate(@Param("entrustId") String entrustId);

    /**
     *  更新位图样品批次号
     * @param id 委托样品id
     * @param batchSampleNumber 批次号
     * @return 结果
     */
    @Update("update  zk_entrust_samping set batch_sample_number = #{batchSampleNumber} where id = #{id} ")
    int updateZkEntrustSampingNumber(@Param("id") String id, @Param("batchSampleNumber") String batchSampleNumber);

    /**
     *  批量更新位图样品批次号
     * @param entrustId 委托id
     * @param batchSampleNumber 批次号
     * @return 结果
     */
    @Update("update  zk_entrust_samping set batch_sample_number = #{batchSampleNumber} where entrust_id = #{entrustId} ")
    int updateZkEntrustSampingNumberByEntrustId(@Param("entrustId")String entrustId, @Param("batchSampleNumber")String batchSampleNumber);

    @Select("select *,'' as number from zk_entrust_samping where entrust_id = #{entrustId} order by batch_sample_number asc")
    List<RockOrSolidTestVo> selectZkEntrustSampingListByEntrustId(@Param("entrustId") String entrustId);
}
