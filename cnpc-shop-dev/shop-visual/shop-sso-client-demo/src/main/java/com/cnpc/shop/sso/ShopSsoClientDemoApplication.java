package com.cnpc.shop.sso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.oauth2.client.EnableOAuth2Sso;

/**
 * @author shop
 * @date 2018年11月15日17:06:26
 * <p>
 * 单点登录客户端 1. 启动实例访问:http://localhost:4040/sso1/ 提示登录，然后获取到用户信息 2. 再启动一个实例：
 * http://localhost:4041/sso1/ 不需要登录即可获取当前用户信息
 */
@EnableOAuth2Sso
@SpringBootApplication
public class ShopSsoClientDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopSsoClientDemoApplication.class, args);
	}

}
