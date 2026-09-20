package com.utum.borehole.domain.dto;

import lombok.Data;

import java.lang.reflect.Field;
import java.util.List;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
@Data
public class ZkDesignImportVerifyDTO {
    private boolean valid;
    private List<String[]> data;
    private Field[] fields;

    public ZkDesignImportVerifyDTO(boolean valid, List<String[]> data, Field[] fields) {
        this.valid = valid;
        this.data = data;
        this.fields = fields;
    }
}
