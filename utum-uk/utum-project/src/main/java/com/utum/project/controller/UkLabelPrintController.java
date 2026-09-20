package com.utum.project.controller;

import com.utum.common.annotation.Log;
import com.utum.common.enums.BusinessType;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.project.domain.bo.UkProjectQueryBo;
import com.utum.project.domain.vo.LabelPrintVo;
import com.utum.project.domain.vo.UkProjectVo;
import com.utum.project.service.IUkLabelPrintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 *
 * @author pxp
 * @date 2024/6/11 16:13
 * * @param null
 *
 * TODO  标签打印
 */
@RestController
@RequestMapping("/project/label")
public class UkLabelPrintController {

    @Autowired
    IUkLabelPrintService ukLabelPrintService;



    /**
     *
     * @author pxp
     * @date 2024/6/11 16:57
     * * @param response
     * @param labelPrintVo
     *
     * TODO  标签打印下载
     */
//    @PreAuthorize("@ss.hasPermi('project:label:export')")
    @Log(title = "项目", businessType = BusinessType.EXPORT)
    @PostMapping("/download")
    public void export(LabelPrintVo labelPrintVo ,HttpServletResponse response )
    {
        ukLabelPrintService.export(response,labelPrintVo);
    }
}
