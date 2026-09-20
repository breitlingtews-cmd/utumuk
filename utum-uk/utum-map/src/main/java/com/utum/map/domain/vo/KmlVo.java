package com.utum.map.domain.vo;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * @program: smartu_cloud
 * @description:
 * @author: PXP
 * @create: 2022-09-08 10:45
 */
@Getter
@Setter
public class KmlVo {

    private  String projectId;

    @NotNull
    private MultipartFile file;
}