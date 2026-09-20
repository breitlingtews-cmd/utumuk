package com.utum.map.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.Result;
import com.utum.map.domain.vo.*;
import org.springframework.stereotype.Service;


public interface IMapQueryService {


    AjaxResult queryBoreByCircle(CircleVo circle);

    AjaxResult queryBoreByPolygon(PolygonVo polygonVo);

    AjaxResult drawLineBuffer(LineBufferVo lineBufferVo);

    AjaxResult generateMileage(MileageVo mileageVo);

    AjaxResult readKml(KmlVo kmlVo);
}
