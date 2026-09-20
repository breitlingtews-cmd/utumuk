package com.utum.soiltest.service;

import com.utum.common.core.domain.AjaxResult;
import com.utum.soiltest.domain.ZkEntrustSamping;
import com.utum.soiltest.domain.vo.BatchEntrustSampingVo;
import com.utum.soiltest.domain.vo.ZkEntrustSampingQuery;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 【请填写功能名称】Service接口
 * 
 * @author huangboran
 * @date 2024-06-14
 */
public interface IZkEntrustSampingService 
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
     * 条件查询委托样品信息
     * @param zkEntrustSampingQuery 条件
     * @return
     */
    public List<ZkEntrustSamping> selectZkEntrustSampingListByProjectId(ZkEntrustSampingQuery zkEntrustSampingQuery);

    /**
     * 查询项目下所有钻孔取样（不依赖委托，直接查 zk_sampling + zk_design）
     *
     * @param projectId 项目ID
     * @return 取样列表
     */
    List<ZkEntrustSamping> selectAllSamplingByProjectId(String projectId, boolean includeTemporary);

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
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键集合
     * @return 结果
     */
    public int deleteZkEntrustSampingByIds(ArrayList<String> ids);

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    public int deleteZkEntrustSampingById(String id);

    List<ZkEntrustSamping> getEntrustSamplingByOptions(ArrayList<ArrayList<String>> options);

    AjaxResult saveBatch(BatchEntrustSampingVo zkEntrustSampings);


    /**
     * 委托是否关联批次
     * @param zkEntrustSampings 委托id
     * @return
     */
    AjaxResult hasBatch(BatchEntrustSampingVo zkEntrustSampings);

    /**
     * 收样
     * @param zkEntrustSamping
     * @return
     */
    AjaxResult receive(ZkEntrustSamping zkEntrustSamping);

    /**
     * 查询取样占比统计信息
     * @param zkEntrustSampingQuery 条件
     * @return 结果
     */
    AjaxResult getEntrustSampingChart(ZkEntrustSampingQuery zkEntrustSampingQuery);
}
