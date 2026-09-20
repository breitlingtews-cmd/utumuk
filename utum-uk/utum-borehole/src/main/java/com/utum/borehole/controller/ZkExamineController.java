package com.utum.borehole.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkExamine;
import com.utum.borehole.service.IZkExamineService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 钻孔审查Controller
 * 
 * @author gjh
 * @date 2024-04-23
 */
@RestController
@RequestMapping("/borehole/examine")
public class ZkExamineController extends BaseController
{
    @Autowired
    private IZkExamineService zkExamineService;


}
