package com.cnpc.shop.common.gateway.annotation;

import com.cnpc.shop.common.gateway.configuration.DynamicRouteAutoConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author shop
 * @date 2018/11/5
 * <p>
 * 开启shop 动态路由
 */
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Import(DynamicRouteAutoConfiguration.class)
public @interface EnableShopDynamicRoute {

}
