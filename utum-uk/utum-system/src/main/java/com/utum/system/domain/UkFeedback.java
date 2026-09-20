package com.utum.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

import javax.validation.constraints.NotNull;

/**
 * 反馈对象 uk_feedback
 * 
 * @author huangboran
 * @date 2024-04-28
 */
public class UkFeedback extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 反馈id */
    private String id;

    /** 反馈内容 */
    @NotNull(message = "反馈内容不能为空")
    @Excel(name = "反馈内容")
    private String content;

    /** 反馈人 */
    @Excel(name = "反馈人")
    private String username;

    /** 反馈人ID */
    @Excel(name = "反馈人ID")
    private Long userId;


    public void setContent(String content) 
    {
        this.content = content;
    }

    public String getContent() 
    {
        return content;
    }
    public void setUsername(String username) 
    {
        this.username = username;
    }

    public String getUsername() 
    {
        return username;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("content", getContent())
            .append("username", getUsername())
            .append("userId", getUserId())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
