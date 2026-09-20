package com.utum.web.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

/**
 * @author : huangboran
 * @date : 2025-01-07-9:13
 * @description : 点
 **/
@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class Point3D {
    private Double x;
    private Double y;
    private Double z;

}
