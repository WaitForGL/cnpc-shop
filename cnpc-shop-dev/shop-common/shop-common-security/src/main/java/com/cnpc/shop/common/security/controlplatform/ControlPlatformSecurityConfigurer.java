package com.cnpc.shop.common.security.controlplatform;

import com.cnpc.shop.admin.api.feign.RemoteParamService;
import com.cnpc.shop.common.security.component.ShopCommenceAuthExceptionEntryPoint;
import com.cnpc.shop.common.security.service.ShopUserDetailsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.SecurityConfigurerAdapter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * @author shichaochao
 * ClassName:ControlPlatformSecurityConfigurer.java
 * date:2022-10-27 11:11
 * Description: 管控平台授权配置
 */
@Getter
@Setter
public class ControlPlatformSecurityConfigurer extends SecurityConfigurerAdapter<DefaultSecurityFilterChain, HttpSecurity> {

    /**
     * json解析
     */
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 登录成功处理
     */
    @Autowired
    private AuthenticationSuccessHandler controlPlatformLoginSuccessHandler;

    /**
     * 用户信息服务
     */
    @Autowired
    private ShopUserDetailsService userDetailsService;

    @Autowired
    private RemoteParamService remoteParamService;

    /**
     * 授权配置
     *
     * @param http {@link HttpSecurity}
     */
    @Override
    public void configure(HttpSecurity http) {
        //创建过滤器
        ControlPlatformAuthenticationFilter controlPlatformAuthenticationFilter = new ControlPlatformAuthenticationFilter();
        //设置身份验证管理器
        controlPlatformAuthenticationFilter.setAuthenticationManager(http.getSharedObject(AuthenticationManager.class));
        //登录成功处理
        controlPlatformAuthenticationFilter.setAuthenticationSuccessHandler(controlPlatformLoginSuccessHandler);
        //设置认证端点
        controlPlatformAuthenticationFilter.setAuthenticationEntryPoint(new ShopCommenceAuthExceptionEntryPoint(objectMapper));
        //身份认证逻辑
        ControlPlatformTokenProvider controlPlatformAuthenticationProvider = new ControlPlatformTokenProvider();
        //设置用户服务
        controlPlatformAuthenticationProvider.setUserDetailsService(userDetailsService);
        //设置获取参数服务
        controlPlatformAuthenticationProvider.setRemoteParamService(remoteParamService);
        //添加过滤器
        http.authenticationProvider(controlPlatformAuthenticationProvider)
                .addFilterAfter(controlPlatformAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }
}
