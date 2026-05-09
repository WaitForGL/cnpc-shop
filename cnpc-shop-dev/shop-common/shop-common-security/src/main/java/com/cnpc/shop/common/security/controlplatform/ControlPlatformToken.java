package com.cnpc.shop.common.security.controlplatform;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.SneakyThrows;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.SpringSecurityCoreVersion;

import java.util.Collection;

/**
 * @author shichaochao
 * ClassName:ControlPlatformToken.java
 * date:2022-11-8 11:18
 * Description: 管控平台令牌
 */
public class ControlPlatformToken extends AbstractAuthenticationToken {
    /**
     * 序列化
     */
    private static final long serialVersionUID = SpringSecurityCoreVersion.SERIAL_VERSION_UID;

    /**
     * 认证前存储用户名,认证后存储用户信息
     */
    private final Object principal;

    /**
     * 使用用户名构造方法
     *
     * @param clientToken 用户名
     */
    public ControlPlatformToken(String clientToken) {
        //权限信息置空
        super(null);
        //设置移动获取的用户单点登录信息加密字符串
        this.principal = clientToken;
        //默认认证未通过
        setAuthenticated(false);
    }

    /**
     * 使用用户信息及授权信息构造器
     *
     * @param principal   用户信息
     * @param authorities 权限信息
     */
    @JsonCreator
    public ControlPlatformToken(@JsonProperty("principal") Object principal,
                                @JsonProperty("authorities") Collection<? extends GrantedAuthority> authorities) {
        //设置权限信息
        super(authorities);
        //设置用户信息
        this.principal = principal;
        //设置认证通过
        super.setAuthenticated(true);
    }

    /**
     * 此函数为 token获取密码信息
     *
     * @return 安全考虑不返回密码信息
     */
    @Override
    public Object getCredentials() {
        return null;
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @Override
    public Object getPrincipal() {
        return this.principal;
    }

    /**
     * 设置是否已认证
     *
     * @param isAuthenticated 是否已认证
     */
    @Override
    @SneakyThrows
    public void setAuthenticated(boolean isAuthenticated) {
        if (isAuthenticated) {
            throw new IllegalArgumentException(
                    "Cannot set this token to trusted - use constructor which takes a GrantedAuthority list instead");
        }

        super.setAuthenticated(false);
    }

    /**
     * 擦除凭证
     */
    @Override
    public void eraseCredentials() {
        super.eraseCredentials();
    }
}
