package com.utum.system.mapper;

import java.util.List;

import com.utum.common.annotation.IncludeTime;
import com.utum.common.annotation.UUID;
import com.utum.system.domain.UkAuthorityFile;

/**
 * 规范文件Mapper接口
 * 
 * @author huangboran
 * @date 2024-04-28
 */
public interface UkAuthorityFileMapper 
{
    /**
     * 查询规范文件
     * 
     * @param id 规范文件主键
     * @return 规范文件
     */
    public UkAuthorityFile selectUkAuthorityFileById(String id);

    /**
     * 查询规范文件列表
     * 
     * @param ukAuthorityFile 规范文件
     * @return 规范文件集合
     */
    public List<UkAuthorityFile> selectUkAuthorityFileList(UkAuthorityFile ukAuthorityFile);

    /**
     * 新增规范文件
     * 
     * @param ukAuthorityFile 规范文件
     * @return 结果
     */
    @IncludeTime
    @UUID
    public int insertUkAuthorityFile(UkAuthorityFile ukAuthorityFile);

    /**
     * 修改规范文件
     * 
     * @param ukAuthorityFile 规范文件
     * @return 结果
     */
    public int updateUkAuthorityFile(UkAuthorityFile ukAuthorityFile);

    /**
     * 删除规范文件
     * 
     * @param id 规范文件主键
     * @return 结果
     */
    public int deleteUkAuthorityFileById(String id);

    /**
     * 批量删除规范文件
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkAuthorityFileByIds(String[] ids);
}
