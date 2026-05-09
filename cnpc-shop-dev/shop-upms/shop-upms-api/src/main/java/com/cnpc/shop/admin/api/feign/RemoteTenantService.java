package com.cnpc.shop.admin.api.feign;

import com.cnpc.shop.admin.api.entity.SysTenant;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.ServiceNameConstants;
import com.cnpc.shop.common.core.util.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * @author shop
 * @date 2019/6/19
 * <p>
 * 租户接口
 */
@FeignClient(contextId = "remoteTenantService", value = ServiceNameConstants.UPMS_SERVICE)
public interface RemoteTenantService {

	/**
	 * 查询全部有效租户
	 * @param from 内部标志
	 * @return
	 */
	@GetMapping("/tenant/list")
	R<List<SysTenant>> list(@RequestHeader(SecurityConstants.FROM) String from);
	/**
	 * 内部调用 通过id查询租户
	 * @param id id
	 * @return R
	 */
	@GetMapping("/tenant/getTenantById/{id}")
	R<SysTenant> getTenantById(@PathVariable("id") Integer id,@RequestHeader(SecurityConstants.FROM) String from);
}
