package com.utum.filemanage.service;

import com.utum.common.core.domain.AjaxResult;

/**
 * @Description
 * @Author gjh
 * @Date 2024/5/10
 */
public interface ImageManageService {
    AjaxResult selectImageByOptions(String projectId, String zkDesignId
            , int openhole
            , int endingInfo
            , int insituTest
            , int sampling
            , int stratum
            , int corePhoto
            , int roundTripImage);
}
