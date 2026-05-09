package com.cnpc.shop.common.data.tenant;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;

/**
 * @author shop
 * @date 2020/4/29
 * <p>
 * 租户信息拦截
 */
@Configuration
public class ShopTenantConfiguration {

	@Bean
	public RequestInterceptor shopFeignTenantInterceptor() {
		return new ShopFeignTenantInterceptor();
	}

	@Bean
	public ClientHttpRequestInterceptor shopTenantRequestInterceptor() {
		return new TenantRequestInterceptor();
	}

}
