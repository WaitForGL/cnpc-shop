package com.cnpc.shop.admin.config;

import com.cnpc.shop.common.sequence.builder.DbSeqBuilder;
import com.cnpc.shop.common.sequence.sequence.Sequence;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * <p>
 * 设置发号器生成规则
 */
@Configuration
public class SequenceConfig {

	@Bean
	public Sequence sequence(DataSource dataSource) {
		return DbSeqBuilder
				.create()
				.bizName(new ShopBizName())// 定义切片规则
				.dataSource(dataSource) // 注入数据源
				.step(1000)     // 每次获取数据的个数
				.retryTimes(3)   // 重试次数
				.tableName("asset_sequence") // 存储表名信息
				.build();
	}

}
