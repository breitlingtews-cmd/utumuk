package com.utum.transfer.domain.vo;

import lombok.Data;

/**
 * @author : huangboran
 * @date : 2024-11-08-10:23
 * @description : 报表项目信息
 **/
@Data
public class JasperProjectVo {
    private String projectName;
    private String projectCode;
    private String professionalLeader;
    private String professionalLeaderSign;
    private String checker;
    private String checkerSign;
}
