package com.cnpc.shop.notify.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.notify.entity.BiddingQueueConfig;
import org.springframework.amqp.core.QueueInformation;

/**
 * @author wuzhenyong
 * ClassName:QueueService.java
 * date:2021-04-25 14:32
 * Description:
 */
public interface QueueService extends IService<BiddingQueueConfig> {
	/**
	 * 创建队列
	 * @param queueName
	 * @return {@link String}
	 */
	String createQueue(String queueName);

	/**
	 * 删除队列
	 * @param queueName
	 * @return {@link Boolean}
	 */
	Boolean deleteQueue(String queueName);

	/**
	 * 检查队列信息
	 * @param queueName
	 * @return {@link QueueInformation}
	 */
	QueueInformation getQueueInfo(String queueName);
}
