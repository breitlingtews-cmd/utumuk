package com.utum.framework.web.service;

import com.alibaba.fastjson2.JSONObject;
import com.utum.common.config.CropWeixinConfig;
import com.utum.common.constant.WeiXinUrlConstants;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.model.LoginBody;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.http.HttpUtils;
import com.utum.framework.security.authentication.CropWeiXinAuthenticationToken;
import com.utum.framework.security.authentication.PhoneAndPwdAuthenticationToken;
import com.utum.framework.security.authentication.PhoneAndUserNamePwdAuthenticationToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import com.utum.common.constant.CacheConstants;
import com.utum.common.constant.Constants;
import com.utum.common.constant.UserConstants;
import com.utum.common.core.domain.entity.SysUser;
import com.utum.common.core.domain.model.LoginUser;
import com.utum.common.core.redis.RedisCache;
import com.utum.common.exception.ServiceException;
import com.utum.common.exception.user.BlackListException;
import com.utum.common.exception.user.CaptchaException;
import com.utum.common.exception.user.CaptchaExpireException;
import com.utum.common.exception.user.UserNotExistsException;
import com.utum.common.exception.user.UserPasswordNotMatchException;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.MessageUtils;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.ip.IpUtils;
import com.utum.framework.manager.AsyncManager;
import com.utum.framework.manager.factory.AsyncFactory;
import com.utum.framework.security.context.AuthenticationContextHolder;
import com.utum.system.service.ISysConfigService;
import com.utum.system.service.ISysUserService;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 登录校验方法
 * 
 * @author utum
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SysLoginService
{

    private final TokenService tokenService;


    private final AuthenticationManager authenticationManager;


    private final RedisCache redisCache;


    private final ISysUserService userService;


    private final ISysConfigService configService;

    private final CropWeixinConfig cropWeixinConfig;


    /**
     * 用户名登录验证
     * 
     * @param username 用户名
     * @param password 密码
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public String login(String username, String password, String code, String uuid)
    {
        // 验证码校验
        validateCaptcha(username, code, uuid);
        // 登录前置校验
        loginPreCheck(username, password);
        // 用户验证
        Authentication authentication = null;
        try
        {
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username, password);
            AuthenticationContextHolder.setContext(authenticationToken);
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
            authentication = authenticationManager.authenticate(authenticationToken);
        }
        catch (Exception e)
        {
            if (e instanceof BadCredentialsException)
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                throw new UserPasswordNotMatchException();
            }
            else
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
                throw new ServiceException(e.getMessage());
            }
        }
        finally
        {
            AuthenticationContextHolder.clearContext();
        }
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        recordLoginInfo(loginUser.getUserId());
        log.info("用户:{} 用户名登录成功",loginUser.getUsername());
        // 生成token
        return tokenService.createToken(loginUser);
    }


    /**
     * 用户名或手机登录验证
     * @param username 用户名
     * @param password 密码
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public String phoneOrUsernamelogin(String username, String password, String code, String uuid)
    {
        // 验证码校验
        validateCaptcha(username, code, uuid);
        // 登录前置校验
        loginPreCheck(username, password);
        // 用户验证
        Authentication authentication = null;
        try
        {
            PhoneAndUserNamePwdAuthenticationToken authenticationToken = new PhoneAndUserNamePwdAuthenticationToken(username, password);
            AuthenticationContextHolder.setContext(authenticationToken);
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
            authentication = authenticationManager.authenticate(authenticationToken);
        }
        catch (Exception e)
        {
            if (e instanceof BadCredentialsException)
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                throw new UserPasswordNotMatchException();
            }
            else
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
                throw new ServiceException(e.getMessage());
            }
        }
        finally
        {
            AuthenticationContextHolder.clearContext();
        }
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        recordLoginInfo(loginUser.getUserId());
        log.info("用户:{} 用户名或手机号登录成功",loginUser.getUsername());
        // 生成token
        return tokenService.createToken(loginUser);
    }


    /**
     * 手机密码码登录
     * @param phonenumber 手机号
     * @param password 密码
     * @param code 验证码
     * @param uuid 唯一标识
     * @return token
     */
    public String phonePwdlogin(String phonenumber, String password, String code, String uuid)
    {
        // 验证码校验
        validateCaptcha(phonenumber, code, uuid);
        //手机号非空
        phoneloginPreCheck(phonenumber, password);

        //用户验证
        Authentication authentication = null;
        try
        {
            PhoneAndPwdAuthenticationToken authenticationToken = new PhoneAndPwdAuthenticationToken(phonenumber, password);
            AuthenticationContextHolder.setContext(authenticationToken);
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
            authentication = authenticationManager.authenticate(authenticationToken);
        }
        catch (Exception e)
        {
            if (e instanceof BadCredentialsException)
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                throw new UserPasswordNotMatchException();
            }
            else
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_FAIL, e.getMessage()));
                throw new ServiceException(e.getMessage());
            }
        }
        finally
        {
            AuthenticationContextHolder.clearContext();
        }
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        recordLoginInfo(loginUser.getUserId());
        log.info("用户:{} 手机号登录成功",loginUser.getUsername());
        // 生成token
        return tokenService.createToken(loginUser);
    }

    /**
     * 手机号登录前置校验
     * @param phonenumber 手机号
     */
    public void phoneloginPreCheck(String phonenumber,String password)
    {
        // 用户名或密码为空 错误
        if (StringUtils.isEmpty(phonenumber) )
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_FAIL, MessageUtils.message("not.null")));
            throw new UserNotExistsException();
        }
        // 密码如果不在指定范围内 错误
        if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }
        // IP黑名单校验
        String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
        if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr()))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_FAIL, MessageUtils.message("login.blocked")));
            throw new BlackListException();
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
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        if (captchaEnabled)
        {
            String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
            String captcha = redisCache.getCacheObject(verifyKey);
            redisCache.deleteObject(verifyKey);
            if (captcha == null)
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
                throw new CaptchaExpireException();
            }
            if (!code.equalsIgnoreCase(captcha))
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
                throw new CaptchaException();
            }
        }
    }

    /**
     * 登录前置校验
     * @param username 用户名
     * @param password 用户密码
     */
    public void loginPreCheck(String username, String password)
    {
        // 用户名或密码为空 错误
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("not.null")));
            throw new UserNotExistsException();
        }
        // 密码如果不在指定范围内 错误
        if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }
        // 用户名不在指定范围内 错误
        if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }
        // IP黑名单校验
        String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
        if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr()))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("login.blocked")));
            throw new BlackListException();
        }
    }

    /**
     * 记录登录信息
     *
     * @param userId 用户ID
     */
    public void recordLoginInfo(Long userId)
    {
        SysUser sysUser = new SysUser();
        sysUser.setUserId(userId);
        sysUser.setLoginIp(IpUtils.getIpAddr());
        sysUser.setLoginDate(DateUtils.getnowDate());
        userService.updateUserProfile(sysUser);
    }

    /**
     *
     * @param state 企业登录state
     * @param userId 企业登录userId
     * @return
     */
    public String cropWeiXinlogin(String state,String userId)  {
        log.info("微信企业登录state:{}",state);
        //查询用户id是否存在用户
       SysUser weixnUser = userService.selectUserByCropWeixnUserId(userId);
       if(weixnUser !=null){
           //    用户验证
           Authentication authentication = null;
           String phonenumber = weixnUser.getPhonenumber();
           String cropUserId = weixnUser.getCropUserId();
           try
           {
               // 企业微信登录系统内不必密码验证
               CropWeiXinAuthenticationToken authenticationToken = new CropWeiXinAuthenticationToken(cropUserId, "");
               AuthenticationContextHolder.setContext(authenticationToken);
               // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
               authentication = authenticationManager.authenticate(authenticationToken);
           }
           catch (Exception e)
           {
               if (e instanceof BadCredentialsException)
               {
                   AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                   throw new UserPasswordNotMatchException();
               }
               else
               {
                   AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_FAIL, e.getMessage()));
                   throw new ServiceException(e.getMessage());
               }
           }
           finally
           {
               AuthenticationContextHolder.clearContext();
           }
           AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
           LoginUser loginUser = (LoginUser) authentication.getPrincipal();
           recordLoginInfo(loginUser.getUserId());
           // 登录成功，删除auth2状态
