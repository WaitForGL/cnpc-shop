package com.cnpc.shop.common.security.controlplatform;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.XmlUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.cnpc.shop.admin.api.constant.ControlPlatformConstant;
import com.cnpc.shop.admin.api.feign.RemoteParamService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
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
import org.w3c.dom.Document;

import javax.xml.xpath.XPathConstants;
import java.util.Map;

/**
 * @author shichaochao
 * ClassName:ControlPlatformTokenProvider.java
 * date:2022-11-8 15:03
 * Description: 实际认证处理
 */
@Slf4j
public class ControlPlatformTokenProvider implements AuthenticationProvider {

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

    @Getter
    @Setter
    private RemoteParamService remoteParamService;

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
        ControlPlatformToken controlPlatformToken = (ControlPlatformToken) authentication;
        //获取用户信息
        String principal = controlPlatformToken.getPrincipal().toString();
        //获取token
        String token = logon();
        //获取手机号信息
        String mobile = singleSignOnAuthentication(principal, token);
        //获取数据库用户信息
        UserDetails user = userDetailsService.loadUserBySocial("SMS@"+mobile);
        //非空校验
        if (user == null) {
            log.debug("Authentication failed: no credentials provided");

            throw new BadCredentialsException(messages
                    .getMessage("AbstractUserDetailsAuthenticationProvider.noopBindAccount", "Noop Bind Account"));
        }
        // 检查账号状态
        detailsChecker.check(user);
        //完善token信息
        ControlPlatformToken authenticationToken = new ControlPlatformToken(user,
                user.getAuthorities());
        //设置token详情
        authenticationToken.setDetails(controlPlatformToken.getDetails());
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
        return ControlPlatformToken.class.isAssignableFrom(authentication);
    }

    /**
     * 管控平台登录
     *
     * @return token 令牌
     */
    private String logon() {
        //获取系统代码
        String sysCode = remoteParamService.getByKey(ControlPlatformConstant.SYS_CODE_KEY, SecurityConstants.FROM_IN).getData();
        //管控平台登录地址
        String controlPlatformLogonUrl = remoteParamService.getByKey(ControlPlatformConstant.CONTROL_PLATFORM_LOGON_URL, SecurityConstants.FROM_IN).getData();
        //构建登录请求参数
        Map<String, Object> logonParams = MapUtil.<String, Object>builder()
                .put(ControlPlatformConstant.LOGON_PARAM_SYS_CODE, sysCode)
                .build();
        //发送请求
        String resultXml = HttpUtil.post(controlPlatformLogonUrl, logonParams);
        //非空校验
        if (StrUtil.isBlank(resultXml)) {
            throw new BadCredentialsException(messages
                    .getMessage("AbstractUserDetailsAuthenticationProvider.noopBindAccount", "Noop Bind Account"));
        }
        //解析xml
        Document document = XmlUtil.readXML(resultXml);
        //获取结果json
        Object resultJson = XmlUtil.getByXPath(ControlPlatformConstant.LOGON_RESULT_XML_PATH, document, XPathConstants.STRING, new MyNameSpaceContext());
        //获取token
        return JSONUtil.parseObj(resultJson).getStr(ControlPlatformConstant.LOGON_RESULT_TOKEN_KEY);
    }

    /**
     * 管控平台单点登录获取用户信息,获取手机号
     *
     * @param clientToken 移动获取的用户单点登录信息 加密字符串
     * @param token       登录token
     * @return 手机号
     */
    private String singleSignOnAuthentication(String clientToken, String token) {
        //构建参数
        Map<String, Object> params = MapUtil.<String, Object>builder()
                //添加token参数
                .put(ControlPlatformConstant.LOGON_RESULT_TOKEN_KEY, token)
                //添加登录加密串
                .put(ControlPlatformConstant.CLIENT_TOKEN_KEY, clientToken)
                .build();
        //获取请求地址
        String url = remoteParamService.getByKey(ControlPlatformConstant.CONTROL_PLATFORM_SSO_URL, SecurityConstants.FROM_IN).getData();
        //发送请求
        String resultXml = HttpUtil.post(url, params);
        //非空校验
        if (StrUtil.isBlank(resultXml)) {
            throw new BadCredentialsException(messages
                    .getMessage("AbstractUserDetailsAuthenticationProvider.noopBindAccount", "Noop Bind Account"));
        }
        //解析xml
        Document document = XmlUtil.readXML(resultXml);
        return XmlUtil.getByXPath(ControlPlatformConstant.SSO_RESULT_TEL_XML_PATH, document, XPathConstants.STRING, new MyNameSpaceContext()).toString();
    }
}
