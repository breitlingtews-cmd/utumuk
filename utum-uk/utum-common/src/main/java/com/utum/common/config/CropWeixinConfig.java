package com.utum.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author : huangboran
 * @date : 2024-11-18-11:44
 * @description : 企业微信登录配置
 **/
@Component
@ConfigurationProperties(prefix = "cropweixin")
public class CropWeixinConfig {
    private String corpid;
    private String corpsecret;
    private String agentid;

    public String getCorpid() {
        return corpid;
    }

    public void setCorpid(String corpid) {
        this.corpid = corpid;
    }

    public String getCorpsecret() {
        return corpsecret;
    }

    public void setCorpsecret(String corpsecret) {
        this.corpsecret = corpsecret;
    }

    public String getAgentid() {
        return agentid;
    }

    public void setAgentid(String agentid) {
        this.agentid = agentid;
    }
}
