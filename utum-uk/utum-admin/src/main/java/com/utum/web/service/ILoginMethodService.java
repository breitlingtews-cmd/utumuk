package com.utum.web.service;

import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.model.LoginBody;



/**
 * @author : huangboran
 * @date : 2024/5/31-15:02
 * @description : 登录方法接口
 **/
public interface ILoginMethodService {

    /**
     * 用户登录
     * @param loginBody
     * @return
     */
    public AjaxResult login(LoginBody loginBody);
}
