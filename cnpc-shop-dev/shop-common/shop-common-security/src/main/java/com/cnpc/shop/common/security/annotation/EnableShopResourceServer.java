package com.cnpc.shop.common.security.annotation;

import com.cnpc.shop.common.security.component.ShopResourceServerAutoConfiguration;
import com.cnpc.shop.common.security.component.ShopSecurityBeanDefinitionRegistrar;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;

import java.lang.annotation.*;

/**
 * @author shop
 * @date 2018/11/10
 * <p>
 * 资源服务注解
 */
@Documented
@Inherited
@EnableResourceServer
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@EnableGlobalMethodSecurity(prePostEnabled = true)
@Import({ ShopResourceServerAutoConfiguration.class, ShopSecurityBeanDefinitionRegistrar.class })
public @interface EnableShopResourceServer {

	/**
	 * 是否开启本地模式
	 * @return true
	 */
	boolean isLocal() default true;

}
