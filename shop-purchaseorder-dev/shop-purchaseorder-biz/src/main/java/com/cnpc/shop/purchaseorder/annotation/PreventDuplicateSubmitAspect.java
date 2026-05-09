package com.cnpc.shop.purchaseorder.annotation;

import cn.hutool.core.text.CharSequenceUtil;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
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

    @Before("@annotation(com.cnpc.shop.purchaseorder.annotation.PreventDuplicateSubmit)")
    public void before(JoinPoint point) {
        log.info("切片开始执行");
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        PreventDuplicateSubmit annotation = method.getAnnotation(PreventDuplicateSubmit.class);
        String prefix = annotation.prefix();
        String suffix = annotation.suffix();
        long timeout = annotation.timeout();
        boolean currentUserCheck = annotation.currentUserCheck();
        TimeUnit timeUnit = annotation.timeUnit();
        String message = annotation.message();
        //获取key
        String key = getKey(currentUserCheck, prefix, suffix);
        // 检查并设置 Redis 值
        Boolean isSet = redisTemplate.opsForValue().setIfAbsent(key, "true", timeout, timeUnit);
        if (Boolean.FALSE.equals(isSet)) {
            throw new ValidateCodeException(message);
        }
    }

    /**
     * 获取防重复唯一标识
     * @param currentUserCheck 登录用户校验标识
     * @param prefix 前缀
     * @param suffix 后缀
     * @return key 校验key
     */
    private String getKey(boolean currentUserCheck, String prefix, String suffix) {
        // 获取当前用户名
        String username = CharSequenceUtil.EMPTY;
        if(currentUserCheck){
            username = SecurityContextHolder.getContext().getAuthentication().getName();
        }
        // 生成 Redis Key
        return prefix + encrypt(username, suffix);
    }

    @After("@annotation(com.cnpc.shop.purchaseorder.annotation.PreventDuplicateSubmit)")
    public void after(JoinPoint point) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        PreventDuplicateSubmit annotation = method.getAnnotation(PreventDuplicateSubmit.class);
        boolean deleteFlag = annotation.deleteFlag();
        if(deleteFlag){
            String prefix = annotation.prefix();
            String suffix = annotation.suffix();
            boolean currentUserCheck = annotation.currentUserCheck();
            //获取key
            String key = getKey(currentUserCheck, prefix, suffix);
            redisTemplate.delete(key);
            log.info("主动删除防重复标识");
        }
        log.info("切片执行完成");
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