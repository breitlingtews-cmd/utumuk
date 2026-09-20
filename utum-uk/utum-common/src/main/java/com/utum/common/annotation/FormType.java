package com.utum.common.annotation;

/**
 * @创建时间 : 2023/8/8
 * @作者 : huangboran
 * @类描述 :
 **/
public enum FormType {




    NUMBER("NUMBER"),
    SINGLEIMAGE("SINGLEIMAGE"),
    LONGTEXT("LONGTEXT"),
    TEXT("TEXT"),
    IMAGE("IMAGE"),
    SELECT("SELECT"),
    SLOT("SLOT"),
    DATETIME("DATETIME")
    ;

    //    type: 'NUMBER'|'LONGTEXT'|'SINGLEIMAGE'|'TEXT'|'IMAGE'|'LONGTEXT'|'SLOT'|SELECT/数据类型
    private String value;

    FormType(String value) {
        this.value = value;
    }

    public String get() {
        return this.value;
    }
}