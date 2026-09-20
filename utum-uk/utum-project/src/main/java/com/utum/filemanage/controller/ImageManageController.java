package com.utum.filemanage.controller;

import com.utum.common.core.domain.AjaxResult;
import com.utum.filemanage.service.ImageManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @Description
 * @Author gjh
 * @Date 2024/5/10
 */
@RestController
public class ImageManageController {

    @Autowired
    ImageManageService imageManageService;

    @PreAuthorize("@ss.hasPermi('imagemanage:select')")
    @PostMapping("/selectImageByOptions")
    public AjaxResult selectImageByOptions(@RequestParam("projectId") String projectId
            , @RequestParam(required = false) String zkDesignId
            , @RequestParam("openhole") int openhole
            , @RequestParam("endingInfo") int endingInfo
            , @RequestParam("insituTest") int insituTest
            , @RequestParam("sampling") int sampling
            , @RequestParam("stratum") int stratum
            , @RequestParam("corePhoto") int corePhoto
            , @RequestParam("roundTripImage") int roundTripImage) {

        return imageManageService.selectImageByOptions(projectId, zkDesignId, openhole, endingInfo, insituTest, sampling, stratum, corePhoto, roundTripImage);
    }
}
