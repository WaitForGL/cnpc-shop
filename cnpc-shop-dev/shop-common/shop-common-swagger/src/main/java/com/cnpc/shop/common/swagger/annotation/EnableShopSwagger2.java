package com.cnpc.shop.common.swagger.annotation;

import com.cnpc.shop.common.swagger.config.GatewaySwaggerAutoConfiguration;
import com.cnpc.shop.common.swagger.config.SwaggerAutoConfiguration;
import org.springframework.context.annotation.Import;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.lang.annotation.*;

/**
 * @author shop
 * @date 2020/10/2 开启shop swagger
 */
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@EnableSwagger2
@Import({ SwaggerAutoConfiguration.class, GatewaySwaggerAutoConfiguration.class })
public @interface EnableShopSwagger2 {

}
