package com.utum.device.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.device.domain.UkDrillingRigGroup;
import com.utum.device.domain.bo.UkDrillingRigGroupBo;

/**
 * 钻机班组Service接口
 * 
 * @author huangboran
 * @date 2024-04-26
 */
public interface IUkDrillingRigGroupService extends IService<UkDrillingRigGroup>
{
    /**
     * 查询钻机班组
     * 
     * @param id 钻机班组主键
     * @return 钻机班组
     */
    public UkDrillingRigGroup selectUkDrillingRigGroupById(String id);

    /**
     * 查询钻机班组列表
     * 
     * @param ukDrillingRigGroup 钻机班组
     * @return 钻机班组集合
     */
    public List<UkDrillingRigGroup> selectUkDrillingRigGroupList(UkDrillingRigGroup ukDrillingRigGroup);

    /**
     * 新增钻机班组
     * 
     * @param ukDrillingRigGroup 钻机班组
     * @return 结果
     */

    public int insertUkDrillingRigGroup(UkDrillingRigGroupBo ukDrillingRigGroup);

    /**
     * 修改钻机班组
     * 
     * @param ukDrillingRigGroup 钻机班组
     * @return 结果
     */
    public int updateUkDrillingRigGroup(UkDrillingRigGroupBo ukDrillingRigGroup);

    /**
     * 批量删除钻机班组
     * 
     * @param ids 需要删除的钻机班组主键集合
     * @return 结果
     */
    public int deleteUkDrillingRigGroupByIds(String[] ids);

    /**
     * 删除钻机班组信息
     * 
     * @param id 钻机班组主键
     * @return 结果
     */
    public int deleteUkDrillingRigGroupById(String id);
}
