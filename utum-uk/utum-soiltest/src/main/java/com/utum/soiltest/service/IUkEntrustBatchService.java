package com.utum.soiltest.service;

import java.util.List;

import com.utum.common.core.domain.AjaxResult;
import com.utum.soiltest.domain.UkEntrustBatch;
import com.utum.soiltest.domain.vo.UkEntrustBatchVo;

/**
 * 委托批次管理Service接口
 * 
 * @author huangboran
 * @date 2024-08-22
 */
public interface IUkEntrustBatchService 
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
    public AjaxResult insertUkEntrustBatch(UkEntrustBatch ukEntrustBatch);

    /**
     * 修改委托批次管理
     * 
     * @param ukEntrustBatch 委托批次管理
     * @return 结果
     */
    public AjaxResult updateUkEntrustBatch(UkEntrustBatch ukEntrustBatch);

    /**
     * 批量删除委托批次管理
     * 
     * @param ids 需要删除的委托批次管理主键集合
     * @return 结果
     */
    public AjaxResult deleteUkEntrustBatchByIds(String[] ids);

    /**
     * 删除委托批次管理信息
     * 
     * @param id 委托批次管理主键
     * @return 结果
     */
    public int deleteUkEntrustBatchById(String id);

    /**
     * @param ukEntrustBatch 试样类型
     * @return 下一次批量编号信息
     */
    public UkEntrustBatch getNextTestBatchInfo(UkEntrustBatch ukEntrustBatch);

    /**
     * 根据 zk_sampling.id 查询关联的委托批次列表
     *
     * @param samplingId zk_sampling 主键
     * @return 委托批次列表
     */
    List<UkEntrustBatchVo> selectListBySamplingId(String samplingId);
}
