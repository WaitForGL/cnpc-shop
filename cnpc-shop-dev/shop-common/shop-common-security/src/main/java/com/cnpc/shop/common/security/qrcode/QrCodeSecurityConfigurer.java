package com.cnpc.shop.common.security.qrcode;

import com.cnpc.shop.common.security.component.ShopCommenceAuthExceptionEntryPoint;
import com.cnpc.shop.common.security.handler.QrCodeLoginSuccessHandler;
import com.cnpc.shop.common.security.service.ShopUserDetailsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.SecurityConfigurerAdapter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * @author shichaochao
 * ClassName:QrCodeSecurityConfigurerAdapter.java
 * date:2022-10-27 11:11
 * Description: 二维码授权配置
 */
@Getter
@Setter
public class QrCodeSecurityConfigurer extends SecurityConfigurerAdapter<DefaultSecurityFilterChain, HttpSecurity> {

    /**
     * json解析
     */
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 登录成功处理
     */
    @Autowired
    private QrCodeLoginSuccessHandler qrCodeLoginSuccessHandler;

    /**
     * 用户信息服务
     */
    @Autowired
    private ShopUserDetailsService userDetailsService;

    /**
     * 授权配置
     *
     * @param http {@link HttpSecurity}
     */
    @Override
    public void configure(HttpSecurity http) {
        //创建过滤器
        QrCodeAuthenticationFilter qrCodeAuthenticationFilter = new QrCodeAuthenticationFilter();
        //设置身份验证管理器
        qrCodeAuthenticationFilter.setAuthenticationManager(http.getSharedObject(AuthenticationManager.class));
        //登录成功处理
        qrCodeAuthenticationFilter.setAuthenticationSuccessHandler(qrCodeLoginSuccessHandler);
        //设置认证端点
        qrCodeAuthenticationFilter.setAuthenticationEntryPoint(new ShopCommenceAuthExceptionEntryPoint(objectMapper));
        //身份认证逻辑
        QrCodeAuthenticationProvider qrCodeAuthenticationProvider = new QrCodeAuthenticationProvider();
        //设置用户服务
        qrCodeAuthenticationProvider.setUserDetailsService(userDetailsService);
        //添加过滤器
        http.authenticationProvider(qrCodeAuthenticationProvider)
                .addFilterAfter(qrCodeAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }
}
