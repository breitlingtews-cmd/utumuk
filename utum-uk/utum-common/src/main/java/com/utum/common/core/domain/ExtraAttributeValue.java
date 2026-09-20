package com.utum.common.core.domain;

import com.utum.common.annotation.Excel;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * @创建时间 : 2024/4/25-13:35
 * @作者 : huangboran
 * @类描述 : 额外属性值
 **/
public class ExtraAttributeValue {
    private static final long serialVersionUID = 1L;

    /**
     * 值id
     */
    private String id;

    /**
     * 数据id
     */
    @Excel(name = "数据id")
    private String dataId;

    /**
     * 属性名
     */
    @Excel(name = "属性id")
    private String attributeId;


    /**
     * 属性名
     */
    @Excel(name = "属性名称")
    private String attributeName;


    /**
     * 值
     */
    @Excel(name = "值")
    private String dataValue;

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setDataId(String dataId) {
        this.dataId = dataId;
    }

    public String getDataId() {
        return dataId;
    }

    public void setAttributeId(String attributeId) {
        this.attributeId = attributeId;
    }

    public String getAttributeId() {
        return attributeId;
    }

    public void setDataValue(String value) {
        this.dataValue = value;
    }

    public String getDataValue() {
        return dataValue;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("dataId", getDataId())
                .append("attributeId", getAttributeId())
                .append("value", getDataValue())
                .append("attributeName", getAttributeName())
                .toString();
    }
}