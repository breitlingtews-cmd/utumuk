package com.utum.transfer.domain.dto.templateData;

/**
 * @author cq
 * @date 2024/5/14
 */
public enum DataType {


    STRING("STRING"),
    DECIMALS("DECIMALS"),
    DECIMALS1("DECIMALS1"),
    DECIMALS2("DECIMALS2"),
    IMAGE("IMAGE"),

    ;

    private String value;

    DataType(String value) {
        this.value = value;
    }
}
