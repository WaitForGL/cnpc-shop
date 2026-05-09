

package com.cnpc.shop.monitor;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author shop
 * @date 2019年11月4日 监控中心
 */
@EnableAdminServer
@EnableDiscoveryClient
@SpringBootApplication
public class ShopMonitorApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopMonitorApplication.class, args);
	}

}
