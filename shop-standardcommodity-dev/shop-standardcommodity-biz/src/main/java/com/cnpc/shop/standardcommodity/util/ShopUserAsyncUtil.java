package com.cnpc.shop.standardcommodity.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.provider.authentication.OAuth2AuthenticationDetails;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * @author LXT
 */
@Slf4j
public class ShopUserAsyncUtil {
    /**
     * 核心令牌获取方法
     *
     * @param securityContext 上下文请求
     */
    public static String getAccessTokenFromContext(SecurityContext securityContext) {
        if (securityContext.getAuthentication() == null) {
            log.warn("安全上下文缺少认证信息");
            return null;
        }

        Object details = securityContext.getAuthentication().getDetails();

        if (details instanceof OAuth2AuthenticationDetails) {
            return ((OAuth2AuthenticationDetails) details).getTokenValue();
        }

        log.warn("无法从认证详情中提取令牌，详情类型: {}",
                details != null ? details.getClass().getName() : "null");
        return null;
    }

    /**
     * 设置线程认证信息
     * @param securityContext
     * @param accessToken
     */
    public static void setThreadAuth(SecurityContext securityContext, String accessToken) {
        // 将父线程的安全上下文绑定到当前子线程
        SecurityContextHolder.setContext(securityContext);
        // 创建最小化请求属性
        RequestAttributes mockAttributes = createMinimalRequestAttributes(accessToken);
        RequestContextHolder.setRequestAttributes(mockAttributes, true);
    }

    /**
     * 最小化请求属性创建
     *
     * @param accessToken 认证
     */
    public static RequestAttributes createMinimalRequestAttributes(String accessToken) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (accessToken != null) {
            request.addHeader("Authorization", "Bearer " + accessToken);
        }
        return new ServletRequestAttributes(request);
    }
}
