package com.utum.borehole.service;

import java.util.List;
import com.utum.borehole.domain.ZkMeasureRetest;
import com.utum.borehole.domain.dto.ZkMeasureQuery;
import com.utum.common.core.domain.AjaxResult;

/**
 * 钻孔复测Service接口
 * 
 * @author huangboran
 * @date 2024-12-16
 */
public interface IZkMeasureRetestService 
{
    /**
     * 查询钻孔复测
     * 
     * @param id 钻孔复测主键
     * @return 钻孔复测
     */
    public ZkMeasureRetest selectZkMeasureRetestById(String id);

    /**
     * 查询钻孔复测列表
     * 
     * @param zkMeasureQuery 钻孔复测
     * @return 钻孔复测集合
     */
    public List<ZkMeasureRetest> selectZkMeasureRetestList(ZkMeasureQuery zkMeasureQuery);

    /**
     * 新增钻孔复测
     * 
     * @param zkMeasureRetest 钻孔复测
     * @return 结果
     */
    public int insertZkMeasureRetest(ZkMeasureRetest zkMeasureRetest);

    /**
     * 修改钻孔复测
     * 
     * @param zkMeasureRetest 钻孔复测
     * @return 结果
     */
    public int updateZkMeasureRetest(ZkMeasureRetest zkMeasureRetest);

    /**
     * 批量删除钻孔复测
     * 
     * @param ids 需要删除的钻孔复测主键集合
     * @return 结果
     */
    public int deleteZkMeasureRetestByIds(String[] ids);

    /**
     * 删除钻孔复测信息
     * 
     * @param id 钻孔复测主键
     * @return 结果
     */
    public int deleteZkMeasureRetestById(String id);

    /**
     * 查询是否存在
     * @param zkMeasureQuery 钻孔id
     * @return
     */
    long selectCount(ZkMeasureQuery zkMeasureQuery);

    /**
     * 导入钻孔复测信息
     * @param zkMeasuresList 钻孔复测数据
     * @param projectId 项目id
     * @param epsg 坐标系
     * @return
     */
    public String importZkMeasureRetest(List<ZkMeasureRetest> zkMeasuresList, String projectId, Integer epsg);

    /**
     * 根据钻孔编号查询
     * @param boreholeId 钻孔编号
     * @return
     */
    public ZkMeasureRetest selectZkMeasureRetestByBoreholeId(String boreholeId);
}
