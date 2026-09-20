package com.utum.soiltest.mapper;

import java.util.List;

import com.utum.common.annotation.UUID;
import com.utum.soiltest.domain.UkEntrustBatch;
import com.utum.soiltest.domain.vo.EntrustProjectVo;
import com.utum.soiltest.domain.vo.EntrustUserSign;
import com.utum.soiltest.domain.vo.ReportHeaderInfo;
import com.utum.soiltest.domain.vo.ReportPersonnelInfo;
import com.utum.soiltest.domain.vo.UkEntrustBatchVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 委托批次管理Mapper接口
 * 
 * @author huangboran
 * @date 2024-08-22
 */
@Mapper
public interface UkEntrustBatchMapper 
{
    /**
     * 查询委托批次管理
     * 
     * @param id 委托批次管理主键
     * @return 委托批次管理
     */
    public UkEntrustBatchVo selectUkEntrustBatchById(String id);

    /**
     * 查询委托批次管理列表
     * 
     * @param ukEntrustBatch 委托批次管理
     * @return 委托批次管理集合
     */
    public List<UkEntrustBatchVo> selectUkEntrustBatchList(UkEntrustBatch ukEntrustBatch);

    /**
     * 新增委托批次管理
     * 
     * @param ukEntrustBatch 委托批次管理
     * @return 结果
     */
    @UUID
    public int insertUkEntrustBatch(UkEntrustBatch ukEntrustBatch);

    /**
     * 修改委托批次管理
     * 
     * @param ukEntrustBatch 委托批次管理
     * @return 结果
     */
    public int updateUkEntrustBatch(UkEntrustBatch ukEntrustBatch);

    /**
     * 删除委托批次管理
     * 
     * @param id 委托批次管理主键
     * @return 结果
     */
    public int deleteUkEntrustBatchById(String id);

    /**
     * 批量删除委托批次管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkEntrustBatchByIds(String[] ids);

    /**
     *
     * @return 最大批号结果
     */
    @Select("SELECT * FROM uk_entrust_batch " +
            "WHERE test_batch_number ~ '^[SWR]\\d{2}-\\d{3}$' " +
            "AND order_type = #{orderType} " +
            "ORDER BY substring(test_batch_number from 2 for 2)::int DESC, " +
            "substring(test_batch_number from 5 for 3)::int DESC " +
            "LIMIT 1")
    public UkEntrustBatch getNextTestBatchNumber(UkEntrustBatch ukEntrustBatch);

    /**
     * 试验批号是否已存在
     * @param testBatchNumber 批号
     * @return 记录数量
     */
    @Select("select count(*) from  uk_entrust_batch where test_batch_number = #{testBatchNumber}")
    int hasTestBatchNumber(@Param("testBatchNumber") String testBatchNumber);

    /**
     *
     * 试验批号是否已存在
     * @param id id
     * @param testBatchNumber 批号
     * @return 记录数量
     */
    @Select("select count(*) from  uk_entrust_batch where test_batch_number = #{testBatchNumber} and id <> #{id}")
    int hasOtherTestBatchNumber(@Param("id")String id, @Param("testBatchNumber") String testBatchNumber);

    @Select("SELECT * FROM uk_entrust_batch WHERE entrust_id = #{entrustId}")
    public UkEntrustBatch selectUkEntrustBatchByEntrustId(@Param("entrustId") String entrustId);

    /**
     * 根据委托ID删除委托批次
     *
     * @param entrustId 委托ID
     * @return 结果
     */
    int deleteByEntrustId(@Param("entrustId") String entrustId);

    @Select("select a.project_name as projectName, a.owner_company as ownerCompany, b.nick_name as professionalLeader, b.user_sign as professionalLeaderSign from uk_project a left join sys_user b on a.project_leader = b.user_id where a.id=#{projectId}")
    EntrustProjectVo getProjectInfo(@Param("projectId") String projectId);

    @Select("select nick_name as nickName,user_sign as sign from sys_user where user_id = #{userId}")
    EntrustUserSign getUserSign(@Param("userId") Long userId);

    /**
     * 按OCR识别出的姓名查询电子签名。去除空格后比较，兼容OCR在中文姓名中插入空格的情况。
     */
    @Select("select user_id as userId, nick_name as nickName, user_sign as sign " +
            "from sys_user where replace(nick_name, ' ', '') = replace(#{nickName}, ' ', '') " +
            "and user_sign is not null and user_sign <> '' limit 1")
    EntrustUserSign getUserSignByNickName(@Param("nickName") String nickName);
    
    /**
     * 查询项目负责人信息（包含签名）
     * @param projectId 项目ID
     * @return 项目负责人信息
     */
    @Select("SELECT f.nick_name as firstLeaderName, s.nick_name as secondLeaderName, " +
            "f.user_sign as firstLeaderSign, s.user_sign as secondLeaderSign " +
            "FROM uk_project p " +
            "LEFT JOIN sys_user f ON p.professional_leader = f.user_id " +
            "LEFT JOIN sys_user s ON p.specialty_leader = s.user_id " +
            "WHERE p.id = #{projectId}")
    ReportPersonnelInfo selectProjectLeaders(@Param("projectId") String projectId);

    /**
     * 查询项目的表头信息（工程名称、土工试验单位、业主单位）
     * @param projectId 项目ID
     * @return 表头信息
     */
    @Select("SELECT project_name AS projectName, soil_test_company AS soilTestCompany, owner_company AS ownerCompany " +
            "FROM uk_project WHERE id = #{projectId}")
    ReportHeaderInfo selectReportHeaderInfo(@Param("projectId") String projectId);

    /**
     * 查询项目下指定类型委托批次的试验编号，多个以逗号拼接
     * @param projectId 项目ID
     * @param orderType 委托单类型（'土样' 或 '岩样'）
     * @return 试验编号（逗号分隔）
     */
    /**
     * 查询项目下指定类型委托批次的试验编号，多个以逗号拼接（去重）
     * @param projectId 项目ID
     * @param orderType 委托单类型（'土样' 或 '岩样'）
     * @return 试验编号（逗号分隔）
     */
    String selectTestNumbersByProjectId(@Param("projectId") String projectId, @Param("orderType") String orderType);

    /**
     * 根据 zk_sampling.id 查询关联的委托批次列表
     * 适用于无委托场景：zk_sampling.id → zk_entrust_samping.samping_id → uk_entrust_batch
     *
     * @param samplingId zk_sampling 主键
     * @return 委托批次列表
     */
    List<UkEntrustBatchVo> selectListBySamplingId(@Param("samplingId") String samplingId);
}
