package com.utum.framework.web.service;

import com.utum.common.core.domain.entity.SysUser;
import com.utum.common.core.domain.model.LoginUser;
import com.utum.common.enums.UserStatus;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.MessageUtils;
import com.utum.common.utils.StringUtils;
import com.utum.system.service.ISysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 用户验证处理
 *
 * @author utum
 */
@Service("userDetailsByCropUserId")
public class UserDetailsByCropUserIdServiceImpl implements UserDetailsService
{
    private static final Logger log = LoggerFactory.getLogger(UserDetailsByCropUserIdServiceImpl.class);

    @Autowired
    private ISysUserService userService;
    
    @Autowired
    private SysPasswordService passwordService;

    @Autowired
    private SysPermissionService permissionService;

    @Override
    public UserDetails loadUserByUsername(String cropUserId) throws UsernameNotFoundException
    {
        SysUser user = userService.selectUserByCropWeixnUserId(cropUserId);
        if (StringUtils.isNull(user))
        {
            log.info("微信登录用户：{} 不存在.", cropUserId);
            throw new ServiceException(MessageUtils.message("user.not.exists"));
        }
        else if (UserStatus.DELETED.getCode().equals(user.getDelFlag()))
        {
            log.info("微信登录用户：{} 已被删除.", cropUserId);
            throw new ServiceException(MessageUtils.message("user.password.delete"));
        }
        else if (UserStatus.DISABLE.getCode().equals(user.getStatus()))
        {
            log.info("微信登录用户：{} 已被停用.", cropUserId);
            throw new ServiceException(MessageUtils.message("user.blocked"));
        }

        passwordService.validateCropUser(user);

        return createLoginUser(user);
    }

    public UserDetails createLoginUser(SysUser user)
    {
        return new LoginUser(user.getUserId(), user.getDeptId(), user, permissionService.getMenuPermission(user));
    }
}
