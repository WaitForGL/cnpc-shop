package com.cnpc.shop.common.security.qrcode;

import com.cnpc.shop.common.security.component.ShopPreAuthenticationChecks;
import com.cnpc.shop.common.security.service.ShopUserDetailsService;
import com.cnpc.shop.common.security.util.ShopSecurityMessageSourceUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsChecker;

/**
 * @author shichaochao
 * ClassName:QrCodeAuthenticationProvider.java
 * date:2022-10-27 15:03
 * Description: 实际认证处理
 */
@Slf4j
public class QrCodeAuthenticationProvider implements AuthenticationProvider {

    /**
     * 消息访问源
     */
    private MessageSourceAccessor messages = ShopSecurityMessageSourceUtil.getAccessor();

    /**
     * 用户信息校验器
     */
    private UserDetailsChecker detailsChecker = new ShopPreAuthenticationChecks();

    /**
     * 用户信息服务
     */
    @Getter
    @Setter
    private ShopUserDetailsService userDetailsService;

    /**
     * 验证逻辑
     *
     * @param authentication 身份验证信息
     * @return 身份验证结果
     * @throws AuthenticationException 验证异常
     */
    @Override
    @SneakyThrows
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        //向下转换
        QrCodeAuthenticationToken qrCodeAuthenticationToken = (QrCodeAuthenticationToken) authentication;
        //获取用户信息
        String principal = qrCodeAuthenticationToken.getPrincipal().toString();
        //获取数据库用户信息
        UserDetails user = userDetailsService.loadUserByUsername(principal);
        //非空校验
        if (user == null) {
            log.debug("Authentication failed: no credentials provided");

            throw new BadCredentialsException(messages
                    .getMessage("AbstractUserDetailsAuthenticationProvider.noopBindAccount", "Noop Bind Account"));
        }
        // 检查账号状态
        detailsChecker.check(user);
        //完善token信息
        QrCodeAuthenticationToken authenticationToken = new QrCodeAuthenticationToken(user,
                user.getAuthorities());
        //设置token详情
        authenticationToken.setDetails(qrCodeAuthenticationToken.getDetails());
        return authenticationToken;
    }

    /**
     * token类型校验
     *
     * @param authentication 身份验证信息
     * @return 通过或不通过
     */
    @Override
    public boolean supports(Class<?> authentication) {
        return QrCodeAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
