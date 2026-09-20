package com.utum.filemanage.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author gjh
 * @Date 2024/5/10
 */

@Mapper
public interface ImageManageMapper {
    List<Map<String, String>> selectImageByOptions(@Param("projectId")String projectId, @Param("zkDesignId")String zkDesignId
            , @Param("openhole")int openhole
            , @Param("endingInfo")int endingInfo
            , @Param("insituTest")int insituTest
            , @Param("sampling")int sampling
            , @Param("stratum")int stratum
            , @Param("corePhoto")int corePhoto
            , @Param("roundTripImage")int roundTripImage);
}
