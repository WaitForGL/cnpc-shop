package com.cnpc.shop.daemon.elastic;

import com.cnpc.shop.common.feign.annotation.EnableShopFeignClients;
import com.cnpc.shop.common.job.annotation.EnableShopXxlJob;
import com.cnpc.shop.common.security.annotation.EnableShopResourceServer;
import com.cnpc.shop.common.swagger.annotation.EnableShopSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author shop
 * @date 2018/7/24 分布式任务调度模块
 */
@EnableShopXxlJob
@EnableShopSwagger2
@EnableShopFeignClients
@EnableShopResourceServer
@EnableDiscoveryClient
@SpringBootApplication
public class ShopDaemonElasticJobApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopDaemonElasticJobApplication.class, args);
	}

}
