package com.cnpc.shop.standardcommodity.annotation;

/**
 * @author liu2Yuan
 * @date 2025/7/11 10:07
 * @description: 防重复提交注解
 */
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface PreventDuplicateSubmit {
    /**
     * Redis 键的前缀
     */
    String prefix() default "url:";

    /**
     * Redis 键的后缀
     */
    String suffix() default "";

    /**
     * 超时时间
     */
    long timeout() default 1;

    /**
     * 超时时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 删除防重复标识
     */
    boolean deleteFlag() default true;

    /**
     * 登录人参与校验标识
     */
    boolean currentUserCheck() default true;

    /**
     * 错误消息
     */
    String message() default "该操作已执行过，请勿重复提交";
}