package com.utum.map.controller;

import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.Result;
import com.utum.map.domain.vo.*;

import com.utum.map.service.IMapQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @program: cloud_smart_u
 * @description:
 * @author: PXP
 * @create: 2022-07-14 18:27
 */
@RestController
@RequestMapping("/map")
public class MapQueryController {


    @Autowired
    IMapQueryService mapQueryService;


    @PostMapping("/queryBoreByCircle")
    @PreAuthorize("@ss.hasPermi('map:circle:query')")
    public AjaxResult queryBoreByCircle(@RequestBody CircleVo circleVo){
        return mapQueryService.queryBoreByCircle(circleVo);
    }

    @PostMapping("/queryBoreByPolygon")
    @PreAuthorize("@ss.hasPermi('map:polygon:query')")
    public AjaxResult queryBoreByPolygon(@RequestBody PolygonVo polygonVo){
        return mapQueryService.queryBoreByPolygon(polygonVo);
    }


    @PostMapping("/drawLineBuffer")
    @PreAuthorize("@ss.hasPermi('map:line:draw')")
    public AjaxResult drawLineBuffer(@RequestBody LineBufferVo lineBufferVo){
        return mapQueryService.drawLineBuffer(lineBufferVo);
    }

    @PostMapping("/generateMileage")
    @PreAuthorize("@ss.hasPermi('map:mileage:draw')")
    public AjaxResult generateMileage(@RequestBody MileageVo mileageVo){
        return mapQueryService.generateMileage(mileageVo);
    }


    @PostMapping(value = "/readKml" ,produces = {"application/json;charset=UTF-8"})
    @PreAuthorize("@ss.hasPermi('map:kml:draw')")
    public AjaxResult readKml(@RequestParam("file") MultipartFile file){
        KmlVo kmlVo  = new KmlVo();
        kmlVo.setFile(file);
        return mapQueryService.readKml(kmlVo);
    }


}