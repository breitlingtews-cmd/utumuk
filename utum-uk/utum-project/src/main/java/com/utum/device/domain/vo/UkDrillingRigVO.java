package com.utum.device.domain.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @创建时间 : 2024/4/28-17:33
 * @作者 : huangboran
 * @类描述 : 钻机树状图
 **/
@Data
@NoArgsConstructor
public class UkDrillingRigVO {
    private String value;
    private String label;
    private List<UkDrilingChildrenVO> children =new ArrayList<>();

    public List<UkDrilingChildrenVO> getChildren() {
        return children;
    }

}
