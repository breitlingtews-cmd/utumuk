package com.utum.geoscene.controller;


import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.page.TableDataInfo;
import com.utum.geoscene.service.IGeoBoreHoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/geo-scene")
public class GeoBoreHoleController extends BaseController {




    @Autowired
    IGeoBoreHoleService geoBoreHoleService;


    /**
     * 获取【请填写功能名称】详细信息
     */
//    @PreAuthorize("@ss.hasPermi('project:geo-scene:query')")
    @GetMapping(value = "/borehole/{id}")
    public TableDataInfo boreholeList(@PathVariable("id") String id)
    {
        return getDataTable(geoBoreHoleService.boreholeList(id));
//        return null;
    }



}
