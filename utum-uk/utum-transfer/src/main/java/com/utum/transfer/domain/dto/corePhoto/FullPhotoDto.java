package com.utum.transfer.domain.dto.corePhoto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author cq
 * @description 整孔照片
 * @date 2024/6/17
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FullPhotoDto {
    private String url; //文件完整的真实存储路径
    private String boreholeCode; //钻孔编号
}
