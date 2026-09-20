package com.utum.system.service;

import java.util.List;
import com.utum.system.domain.UkAuthorityFile;
import org.springframework.web.multipart.MultipartFile;

/**
 * 规范文件Service接口
 * 
 * @author huangboran
 * @date 2024-04-28
 */
public interface IUkAuthorityFileService 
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
     * @param file
     * @return 结果
     */
    public int insertUkAuthorityFile(UkAuthorityFile ukAuthorityFile, MultipartFile file);

    /**
     * 修改规范文件
     * 
     * @param ukAuthorityFile 规范文件
     * @return 结果
     */
    public int updateUkAuthorityFile(UkAuthorityFile ukAuthorityFile,MultipartFile file);

    /**
     * 批量删除规范文件
     * 
     * @param ids 需要删除的规范文件主键集合
     * @return 结果
     */
    public int deleteUkAuthorityFileByIds(String[] ids);

    /**
     * 删除规范文件信息
     * 
     * @param id 规范文件主键
     * @return 结果
     */
    public int deleteUkAuthorityFileById(String id);
}
