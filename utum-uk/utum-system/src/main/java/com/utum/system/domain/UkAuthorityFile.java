package com.utum.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

/**
 * 规范文件对象 uk_authority_file
 * 
 * @author huangboran
 * @date 2024-04-28
 */
public class UkAuthorityFile extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 规范文件id */
    private String id;

    /** 规范名称 */
    @Excel(name = "规范名称")
    private String fileName;

    /** 规范时间 */
    @Excel(name = "规范时间")
    private String fileTime;

    /** 上传人 */
    @Excel(name = "上传人")
    private String uploadUser;

    /** 规范类别 */
    @Excel(name = "规范类别")
    private String fileType;

    /** 文件路径 */
    @Excel(name = "文件路径")
    private String filePath;

    /** 规范编号 */
    @Excel(name = "规范编号")
    private String fileCode;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setFileName(String fileName)
    {
        this.fileName = fileName;
    }

    public String getFileName() 
    {
        return fileName;
    }
    public void setFileTime(String fileTime) 
    {
        this.fileTime = fileTime;
    }

    public String getFileTime() 
    {
        return fileTime;
    }
    public void setUploadUser(String uploadUser) 
    {
        this.uploadUser = uploadUser;
    }

    public String getUploadUser() 
    {
        return uploadUser;
    }
    public void setFileType(String fileType) 
    {
        this.fileType = fileType;
    }

    public String getFileType() 
    {
        return fileType;
    }
    public void setFilePath(String filePath) 
    {
        this.filePath = filePath;
    }

    public String getFilePath() 
    {
        return filePath;
    }
    public void setFileCode(String fileCode) 
    {
        this.fileCode = fileCode;
    }

    public String getFileCode() 
    {
        return fileCode;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("fileName", getFileName())
            .append("fileTime", getFileTime())
            .append("uploadUser", getUploadUser())
            .append("fileType", getFileType())
            .append("filePath", getFilePath())
            .append("fileCode", getFileCode())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
