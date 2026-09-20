package com.utum.common.core.domain.model;

/**
 * 用户登录对象
 * 
 * @author utum
 */
public class LoginBody
{

    /**
     * 登录方式
     */
    private Integer type;

    /**
     * 手机号
     */
    private String phonenumber;

    /**
     * 用户名
     */
    private String username;

    /**
     * 用户密码
     */
    private String password;

    /**
     * 验证码
     */
    private String code;

    /**
     * 唯一标识
     */
    private String uuid;

    /**
     * 微信Code
     */
    private String cropWeiXinCode;

    /**
     * 企业微信auth2 状态state
     */
    private String state;

    /**
     * 0 已创建 1 已扫码
     */
    private Integer qrcodeState;
    /**
     * 企业微信用户id
     */
    private String userId;

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getPassword()
    {
        return password;
    }

    public void setPassword(String password)
    {
        this.password = password;
    }

    public String getCode()
    {
        return code;
    }

    public void setCode(String code)
    {
        this.code = code;
    }

    public String getUuid()
    {
        return uuid;
    }

    public void setUuid(String uuid)
    {
        this.uuid = uuid;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getPhonenumber() {
        return phonenumber;
    }

    public void setPhonenumber(String phonenumber) {
        this.phonenumber = phonenumber;
    }

    public String getCropWeiXinCode() {
        return cropWeiXinCode;
    }

    public void setCropWeiXinCode(String cropWeiXinCode) {
        this.cropWeiXinCode = cropWeiXinCode;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Integer getQrcodeState() {
        return qrcodeState;
    }

    public void setQrcodeState(Integer qrcodeState) {
        this.qrcodeState = qrcodeState;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
