package com.utum.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.system.mapper.SysTableExtraMapper;
import com.utum.system.domain.SysTableExtra;
import com.utum.system.service.ISysTableExtraService;

/**
 * 项目扩展管理Service业务层处理
 * 
 * @author huangboran
 * @date 2024-05-16
 */
@Service
public class SysTableExtraServiceImpl implements ISysTableExtraService 
{
    @Autowired
    private SysTableExtraMapper sysTableExtraMapper;

    /**
     * 查询项目扩展管理
     * 
     * @param id 项目扩展管理主键
     * @return 项目扩展管理
     */
    @Override
    public SysTableExtra selectSysTableExtraById(String id)
    {
        return sysTableExtraMapper.selectSysTableExtraById(id);
    }

    /**
     * 查询项目扩展管理列表
     * 
     * @param sysTableExtra 项目扩展管理
     * @return 项目扩展管理
     */
    @Override
    public List<SysTableExtra> selectSysTableExtraList(SysTableExtra sysTableExtra)
    {
        return sysTableExtraMapper.selectSysTableExtraList(sysTableExtra);
    }

    /**
     * 新增项目扩展管理
     * 
     * @param sysTableExtra 项目扩展管理
     * @return 结果
     */
    @Override
    public int insertSysTableExtra(SysTableExtra sysTableExtra)
    {
        return sysTableExtraMapper.insertSysTableExtra(sysTableExtra);
    }

    /**
     * 修改项目扩展管理
     * 
     * @param sysTableExtra 项目扩展管理
     * @return 结果
     */
    @Override
    public int updateSysTableExtra(SysTableExtra sysTableExtra)
    {
        return sysTableExtraMapper.updateSysTableExtra(sysTableExtra);
    }

    /**
     * 批量删除项目扩展管理
     * 
     * @param ids 需要删除的项目扩展管理主键
     * @return 结果
     */
    @Override
    public int deleteSysTableExtraByIds(String[] ids)
    {
        return sysTableExtraMapper.deleteSysTableExtraByIds(ids);
    }

    /**
     * 删除项目扩展管理信息
     * 
     * @param id 项目扩展管理主键
     * @return 结果
     */
    @Override
    public int deleteSysTableExtraById(String id)
    {
        return sysTableExtraMapper.deleteSysTableExtraById(id);
    }
}
