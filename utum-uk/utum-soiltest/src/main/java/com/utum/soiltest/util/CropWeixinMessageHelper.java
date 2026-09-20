package com.utum.soiltest.util;

import com.alibaba.fastjson2.JSONObject;
import com.utum.common.config.CropWeixinConfig;
import com.utum.common.constant.CacheConstants;
import com.utum.common.constant.WeiXinUrlConstants;
import com.utum.common.core.redis.RedisCache;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.http.HttpUtils;
import com.utum.system.mapper.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 企业微信消息推送工具
 * 用于审批流程各节点向待操作人推送 textcard 卡片消息
 */
@Component
public class CropWeixinMessageHelper {

    private static final Logger log = LoggerFactory.getLogger(CropWeixinMessageHelper.class);

    /** 企业微信审批专用落地页基础URL */
    private static final String APP_BASE_URL = "https://kcy.gdadri.com:8090/wxwork/approval";

    @Autowired
    private CropWeixinConfig cropWeixinConfig;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 向指定角色的所有已绑定企业微信的用户推送审批消息
     *
     * @param roleKeys   角色键列表，如 ["tester","verification","checker"]
     * @param title      消息卡片标题
     * @param desc       消息卡片描述
     * @param approvalId 审批记录ID，用于消息卡片跳转
     */
    public void sendToRoles(List<String> roleKeys, String title, String desc, String approvalId) {
        List<String> cropUserIds = collectCropUserIdsByRoles(roleKeys);

        if (cropUserIds.isEmpty()) {
            log.info("消息推送：角色 {} 下无已绑定企业微信的用户，跳过推送", roleKeys);
            return;
        }

        sendMessage(cropUserIds, title, desc, approvalId);
    }

    /**
     * 向指定角色推送审批消息，并排除指定系统用户。
     */
    public void sendToRolesExcludeUsers(List<String> roleKeys, List<Long> excludeUserIds,
                                        String title, String desc, String approvalId) {
        List<String> cropUserIds = collectCropUserIdsByRoles(roleKeys);
        if (cropUserIds.isEmpty()) {
            log.info("消息推送：角色 {} 下无已绑定企业微信的用户，跳过推送", roleKeys);
            return;
        }

        Set<String> excludeCropUserIds = resolveCropUserIds(excludeUserIds);
        if (!excludeCropUserIds.isEmpty()) {
            cropUserIds.removeIf(excludeCropUserIds::contains);
        }

        if (cropUserIds.isEmpty()) {
            log.info("消息推送：角色 {} 排除用户 {} 后无接收人，跳过推送", roleKeys, excludeUserIds);
            return;
        }

        sendMessage(cropUserIds, title, desc, approvalId);
    }

    /**
     * 向指定系统用户推送消息（通过 userId 查找绑定的 cropUserId）
     *
     * @param userId     系统用户ID
     * @param title      消息卡片标题
     * @param desc       消息卡片描述
     * @param approvalId 审批记录ID，用于消息卡片跳转
     */
    public void sendToUser(Long userId, String title, String desc, String approvalId) {
        if (userId == null) return;
        com.utum.common.core.domain.entity.SysUser user = sysUserMapper.selectUserById(userId);
        if (user == null || user.getCropUserId() == null || user.getCropUserId().isEmpty()) {
            log.info("消息推送：用户{}未绑定企业微信，跳过推送", userId);
            return;
        }
        sendMessage(java.util.Collections.singletonList(user.getCropUserId()), title, desc, approvalId);
    }

    /** 向指定系统用户推送可跳转到任意业务页面的消息。 */
    public void sendToUserWithUrl(Long userId, String title, String desc, String url) {
        if (userId == null) return;
        com.utum.common.core.domain.entity.SysUser user = sysUserMapper.selectUserById(userId);
        if (user == null || user.getCropUserId() == null || user.getCropUserId().isEmpty()) {
            log.info("消息推送：用户{}未绑定企业微信，跳过推送", userId);
            return;
        }
        sendMessageWithUrl(java.util.Collections.singletonList(user.getCropUserId()), title, desc, url);
    }

    /** 向指定系统用户推送普通文本消息，仅做业务提醒，不承载办理入口。 */
    public void sendTextToUser(Long userId, String content) {
        if (userId == null) return;
        com.utum.common.core.domain.entity.SysUser user = sysUserMapper.selectUserById(userId);
        if (user == null || user.getCropUserId() == null || user.getCropUserId().isEmpty()) {
            log.info("消息推送：用户{}未绑定企业微信，跳过推送", userId);
            return;
        }
        sendTextMessage(java.util.Collections.singletonList(user.getCropUserId()), content);
    }

