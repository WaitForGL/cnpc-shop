package com.cnpc.shop.notify.api.feign;

import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.notify.entity.PrivateMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 私有消息通知对外接口
 * @author zhaosida
 * @date 2021年07月02日09:15:00
 */
@FeignClient(contextId = "RemoteMsgNotifyRecordService", value = "shop-notify-biz")
public interface RemoteMsgNotifyRecordService {

	/**
	 * 通过业务Code修改处理状态
	 *
	 * @param map 业务代码
	 * @return R
	 */
	@PostMapping("/msgnotifyrecord/updateHandleFlagByCode")
	R updateHandleFlagByCode(@RequestBody Map<String, Object> map);

	/**
	 * 修改审核消息
	 * @param privateMessage 审核消息
	 * @param from
	 * @return R
	 */
	@PutMapping("/privatemessage/updateEntity")
	R updateEntity(@RequestBody PrivateMessage privateMessage,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 通过orderCode删除消息
	 * @param orderCode
	 * @param from
	 * @return
	 */
	@GetMapping("/privatemessage/delete/{orderCode}" )
	R removeByOrderCode(@PathVariable("orderCode") String orderCode,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 通过OrderCode修改消息撤回状态
	 * @param orderCode
	 * @param from
	 * @return
	 */
	@GetMapping("/privatemessage/updateWithdrawStatus/{orderCode}" )
	R<Integer> updateWithdrawStatus(@PathVariable("orderCode") String orderCode,@RequestHeader(SecurityConstants.FROM) String from);
}
