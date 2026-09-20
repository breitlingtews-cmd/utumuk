package com.utum.soiltest.domain;

import java.time.LocalDateTime;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.utum.common.annotation.Excel;

import com.utum.common.core.domain.BaseEntity;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 【请填写功能名称】对象 uk_test_entrust
 * 
 * @author huangboran
 * @date 2024-06-13
 */
@Data
public class UkTestEntrust extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    /** 委托时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "委托时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date entrustDate;

    /** 要求交付时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "要求交付时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date requiresCompletionDate;

    /** 试验类型  */
    @Excel(name = "试验类型 ")
    private String testType;

    /** 委托单位 */
    @Excel(name = "委托单位")
    private String entrustingOrganization;

    /** 委托人 */
    @Excel(name = "委托人")
    private String entrustingPerson;

    /** 委托人手机号 */
    @Excel(name = "委托人手机号")
    private String entrustingPersonPhone;

    /** 接收单位 */
    @Excel(name = "接收单位")
    private String receiverOrganization;

    /** 接收人 */
    @Excel(name = "接收人")
    private String receiverPerson;

    /** 数据信息 */
    @Excel(name = "数据信息")
    private String headInfo;

    /** 所属项目id */
    @Excel(name = "所属项目id")
    private String projectId;

    /** 委托表状态 0：编辑中  1：已保存 2：已投递 3：委托已返回 */
    @Excel(name = "委托表状态 0：编辑中  1：已保存 2：已投递 3：委托已返回")
    private Integer state;

    /** 标题 【日期+类型】 */
    @Excel(name = "标题 【日期+类型】")
    private String title;


}
