package com.cnpc.shop.auth;

import com.cnpc.shop.common.feign.annotation.EnableShopFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author shop
 * @date 2020-02-08 认证授权中心
 */
@EnableShopFeignClients
@EnableDiscoveryClient
@SpringBootApplication
public class ShopAuthApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopAuthApplication.class, args);
	}

}
