package com.cnpc.shop.manager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author LCN
 * @author shop tx-manager ，进行了代码逻辑和代码规范重构
 */
@EnableDiscoveryClient
@SpringBootApplication
public class ShopTxManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopTxManagerApplication.class, args);
	}

}
