package com.cnpc.shop.gateway.filter;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import com.cnpc.shop.common.core.constant.CacheConstants;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.enums.CaptchaFlagTypeEnum;
import com.cnpc.shop.common.core.constant.enums.LoginTypeEnum;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.common.core.util.WebUtils;
import com.cnpc.shop.gateway.config.FilterIgnorePropertiesConfig;
import com.cnpc.shop.gateway.constant.QrConstant;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * @author shop
 * @date 2020/5/19 登录逻辑验证码处理
 */
@Slf4j
@Component
@AllArgsConstructor
@SuppressWarnings("all")
public class ValidateCodeGatewayFilter extends AbstractGatewayFilterFactory {

    private final ObjectMapper objectMapper;

    private final RedisTemplate redisTemplate;

    private final FilterIgnorePropertiesConfig filterIgnorePropertiesConfig;

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            // 不是账号密码登录、短信登录，直接向下执行
            if (!StrUtil.containsAnyIgnoreCase(request.getURI().getPath(), SecurityConstants.OAUTH_TOKEN_URL,
                    SecurityConstants.SMS_TOKEN_URL, SecurityConstants.QR_CODE_TOKEN_URL,SecurityConstants.CONTROL_PLATFORM_TOKEN_URL)) {
                return chain.filter(exchange);
            }

            // 刷新token，直接向下执行
            String grantType = request.getQueryParams().getFirst("grant_type");
            if (StrUtil.equals(SecurityConstants.REFRESH_TOKEN, grantType)) {
                return chain.filter(exchange);
            }

            // 判断客户端是否跳过检验
            if (!isCheckCaptchaClient(request)) {
                return chain.filter(exchange);
            }

            try {
                String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
                String clientId = WebUtils.extractClientId(header).orElse(null);
                if (StrUtil.isNotBlank(clientId) && filterIgnorePropertiesConfig.getClients().contains(clientId)) {
                    return chain.filter(exchange);
                }

                // 如果是社交登录，判断是否包含SMS
                if (StrUtil.containsAnyIgnoreCase(request.getURI().getPath(), SecurityConstants.SOCIAL_TOKEN_URL)) {
                    String mobile = request.getQueryParams().getFirst("mobile");
                    if (StrUtil.containsAny(mobile, LoginTypeEnum.SMS.getType())) {
                        throw new ValidateCodeException("验证码不合法");
                    } else {
                        return chain.filter(exchange);
                    }
                }
                //校验二维码登录
                if (StrUtil.containsAnyIgnoreCase(request.getURI().getPath(), SecurityConstants.QR_CODE_TOKEN_URL)) {
                    //解析头信息获取Authorization
                    String head = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
                    //获取客户端信息
                    String client = WebUtils.extractClientId(head).orElse(null);
                    //获取用户信息就是获取二维码id
                    String qrcodeId = request.getQueryParams().getFirst(QrConstant.QR_CODE_TOKEN_PARAMETER);
                    //获取绑定的用户参数
                    String usernameParam = request.getQueryParams().getFirst(QrConstant.QR_CODE_BINDING_USER_PARAMETER);
                    //非空校验
                    if (StrUtil.isBlank(usernameParam)) {
                        throw new ValidateCodeException("用户名信息无效");
                    }
                    //获取redis中存储的二维码信息
                    Object qrcode = redisTemplate.opsForValue().get(qrcodeId);
                    //非空校验
                    if (Objects.isNull(qrcode)) {
                        throw new ValidateCodeException("二维码已过期");
                    }
                    //解析缓存对象
                    JSONObject jsonObject = JSONUtil.parseObj(qrcode);
                    //获取授权状态
                    String status = jsonObject.getStr(QrConstant.QR_CODE_REDIS_STATUS_KEY);
                    //校验授权是否同意
                    if (!QrConstant.QR_CODE_STATUS_SUCCESS.equals(status)) {
                        throw new ValidateCodeException("用户撤销授权,无法登录");
                    }
                    //获取二维码对应的授权账号
                    String username = jsonObject.getStr(QrConstant.QR_CODE_BINDING_USER_PARAMETER);
                    //校验参数与redis授权账户是否一致
                    if (!usernameParam.equals(username)) {
                        throw new ValidateCodeException("二维码已过期");
                    }
                    //删除redis缓存
                    redisTemplate.delete(qrcodeId);
                    //执行过滤器链
                    return chain.filter(exchange);
                }
                // 如果是手机验证码登录
                if (StrUtil.containsAnyIgnoreCase(request.getURI().getPath(), SecurityConstants.SMS_TOKEN_URL)) {
                    String head = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
                    String client = WebUtils.extractClientId(head).orElse(null);
                    //获取用户信息
                    String mobile = request.getQueryParams().getFirst("mobile");
                    String phone = mobile.replace("SMS@", "");
                    phone = phone.toLowerCase();
                    // 根据id  区分管理端验证码
                    Object redCode = redisTemplate.opsForValue()
                            .get(CacheConstants.DEFAULT_CODE_KEY + LoginTypeEnum.SMS.getType() + "@" + phone);
                    if (redCode == null) {
                        log.info("手机号验证码已过期:{}，{}", mobile, redCode);
                        throw new ValidateCodeException("手机号验证码已过期");
                    }
                    String code = request.getQueryParams().getFirst("code");
                    if (String.valueOf(redCode).equals(code)) {
                        redisTemplate.delete(CacheConstants.DEFAULT_CODE_KEY + LoginTypeEnum.SMS.getType() + "@" + phone);
                        return chain.filter(exchange);
                    }
                    throw new ValidateCodeException("验证码输入错误，请重新输入");
                }
                //管控平台登录
                if (StrUtil.containsAnyIgnoreCase(request.getURI().getPath(), SecurityConstants.CONTROL_PLATFORM_TOKEN_URL)) {
                    return chain.filter(exchange);
                }
                // 校验验证码
                checkCode(request);
            } catch (Exception e) {
                ServerHttpResponse response = exchange.getResponse();
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                response.setStatusCode(HttpStatus.PRECONDITION_REQUIRED);
                try {
                    return response.writeWith(Mono.just(
                            response.bufferFactory().wrap(objectMapper.writeValueAsBytes(R.failed(e.getMessage())))));
                } catch (JsonProcessingException e1) {
                    log.error("对象输出异常", e1);
                }
            }

