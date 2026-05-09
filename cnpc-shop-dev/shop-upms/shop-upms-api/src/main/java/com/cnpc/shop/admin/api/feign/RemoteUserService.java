package com.cnpc.shop.admin.api.feign;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.AppraiseUserDTO;
import com.cnpc.shop.admin.api.dto.QueryUserDTO;
import com.cnpc.shop.admin.api.dto.UserInfo;
import com.cnpc.shop.admin.api.dto.UserListByRolePageDTO;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.query.PostQuery;
import com.cnpc.shop.admin.api.query.UserDeptQuery;
import com.cnpc.shop.admin.api.query.UserRoleQuery;
import com.cnpc.shop.admin.api.query.UsersQuery;
import com.cnpc.shop.admin.api.vo.*;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.ServiceNameConstants;
import com.cnpc.shop.common.core.util.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author shop
 * @date 2018/6/22
 */
@FeignClient(contextId = "remoteUserService", value = ServiceNameConstants.UPMS_SERVICE)
public interface RemoteUserService {

	/**
	 * 通过用户名查询用户、角色信息
	 *
	 * @param username 用户名
	 * @param from     调用标志
	 * @return R
	 */
	@GetMapping("/user/info/{username}")
	R<UserInfo> info(@PathVariable("username") String username, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 通过用户名查询用户、角色信息
	 *
	 * @param userDTO DTO
	 * @param from    调用标志
	 * @return R
	 */
	@PostMapping("/user/superviseUserList")
	R<List<SuperviseUserInfoVO>> superviseUserList(@RequestBody AppraiseUserDTO userDTO, @RequestHeader(SecurityConstants.FROM) String from);


	/**
	 * 通过社交账号或手机号查询用户、角色信息
	 *
	 * @param inStr appid@code
	 * @param from  调用标志
	 * @return
	 */
	@GetMapping("/social/info/{inStr}")
	R<UserInfo> social(@PathVariable("inStr") String inStr, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询上级部门的用户信息
	 *
	 * @param username 用户名
	 * @return R
	 */
	@GetMapping("/user/ancestor/{username}")
	R<List<SysUser>> ancestorUsers(@PathVariable("username") String username);


	/**
	 * 查询用户列表
	 *
	 * @param page   分页
	 * @param roleId 角色
	 * @return 用户信息
	 */
	@PostMapping("/user/userListByRoleId")
	R<Page<SysUser>> userListByRoleId(Page page, @RequestParam("roleId") String roleId);

	/**
	 * 通过角色编码查询用户列表
	 *
	 * @param roleCode 角色编码
	 * @return 用户信息
	 */
	@GetMapping("/user/userListByRoleCode")
	R<List<SysUser>> userListByRoleCode(@RequestParam("roleCode") String roleCode, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 批量查询-- 通过username查询
	 *
	 * @param username 用户名 逗号隔开
	 * @return R
	 */
	@GetMapping("/user/getUserNames")
	R<Map<String, String>> getUserNames(@RequestParam("username") String username);

	@GetMapping("/user/{id}")
	R<UserVO> user(@PathVariable("id") Integer id);

	@GetMapping("/user/getUserInfoById/{id}")
	R<UserVO> getUserInfoById(@PathVariable("id") Integer id, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据角色ID获取用户信息
	 *
	 * @param roleId 角色ID
	 * @return R<List < SysUser>>
	 */
	@GetMapping("/user/getUserListByRoleId/{roleId}")
	R<List<SysUser>> getUserListByRoleId(@PathVariable("roleId") String roleId, @RequestHeader(SecurityConstants.FROM) String from);

	@GetMapping("/user/getUserListByPostId/{id}")
	R<List<SysUser>> getUserListByPostId(@PathVariable("id") Long id, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据用户获取签名
	 *
	 * @param name 用户名 逗号隔开
	 * @return R
	 */
	@GetMapping("/user/url")
	R<Map<String, String>> getUrl(@RequestParam("name") String name, @RequestParam("tenantId") String tenantId, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 批量查询-- 通过username查询
	 *
	 * @param username 用户名 逗号隔开
	 * @return R
	 */
	@GetMapping("/user/getTenantUserNames")
	R<Map<String, String>> getTenantUserNames(@RequestParam("username") String username, @RequestParam("tenantId") String tenantId, @RequestHeader(SecurityConstants.FROM) String from);

	@GetMapping("/user/getNameByDeptIdAndRoleId")
	R<List<String>> getNameByDeptIdAndRoleId(@RequestParam("deptId") String deptId, @RequestParam("roleId") String roleId, @RequestHeader(SecurityConstants.FROM) String from);

	@GetMapping("/user/getUserNameByRoleId")
	R<List<String>> getUserNameByRoleId(@RequestParam("deptId") Integer deptId, @RequestParam("roleId") Integer roleId, @RequestHeader(SecurityConstants.FROM) String from);

	@GetMapping("/user/getDeptLeader")
	R<List<SysUser>> getDeptLeader(@RequestParam("deptId") Integer deptId, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 获取指定用户全部信息
	 *
	 * @return 用户信息
	 */
	@PostMapping("/user/getUserRoleinfo")
	R<List<String>> getUserRoleinfo(@RequestBody UserRoleQuery userRoleQuery, @RequestHeader(SecurityConstants.FROM) String from);

	@GetMapping("/user/getUserByDeptId")
	R<List<SysUser>> getUserByDeptId(@RequestParam("deptId") Integer deptId, @RequestHeader(SecurityConstants.FROM) String from);


	/**
	 * 获取部门下的用户信息
	 *
	 * @param deptIds 部门id集
	 * @param from    内部调用标识
	 * @return 用户信息
	 */
	@GetMapping("/user/getAllUserByDeptIds")
	R<List<UserRolePostVO>> getAllUserByDeptIds(@RequestParam("deptIds") String deptIds, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据部门ID和岗位编码获取用户信息
	 *
	 * @param postCode   岗位编码
	 * @param deptIdList 部门id列表
	 * @param from
	 * @return {@link R<List<SysUser>>}
	 */
	@PostMapping("/user/listUserByDept")
	R<List<SysUser>> listUserByDept(@RequestParam("postCode") String postCode, @RequestBody List<Integer> deptIdList, @RequestHeader(SecurityConstants.FROM) String from);

	@GetMapping("/user/getUserNamesByPost")
	R<List<String>> getUserNamesByPost(@RequestParam(value = "deptId", required = false) Integer deptId,
									   @RequestParam("postCode") String postCode,
									   @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据部门ID和岗位ID获取用户信息
	 *
	 * @param query 查询
	 *              根据部门ID和岗位ID获取用
	 * @return {@link R<List<SysUser>>}
	 */
	@PostMapping("/user/listUserByPost")
	R<List<SysUser>> listUserByPost(@RequestBody PostQuery query, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 用户通过部门id查询列表
	 *
	 * @param query 查询
	 * @param from  内部调用
	 * @return {@link R<List<SysUser>>}
	 */
	@ApiOperation(value = "根据部门ID集合获取用户", notes = "根据部门ID集合获取用户")
	@PostMapping("/user/listUserByDeptIds")
	R<List<SysUser>> listUserByDeptIds(@RequestBody UserDeptQuery query, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据角色标识及租户ID获取用户信息
	 *
	 * @param query 查询
	 * @param from  从
	 * @return {@link R<List<SysUser>>}
	 */
	@ApiOperation(value = "根据角色标识及租户ID获取用户信息", notes = "根据角色标识及租户ID获取用户信息")
	@GetMapping("/user/listUserByRoleCode")
	R<List<SysUser>> listUserByRoleCode(@SpringQueryMap UserRoleQuery query, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 获取用户信息
	 *
	 * @param tenantId
	 * @param userName
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "获取用户信息", notes = "获取用户信息")
	@GetMapping("/user/simpleInfo")
	R<SysUser> simpleInfo(@RequestParam("tenantId") Integer tenantId, @RequestParam("userName") String userName, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据登录用户名获取用户集
	 *
	 * @param usernames 登录用户名集
	 * @param tenantId  租户信息
	 * @param from      内部调用标识
	 * @return 用户信息
	 */
	@ApiOperation(value = "根据用户名集获取对应的用户信息集", notes = "根据用户名集获取对应的用户信息集")
	@GetMapping("/user/getUserByUsernames")
	R<Map<String, SysUser>> getUserByUsernames(@RequestParam("usernames") String usernames, @RequestParam("tenantId") String tenantId, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据用户id集获取对应的用户信息
	 *
	 * @param userIds  用户id集
	 * @param tenantId 租户id
	 * @param from     内部调用标识
	 * @return 用户信息集
	 */
	@ApiOperation(value = "根据用户id集获取对应的用户信息", notes = "根据用户id集获取对应的用户信息")
	@GetMapping("/user/getUserByUserIds")
	R<Map<String, SysUser>> getUserByUserIds(@RequestParam("userIds") String userIds, @RequestParam("tenantId") String tenantId, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询用户列表
	 *
	 * @param query 查询条件
	 * @param from  内部调用标识
	 * @return 用户列表
	 */
	@GetMapping("/user/findUsers")
	@ApiOperation(value = "查询用户列表", notes = "查询用户列表")
	R<List<SysUser>> findUsers(@SpringQueryMap UsersQuery query, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据员工编号批量查询用户
	 *
	 * @param userNumbers 员工编号
	 * @param from        内部调用
	 * @return {@link R}<{@link Map}<{@link String}, {@link SysUser}>>
	 */
	@ApiOperation(value = "根据员工编号批量查询用户", notes = "根据员工编号批量查询用户")
	@GetMapping("/user/listUserByUserNumber")
	R<Map<String, SysUser>> listUserByUserNumber(@RequestParam("userNumbers") String userNumbers, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据用户名批量查询用户
	 *
	 * @param userNameList 用户名单
	 * @param from         从
	 * @return {@link R}<{@link List}<{@link SysUser}>>
	 */
	@ApiOperation(value = "根据用户名批量查询用户", notes = "根据用户名批量查询用户")
	@PostMapping("/user/selectBatchUserByUserName")
	R<List<SysUser>> selectBatchUserByUserName(@RequestBody List<String> userNameList, @RequestHeader(SecurityConstants.FROM) String from);


	/**
	 * 用户通过usernames查询列表
	 *
	 * @param userNameList 查询
	 * @param from         内部调用
	 * @return {@link R<List<SysUser>>}
	 */
	@ApiOperation(value = "根据所有用户集合获取用户", notes = "根据所有用户集合获取用户")
	@PostMapping("/user/selectAmibaUserName")
	R<List<SysUser>> selectAmibaUserName(@RequestBody List<String> userNameList, @RequestHeader(SecurityConstants.FROM) String from);


	/**
	 * 根据部门id 姓名/邮箱/手机号 查询用户列表
	 *
	 * @param deptId    部门id
	 * @param queryName 查询条件
	 * @param from      内部调用标识
	 * @return 用户信息集
	 */
	@ApiOperation(value = "根据用户id集获取对应的用户信息", notes = "根据用户id集获取对应的用户信息")
	@GetMapping("/user/getUserListByQuery")
	R<List<SysUser>> getUserListByQuery(@RequestParam("deptId") Integer deptId, @RequestParam("queryName") String queryName, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据角色标识查询用户取最新时间
	 *
	 * @param role 角色标识
	 * @param from 内部调用标识
	 * @return 用户信息集
	 */
	@ApiOperation(value = "根据角色标识查询用户取最新时间", notes = "根据角色标识查询用户取最新时间")
	@GetMapping("/user/getUserListByRoleDesc")
	R<List<SysUser>> getUserListByRoleDesc(@RequestParam("role") String role, @RequestParam("tenantId") Integer tenantId, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 获取部门下所有人员信息
	 *
	 * @param ids 部门ID集合
	 * @return R<List < SysUser>>
	 */
	@ApiOperation(value = "根据部门ID集合获取部门下所有人员信息")
	@PostMapping("/user/getUserByDeptIdList")
	R<List<SysUser>> getUserByDeptIdList(@RequestBody List<String> ids);

	/**
	 * 分页查询用户 远程调用
	 *
	 * @param dto 查询参数列表
	 * @return 用户集合
	 */
	@ApiOperation(value = "分页查询用户 远程调用")
	@GetMapping("/user/remotePage")
	R<QueryUserVO> getRemoteUserPage(@SpringQueryMap QueryUserDTO dto);

	/**
	 * 根据用户Id获取角色code集合
	 *
	 * @param userId 查询参数列表
	 * @param from   内部调用标识
	 * @return 用户集合
	 */
	@ApiOperation(value = "根据用户Id获取角色code集合")
	@GetMapping("/user/getRoleCodeListByUserId")
	R<List<String>> getRoleCodeListByUserId(@RequestParam("userId") String userId, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 通过条件查询用户 内部调用
	 *
	 * @param sysUser sysUser
	 * @param from    从
	 * @return {@link R}<{@link List}<{@link SysUser}>>
	 */
	@ApiOperation(value = "根据条件批量查询用户", notes = "根据用户名批量查询用户")
	@PostMapping("/user/seletUserList")
	R<List<SysUser>> seletUserList(@RequestBody SysUser sysUser, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询当前运营管理员下的所有业务员
	 *
	 * @param mapJson
	 * @param from    内部调用标识
	 * @return 用户集合
	 */
	@ApiOperation(value = "查询当前运营管理员下的所有业务员")
	@GetMapping("/user/getSalesmanList")
	List<UserVO> getSalesmanList(@RequestParam("mapJson") String mapJson, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据角色标识分页查询用户支持模糊搜索用户名称
	 *
	 * @param userListByRolePageDTO		条件
	 * @param from    内部调用标识
	 * @return 用户集合
	 */
	@ApiOperation(value = "根据角色标识分页查询用户支持模糊搜索用户名称")
	@GetMapping("/user/getUserListByRolePage")
	R<SysUserPageVO> getUserListByRolePage(@RequestBody UserListByRolePageDTO userListByRolePageDTO, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 获取指定角色的成员用户
	 *
	 * @param roleCodes 角色列表
	 * @param from    内部调用标识
	 * @return 用户集合
	 */
	@ApiOperation(value = "获取指定角色的成员用户")
	@PostMapping("/user/userByRoleCodes")
	R<List<UserVO>> userByRoleCodes(@RequestBody List<String> roleCodes, @RequestHeader(SecurityConstants.FROM) String from);
}

/*	*//**
	 * 查询当前运营管理员下的所有业务员
	 * @param  mapJson
	 * @param from 内部调用标识
	 * @return 用户集合
	 *//*
	@ApiOperation(value = "查询当前运营管理员下的所有业务员")
	@GetMapping("/user/getSalesmanList")
	R<Page<UserVO>> getSalesmanList(@RequestParam("mapJson") String mapJson, @RequestHeader(SecurityConstants.FROM) String from);
}*/
