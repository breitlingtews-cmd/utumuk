package com.utum.common.constant;

/**
 * @author : huangboran
 * @date : 2024-11-18-13:35
 * @description : 微信请求URL常量
 **/
public class WeiXinUrlConstants {
    //access_token获取
    public static final String GET_TOKEN = "https://qyapi.weixin.qq.com/cgi-bin/gettoken";
    //用户信息
    public static final String GET_USERINFO = "https://qyapi.weixin.qq.com/cgi-bin/auth/getuserinfo";
    //用户详细信息
    public static final String GET_USERINFO_DETAIL = "https://qyapi.weixin.qq.com/cgi-bin/auth/getuserdetail";
    // 企业成员信息
    public static final String GET_CROP_MEMBER_DETAIL = "https://qyapi.weixin.qq.com/cgi-bin/user/get";
    // 发送应用消息
    public static final String SEND_MESSAGE = "https://qyapi.weixin.qq.com/cgi-bin/message/send";
}
