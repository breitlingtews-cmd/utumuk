package com.utum.web.controller.system;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.utum.system.service.ISysUserService;
import com.utum.web.service.ILoginMethodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.utum.common.constant.Constants;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.entity.SysMenu;
import com.utum.common.core.domain.entity.SysUser;
import com.utum.common.core.domain.model.LoginBody;
import com.utum.common.utils.SecurityUtils;
import com.utum.framework.web.service.SysLoginService;
import com.utum.framework.web.service.SysPermissionService;
import com.utum.system.service.ISysMenuService;

/**
 * 登录验证
 * 
 * @author utum
 */
@RestController
public class SysLoginController
{
    @Autowired
    private SysLoginService loginService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private SysPermissionService permissionService;


    @Autowired
    private ISysUserService userService;

    @Autowired
    private ILoginMethodService loginMethodService;


    /**
     * 登录方法
     * 
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody LoginBody loginBody)
    {

        return loginMethodService.login(loginBody);
    }

    /**
     * 获取用户信息
     * 
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public AjaxResult getInfo()
    {
        SysUser user = SecurityUtils.getLoginUser().getUser();
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("user", user);
        ajax.put("roles", roles);
        ajax.put("permissions", permissions);
        return ajax;
    }

    /**
     * 获取路由信息
     * 
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public AjaxResult getRouters()
    {
        Long userId = SecurityUtils.getUserId();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return AjaxResult.success(menuService.buildMenus(menus));
    }

    /**
     * 获取企业微信Auth2登录链接
     *
     * @return auth2链接
     */
    @GetMapping("getAuth2Url")
    public AjaxResult getAuth2Url()
    {
        return  loginService.getAuth2Url();
    }

    /**
     * 获取企业微信敏感信息（企业微信端登录使用）
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/getCropWechatPrivateUserInfo")
    public AjaxResult getCropWechatPrivateUserInfo(@RequestBody LoginBody loginBody)
    {

        return loginService.getCropWechatPrivateUserInfo(loginBody);
    }

    /**
     * 获取企业微信敏感信息（企业微信端绑定使用）
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/getCropWechatPrivateUserInfoForBinding")
    public AjaxResult getCropWechatPrivateUserInfoForBinding(@RequestBody LoginBody loginBody)
    {

        return loginService.getCropWechatPrivateUserInfoForBinding(loginBody);
    }


    /**
     * 获取企业微信Auth2登录状态
     * @return 登录信息
     */
    @PostMapping("getAuth2LoginState")
    public AjaxResult getAuth2LoginState(@RequestBody LoginBody loginBody)
    {
        return  loginService.getAuth2LoginState(loginBody);
    }

    /**
     * 企业微信端网页授权登录
     * @return 登录信息
     */
    @PostMapping("authLogin")
    public AjaxResult authLogin(@RequestBody LoginBody loginBody)
    {
        return  loginService.authLogin(loginBody);
    }

    /**
     * 企业微信端网页授权登录
     * @return 登录信息
     */
    @PostMapping("authBinding")
    public AjaxResult authBinding(@RequestBody LoginBody loginBody)
    {
        return  loginService.authBinding(loginBody);
    }

    /**
     * 获取企业微信Auth2绑定链接
     *
     * @return auth2链接
     */
    @GetMapping("getAuth2BindingUrl")
    public AjaxResult getAuth2BindingUrl()
    {
        return  loginService.getAuth2BindingUrl();
    }
    /**
     * 企业微信端网页授权登录
     * @return 登录信息
     */
    @PostMapping("cropWechatBinding")
    public AjaxResult cropWechatBinding(@RequestBody LoginBody loginBody)
    {
        return  loginService.cropWechatBinding(loginBody);
    }

    /**
     * 企业微信端网页授权登录
     * @return 登录信息
     */
    @PostMapping("unbindCropWechat")
    public AjaxResult unbindCropWechat()
    {
        return  loginService.unbindCropWechat();
    }

    /**
     * 企业微信审批页静默OAuth2登录（snsapi_base，无需用户授权弹窗）
     * @param body 包含 code 字段
     * @return 登录 token
     */
    @PostMapping("/wxwork/approvalLogin")
    public AjaxResult approvalLogin(@RequestBody Map<String, String> body)
    {
        String token = loginService.approvalLogin(body.get("code"));
        return AjaxResult.success().put("token", token);
    }

    /**
     * 获取企业微信审批页静默OAuth2跳转链接（scope=snsapi_base，无授权弹窗）
     * @param id 审批记录ID
     * @return 含 url 字段的结果
     */
    @GetMapping("/wxwork/approvalOAuthUrl")
    public AjaxResult getApprovalOAuthUrl(@org.springframework.web.bind.annotation.RequestParam String id)
    {
        return loginService.getApprovalOAuthUrl(id);
    }

    @GetMapping("/wxwork/originalApprovalOAuthUrl")
    public AjaxResult getOriginalApprovalOAuthUrl(@org.springframework.web.bind.annotation.RequestParam String id) {
        return loginService.getOriginalApprovalOAuthUrl(id);
    }

}
