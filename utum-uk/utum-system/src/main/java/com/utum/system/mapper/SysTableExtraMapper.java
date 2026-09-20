package com.utum.system.mapper;

import java.util.List;

import com.utum.common.annotation.UUID;
import com.utum.system.domain.SysTableExtra;

/**
 * 项目扩展管理Mapper接口
 * 
 * @author huangboran
 * @date 2024-05-16
 */
public interface SysTableExtraMapper 
{
    /**
     * 查询项目扩展管理
     * 
     * @param id 项目扩展管理主键
     * @return 项目扩展管理
     */
    public SysTableExtra selectSysTableExtraById(String id);

    /**
     * 查询项目扩展管理列表
     * 
     * @param sysTableExtra 项目扩展管理
     * @return 项目扩展管理集合
     */
    public List<SysTableExtra> selectSysTableExtraList(SysTableExtra sysTableExtra);


    public List<SysTableExtra> selectExtraTables();

    /**
     * 新增项目扩展管理
     * 
     * @param sysTableExtra 项目扩展管理
     * @return 结果
     */
    @UUID
    public int insertSysTableExtra(SysTableExtra sysTableExtra);

    /**
     * 修改项目扩展管理
     * 
     * @param sysTableExtra 项目扩展管理
     * @return 结果
     */
    public int updateSysTableExtra(SysTableExtra sysTableExtra);

    /**
     * 删除项目扩展管理
     * 
     * @param id 项目扩展管理主键
     * @return 结果
     */
    public int deleteSysTableExtraById(String id);

    /**
     * 批量删除项目扩展管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysTableExtraByIds(String[] ids);
}
