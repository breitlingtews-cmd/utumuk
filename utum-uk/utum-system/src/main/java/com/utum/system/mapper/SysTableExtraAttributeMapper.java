package com.utum.system.mapper;

import java.util.List;

import com.utum.common.annotation.UUID;
import com.utum.system.domain.SysTableExtraAttribute;
import com.utum.system.domain.bo.ExtraAttributeDelBo;
import com.utum.system.domain.bo.ExtraTableAttributeBo;

/**
 * 项目扩展属性Mapper接口
 * 
 * @author huangboran
 * @date 2024-05-16
 */
public interface SysTableExtraAttributeMapper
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
     * @param extraTableAttributeBo 项目扩展属性
     * @return 项目扩展属性集合
     */
    public List<SysTableExtraAttribute> selectExtraAttributeList(ExtraTableAttributeBo extraTableAttributeBo);

    /**
     * 新增项目扩展属性
     * 
     * @param extraTableAttributeBo 项目扩展属性
     * @return 结果
     */
    @UUID
    public int insertExtraAttribute(ExtraTableAttributeBo extraTableAttributeBo);

    /**
     * 修改项目扩展属性
     * 
     * @param extraTableAttributeBo 项目扩展属性
     * @return 结果
     */
    public int updateExtraAttribute(ExtraTableAttributeBo extraTableAttributeBo);

    /**
     * 删除项目扩展属性
     * 
     * @param id 项目扩展属性主键
     * @return 结果
     */
    public int deleteExtraAttributeById(String id);

    /**
     * 批量删除项目扩展属性
     * 
     * @param extraAttributeDelBo 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteExtraAttributeByIds(ExtraAttributeDelBo extraAttributeDelBo);
}
