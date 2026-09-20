package com.utum.web.service;

import com.utum.common.core.domain.AjaxResult;
import com.utum.web.domain.OfflineOperationRVO;

/**
 * @author : huangboran
 * @date : 2024/5/27-17:50
 * @description : 数据同步接口
 **/
public interface IAppSynchronisationService {

    /***
     *
     * <p>描述: 离线数据同步默认实现</p>
     * @author huangboran
     * @date 2024-05-27 17:52:43
     * @param   vo 项目id 数据表 数据id 数据 数据状态 操作类型
     * @return com.utum.common.core.domain.AjaxResult
     **/
    public AjaxResult single(OfflineOperationRVO vo);
}
