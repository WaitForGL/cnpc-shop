package com.cnpc.shop.admin.api.feign;

import com.cnpc.shop.admin.api.entity.SysRole;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.ServiceNameConstants;
import com.cnpc.shop.common.core.util.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author shop
 * @date 2018/6/22
 */
@FeignClient(contextId = "remoteRoleService", value = ServiceNameConstants.UPMS_SERVICE)
public interface RemoteRoleService {

	/**
	 * 根据ID查询角色信息
	 * @param id 角色ID
	 * @param from Y
	 * @return R<SysRole>
	 */
	@GetMapping("/role/getRoleInfoById/{id}")
    R<SysRole> getRoleInfoById(@PathVariable("id") Integer id, @RequestHeader(SecurityConstants.FROM) String from);


	/**
	 * 获取角色集合
	 *
	 * @param ids  ids
	 * @param from 从
	 * @return {@link R<List<SysRole>>}
	 */
	@GetMapping("/role/getRoleListByIds")
	R<List<SysRole>> getRoleListByIds(@RequestParam("ids") List<Integer> ids, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 获取角色信息
	 * key：角色ID，value：角色名称
	 * @param from 从
	 * @return {@link R}<{@link Map}<{@link Integer}, {@link String}>>
	 */
	@GetMapping("/role/getRoleMap")
	R<Map<Integer, String>> getRoleMap(@RequestHeader(SecurityConstants.FROM) String from);
}
