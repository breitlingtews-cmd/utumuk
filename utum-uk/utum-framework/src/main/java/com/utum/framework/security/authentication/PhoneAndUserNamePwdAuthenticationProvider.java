package com.utum.framework.security.authentication;

/**
 * @创建时间 : 2023/10/20
 * @作者 : huangboran
 * @类描述 : 自定义手机号密码登录认证
 **/
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * 自定义短信登录身份认证
 */
public class PhoneAndUserNamePwdAuthenticationProvider implements AuthenticationProvider {

    private UserDetailsService userDetailsService;

    public PhoneAndUserNamePwdAuthenticationProvider(UserDetailsService userDetailsService){
        setUserDetailsService(userDetailsService);
    }

    /**
     * 重写 authenticate方法，实现身份验证逻辑。
     */
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        PhoneAndUserNamePwdAuthenticationToken authenticationToken = (PhoneAndUserNamePwdAuthenticationToken) authentication;
        String telephone = (String) authenticationToken.getPrincipal();
        String password = (String) authenticationToken.getCredentials();
        // 委托 UserDetailsService 查找系统用户
        UserDetails userDetails = userDetailsService.loadUserByUsername(telephone);
        // 鉴权成功，返回一个拥有鉴权的 AbstractAuthenticationToken
        PhoneAndUserNamePwdAuthenticationToken authenticationResult = new PhoneAndUserNamePwdAuthenticationToken(userDetails,password, userDetails.getAuthorities());
        authenticationResult.setDetails(authenticationToken.getDetails());
        return authenticationResult;
    }

    /**
     * 重写supports方法，指定此 AuthenticationProvider 仅支持自定义手机号密码登录认证。
     */
    @Override
    public boolean supports(Class<?> authentication) {
        return PhoneAndUserNamePwdAuthenticationToken.class.isAssignableFrom(authentication);
    }

    public UserDetailsService getUserDetailsService() {
        return userDetailsService;
    }

    public void setUserDetailsService(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

}

