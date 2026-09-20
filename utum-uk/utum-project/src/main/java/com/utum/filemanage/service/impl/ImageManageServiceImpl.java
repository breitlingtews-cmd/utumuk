package com.utum.filemanage.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.utum.common.core.domain.AjaxResult;
import com.utum.filemanage.mapper.ImageManageMapper;
import com.utum.filemanage.service.ImageManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author gjh
 * @Date 2024/5/10
 */
@Service
public class ImageManageServiceImpl implements ImageManageService {
    @Autowired
    ImageManageMapper imageManageMapper;

    @Override
    public AjaxResult selectImageByOptions(String projectId, String zkDesignId, int openhole, int endingInfo, int insituTest, int sampling, int stratum, int corePhoto, int roundTripImage) {
        List<String> images = new ArrayList<>();
        List<String> titles = new ArrayList<>();
        List<String> imageTypes = new ArrayList<>();
        List<String> boreCodes = new ArrayList<>();
        List<String> innerList = new ArrayList<>();

        List<Map<String, Object>> boreCodeOptions = new ArrayList<>();


        List<Map<String, String>> maps = imageManageMapper.selectImageByOptions(projectId, zkDesignId, openhole, endingInfo, insituTest, sampling, stratum, corePhoto, roundTripImage);
        for (int i = 0; i < maps.size(); i++) {
            Map<String, String> map = maps.get(i);

            //开孔
            if (map.get("openholeImage") != null && map.get("openholeImage").length() > 5) {
                String image = map.get("openholeImage");
                String title = map.get("openholeTitle");

                String[] imageArray = image.split(",");
                handleImage(images, imageArray, titles, title,boreCodes,map.get("boreCodeTitle"),imageTypes,"开孔图片",innerList,"");
                handleOption(map,boreCodeOptions);
            }

            //终孔
            if (map.get("endImage") != null && map.get("endImage").length() > 5) {
                String image = map.get("endImage");
                String title = map.get("endingTitle");

                String[] imageArray = image.split(",");
                handleImage(images, imageArray, titles, title,boreCodes,map.get("boreCodeTitle"),imageTypes,"终孔图片",innerList,"");
                handleOption(map,boreCodeOptions);


            }

            //原位试验
            if (map.get("insituImage") != null && map.get("insituImage").length() > 5) {
                String image = map.get("insituImage");
                String title = map.get("insituTitle");
                // 将逗号分隔的字符串转换为数组
                String[] imageArray = image.split(",");
                handleImage(images, imageArray, titles, title,boreCodes,map.get("boreCodeTitle"),imageTypes,"原位试验图片",innerList,map.get("insituInner"));

                handleOption(map,boreCodeOptions);

            }

            //地层描述
            if (map.get("stratumImage") != null && map.get("stratumImage").length() > 5) {
                String image = map.get("stratumImage");
                String title = map.get("stratumTitle");

                String[] imageArray = image.split(",");
                handleImage(images, imageArray, titles, title,boreCodes,map.get("boreCodeTitle"),imageTypes,"地层描述图片",innerList,map.get("stratumInner"));
                handleOption(map,boreCodeOptions);


            }

            //取样
            if (map.get("sampleImage") != null && map.get("sampleImage").length() > 5) {

                String image = map.get("sampleImage");
                String title = map.get("sampleTitle");

                String[] imageArray = image.split(",");
                handleImage(images, imageArray, titles, title,boreCodes,map.get("boreCodeTitle"),imageTypes,"取样图片",innerList,map.get("sampleInner"));
                handleOption(map,boreCodeOptions);


            }

            //岩芯照片
            if (map.get("coreImage") != null && map.get("coreImage").length() > 5) {

                String image = map.get("coreImage");
                String title = map.get("corePhotoTitle");

                String[] imageArray = image.split(",");
                handleImage(images, imageArray, titles, title,boreCodes,map.get("boreCodeTitle"),imageTypes,"岩芯照片",innerList,map.get("corePhotoInner"));
                handleOption(map,boreCodeOptions);


            }

            //回次照片
            if (map.get("roundTripImage") != null && map.get("roundTripImage").length() > 5) {
                String image = map.get("roundTripImage");
                String title = map.get("roundTripTitle");

                String[] imageArray = image.split(",");
                handleImage(images, imageArray, titles, title, boreCodes, map.get("boreCodeTitle"), imageTypes, "回次照片", innerList, "");
                handleOption(map, boreCodeOptions);
            }
        }
        HashMap<String, Object> map = new HashMap<>();
        map.put("images", images);
        map.put("titles", titles);
        map.put("imageTypes", imageTypes);
        map.put("boreCodes",boreCodes);
        map.put("innerList",innerList);
        map.put("boreCodeOptions",boreCodeOptions);
        return AjaxResult.success(map);
    }

    void handleImage(List<String> images, String[] imageArray, List<String> titles, String title,List<String> imageTypes, String imageType,List<String> boreCodes, String boreCode,List<String> innerList, String inner) {
        for (String image : imageArray) {
            if (images.contains(image) && titles.contains(title)) {
                continue;
            }
            images.add(image);
            titles.add(title);
            imageTypes.add(imageType);
            boreCodes.add(boreCode);
            innerList.add(inner);
        }

    }

    void handleOption(Map<String, String> map,List<Map<String, Object>> boreCodeOptions){
        Map<String, Object> boreCodeAndId = new HashMap<>();
        boreCodeAndId.put("code",map.get("boreCode"));
        boreCodeAndId.put("id",map.get("zkId"));

        if (!boreCodeOptions.contains(boreCodeAndId)) {
            boreCodeOptions.add(boreCodeAndId);
        }
    }
}