    /** 向指定系统用户推送无跳转链接的 Markdown 结构化消息。 */
    public void sendMarkdownToUser(Long userId, String content) {
        if (userId == null) return;
        com.utum.common.core.domain.entity.SysUser user = sysUserMapper.selectUserById(userId);
        if (user == null || user.getCropUserId() == null || user.getCropUserId().isEmpty()) {
            log.info("消息推送：用户{}未绑定企业微信，跳过推送", userId);
            return;
        }
        sendMarkdownMessage(java.util.Collections.singletonList(user.getCropUserId()), content);
    }

    /**
     * 向指定 cropUserId 列表推送审批消息
     *
     * @param cropUserIds 企业微信用户 ID 列表
     * @param title       消息卡片标题
     * @param desc        消息卡片描述
     * @param approvalId  审批记录ID，用于消息卡片跳转
     */
    public void sendMessage(List<String> cropUserIds, String title, String desc, String approvalId) {
        if (cropUserIds == null || cropUserIds.isEmpty()) return;

        String cardUrl = (approvalId != null && !approvalId.isEmpty())
            ? APP_BASE_URL + "?id=" + approvalId
            : APP_BASE_URL;

        sendMessageWithUrl(cropUserIds, title, desc, cardUrl);
    }

    /** 独立校核记录需要保存失败原因，不能将未绑定或发送失败当作已通知。 */
    public void sendRequiredNotice(Long userId, String title, String desc, String url) {
        if (userId == null) {
            throw new com.utum.common.exception.ServiceException("企业微信通知接收人不能为空");
        }
        com.utum.common.core.domain.entity.SysUser user = sysUserMapper.selectUserById(userId);
        if (user == null || !"0".equals(user.getStatus()) || !"0".equals(user.getDelFlag())) {
            throw new com.utum.common.exception.ServiceException("企业微信通知接收人不存在或已停用");
        }
        if (StringUtils.isBlank(user.getCropUserId())) {
            throw new com.utum.common.exception.ServiceException("接收人未绑定企业微信，APP待办仍可正常办理");
        }
        if (!sendMessageWithUrl(java.util.Collections.singletonList(user.getCropUserId().trim()), title, desc, url, true)) {
            throw new com.utum.common.exception.ServiceException("企业微信发送失败，可在校核详情中重新通知");
        }
    }

    private boolean sendMessageWithUrl(List<String> cropUserIds, String title, String desc, String cardUrl) {
        return sendMessageWithUrl(cropUserIds, title, desc, cardUrl, false);
    }

    private boolean sendMessageWithUrl(List<String> cropUserIds, String title, String desc, String cardUrl,
                                       boolean requireAllRecipients) {
        if (cropUserIds == null || cropUserIds.isEmpty()) return false;

        String accessToken = getAccessToken();
        if (accessToken == null) {
            log.error("企业微信消息推送失败：无法获取 access_token");
            return false;
        }

        JSONObject textCard = new JSONObject();
        textCard.put("title", title);
        textCard.put("description", desc);
        textCard.put("url", cardUrl);
        textCard.put("btntxt", "前往处理");

        JSONObject body = new JSONObject();
        body.put("touser", String.join("|", cropUserIds));
        body.put("msgtype", "textcard");
        body.put("agentid", Integer.parseInt(cropWeixinConfig.getAgentid()));
        body.put("textcard", textCard);

        Map<String, String> params = new HashMap<>();
        params.put("access_token", accessToken);

        try {
            JSONObject result = HttpUtils.sendPost(WeiXinUrlConstants.SEND_MESSAGE, body, params, null);
            if (result != null && Integer.valueOf(0).equals(result.getInteger("errcode"))) {
                // 企业微信可能返回成功状态，同时列出未送达的接收人。
                if (requireAllRecipients && (StringUtils.isNotBlank(result.getString("invaliduser"))
                        || StringUtils.isNotBlank(result.getString("invalidparty"))
                        || StringUtils.isNotBlank(result.getString("invalidtag"))
                        || StringUtils.isNotBlank(result.getString("unlicenseduser")))) {
                    log.error("企业微信消息存在未送达接收人，接收人: {}，响应: {}", cropUserIds, result);
                    return false;
                }
                log.info("企业微信消息推送成功，接收人: {}", cropUserIds);
                return true;
            } else {
                log.error("企业微信消息推送失败，响应: {}", result);
            }
        } catch (Exception e) {
            log.error("企业微信消息推送异常", e);
        }
        return false;
    }