            return chain.filter(exchange);
        };
    }

    /**
     * 是否需要校验客户端，根据client 查询客户端配置
     *
     * @param request 请求
     * @return true 需要校验， false 不需要校验
     */
    private boolean isCheckCaptchaClient(ServerHttpRequest request) {
        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        String clientId = WebUtils.extractClientId(header).orElse(null);
        // 获取租户拼接区分租户的key
        String tenantId = request.getHeaders().getFirst(CommonConstants.TENANT_ID);
        String key = String.format("%s:%s:%s", StrUtil.isBlank(tenantId) ? CommonConstants.TENANT_ID_1 : tenantId,
                CacheConstants.CLIENT_FLAG, clientId);

        redisTemplate.setKeySerializer(new StringRedisSerializer());
        Object val = redisTemplate.opsForValue().get(key);

        // 当配置不存在时，默认需要校验
        if (val == null) {
            return true;
        }

        JSONObject information = JSONUtil.parseObj(val.toString());
        if (StrUtil.equals(CaptchaFlagTypeEnum.OFF.getType(), information.getStr(CommonConstants.CAPTCHA_FLAG))) {
            return false;
        }
        return true;
    }

    /**
     * 检查code
     *
     * @param request
     */
    @SneakyThrows
    private void checkCode(ServerHttpRequest request) {
        String code = request.getQueryParams().getFirst("code");

        if (StrUtil.isBlank(code)) {
            throw new ValidateCodeException("验证码不能为空");
        }

        String randomStr = request.getQueryParams().getFirst("randomStr");

        // 若是滑块登录
        if (CommonConstants.IMAGE_CODE_TYPE.equalsIgnoreCase(randomStr)) {
            CaptchaService captchaService = SpringContextHolder.getBean(CaptchaService.class);
            CaptchaVO vo = new CaptchaVO();
            vo.setCaptchaVerification(code);
            vo.setCaptchaType(CommonConstants.IMAGE_CODE_TYPE);
            if (!captchaService.verification(vo).isSuccess()) {
                throw new ValidateCodeException("验证码不能为空");
            }
            return;
        }

        // https://gitee.com/log4j/pig/issues/IWA0D
        String mobile = request.getQueryParams().getFirst("mobile");
        if (StrUtil.isNotBlank(mobile)) {
            randomStr = mobile;
        }

        String key = CacheConstants.DEFAULT_CODE_KEY + randomStr;
        redisTemplate.setKeySerializer(new StringRedisSerializer());

        if (!redisTemplate.hasKey(key)) {
            throw new ValidateCodeException("验证码不合法");
        }

        Object codeObj = redisTemplate.opsForValue().get(key);

        if (codeObj == null) {
            throw new ValidateCodeException("验证码不合法");
        }

        String saveCode = codeObj.toString();
        if (StrUtil.isBlank(saveCode)) {
            redisTemplate.delete(key);
            throw new ValidateCodeException("验证码不合法");
        }

        if (!StrUtil.equals(saveCode, code)) {
            redisTemplate.delete(key);
            throw new ValidateCodeException("验证码不合法");
        }

        redisTemplate.delete(key);
    }

}
