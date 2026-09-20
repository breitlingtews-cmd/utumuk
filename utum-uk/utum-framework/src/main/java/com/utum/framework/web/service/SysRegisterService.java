package com.utum.framework.web.service;

import com.utum.common.core.domain.Result;
import com.utum.common.core.domain.entity.SysDept;
import com.utum.common.exception.ServiceException;
import com.utum.system.domain.SysUserRole;
import com.utum.system.mapper.SysDeptMapper;
import com.utum.system.mapper.SysUserRoleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.utum.common.constant.CacheConstants;
import com.utum.common.constant.Constants;
import com.utum.common.constant.UserConstants;
import com.utum.common.core.domain.entity.SysUser;
import com.utum.common.core.domain.model.RegisterBody;
import com.utum.common.core.redis.RedisCache;
import com.utum.common.exception.user.CaptchaException;
import com.utum.common.exception.user.CaptchaExpireException;
import com.utum.common.utils.MessageUtils;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.StringUtils;
import com.utum.framework.manager.AsyncManager;
import com.utum.framework.manager.factory.AsyncFactory;
import com.utum.system.service.ISysConfigService;
import com.utum.system.service.ISysUserService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 注册校验方法
 * 
 * @author utum
 */
@Component
@Slf4j
public class SysRegisterService
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private SysDeptMapper sysDeptMapper;

    /**
     * 注册
     */
    public String register(RegisterBody registerBody)
    {
        String msg = "", username = registerBody.getUsername(), password = registerBody.getPassword(), phonenumber = registerBody.getPhonenumber();
        SysUser sysUser = new SysUser();
        sysUser.setUserName(username);
        sysUser.setPhonenumber(phonenumber);
        sysUser.setStatus("0"); // 默认状态可用
        sysUser.setCreateTime(new Date());
        sysUser.setCreateBy("主动注册");
        // 默认默认部门
        List<SysDept> deptList = sysDeptMapper.selectDeptList(new SysDept());
        if(deptList!=null&&deptList.size() > 0){
            sysUser.setDeptId(deptList.get(0).getDeptId());
        }


        // 验证码开关
//        boolean captchaEnabled = configService.selectCaptchaEnabled();
//        if (captchaEnabled)
//        {
//            validateCaptcha(username, registerBody.getCode(), registerBody.getUuid());
//        }
        validateSms(registerBody);

        if(!userService.checkPhoneUnique(sysUser)){
           throw new ServiceException("手机号码已存在");
        }

        if (StringUtils.isEmpty(username))
        {
            msg = "用户名不能为空";
        }
        if (StringUtils.isEmpty(phonenumber))
        {
            msg = "手机号码不能为空";
        }
        else if (StringUtils.isEmpty(password))
        {
            msg = "用户密码不能为空";
        }
        else if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            msg = "账户长度必须在2到20个字符之间";
        }
        else if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            msg = "密码长度必须在5到20个字符之间";
        }
        else if (!userService.checkUserNameUnique(sysUser))
        {
            msg = "保存用户'" + username + "'失败，注册账号已存在";
        }
        else
        {
            sysUser.setNickName(username);
            sysUser.setPassword(SecurityUtils.encryptPassword(password));
            boolean regFlag = userService.registerUser(sysUser);

            if (!regFlag)
            {
                msg = "注册失败,请联系系统管理人员";
            }
            else
            {
                //插入权限
                List<SysUserRole> userRoleList = new ArrayList<>();
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(sysUser.getUserId());
                userRole.setRoleId(2L);
                userRoleList.add(userRole);
                sysUserRoleMapper.batchUserRole(userRoleList);

                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.REGISTER, MessageUtils.message("user.register.success")));
            }
        }
        return msg;
    }

    /**
     * 验证短信验证码
     * @param registerBody
     */
    private void validateSms(RegisterBody registerBody) {
        if(!redisCache.hasKey(registerBody.getPhonenumber())||redisCache.getExpire(registerBody.getPhonenumber())<=0){
            throw new ServiceException("短信验证码过期");
        }
       String code = redisCache.getCacheObject(registerBody.getPhonenumber());
        log.info("redis短信验证码：{}", code);
        log.info("请求短信验证码：{}", registerBody.getCode());
        if(!registerBody.getCode().equals(code)){
            throw new ServiceException("短信验证码不匹配");
        }
    }

    /**
     * 校验验证码
     * 
     * @param username 用户名
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public void validateCaptcha(String username, String code, String uuid)
    {
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
        String captcha = redisCache.getCacheObject(verifyKey);
        redisCache.deleteObject(verifyKey);
        if (captcha == null)
        {
            throw new CaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha))
        {
            throw new CaptchaException();
        }
    }
}
