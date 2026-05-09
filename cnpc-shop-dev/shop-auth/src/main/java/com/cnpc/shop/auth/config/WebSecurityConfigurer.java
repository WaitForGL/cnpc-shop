package com.cnpc.shop.auth.config;

import com.cnpc.shop.common.security.controlplatform.ControlPlatformSecurityConfigurer;
import com.cnpc.shop.common.security.handler.*;
import com.cnpc.shop.common.security.mobile.MobileSecurityConfigurer;
import com.cnpc.shop.common.security.qrcode.QrCodeSecurityConfigurer;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

/**
 * @author shop
 * @date 2018/6/22 认证相关配置
 */
@Primary
@Order(90)
@Configuration
public class WebSecurityConfigurer extends WebSecurityConfigurerAdapter {

    @Override
    @SneakyThrows
    protected void configure(HttpSecurity http) {
        http.formLogin().loginPage("/token/login").loginProcessingUrl("/token/form")
                .successHandler(tenantSavedRequestAwareAuthenticationSuccessHandler())
                .failureHandler(authenticationFailureHandler()).and().logout()
                .logoutSuccessHandler(logoutSuccessHandler()).deleteCookies("JSESSIONID").invalidateHttpSession(true)
                .and().authorizeRequests().antMatchers("/token/**", "/actuator/**", "/mobile/**").permitAll()
                .anyRequest().authenticated().and().csrf().disable().apply(mobileSecurityConfigurer())
                .and()
                //添加二维码授权配置
                .apply(qrCodeSecurityConfigurer())
                .and()
                .apply(controlPlatformSecurityConfigurer())
        ;
    }

    /**
     * 不拦截静态资源
     *
     * @param web
     */
    @Override
    public void configure(WebSecurity web) {
        web.ignoring().antMatchers("/favicon.ico", "/css/**", "/error");
    }

    @Bean
    @Override
    @SneakyThrows
    public AuthenticationManager authenticationManagerBean() {
        return super.authenticationManagerBean();
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return new FormAuthenticationFailureHandler();
    }

    @Bean
    public LogoutSuccessHandler logoutSuccessHandler() {
        return new SsoLogoutSuccessHandler();
    }

    @Bean
    public AuthenticationSuccessHandler mobileLoginSuccessHandler() {
        return new MobileLoginSuccessHandler();
    }

    /**
     * 注册二维码认证成功处理器
     *
     * @return 二维码认证成功处理器
     */
    @Bean
    public AuthenticationSuccessHandler qrcodeLoginSuccessHandler() {
        return new QrCodeLoginSuccessHandler();
    }

    /**
     * 注册管控平台认证成功处理器
     *
     * @return 管控平台认证成功处理器
     */
    @Bean
    public ControlPlatformLoginSuccessHandler controlPlatformLoginSuccessHandler() {
        return new ControlPlatformLoginSuccessHandler();
    }

    /**
     * 具备租户传递能力
     *
     * @return AuthenticationSuccessHandler
     */
    @Bean
    public AuthenticationSuccessHandler tenantSavedRequestAwareAuthenticationSuccessHandler() {
        return new TenantSavedRequestAwareAuthenticationSuccessHandler();
    }

    @Bean
    public MobileSecurityConfigurer mobileSecurityConfigurer() {
        return new MobileSecurityConfigurer();
    }

    /**
     * 注册二维码认证配置
     *
     * @return 二维码认证配置
     */
    @Bean
    public QrCodeSecurityConfigurer qrCodeSecurityConfigurer() {
        return new QrCodeSecurityConfigurer();
    }

    /**
     * 注册管控平台认证配置
     *
     * @return 管控平台认证配置
     */
    @Bean
    public ControlPlatformSecurityConfigurer controlPlatformSecurityConfigurer() {
        return new ControlPlatformSecurityConfigurer();
    }

    /**
     * https://spring.io/blog/2017/11/01/spring-security-5-0-0-rc1-released#password-storage-updated
     * Encoded password does not look like BCrypt
     *
     * @return PasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

}
