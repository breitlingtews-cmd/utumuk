package com.utum.project.domain.vo;

import lombok.Data;

@Data
public class LabelPrintVo {

    private Integer templateNum ;

    private Integer pageNum;
    private Integer pageStartNum;
    private Integer pageEndNum;

    private String belongProjectId;
    
    // 码类型：QR(二维码)或BARCODE(条形码)，仅对土样标签(templateNum=1)有效
    private String codeType;
}