//           redisCache.deleteObject(state);
           LoginBody body = redisCache.getCacheObject(state);
           body.setQrcodeState(4);
           //登录成功,设置30秒后删除
           redisCache.setCacheObject(state,body,30,TimeUnit.SECONDS);
           log.info("用户:{} 网页端(app)企业微信扫码登录成功",loginUser.getUsername());
           // 生成token
           return tokenService.createToken(loginUser);
       } else {
           throw new ServiceException("企业微信用户未注册或未关联");
       }
     }


    /**
     * 移动端企业微信登录
     * @param code 移动端授权登录code
     * @return token
     */
    public String cropWeiXinmobilelogin(String code) {
        log.info("微信企业登录code:{}",code);
        // 判断当前token是否存在
        long remainExpireTime = redisCache.getExpire(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN);
        log.info("企业微信token过期剩余时间:{}",remainExpireTime);
        String access_token = redisCache.getCacheObject(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN);
        if(access_token==null||access_token.isEmpty()){
            //获取微信access_token
            String corpid = cropWeixinConfig.getCorpid();
            String corpsecret = cropWeixinConfig.getCorpsecret();
            log.info("微信企业登录corpid:{}",corpid);
            log.info("微信企业登录corpsecret:{}",corpsecret);
            Map<String,String> param = new HashMap<>();
            param.put("corpid",corpid);
            param.put("corpsecret",corpsecret);
            JSONObject jsonObject = HttpUtils.sendGet(WeiXinUrlConstants.GET_TOKEN, param, null);
            log.info("微信企业登录token返回:{}",jsonObject.toString());
            if(jsonObject.getInteger("errcode") == 0 && "ok".equals(jsonObject.getString("errmsg"))){
                //设置token缓存
                Integer expireTime = jsonObject.getInteger("expires_in") == 0?7200:jsonObject.getInteger("expires_in");
                access_token = jsonObject.getString("access_token");
                redisCache.setCacheObject(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN,access_token,expireTime, TimeUnit.SECONDS);
            } else {
                throw new ServiceException("企业微信登录验证获取失败，请检查配置！");
            }
        }
        Map<String,String> param2 = new HashMap<>();
        param2.put("access_token",access_token);
        param2.put("code",code);
        JSONObject jsonObject2 = HttpUtils.sendGet(WeiXinUrlConstants.GET_USERINFO, param2, null);
        log.info("获取用户企业微信用户Id：{}",jsonObject2);
        if(jsonObject2!=null&&jsonObject2.getInteger("errcode") == 0&& jsonObject2.getString("userid") ==null && jsonObject2.getString("openid") !=null){
            throw new ServiceException("用户未加入企业");
        } else if(jsonObject2 == null || jsonObject2.getInteger("errcode") != 0) {
            if(jsonObject2!=null){
                log.error("errorCode:{}\nerrorMsg:{}",jsonObject2.getInteger("errcode"),jsonObject2.getString("errmsg"));
            }
            throw new ServiceException("获取用户信息错误");
        }
        // 企业微信用户Id
        String userId = jsonObject2.getString("userid");
        // 获取用户票据访问敏感信息
        String userTicket = jsonObject2.getString("user_ticket");
        log.info("用户票据信息:{}",userTicket);

        //查询用户id是否存在用户
        SysUser weixnUser = userService.selectUserByCropWeixnUserId(userId);
        //为空，登录即创建用户(移动端code不支持user_ticket)
        if(weixnUser==null&&(userTicket==null||userTicket.isEmpty())){
            throw new ServiceException("首次登录请在网页端进行企业微信扫码");
            // 创建默认新用户并关联微信UserId
//            JSONObject param3 = new JSONObject();
//            param3.put("user_ticket",userTicket);
//            Map<String,String> param4 = new HashMap<>();
//            param4.put("access_token",access_token);
//            JSONObject jsonObject3 = HttpUtils.sendPost(WeiXinUrlConstants.GET_USERINFO_DETAIL,param3 ,param4, null);
//            log.info("获取用户企业微信详细信息：{}",jsonObject3);
//            if(jsonObject3 == null || jsonObject3.getInteger("errcode") != 0) {
//                if(jsonObject3!=null){
//                    log.error("errorCode:{}\nerrorMsg:{}",jsonObject3.getInteger("errcode"),jsonObject3.getString("errmsg"));
//                }
//                throw new ServiceException("获取用户详细信息错误");
//            }
//            userService.addOrBindingCropWeiXinUserByPhone(jsonObject3);
//            weixnUser = userService.selectUserByCropWeixnUserId(userId);
        }
        //返回登录token
        if(weixnUser !=null){
            //    用户验证
            Authentication authentication = null;
            String phonenumber = weixnUser.getPhonenumber();
            String cropUserId = weixnUser.getCropUserId();
            try
            {
                // 企业微信登录系统内不必密码验证
                CropWeiXinAuthenticationToken authenticationToken = new CropWeiXinAuthenticationToken(cropUserId, "");
                AuthenticationContextHolder.setContext(authenticationToken);
                // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
                authentication = authenticationManager.authenticate(authenticationToken);
            }
            catch (Exception e)
            {
                if (e instanceof BadCredentialsException)
                {
                    AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                    throw new UserPasswordNotMatchException();
                }
                else
                {
                    AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_FAIL, e.getMessage()));
                    throw new ServiceException(e.getMessage());
                }
            }
            finally
            {
                AuthenticationContextHolder.clearContext();
            }
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(phonenumber, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            recordLoginInfo(loginUser.getUserId());
            log.info("用户:{} 移动端企业微信登录成功",loginUser.getUsername());
            // 生成token
            return tokenService.createToken(loginUser);
        } else {
            throw new ServiceException("企业微信用户未注册或未关联");
        }
    }

    /**
     * 获取企业微信Auth2登录链接
     * @return
     */
    public AjaxResult getAuth2Url() {
        String stateUUID = UUID.randomUUID().toString();
        // 设置三分钟登录二维码过期，需要重新获取
        LoginBody cacheBody = new LoginBody();
        cacheBody.setState(stateUUID);
        cacheBody.setQrcodeState(0);
        cacheBody.setCropWeiXinCode(null);
        redisCache.setCacheObject(stateUUID,cacheBody,120,TimeUnit.SECONDS);
        // 0 已创建 1 已扫码
        String appid = cropWeixinConfig.getCorpid();
        String agentid = cropWeixinConfig.getAgentid();
        String url = "https://open.weixin.qq.com/connect/oauth2/authorize?appid="+appid+"&redirect_uri=https%3A%2F%2Fkcy.gdadri.com%3A8090%2FcropWechatLogin&response_type=code&scope=snsapi_privateinfo&state="+stateUUID+"&agentid="+agentid+"#wechat_redirect";
        return AjaxResult.success().put("url",url).put("state",stateUUID);
    }

    /**
     * 获取企业微信Auth2绑定链接
     * @return
     */
    public AjaxResult getAuth2BindingUrl() {
        String stateUUID = UUID.randomUUID().toString();
        // 设置三分钟登录二维码过期，需要重新获取
        LoginBody cacheBody = new LoginBody();
        cacheBody.setState(stateUUID);
        cacheBody.setQrcodeState(0);
        cacheBody.setCropWeiXinCode(null);
        redisCache.setCacheObject(stateUUID,cacheBody,120,TimeUnit.SECONDS);
        // 0 已创建 1 已扫码
        String appid = cropWeixinConfig.getCorpid();
        String agentid = cropWeixinConfig.getAgentid();
        String url = "https://open.weixin.qq.com/connect/oauth2/authorize?appid="+appid+"&redirect_uri=https%3A%2F%2Fkcy.gdadri.com%3A8090%2FcropWechatBinding&response_type=code&scope=snsapi_privateinfo&state="+stateUUID+"&agentid="+agentid+"#wechat_redirect";
        return AjaxResult.success().put("url",url).put("state",stateUUID);
    }



    /**
     * 获取企业微信Auth2登录链接（前端轮训）
     * qrcodestate 0 已创建 1 已扫码 2 已过期 3 已授权 4 已登录
     * @return
     */
    public AjaxResult getAuth2LoginState(LoginBody loginBody) {
        String state = loginBody.getState();
        LoginBody cacheBody = null;
        // 设置三分钟登录二维码过期，需要重新获取
       long expireTime =  redisCache.getExpire(state);
       log.info("授权登录过期状态时间:{}",expireTime);
       LoginBody body = redisCache.getCacheObject(state);
        log.info("授权登录过期状态:{}",body);
       if(expireTime>0||body!=null){
           //有效状态
           cacheBody = redisCache.getCacheObject(state);
       } else {
           cacheBody = new LoginBody();
           cacheBody.setState(state);
           cacheBody.setQrcodeState(2);
       }
       return AjaxResult.success(cacheBody);
    }

    /**
     * 企业微信端登录授权
     * qrcodestate 0 已创建 1 已扫码 2 已过期 3 已授权 4已登录
     * @return
     */
    public AjaxResult authLogin(LoginBody loginBody) {
        String state = loginBody.getState();
        LoginBody cacheBody = null;
        // 设置三分钟登录二维码过期，需要重新获取
        long expireTime =  redisCache.getExpire(state);
        if(expireTime>0){
            //有效状态
            cacheBody = redisCache.getCacheObject(state);
            //已授权
            cacheBody.setQrcodeState(3);
            redisCache.setCacheObject(state,cacheBody,60,TimeUnit.SECONDS);
        } else {
            throw new ServiceException("二维码已超时,请刷新重试");
        }
        return AjaxResult.success(cacheBody);
    }

    /**
     * 企业微信端登录授权
     * qrcodestate 0 已创建 1 已扫码 2 已过期 3 已授权 4已登录
     * @return
     */
    public AjaxResult authBinding(LoginBody loginBody) {
        String state = loginBody.getState();
        LoginBody cacheBody = null;
        // 设置三分钟登录二维码过期，需要重新获取
        long expireTime =  redisCache.getExpire(state);
        if(expireTime>0){
            //有效状态
            cacheBody = redisCache.getCacheObject(state);
            //已授权
            cacheBody.setQrcodeState(3);
            redisCache.setCacheObject(state,cacheBody,60,TimeUnit.SECONDS);
        } else {
            throw new ServiceException("二维码已超时,请刷新重试");
        }
        return AjaxResult.success(cacheBody);
    }



    /**
     * 获取企业微信敏感信息（登录用）
     * @param loginBody 用户授权获取的code
     * @return
     */
    public AjaxResult getCropWechatPrivateUserInfo(LoginBody loginBody) {
        String code = loginBody.getCode();
        String state = loginBody.getState();
        log.info("微信企业登录code:{}",code);
        log.info("微信企业登录state:{}",state);
        // 判断当前token是否存在
        long remainExpireTime = redisCache.getExpire(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN);
        log.info("企业微信token过期剩余时间:{}",remainExpireTime);
        String access_token = redisCache.getCacheObject(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN);
        if(access_token==null||access_token.isEmpty()||remainExpireTime<=0){
            //获取微信access_token
            String corpid = cropWeixinConfig.getCorpid();
            String corpsecret = cropWeixinConfig.getCorpsecret();
            log.info("微信企业登录corpid:{}",corpid);
            log.info("微信企业登录corpsecret:{}",corpsecret);
            Map<String,String> param = new HashMap<>();
            param.put("corpid",corpid);
            param.put("corpsecret",corpsecret);
            JSONObject jsonObject = HttpUtils.sendGet(WeiXinUrlConstants.GET_TOKEN, param, null);
            log.info("微信企业登录token返回:{}",jsonObject.toString());
            if(jsonObject.getInteger("errcode") == 0 && "ok".equals(jsonObject.getString("errmsg"))){
                //设置token缓存
                Integer expireTime = jsonObject.getInteger("expires_in") == 0?7200:jsonObject.getInteger("expires_in");
                access_token = jsonObject.getString("access_token");
                redisCache.setCacheObject(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN,access_token,expireTime, TimeUnit.SECONDS);
            } else {
                throw new ServiceException("企业微信登录验证获取失败，请检查配置！");
            }
        }
        Map<String,String> param2 = new HashMap<>();
        param2.put("access_token",access_token);
        param2.put("code",code);
        JSONObject jsonObject2 = HttpUtils.sendGet(WeiXinUrlConstants.GET_USERINFO, param2, null);
        log.info("获取用户企业微信用户Id：{}",jsonObject2);
        if(jsonObject2!=null&&jsonObject2.getInteger("errcode") == 0&& jsonObject2.getString("userid") ==null && jsonObject2.getString("openid") !=null){
            throw new ServiceException("用户未加入企业");
        } else if(jsonObject2 == null || jsonObject2.getInteger("errcode") != 0) {
            if(jsonObject2!=null){
                log.error("errorCode:{}\nerrorMsg:{}",jsonObject2.getInteger("errcode"),jsonObject2.getString("errmsg"));
            }
            throw new ServiceException("获取用户信息错误");
        }
//        JSONObject jsonObject2 = JSONObject.parseObject("{\n" +
//                "   \"errcode\": 0,\n" +
//                "   \"errmsg\": \"ok\",\n" +
//                "   \"userid\":\"8564564654545456\",\n" +
//                "   \"user_ticket\": \"15456464554\"\n" +
//                "}");
        // 企业微信用户Id
        String userId = jsonObject2.getString("userid");
        // 获取用户票据访问敏感信息
        String userTicket = jsonObject2.getString("user_ticket");
        log.info("用户票据信息:{}",userTicket);

        //查询用户id是否存在用户
        SysUser weixnUser = userService.selectUserByCropWeixnUserId(userId);

        if(weixnUser==null){
            // 创建默认新用户并关联微信UserId
            JSONObject param3 = new JSONObject();
            param3.put("user_ticket",userTicket);
            Map<String,String> param4 = new HashMap<>();
            param4.put("access_token",access_token);
            JSONObject jsonObject3 = HttpUtils.sendPost(WeiXinUrlConstants.GET_USERINFO_DETAIL,param3 ,param4, null);
            log.info("获取用户企业微信详细信息：{}",jsonObject3);
            if(jsonObject3 == null || jsonObject3.getInteger("errcode") != 0) {
                if(jsonObject3!=null){
                    log.error("errorCode:{}\nerrorMsg:{}",jsonObject3.getInteger("errcode"),jsonObject3.getString("errmsg"));
                }
                throw new ServiceException("获取用户详细信息错误");
            }

//           JSONObject jsonObject3 = JSONObject.parseObject("{\n" +
//                   "   \"errcode\": 0,\n" +
//                   "   \"errmsg\": \"ok\",\n" +
//                   "   \"userid\":\"8564564654545456\",\n" +
//                   "   \"gender\":\"1\",\n" +
//                   "   \"avatar\":\"https://q8.itc.cn/q_70/images03/20240613/a700e793557543dc9e8a4a495172421c.jpeg\",\n" +
//                   "   \"qr_code\":\"\",\n" +
//                   "   \"mobile\": \"15771013096\",\n" +
//                   "   \"email\": \"huangboran123@gmali.com\",\n" +
//                   "   \"biz_mail\":\"huangboran123@gmali.com\",\n" +
//                   "   \"address\": \"湖北省武汉市江岸区石牌岭\"\n" +
//                   "}");
            userService.addOrBindingCropWeiXinUserByPhone(jsonObject3);
            weixnUser = userService.selectUserByCropWeixnUserId(userId);
        }

        //获取成员信息
        Map<String,String> param4 = new HashMap<>();
        param4.put("access_token",access_token);
        param4.put("userid",userId);
        JSONObject jsonObject4 = HttpUtils.sendGet(WeiXinUrlConstants.GET_CROP_MEMBER_DETAIL, param4, null);
        log.info("企业微信成员信息:{}",jsonObject4);

        // 修改autu2登录状态为已扫码
        LoginBody cacheBody = new LoginBody();
        cacheBody.setState(state);
        cacheBody.setQrcodeState(1);
        cacheBody.setCropWeiXinCode(code);
        cacheBody.setUserId(userId);
        redisCache.setCacheObject(state,cacheBody,60,TimeUnit.SECONDS);
        return AjaxResult.success(weixnUser).put("member",jsonObject4);
    }

    /**
     * 获取企业微信敏感信息（绑定用）
     * @param loginBody 用户授权获取的code
     * @return
     */
    public AjaxResult getCropWechatPrivateUserInfoForBinding(LoginBody loginBody) {
        String code = loginBody.getCode();
        String state = loginBody.getState();
        log.info("微信企业登录code:{}",code);
        log.info("微信企业登录state:{}",state);
        // 判断当前token是否存在
        long remainExpireTime = redisCache.getExpire(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN);
        log.info("企业微信token过期剩余时间:{}",remainExpireTime);
        String access_token = redisCache.getCacheObject(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN);
        if(access_token==null||access_token.isEmpty()||remainExpireTime<=0){
            //获取微信access_token
            String corpid = cropWeixinConfig.getCorpid();
            String corpsecret = cropWeixinConfig.getCorpsecret();
            log.info("微信企业登录corpid:{}",corpid);
            log.info("微信企业登录corpsecret:{}",corpsecret);
            Map<String,String> param = new HashMap<>();
            param.put("corpid",corpid);
            param.put("corpsecret",corpsecret);
            JSONObject jsonObject = HttpUtils.sendGet(WeiXinUrlConstants.GET_TOKEN, param, null);
            log.info("微信企业登录token返回:{}",jsonObject.toString());
            if(jsonObject.getInteger("errcode") == 0 && "ok".equals(jsonObject.getString("errmsg"))){
                //设置token缓存
                Integer expireTime = jsonObject.getInteger("expires_in") == 0?7200:jsonObject.getInteger("expires_in");
                access_token = jsonObject.getString("access_token");
                redisCache.setCacheObject(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN,access_token,expireTime, TimeUnit.SECONDS);
            } else {
                throw new ServiceException("企业微信登录验证获取失败，请检查配置！");
            }
        }
        Map<String,String> param2 = new HashMap<>();
        param2.put("access_token",access_token);
        param2.put("code",code);
        JSONObject jsonObject2 = HttpUtils.sendGet(WeiXinUrlConstants.GET_USERINFO, param2, null);
        log.info("获取用户企业微信用户Id：{}",jsonObject2);
        if(jsonObject2!=null&&jsonObject2.getInteger("errcode") == 0&& jsonObject2.getString("userid") ==null && jsonObject2.getString("openid") !=null){
            throw new ServiceException("用户未加入企业");
        } else if(jsonObject2 == null || jsonObject2.getInteger("errcode") != 0) {
            if(jsonObject2!=null){
                log.error("errorCode:{}\nerrorMsg:{}",jsonObject2.getInteger("errcode"),jsonObject2.getString("errmsg"));
            }
            throw new ServiceException("获取用户信息错误");
        }
        // 企业微信用户Id
        String userId = jsonObject2.getString("userid");
        // 获取用户票据访问敏感信息
        String userTicket = jsonObject2.getString("user_ticket");
        log.info("用户票据信息:{}",userTicket);

        //查询用户id是否存在用户
        SysUser weixnUser = userService.selectUserByCropWeixnUserId(userId);
        JSONObject jsonObject3 = null;
        if(weixnUser==null){
            // 创建默认新用户并关联微信UserId
            JSONObject param3 = new JSONObject();
            param3.put("user_ticket",userTicket);
            Map<String,String> param4 = new HashMap<>();
            param4.put("access_token",access_token);
            jsonObject3 = HttpUtils.sendPost(WeiXinUrlConstants.GET_USERINFO_DETAIL,param3 ,param4, null);
            log.info("获取用户企业微信详细信息：{}",jsonObject3);
            if(jsonObject3 == null || jsonObject3.getInteger("errcode") != 0) {
                if(jsonObject3!=null){
                    log.error("errorCode:{}\nerrorMsg:{}",jsonObject3.getInteger("errcode"),jsonObject3.getString("errmsg"));
                }
                throw new ServiceException("获取用户详细信息错误");
            }
        } else {
            throw new ServiceException("该用户已绑定，请先解除绑定");
        }

        //获取成员信息
        Map<String,String> param4 = new HashMap<>();
        param4.put("access_token",access_token);
        param4.put("userid",userId);
        JSONObject jsonObject4 = HttpUtils.sendGet(WeiXinUrlConstants.GET_CROP_MEMBER_DETAIL, param4, null);
        log.info("企业微信成员信息:{}",jsonObject4);

        // 修改autu2登录状态为已扫码
        LoginBody cacheBody = new LoginBody();
        cacheBody.setState(state);
        cacheBody.setQrcodeState(1);
        cacheBody.setUserId(userId);
        redisCache.setCacheObject(state,cacheBody,60,TimeUnit.SECONDS);
        return AjaxResult.success(jsonObject3).put("member",jsonObject4);
    }


    /**
     * 当前操作用户执行执行绑定操作
     * @param loginBody userId 为crop_user_id state为绑定唯一状态
     * @return
     */
    public AjaxResult cropWechatBinding(LoginBody loginBody) {
        Long sysUserId = SecurityUtils.getUserId();
        SysUser update = new SysUser();
        update.setUserId(sysUserId);
        update.setCropUserId(loginBody.getUserId());
        userService.bindCropWechat(update);
        LoginBody body = redisCache.getCacheObject(loginBody.getState());
        body.setQrcodeState(4);
        //登录成功,设置30秒后删除
        redisCache.setCacheObject(loginBody.getState(),body,30,TimeUnit.SECONDS);
        return AjaxResult.success("绑定成功");
    }

    /**
     * 解除微信绑定
     * @return
     */
    public AjaxResult unbindCropWechat() {
        userService.unbindCropWechat(SecurityUtils.getUserId());
        return AjaxResult.success("解除微信绑定成功");
    }

    /**
     * 获取企业微信审批页静默OAuth2跳转链接（scope=snsapi_base，无授权弹窗）
     * @param id 审批记录ID
     * @return 含 url 字段的 AjaxResult
     */
    public AjaxResult getApprovalOAuthUrl(String id) {
        return getApprovalOAuthUrl(id, false);
    }

    public AjaxResult getOriginalApprovalOAuthUrl(String id) {
        if (id == null || !id.matches("[a-fA-F0-9]{32}")) throw new ServiceException("原始记录校核编号无效");
        return getApprovalOAuthUrl(id, true);
    }

    private AjaxResult getApprovalOAuthUrl(String id, boolean originalRecord) {
        try {
            String redirectUri = java.net.URLEncoder.encode(
                "https://kcy.gdadri.com:8090/wxwork/" + (originalRecord ? "original-approval" : "approval") + "?id=" + id, "UTF-8");
            String url = "https://open.weixin.qq.com/connect/oauth2/authorize"
                + "?appid=" + cropWeixinConfig.getCorpid()
                + "&redirect_uri=" + redirectUri
                + "&response_type=code&scope=snsapi_base"
                + "&agentid=" + cropWeixinConfig.getAgentid()
                + "&state=approval#wechat_redirect";
            return AjaxResult.success().put("url", url);
        } catch (java.io.UnsupportedEncodingException e) {
            throw new ServiceException("URL编码失败");
        }
    }

    /**
     * 企业微信审批页静默OAuth2登录（scope=snsapi_base，code换token）
     * @param code 微信回调code
     * @return JWT token
     */
    public String approvalLogin(String code) {
        log.info("审批页静默登录 code:{}", code);
        long remainExpireTime = redisCache.getExpire(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN);
        String access_token = redisCache.getCacheObject(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN);
        if (access_token == null || access_token.isEmpty() || remainExpireTime <= 0) {
            Map<String, String> param = new HashMap<>();
            param.put("corpid", cropWeixinConfig.getCorpid());
            param.put("corpsecret", cropWeixinConfig.getCorpsecret());
            JSONObject tokenResp = HttpUtils.sendGet(WeiXinUrlConstants.GET_TOKEN, param, null);
            if (tokenResp != null && tokenResp.getInteger("errcode") == 0 && "ok".equals(tokenResp.getString("errmsg"))) {
                Integer expireIn = tokenResp.getInteger("expires_in") == 0 ? 7200 : tokenResp.getInteger("expires_in");
                access_token = tokenResp.getString("access_token");
                redisCache.setCacheObject(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN, access_token, expireIn, TimeUnit.SECONDS);
            } else {
                throw new ServiceException("企业微信登录验证获取失败，请检查配置！");
            }
        }
        Map<String, String> param2 = new HashMap<>();
        param2.put("access_token", access_token);
        param2.put("code", code);
        JSONObject userInfoResp = HttpUtils.sendGet(WeiXinUrlConstants.GET_USERINFO, param2, null);
        log.info("审批页静默登录获取userId:{}", userInfoResp);
        if (userInfoResp == null || userInfoResp.getInteger("errcode") != 0) {
            throw new ServiceException("微信授权失败，无法获取用户信息");
        }
        String cropUserId = userInfoResp.getString("userid");
        if (StringUtils.isEmpty(cropUserId)) {
            throw new ServiceException("微信授权失败，用户未加入企业");
        }
        SysUser weixnUser = userService.selectUserByCropWeixnUserId(cropUserId);
        if (weixnUser == null) {
            throw new ServiceException("企业微信用户未注册或未关联系统账号");
        }
        Authentication authentication;
        try {
            CropWeiXinAuthenticationToken authToken = new CropWeiXinAuthenticationToken(cropUserId, "");
            AuthenticationContextHolder.setContext(authToken);
            authentication = authenticationManager.authenticate(authToken);
        } catch (BadCredentialsException e) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(weixnUser.getPhonenumber(), Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        } catch (Exception e) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(weixnUser.getPhonenumber(), Constants.LOGIN_FAIL, e.getMessage()));
            throw new ServiceException(e.getMessage());
        } finally {
            AuthenticationContextHolder.clearContext();
        }
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        recordLoginInfo(loginUser.getUserId());
        log.info("用户:{} 审批页静默登录成功", loginUser.getUsername());
        return tokenService.createToken(loginUser);
    }
}
