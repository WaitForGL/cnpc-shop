package com.cnpc.shop.daemon.quartz;

import com.cnpc.shop.common.feign.annotation.EnableShopFeignClients;
import com.cnpc.shop.common.security.annotation.EnableShopResourceServer;
import com.cnpc.shop.common.swagger.annotation.EnableShopSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author frwcloud
 * @date 2019/01/23 定时任务模块
 */
@EnableShopSwagger2
@EnableShopFeignClients
@EnableShopResourceServer
@EnableDiscoveryClient
@SpringBootApplication
public class ShopDaemonQuartzApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopDaemonQuartzApplication.class, args);
	}

}
