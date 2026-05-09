package com.cnpc.shop.notify.api.feign;


import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.notify.vo.SendMessageVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * RabbitMq 对外接口
 * @author zhaosida
 * @date 2021年07月02日09:15:00
 */
@FeignClient(contextId = "RemoteQueueService", value = "shop-notify-biz")
public interface RemoteQueueService {


	/**
	 * 发送RabbitMq消息
	 *
	 * @param sendMessageVo 消息体
	 * @param  from
	 * @return R
	 */
	@PostMapping("/queue/sendMessage")
	R sendMessage(@RequestBody SendMessageVo sendMessageVo, @RequestHeader(SecurityConstants.FROM) String from);
}
