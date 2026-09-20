package com.utum.common.core.domain.entity;

import com.utum.common.annotation.Excel;
import com.utum.common.annotation.Excel.ColumnType;
import lombok.Data;

/**
 * 用户电子签名导入VO
 * 
 * @author gemini
 */
@Data
public class SysUserSignatureImportVo
{
    private static final long serialVersionUID = 1L;

    /** 用户昵称 */
    @Excel(name = "姓名")
    private String nickName;

    /** 手机号码 */
    @Excel(name = "手机号码")
    private String phonenumber;

    /** 电子签名 */
    @Excel(name = "电子签名", cellType = ColumnType.IMAGE)
    private String userSign;
}
