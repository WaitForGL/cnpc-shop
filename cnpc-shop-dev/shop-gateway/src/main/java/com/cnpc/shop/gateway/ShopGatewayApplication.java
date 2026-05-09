package com.cnpc.shop.gateway;

import com.cnpc.shop.common.gateway.annotation.EnableShopDynamicRoute;
import com.cnpc.shop.common.swagger.annotation.EnableShopSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author shop
 * @date 2018年06月21日 网关应用
 */
@EnableShopSwagger2
@EnableShopDynamicRoute
@EnableDiscoveryClient
@SpringBootApplication
public class ShopGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopGatewayApplication.class, args);
	}

}
