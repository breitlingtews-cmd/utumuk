package com.utum.system.service.impl;

import java.util.ArrayList;
import java.util.List;

import com.utum.system.domain.SysTableExtra;
import com.utum.system.domain.bo.ExtraAttributeDelBo;
import com.utum.system.domain.bo.ExtraTableAttributeBo;
import com.utum.system.mapper.SysTableExtraMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.system.mapper.SysTableExtraAttributeMapper;
import com.utum.system.domain.SysTableExtraAttribute;
import com.utum.system.service.ISysTableExtraAttributeService;

/**
 * 项目扩展属性Service业务层处理
 * 
 * @author huangboran
 * @date 2024-05-16
 */
@Service
public class SysTableExtraAttributeServiceImpl implements ISysTableExtraAttributeService
{
    @Autowired
    private SysTableExtraAttributeMapper sysTableExtraAttributeMapper;

    @Autowired
    private SysTableExtraMapper sysTableExtraMapper;


    /**
     * 查询项目扩展属性
     * 
     * @param extraTableAttributeBo 项目扩展属性主键
     * @return 项目扩展属性
     */
    @Override
    public SysTableExtraAttribute selectExtraAttributeById(ExtraTableAttributeBo extraTableAttributeBo)
    {
        SysTableExtra sysTableExtra = sysTableExtraMapper.selectSysTableExtraById(extraTableAttributeBo.getTableId());
        extraTableAttributeBo.setTableName(sysTableExtra.getName());
        return sysTableExtraAttributeMapper.selectExtraAttributeById(extraTableAttributeBo);
    }

    /**
     * 查询项目扩展属性列表
     * 
     * @param sysTableExtraAttribute 项目扩展属性
     * @return 项目扩展属性
     */
    @Override
    public List<SysTableExtraAttribute> selectExtraAttributeList(ExtraTableAttributeBo sysTableExtraAttribute)
    {
        // 根据id查询表名
        SysTableExtra sysTableExtra = sysTableExtraMapper.selectSysTableExtraById(sysTableExtraAttribute.getTableId());
        if(sysTableExtra!=null){
            sysTableExtraAttribute.setTableName(sysTableExtra.getName());
        }else {
            return new ArrayList<>();
        }

        return sysTableExtraAttributeMapper.selectExtraAttributeList(sysTableExtraAttribute);
    }

    /**
     * 新增项目扩展属性
     * 
     * @param extraTableAttributeBo 项目扩展属性
     * @return 结果
     */
    @Override
    public int insertExtraAttribute(ExtraTableAttributeBo extraTableAttributeBo)
    {
        SysTableExtra sysTableExtra = sysTableExtraMapper.selectSysTableExtraById(extraTableAttributeBo.getTableId());
        if(sysTableExtra!=null){
            extraTableAttributeBo.setTableName(sysTableExtra.getName());
        }else {
            return 0;
        }
        return sysTableExtraAttributeMapper.insertExtraAttribute(extraTableAttributeBo);
    }

    /**
     * 修改项目扩展属性
     * 
     * @param extraTableAttributeBo 项目扩展属性
     * @return 结果
     */
    @Override
    public int updateExtraAttribute(ExtraTableAttributeBo extraTableAttributeBo)
    {
        SysTableExtra sysTableExtra = sysTableExtraMapper.selectSysTableExtraById(extraTableAttributeBo.getTableId());
        if(sysTableExtra!=null){
            extraTableAttributeBo.setTableName(sysTableExtra.getName());
        }else {
            return 0;
        }
        return sysTableExtraAttributeMapper.updateExtraAttribute(extraTableAttributeBo);
    }

    /**
     * 批量删除项目扩展属性
     * 
     * @param extraAttributeDelBo 需要删除的项目扩展属性主键
     * @return 结果
     */
    @Override
    public int deleteExtraAttributeByIds(ExtraAttributeDelBo extraAttributeDelBo)
    {
        SysTableExtra sysTableExtra = sysTableExtraMapper.selectSysTableExtraById(extraAttributeDelBo.getTableId());
        if(sysTableExtra!=null){
            extraAttributeDelBo.setTableName(sysTableExtra.getName());
        }else {
            return 0;
        }
        return sysTableExtraAttributeMapper.deleteExtraAttributeByIds(extraAttributeDelBo);
    }

    /**
     * 删除项目扩展属性信息
     * 
     * @param id 项目扩展属性主键
     * @return 结果
     */
    @Override
    public int deleteExtraAttributeById(String id)
    {
        return sysTableExtraAttributeMapper.deleteExtraAttributeById(id);
    }
}
