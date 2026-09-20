package com.utum.system.service;

import java.util.List;
import com.utum.system.domain.SysTableExtraAttribute;
import com.utum.system.domain.bo.ExtraAttributeDelBo;
import com.utum.system.domain.bo.ExtraTableAttributeBo;

/**
 * 项目扩展属性Service接口
 * 
 * @author huangboran
 * @date 2024-05-16
 */
public interface ISysTableExtraAttributeService
{
    /**
     * 查询项目扩展属性
     * 
     * @param extraTableAttributeBo 项目扩展属性主键
     * @return 项目扩展属性
     */
    public SysTableExtraAttribute selectExtraAttributeById(ExtraTableAttributeBo extraTableAttributeBo);

    /**
     * 查询项目扩展属性列表
     * 
     * @param sysTableExtraAttribute 项目扩展属性
     * @return 项目扩展属性集合
     */
    public List<SysTableExtraAttribute> selectExtraAttributeList(ExtraTableAttributeBo sysTableExtraAttribute);

    /**
     * 新增项目扩展属性
     * 
     * @param extraTableAttributeBo 项目扩展属性
     * @return 结果
     */
    public int insertExtraAttribute(ExtraTableAttributeBo extraTableAttributeBo);

    /**
     * 修改项目扩展属性
     * 
     * @param extraTableAttributeBo 项目扩展属性
     * @return 结果
     */
    public int updateExtraAttribute(ExtraTableAttributeBo extraTableAttributeBo);

    /**
     * 批量删除项目扩展属性
     * 
     * @param extraAttributeDelBo 需要删除的项目扩展属性主键集合
     * @return 结果
     */
    public int deleteExtraAttributeByIds(ExtraAttributeDelBo extraAttributeDelBo);

    /**
     * 删除项目扩展属性信息
     * 
     * @param id 项目扩展属性主键
     * @return 结果
     */
    public int deleteExtraAttributeById(String id);
}
