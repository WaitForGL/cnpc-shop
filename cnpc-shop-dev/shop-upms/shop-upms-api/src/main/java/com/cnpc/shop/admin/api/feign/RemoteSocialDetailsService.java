package com.cnpc.shop.admin.api.feign;


import com.cnpc.shop.admin.api.entity.SysSocialDetails;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.ServiceNameConstants;
import com.cnpc.shop.common.core.util.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @author shop
 * @date 2020/5/12
 * <p>
 * 查询系统社交登录账号
 */
@FeignClient(contextId = "remoteSocialDetailsService", value = ServiceNameConstants.UPMS_SERVICE)
public interface RemoteSocialDetailsService {

	@GetMapping("/social/getSysSocialDetailsByType/{type}")
	R<SysSocialDetails> getSysSocialDetailsByType(@PathVariable("type") String type, @RequestHeader(SecurityConstants.FROM) String from);
}
