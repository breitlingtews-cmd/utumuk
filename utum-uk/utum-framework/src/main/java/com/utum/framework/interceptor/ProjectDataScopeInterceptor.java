package com.utum.framework.interceptor;

import com.alibaba.fastjson2.JSON;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.annotation.RepeatSubmit;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.ServletUtils;
import com.utum.framework.mapper.ProjectDataScopeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

/**
 * 防止重复提交拦截器
 *
 * @author utum
 */
@Component
@RequiredArgsConstructor
@Slf4j
public  class ProjectDataScopeInterceptor implements HandlerInterceptor
{

    private final ProjectDataScopeMapper projectDataScopeMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception
    {
        if (handler instanceof HandlerMethod)
        {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Method method = handlerMethod.getMethod();
            ProjectDataWriteAuthScope annotation = method.getAnnotation(ProjectDataWriteAuthScope.class);
            if (annotation != null)
            {
                long userId = SecurityUtils.getUserId();
                // 管理员直接通过
                if(SecurityUtils.isAdmin(userId)){
                    return true;
                }
                boolean hasOpt = true;
                //1.获取项目ID请求头：Projectid
                String projectId =  request.getHeader("Projectid");
                //2.获取登录用户Id

                if(projectId==null||"".equals(projectId)){
                    hasOpt = false;
                }
                int count = projectDataScopeMapper.projectHasMember(projectId, userId);
                hasOpt = (count > 0);
                if(!hasOpt)
                {
                    log.info("用户无项目权限");
                    AjaxResult ajaxResult = AjaxResult.error("无操作权限");
                    ServletUtils.renderString(response, JSON.toJSONString(ajaxResult));
                    return false;
                } else {
                    return true;
                }
            }
            return true;
        }
        else
        {
            return true;
        }
    }

}
