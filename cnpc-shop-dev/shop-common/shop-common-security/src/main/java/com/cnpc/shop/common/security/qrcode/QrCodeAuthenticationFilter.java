package com.cnpc.shop.common.security.qrcode;

import cn.hutool.core.util.StrUtil;
import com.cnpc.shop.admin.api.constant.QrConstant;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

/**
 * @author shichaochao
 * ClassName:QrCodeAuthenticationFilter.java
 * date:2022-10-27 14:37
 * Description: 二维码授权过滤器
 */
public class QrCodeAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

    /**
     * 仅限post请求
     */
    @Getter
    @Setter
    private boolean postOnly = true;

    /**
     * 授权入口端点
     */
    @Getter
    @Setter
    private AuthenticationEntryPoint authenticationEntryPoint;

    /**
     * 无参构造器
     */
    protected QrCodeAuthenticationFilter() {
        //过滤二维码请求
        super(new AntPathRequestMatcher(SecurityConstants.QR_CODE_TOKEN_URL, "POST"));
    }

    /**
     * 身份认证
     *
     * @param request  请求
     * @param response 响应
     * @return 授权
     * @throws AuthenticationException 授权异常
     * @throws IOException             io流异常
     * @throws ServletException        servlet异常
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException, IOException, ServletException {
        //限制POST请求
        if (postOnly && !request.getMethod().equals(HttpMethod.POST.name())) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        }
        //获取登录用户名
        String username = request.getParameter(QrConstant.QR_BINDING_USERNAME_KEY);
        //非空校验
        if (Objects.isNull(username)) {
            //null转换空串
            username = StrUtil.EMPTY;
        }
        //去除前后空白
        username = StrUtil.trim(username);
        //构建token
        QrCodeAuthenticationToken qrCodeAuthenticationToken = new QrCodeAuthenticationToken(username);
        //设置授权详情
        setDetails(request, qrCodeAuthenticationToken);
        //声明结果
        Authentication authResult = null;
        try {
            //授权管理器验证
            authResult = this.getAuthenticationManager().authenticate(qrCodeAuthenticationToken);

            logger.debug("Authentication success: " + authResult);
            //设置授权信息
            SecurityContextHolder.getContext().setAuthentication(authResult);

        } catch (Exception failed) {
            //清空上下文
            SecurityContextHolder.clearContext();
            logger.debug("Authentication request failed: " + failed);

            try {
                //失败处理
                authenticationEntryPoint.commence(request, response,
                        new UsernameNotFoundException(failed.getMessage(), failed));
            } catch (Exception e) {
                logger.error("authenticationEntryPoint handle error:{}", failed);
            }
        }

        return authResult;
    }

    /**
     * 设置token详情
     *
     * @param request                   请求
     * @param qrCodeAuthenticationToken 令牌实体
     */
    private void setDetails(HttpServletRequest request, QrCodeAuthenticationToken qrCodeAuthenticationToken) {
        //设置详情
        qrCodeAuthenticationToken.setDetails(authenticationDetailsSource.buildDetails(request));
    }

}
