package com.utum.web.controller.common;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.entity.SysUser;
import com.utum.common.core.redis.RedisCache;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.sms.SendSms;
import com.utum.system.service.ISysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * @创建时间 : 2023/10/19
 * @作者 : huangboran
 * @类描述 : 短信服务
 **/
@RestController
public class SMSController {
    private static final Logger log = LoggerFactory.getLogger(SMSController.class);
    @Autowired
    private RedisCache redisCache;
    @Autowired
    private ISysUserService userService;


    @GetMapping("/getSmsVcode")
    public AjaxResult getSmsVcode(String phonenumber, Integer type)
    {
        try
        {   AjaxResult rs;
            //注册
            if(type!=null&&type ==1){
                SysUser byPhone = userService.selectUserByPhone(phonenumber);
                if (byPhone != null) {
                    throw new ServiceException("号码已注册");
//                    return AjaxResult.error("号码已注册");
                }
            }
            if(type!=null&&type ==2){
                SysUser byPhone = userService.selectUserByPhone(phonenumber);
                if (byPhone == null) {
                    throw new ServiceException("号码未注册");
//                    return AjaxResult.error("号码未注册");
                }
            }
            int emailServiceCode = (int) ((Math.random() * 9 + 1) * 100000);
            String temptMailCode = String.valueOf(emailServiceCode);
            //创建加密数组
            char[] C = new char[]{'D', 'e', 'C', 'A', '#', 'b', 'J', 'I', 'z', 'M'};
            // 创建返回字符串
            StringBuffer emailCode = new StringBuffer();
            //验证码变数组
            char[] chars = temptMailCode.toCharArray();
            //加密
            for (char a : chars) {
                int index = Integer.valueOf(a + "");
                emailCode.append(C[index]);
            }
            String send = SendSms.send(phonenumber, temptMailCode);
            JSONObject object = JSON.parseObject(send);
            String code = object.getString("code");
            if (code.equals("000000")) {
                log.info(phonenumber + " 请求验证码");
                log.info(" 验证码：{}",temptMailCode);
               // redisTemplate.opsForValue().set(phone, temptMailCode, 60 * 5, TimeUnit.SECONDS);
                redisCache.setCacheObject(phonenumber, temptMailCode, 60 * 5, TimeUnit.SECONDS);
                rs = AjaxResult.success("发送成功");
            } else {
                throw new ServiceException("失败！重试！");
            }
            return rs;

        }
        catch (Exception e)
        {
            log.error("验证码发送失败", e);
            throw new ServiceException("验证码发送失败");

        }
    }
}
