package com.cnpc.shop.standardcommodity.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author shichaochao
 * ClassName:MybatisPlusConfig.java
 * date:2023-04-23 10:28
 * Description: mybatis plus 扩展配置
 */
@Configuration
@AllArgsConstructor
public class MybatisPlusConfig {
	/**
	 * 获取拦截器
	 */
	private final MybatisPlusInterceptor mybatisPlusInterceptor;

	/**
	 * 拦截器链中添加乐观锁
	 * @return 乐观锁拦截器
	 */
	@Bean
	public OptimisticLockerInnerInterceptor optimisticLockerInnerInterceptor(){
		//创建乐观锁拦截器
		OptimisticLockerInnerInterceptor optimisticLockerInnerInterceptor = new OptimisticLockerInnerInterceptor();
		//添加到拦截器链中
		mybatisPlusInterceptor.addInnerInterceptor(optimisticLockerInnerInterceptor);
		return optimisticLockerInnerInterceptor;
	}
}
