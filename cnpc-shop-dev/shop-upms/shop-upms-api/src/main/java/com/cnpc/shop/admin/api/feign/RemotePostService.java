package com.cnpc.shop.admin.api.feign;

import com.cnpc.shop.admin.api.entity.SysPost;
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
 * @date 2018/6/22
 */
@FeignClient(contextId = "remotePostService", value = ServiceNameConstants.UPMS_SERVICE)
public interface RemotePostService {

	/**
	 * 根据Id查询岗位信息
	 * @param id ID
	 * @return  R<SysPost>
	 */
	@GetMapping("/syspost/getPostInfoById/{id}")
	R<SysPost> getPostInfoById(@PathVariable("id" ) Long id, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 通过用户名称获取岗位信息
	 * @param userName 用户名
	 * @return List<SysPost>
	 */
	@GetMapping("/syspost/getSysPostByUserName/{userName}")
	R<List<SysPost>> getSysPostByUserName(@PathVariable("userName") String userName, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 通过用户名称获取岗位信息
	 * @param postIdentification 用户名
	 * @return List<SysPost>
	 */
	@GetMapping("/syspost/getSysPostLists/{postIdentification}")
	R<List<SysPost>> getSysPostList(@PathVariable("postIdentification") String postIdentification, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 获取所有职位信息
	 * @param tenantId 租户id
	 * @param from 内部调用标识
	 * @return 职位列表
	 */
	@GetMapping("/syspost/getAllSysPost/{tenantId}")
	R<List<SysPost>> getAllSysPost(@PathVariable("tenantId") Integer tenantId,@RequestHeader(SecurityConstants.FROM) String from);
}
