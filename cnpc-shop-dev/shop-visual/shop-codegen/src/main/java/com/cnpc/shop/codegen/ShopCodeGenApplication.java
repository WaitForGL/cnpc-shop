package com.cnpc.shop.codegen;

import com.cnpc.shop.common.datasource.annotation.EnableDynamicDataSource;
import com.cnpc.shop.common.feign.annotation.EnableShopFeignClients;
import com.cnpc.shop.common.security.annotation.EnableShopResourceServer;
import com.cnpc.shop.common.swagger.annotation.EnableShopSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author shop
 * @date 2018/07/29 代码生成模块
 */
@EnableDynamicDataSource
@EnableShopSwagger2
@EnableShopFeignClients
@EnableDiscoveryClient
@EnableShopResourceServer
@SpringBootApplication
public class ShopCodeGenApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopCodeGenApplication.class, args);
	}

}
