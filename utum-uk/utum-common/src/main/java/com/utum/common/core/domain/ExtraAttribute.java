package com.utum.common.core.domain;

import com.utum.common.annotation.Excel;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * @创建时间 : 2024/4/25-12:05
 * @作者 : huangboran
 * @类描述 : 额外属性表
 **/
public class ExtraAttribute {
    private static final long serialVersionUID = 1L;

    /**
     * 属性id
     */
    private String id;

    /**
     * 属性类型 1 String 2 Number
     */
    private Integer type;

    /**
     * 属性名
     */
    private String name;

    /**
     * 属性描述
     */
    private String description;

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("type", getType())
                .append("name", getName())
                .append("description", getDescription())
                .toString();
    }

}