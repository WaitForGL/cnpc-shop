package com.cnpc.shop.notify.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.notify.entity.BiddingQueueConfig;
import com.cnpc.shop.notify.mapper.QueueMapper;
import com.cnpc.shop.notify.service.QueueService;
import lombok.AllArgsConstructor;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author wuzhenyong
 * ClassName:QueueServiceImpl.java
 * date:2021-04-25 14:33
 * Description:
 */
@Service
@AllArgsConstructor
public class QueueServiceImpl extends ServiceImpl<QueueMapper, BiddingQueueConfig> implements QueueService {
	private final RabbitAdmin rabbitAdmin;
	private final QueueMapper queueMapper;

	/**
	 * 创建队列
	 * @param queueName
	 * @return {@link String}
	 */
	@Override
	public String createQueue(String queueName) {
		BiddingQueueConfig biddingQueueConfig = queueMapper.selectOne(Wrappers.lambdaQuery(BiddingQueueConfig.class).eq(BiddingQueueConfig::getQueue, queueName));
		if (biddingQueueConfig == null) {
			biddingQueueConfig = new BiddingQueueConfig();
			biddingQueueConfig.setCreatetime(new Date());
			biddingQueueConfig.setQueue(queueName);
			biddingQueueConfig.setStatus("1");
			int insert = queueMapper.insert(biddingQueueConfig);
			rabbitAdmin.declareQueue(new Queue(queueName,true));
			return queueName + "队列创建成功";
		}
		return queueName + "队列创建失败";
	}

	/**
	 * 删除队列
	 * @param queueName
	 * @return {@link Boolean}
	 */
	@Override
	public Boolean deleteQueue(String queueName) {
		int delete = queueMapper.delete(Wrappers.lambdaQuery(BiddingQueueConfig.class).eq(BiddingQueueConfig::getQueue, queueName));
		if (delete > 0) {
			rabbitAdmin.deleteQueue(queueName);
			return true;
		}
		return false;
	}

	/**
	 * 检查队列信息
	 * @param queueName
	 * @return {@link QueueInformation}
	 */
	@Override
	public QueueInformation getQueueInfo(String queueName) {
		return rabbitAdmin.getQueueInfo(queueName);
	}
}
