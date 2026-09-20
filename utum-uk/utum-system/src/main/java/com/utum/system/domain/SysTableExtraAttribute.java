package com.utum.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;

/**
 * 项目扩展属性对象 uk_project_extra_attribute
 * 
 * @author huangboran
 * @date 2024-05-16
 */
public class SysTableExtraAttribute extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 属性id */
    private String id;

    /** 属性类型 1 String 2 Number */
    @Excel(name = "属性类型")
    private Integer type;

    /** 属性名 */
    @Excel(name = "属性名")
    private String name;

    /** 属性描述 */
    @Excel(name = "属性描述")
    private String description;


    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getName() 
    {
        return name;
    }
    public void setDescription(String description) 
    {
        this.description = description;
    }

    public String getDescription() 
    {
        return description;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("type", getType())
            .append("name", getName())
            .append("description", getDescription())
            .toString();
    }
}
