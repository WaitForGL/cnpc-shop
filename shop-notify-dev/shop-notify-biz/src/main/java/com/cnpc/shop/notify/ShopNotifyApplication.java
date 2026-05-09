package com.cnpc.shop.notify;

import com.cnpc.shop.common.feign.annotation.EnableShopFeignClients;
import com.cnpc.shop.common.security.annotation.EnableShopResourceServer;
import com.cnpc.shop.common.swagger.annotation.EnableShopSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author shop archetype
 * <p>
 * 项目启动类
 */
@EnableShopSwagger2
@EnableShopFeignClients
@EnableDiscoveryClient
@EnableShopResourceServer
@SpringBootApplication
public class ShopNotifyApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopNotifyApplication.class, args);
    }
}
