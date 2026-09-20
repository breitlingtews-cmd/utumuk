package com.utum.web.service.Impl;

import com.utum.common.constant.Constants;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.model.LoginBody;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.RSAUtils;
import com.utum.web.service.ILoginMethodService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.utum.framework.web.service.SysLoginService;

/**
 * @author : huangboran
 * @date : 2024/5/31-15:03
 * @description : 登录方法实现
 **/

@Service
@RequiredArgsConstructor
public class LoginMethodServiceImpl implements ILoginMethodService {


    private final SysLoginService loginService;

    /***
     *
     * <p>描述: 用户登录</p>
     * @author huangboran
     * @date 2024-05-31 14:33:23
     * @param loginBody 登录参数
     * @return com.utum.common.core.domain.AjaxResult
     **/
    @Override
    public AjaxResult login(LoginBody loginBody) {


        //验证码登录
        if(loginBody.getType()==1){
            // 手机号密码登录
            AjaxResult ajax = AjaxResult.success();
            String token =loginService.phonePwdlogin(loginBody.getPhonenumber(),loginBody.getPassword(), loginBody.getCode(),
                    loginBody.getUuid());
            ajax.put(Constants.TOKEN, token);
            return ajax;
        } else if(loginBody.getType()==2) {
            //用户名密码登录
            AjaxResult ajax = AjaxResult.success();
            // 解密密码
            String decryptedPassword;
            try {
                String encryptedPassword = loginBody.getPassword();
                if (encryptedPassword == null || encryptedPassword.trim().isEmpty()) {
                    throw new ServiceException("密码不能为空");
                }
                decryptedPassword = RSAUtils.decryptRSADefault(encryptedPassword);
            } catch (ServiceException e) {
                throw e;
            } catch (Exception e) {
                throw new ServiceException("密码解密失败: " + e.getMessage());
            }
            // 生成令牌
            String token = loginService.login(loginBody.getUsername(), decryptedPassword, loginBody.getCode(),
                    loginBody.getUuid());
            ajax.put(Constants.TOKEN, token);
            return ajax;

        }
         // 用户名和密码均可登录
        else if(loginBody.getType() == 3) {
            AjaxResult ajax = AjaxResult.success();
            // 解密密码
            String decryptedPassword;
            try {
                String encryptedPassword = loginBody.getPassword();
                if (encryptedPassword == null || encryptedPassword.trim().isEmpty()) {
                    throw new ServiceException("密码不能为空");
                }
                decryptedPassword = RSAUtils.decryptRSADefault(encryptedPassword);
            } catch (ServiceException e) {
                throw e;
            } catch (Exception e) {
                throw new ServiceException("密码解密失败: " + e.getMessage());
            }
            // 生成令牌
            String token = loginService.phoneOrUsernamelogin(loginBody.getUsername(), decryptedPassword, loginBody.getCode(),
                    loginBody.getUuid());
            ajax.put(Constants.TOKEN, token);
            return ajax;
        //企业微信扫码登录
        } else if (loginBody.getType() == 4){
            AjaxResult ajax = AjaxResult.success();
            String token = loginService.cropWeiXinlogin(loginBody.getState(),loginBody.getUserId());
            ajax.put(Constants.TOKEN, token);
            return ajax;
        // 移动端企业微信授权登录
        } else if(loginBody.getType() == 5) {
            AjaxResult ajax = AjaxResult.success();
            String token = loginService.cropWeiXinmobilelogin(loginBody.getCode());
            ajax.put(Constants.TOKEN, token);
            return ajax;
        } else {
            throw new ServiceException("登录方法未确定");
        }

    }
}
