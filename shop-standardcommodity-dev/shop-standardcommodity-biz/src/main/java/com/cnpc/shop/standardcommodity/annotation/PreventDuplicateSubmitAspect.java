package com.cnpc.shop.standardcommodity.annotation;

import cn.hutool.core.text.CharSequenceUtil;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.repository.query.Param;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.TimeUnit;

/**
 * @author liu2Yuan
 * @date 2025/7/11 10:08
 * @description: aop处理防反复注解
 */
@Aspect
@Component
@Slf4j
public class PreventDuplicateSubmitAspect {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    private final ExpressionParser parser = new SpelExpressionParser();


    @Before("@annotation(com.cnpc.shop.standardcommodity.annotation.PreventDuplicateSubmit)")
    public void before(JoinPoint point) {
        log.info("切片开始执行");
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        PreventDuplicateSubmit annotation = method.getAnnotation(PreventDuplicateSubmit.class);
        long timeout = annotation.timeout();
        TimeUnit timeUnit = annotation.timeUnit();
        String message = annotation.message();
        String actualSuffix = getActualSuffix(annotation, point.getArgs(), method.getParameters());
        String key = getKey(annotation, actualSuffix);

        // 检查并设置 Redis 值
        Boolean isSet = redisTemplate.opsForValue().setIfAbsent(key, "true", timeout, timeUnit);
        if (Boolean.FALSE.equals(isSet)) {
            throw new ValidateCodeException(message);
        }
    }

    @After("@annotation(com.cnpc.shop.standardcommodity.annotation.PreventDuplicateSubmit)")
    public void after(JoinPoint point) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        PreventDuplicateSubmit annotation = method.getAnnotation(PreventDuplicateSubmit.class);
        boolean deleteFlag = annotation.deleteFlag();
        if (deleteFlag) {
            // 获取后缀需要的参数
            String actualSuffix = getActualSuffix(annotation, point.getArgs(), method.getParameters());
            // 生成 Redis Key
            String key = getKey(annotation, actualSuffix);
            redisTemplate.delete(key);
            log.info("主动删除防重复标识");
        }
        log.info("切片执行完成");
    }


    public String getActualSuffix(PreventDuplicateSubmit annotation, Object[] args, Parameter[] parameters) {
        // 创建SpEL上下文
        EvaluationContext context = new StandardEvaluationContext();
        for (int i = 0; i < parameters.length; i++) {
            // 将方法参数注册到SpEL上下文中，使用参数名作为变量名
            Parameter param = parameters[i];
            // 优先使用@Param注解指定的名称
            Param paramAnnotation = param.getAnnotation(Param.class);
            String paramName = paramAnnotation != null ? paramAnnotation.value() : param.getName();
            context.setVariable(paramName, args[i]);
        }
        String actualSuffix = "";
        if (StringUtils.isNotBlank(annotation.suffix())) {
            // 解析suffix属性中的SpEL表达式
            String suffixExpr = annotation.suffix();
            // 获取数据
            Object value = parser.parseExpression(suffixExpr).getValue(context);
            actualSuffix = value != null ? value.toString() : "";
        }
        return actualSuffix;
    }


    public String getKey(PreventDuplicateSubmit annotation, String actualSuffix) {
        String prefix = annotation.prefix();
        boolean currentUserCheck = annotation.currentUserCheck();
        // 获取当前用户名
        String username = CharSequenceUtil.EMPTY;
        if (currentUserCheck) {
            username = SecurityContextHolder.getContext().getAuthentication().getName();
        }
        // 生成 Redis Key
        return prefix + encrypt(username, actualSuffix);
    }

    /**
     * 加密
     *
     * @param username 操作人
     * @param suffix   流程实例id
     * @return 加密数据
     */
    private String encrypt(String username, String suffix) {
        try {
            // 获取MD5实例
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 拼接三个字符串
            String combined = username;
            if (CharSequenceUtil.isNotBlank(suffix)) {
                combined = username + suffix;
            }
            // 计算MD5哈希值
            byte[] digest = md.digest(combined.getBytes(StandardCharsets.UTF_8));
            // 转换为16进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : digest) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new ValidateCodeException("MD5加密失败");
        }
    }
}