package com.utum.geoscene.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

/**
 * 【请填写功能名称】对象 mod_eff_file
 * 
 * @author huangboran
 * @date 2024-06-24
 */
public class ModEffFile extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 上传文件名称 */
    @Excel(name = "上传文件名称")
    private String fileName;

    /** 上传文件地址 */
    @Excel(name = "上传文件地址")
    private String fileUrl;

    /** 转换地址 */
    @Excel(name = "转换地址")
    private String targetUrl;

    /** 文件MD5 */
    @Excel(name = "文件MD5")
    private String md5;

    /** 模型转换状态 */
    @Excel(name = "模型转换状态")
    private String status;

    /** 模型配置 */
    @Excel(name = "模型配置")
    private String options;

    /** 坐标值 */
    @Excel(name = "坐标值")
    private String epsg;


    private String projectId;

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }
    public void setFileName(String fileName) 
    {
        this.fileName = fileName;
    }

    public String getFileName() 
    {
        return fileName;
    }
    public void setFileUrl(String fileUrl) 
    {
        this.fileUrl = fileUrl;
    }

    public String getFileUrl() 
    {
        return fileUrl;
    }
    public void setTargetUrl(String targetUrl) 
    {
        this.targetUrl = targetUrl;
    }

    public String getTargetUrl() 
    {
        return targetUrl;
    }
    public void setMd5(String md5) 
    {
        this.md5 = md5;
    }

    public String getMd5() 
    {
        return md5;
    }
    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }
    public void setOptions(String options) 
    {
        this.options = options;
    }

    public String getOptions() 
    {
        return options;
    }
    public void setEpsg(String epsg) 
    {
        this.epsg = epsg;
    }

    public String getEpsg() 
    {
        return epsg;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("fileName", getFileName())
            .append("fileUrl", getFileUrl())
            .append("targetUrl", getTargetUrl())
            .append("md5", getMd5())
            .append("status", getStatus())
            .append("options", getOptions())
            .append("epsg", getEpsg())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
