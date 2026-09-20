package com.utum.soiltest.domain.vo;

import lombok.Data;

/**
 * @author : huangboran
 * @date : 2024-11-08-10:34
 * @description : 签名信息
 **/
@Data
public class EntrustUserSign {
    private Long userId;
    private String  nickName;
    private String sign;
}
