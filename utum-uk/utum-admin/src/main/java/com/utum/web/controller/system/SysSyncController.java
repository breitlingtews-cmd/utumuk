package com.utum.web.controller.system;

import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.web.domain.OfflineOperationRVO;
import com.utum.web.service.IAppSynchronisationService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author : huangboran
 * @date : 2024/5/27-17:41
 * @description : 离线数据同步
 **/
@RestController
@RequestMapping("/system/sync")
@RequiredArgsConstructor
public class SysSyncController {

   private final IAppSynchronisationService appSynchronisationService;

    @Log(title = "离线同步", businessType = BusinessType.IMPORT)
    @PostMapping("/single")
    public AjaxResult single(@Validated @RequestBody OfflineOperationRVO vo){
        return appSynchronisationService.single(vo);
    }
}