    private void sendTextMessage(List<String> cropUserIds, String content) {
        if (cropUserIds == null || cropUserIds.isEmpty() || content == null || content.isEmpty()) return;

        String accessToken = getAccessToken();
        if (accessToken == null) {
            log.error("企业微信文本消息推送失败：无法获取 access_token");
            return;
        }

        JSONObject text = new JSONObject();
        text.put("content", content);

        JSONObject body = new JSONObject();
        body.put("touser", String.join("|", cropUserIds));
        body.put("msgtype", "text");
        body.put("agentid", Integer.parseInt(cropWeixinConfig.getAgentid()));
        body.put("text", text);

        Map<String, String> params = new HashMap<>();
        params.put("access_token", accessToken);

        try {
            JSONObject result = HttpUtils.sendPost(WeiXinUrlConstants.SEND_MESSAGE, body, params, null);
            if (result != null && result.getInteger("errcode") == 0) {
                log.info("企业微信文本消息推送成功，接收人: {}", cropUserIds);
            } else {
                log.error("企业微信文本消息推送失败，响应: {}", result);
            }
        } catch (Exception e) {
            log.error("企业微信文本消息推送异常", e);
        }
    }

    private void sendMarkdownMessage(List<String> cropUserIds, String content) {
        if (cropUserIds == null || cropUserIds.isEmpty() || content == null || content.isEmpty()) return;

        String accessToken = getAccessToken();
        if (accessToken == null) {
            log.error("企业微信结构化消息推送失败：无法获取 access_token");
            return;
        }

        JSONObject markdown = new JSONObject();
        markdown.put("content", content);

        JSONObject body = new JSONObject();
        body.put("touser", String.join("|", cropUserIds));
        body.put("msgtype", "markdown");
        body.put("agentid", Integer.parseInt(cropWeixinConfig.getAgentid()));
        body.put("markdown", markdown);

        Map<String, String> params = new HashMap<>();
        params.put("access_token", accessToken);

        try {
            JSONObject result = HttpUtils.sendPost(WeiXinUrlConstants.SEND_MESSAGE, body, params, null);
            if (result != null && result.getInteger("errcode") == 0) {
                log.info("企业微信结构化消息推送成功，接收人: {}", cropUserIds);
            } else {
                log.error("企业微信结构化消息推送失败，响应: {}", result);
            }
        } catch (Exception e) {
            log.error("企业微信结构化消息推送异常", e);
        }
    }

    private List<String> collectCropUserIdsByRoles(List<String> roleKeys) {
        if (roleKeys == null || roleKeys.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return roleKeys.stream()
            .flatMap(role -> sysUserMapper.selectCropUserIdsByRoleKey(role).stream())
            .distinct()
            .collect(Collectors.toList());
    }

    private Set<String> resolveCropUserIds(List<Long> userIds) {
        Set<String> cropUserIds = new HashSet<>();
        if (userIds == null || userIds.isEmpty()) {
            return cropUserIds;
        }
        for (Long userId : userIds) {
            if (userId == null) {
                continue;
            }
            com.utum.common.core.domain.entity.SysUser user = sysUserMapper.selectUserById(userId);
            if (user != null && user.getCropUserId() != null && !user.getCropUserId().isEmpty()) {
                cropUserIds.add(user.getCropUserId());
            }
        }
        return cropUserIds;
    }

    /**
     * 获取 access_token，优先从 Redis 缓存读取
     */
    private String getAccessToken() {
        long remaining = redisCache.getExpire(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN);
        String token = redisCache.getCacheObject(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN);
        if (token != null && !token.isEmpty() && remaining > 0) {
            return token;
        }
        try {
            Map<String, String> param = new HashMap<>();
            param.put("corpid", cropWeixinConfig.getCorpid());
            param.put("corpsecret", cropWeixinConfig.getCorpsecret());
            JSONObject resp = HttpUtils.sendGet(WeiXinUrlConstants.GET_TOKEN, param, null);
            if (resp != null && resp.getInteger("errcode") == 0) {
                token = resp.getString("access_token");
                int expireIn = resp.getInteger("expires_in") == 0 ? 7200 : resp.getInteger("expires_in");
                redisCache.setCacheObject(CacheConstants.CROP_WEIXIN_ACCESS_TOKEN, token, expireIn, TimeUnit.SECONDS);
                return token;
            }
        } catch (Exception e) {
            log.error("获取企业微信 access_token 失败", e);
        }
        return null;
    }
}
