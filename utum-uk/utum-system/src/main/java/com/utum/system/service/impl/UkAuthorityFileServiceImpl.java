package com.utum.system.service.impl;

import java.io.IOException;
import java.rmi.ServerException;
import java.util.List;

import com.utum.common.config.UtumConfig;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.file.FileUploadUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.system.mapper.UkAuthorityFileMapper;
import com.utum.system.domain.UkAuthorityFile;
import com.utum.system.service.IUkAuthorityFileService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 规范文件Service业务层处理
 * 
 * @author huangboran
 * @date 2024-04-28
 */
@Service
public class UkAuthorityFileServiceImpl implements IUkAuthorityFileService 
{
    @Autowired
    private UkAuthorityFileMapper ukAuthorityFileMapper;

    /**
     * 查询规范文件
     * 
     * @param id 规范文件主键
     * @return 规范文件
     */
    @Override
    public UkAuthorityFile selectUkAuthorityFileById(String id)
    {
        return ukAuthorityFileMapper.selectUkAuthorityFileById(id);
    }

    /**
     * 查询规范文件列表
     * 
     * @param ukAuthorityFile 规范文件
     * @return 规范文件
     */
    @Override
    public List<UkAuthorityFile> selectUkAuthorityFileList(UkAuthorityFile ukAuthorityFile)
    {
        return ukAuthorityFileMapper.selectUkAuthorityFileList(ukAuthorityFile);
    }

    /**
     * 新增规范文件
     * 
     * @param ukAuthorityFile 规范文件
     * @param file
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertUkAuthorityFile(UkAuthorityFile ukAuthorityFile, MultipartFile file)
    {
        //上传文件
       String path =  UtumConfig.getAuthorityFilePath();

        try {
            String fileName = FileUploadUtils.upload(path, file);
            ukAuthorityFile.setFileName(file.getOriginalFilename());
            ukAuthorityFile.setFilePath(fileName);
            ukAuthorityFile.setUploadUser(SecurityUtils.getLoginUser().getUser().getNickName());
        } catch (IOException e) {
            e.printStackTrace();
            throw new ServiceException("规范文件上传失败");
        }

        return ukAuthorityFileMapper.insertUkAuthorityFile(ukAuthorityFile);
    }

    /**
     * 修改规范文件
     * 
     * @param ukAuthorityFile 规范文件
     * @return 结果
     */
    @Override
    public int updateUkAuthorityFile(UkAuthorityFile ukAuthorityFile,MultipartFile file)
    {
        String path =  UtumConfig.getAuthorityFilePath();
        try {
            String fileName = FileUploadUtils.upload(path, file);
            ukAuthorityFile.setFileName(ukAuthorityFile.getFileName());
            ukAuthorityFile.setFilePath(fileName);
            ukAuthorityFile.setUploadUser(SecurityUtils.getLoginUser().getUser().getNickName());
        } catch (IOException e) {
            e.printStackTrace();
            throw new ServiceException("规范更新上传失败");
        }
        ukAuthorityFile.setUpdateTime(DateUtils.getnowDate());
        return ukAuthorityFileMapper.updateUkAuthorityFile(ukAuthorityFile);
    }

    /**
     * 批量删除规范文件
     * 
     * @param ids 需要删除的规范文件主键
     * @return 结果
     */
    @Override
    public int deleteUkAuthorityFileByIds(String[] ids)
    {
        return ukAuthorityFileMapper.deleteUkAuthorityFileByIds(ids);
    }

    /**
     * 删除规范文件信息
     * 
     * @param id 规范文件主键
     * @return 结果
     */
    @Override
    public int deleteUkAuthorityFileById(String id)
    {
        return ukAuthorityFileMapper.deleteUkAuthorityFileById(id);
    }
}
