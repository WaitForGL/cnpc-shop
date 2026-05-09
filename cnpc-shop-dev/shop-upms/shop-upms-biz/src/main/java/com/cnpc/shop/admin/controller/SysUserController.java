package com.cnpc.shop.admin.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.*;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.query.*;
import com.cnpc.shop.admin.api.vo.*;
import com.cnpc.shop.admin.service.SysDeptService;
import com.cnpc.shop.admin.service.SysUserService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.data.tenant.TenantContextHolder;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.common.security.util.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author shop
 * @date 2018/12/16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/user")
@Api(value = "user", tags = "用户管理模块")
public class SysUserController {

	private final SysUserService userService;
	private final SysDeptService deptService;

	@Inner
	@GetMapping("/info/{username}")
	public R info(@PathVariable String username) {
		SysUser user = userService.getOne(Wrappers.<SysUser>query().lambda().eq(SysUser::getUsername, username)
				.eq(SysUser::getTenantId, TenantContextHolder.getTenantId()));
		if (user == null) {
			return R.failed(null, String.format("用户信息为空 %s", username));
		}
		return R.ok(userService.findUserInfo(user));
	}

    /**
     * 获取用户信息
     * @param tenantId
     * @param userName
     * @return
     */
    @Inner
    @ApiOperation(value = "获取用户信息", notes = "获取用户信息")
    @GetMapping("/simpleInfo")
    public R<SysUser> simpleInfo(@RequestParam("tenantId")Integer tenantId, @RequestParam("userName") String userName) {
        TenantContextHolder.setTenantId(tenantId);
        SysUser user = userService.getOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, userName)
                .eq(SysUser::getTenantId, tenantId));
        return R.ok(user);
    }

	/**
	 * 查看员工资料
	 * @return
	 */
	@ApiOperation(value = "查看员工资料", notes = "查看员工资料")
	@GetMapping("/getInfoById/{userId}")
	public R<UserInfo> getInfoById(@PathVariable String userId) {
		SysUser user = userService.getOne(Wrappers.<SysUser>lambdaQuery()
				.eq(SysUser::getTenantId, TenantContextHolder.getTenantId())
				.eq(SysUser::getUserId, Integer.parseInt(userId)));
		if (user == null) {
			return R.failed(null, "用户信息为空 %s");
		}
		return R.ok(userService.findUserInfo(user));
	}

	/**
	 * 移动端-通讯录列表
	 *
	 * @param page
	 * @return
	 */
	@ApiOperation(value = "移动端-通讯录列表", notes = "移动端-通讯录列表")
	@GetMapping("/pageMobile")
	public R<Page<SysUser>> pageMobile(Page<SysUser> page, UsersQuery query) {
		return R.ok(userService.pageMobile(page, query));
	}

	/**
	 * 获取指定用户全部信息
	 *
	 * @return 用户信息
	 */
	@Inner
	@PostMapping("/getUserRoleinfo")
	public R<List<String>> getUserRoleinfo(@RequestBody UserRoleQuery userRoleQuery) {
		List<String> userNameList = userService.getUserRoleinfo(userRoleQuery);
		return R.ok(userNameList);
	}

	/**
	 * 获取当前用户全部信息
	 *
	 * @return 用户信息
	 */
	@GetMapping(value = {"/info"})
	public R info() {
		String username = SecurityUtils.getUser().getUsername();
		SysUser user = userService.getOne(Wrappers.<SysUser>query().lambda().eq(SysUser::getUsername, username)
				.eq(SysUser::getTenantId, TenantContextHolder.getTenantId()));
		if (user == null) {
			return R.failed(null, "获取当前用户信息失败");
		}
		return R.ok(userService.findUserInfo(user));
	}

	/**
	 * 通过ID查询用户信息
	 *
	 * @param id ID
	 * @return 用户信息
	 */
	@GetMapping("/{id}")
	public R user(@PathVariable Integer id) {
		return R.ok(userService.selectUserVoById(id));
	}

	/**
	 * 通过ID查询用户信息
	 *
	 * @param id ID
	 * @return 用户信息
	 */
	@Inner
	@GetMapping("/getUserInfoById/{id}")
	public R getUserInfoById(@PathVariable Integer id) {
		return R.ok(userService.selectUserVoById(id));
	}

	/**
	 * 根据用户名查询用户信息
	 *
	 * @param username 用户名
	 * @return
	 */
	@GetMapping("/details/{username}")
	public R user(@PathVariable String username) {
		SysUser condition = new SysUser();
		condition.setUsername(username);
		return R.ok(userService.queryUserInfo(condition));
	}

	/**
	 * 删除用户信息
	 *
	 * @param id ID
	 * @return R
	 */
	@SysLog("删除用户信息")
	@DeleteMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('sys_user_del')")
	@ApiOperation(value = "删除用户", notes = "根据ID删除用户")
	@ApiImplicitParam(name = "id", value = "用户ID", required = true, dataType = "int", paramType = "path")
	public R userDel(@PathVariable Integer id) {
		SysUser sysUser = userService.getById(id);
		return R.ok(userService.deleteUserById(sysUser));
	}

	/**
	 * 添加用户
	 *
	 * @param userDto 用户信息
	 * @return success/false
	 */
	@SysLog("添加用户")
	@PostMapping
	@PreAuthorize("@pms.hasPermission('sys_user_add')")
	public R user(@RequestBody UserDTO userDto) {
		return R.ok(userService.saveUser(userDto));
	}

	/**
	 * 更新用户信息
	 *
	 * @param userDto 用户信息
	 * @return R
	 */
	@SysLog("更新用户信息")
	@PutMapping
	@PreAuthorize("@pms.hasPermission('sys_user_edit')")
	public R updateUser(@Valid @RequestBody UserDTO userDto) {
		return R.ok(userService.updateUser(userDto));
	}

	/**
	 * 密码修改检测
	 *
	 * @return R
	 */
	@GetMapping("/password/checkStatus")
	public R<CheckPasswordStatusVO> checkStatus() {
		return R.ok(userService.checkStatus());
	}


	/**
	 * 分页查询用户
	 *
	 * @param page    参数集
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@GetMapping("/page")
	public R getUserPage(Page page, UserDTO userDTO) {
		return R.ok(userService.getUsersWithRolePage(page, userDTO));
	}

	/**
	 * 分页查询用户
	 *
	 * @param dto 查询参数列表
	 * @return 用户集合
	 */
	@GetMapping("/remotePage")
	public R<QueryUserVO> getRemoteUserPage(QueryUserDTO dto) {
		return R.ok(userService.getRemoteUserPage(dto));
	}

	/**
	 * 分页查询用户
	 *
	 * @param page    参数集
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@GetMapping("/appraiseUserpage")
	public R appraiseUserpage(Page page, AppraiseUserDTO userDTO) {
		return R.ok(userService.appraiseUserpage(page, userDTO));
	}

	/**
	 * 分页查询用户
	 *
	 * @param page    参数集
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@GetMapping("/superviseUserPage")
	public R superviseUserPage(Page page, AppraiseUserDTO userDTO) {
		return R.ok(userService.superviseUserPage(page, userDTO));
	}

	/**
	 * 列表查询用户
	 *
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@Inner
	@PostMapping("/superviseUserList")
	public R superviseUserList(@RequestBody AppraiseUserDTO userDTO) {
		return R.ok(userService.superviseUserList(userDTO));
	}

	/**
	 * 列表查询用户
	 *
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@PostMapping("/superviseUsers")
	public R superviseUsers(@RequestBody AppraiseUserDTO userDTO) {
		return R.ok(userService.superviseUserList(userDTO));
	}

	/**
	 * 修改个人信息
	 *
	 * @param userDto userDto
	 * @return success/false
	 */
	@SysLog("修改个人信息")
	@ApiOperation(value = "修改个人信息", notes = "修改个人信息")
	@PutMapping("/edit")
	public R updateUserInfo(@Valid @RequestBody UserDTO userDto) {
		return userService.updateUserInfo(userDto);
	}

	/**
	 * @param username 用户名称
	 * @return 上级部门用户列表
	 */
	@GetMapping("/ancestor/{username}")
	public R listAncestorUsers(@PathVariable String username) {
		return R.ok(userService.listAncestorUsers(username));
	}

	/**
	 * 分页查询用户
	 *
	 * @param page   参数集
	 * @param roleId 角色id
	 * @return 用户集合
	 */
	@PostMapping("/userListByRoleId")
	public R userListByRoleId(Page page, String roleId) {
		return R.ok(userService.userListByRoleId(page, roleId));
	}

	/**
	 * 根据角色ID获取用户信息
	 *
	 * @param roleId 角色ID
	 * @return R<List < SysUser>>
	 */
	@GetMapping("/getUserListByRoleId/{roleId}")
	@Inner
	public R<List<SysUser>> getUserListByRoleId(@PathVariable("roleId") String roleId) {
		return R.ok(userService.getUserListByRoleId(roleId));
	}

	/**
	 * 通过角色编码查询用户列表
	 *
	 * @param roleCode 角色编码
	 * @return R<List < SysUser>>
	 */
	@GetMapping("/userListByRoleCode")
	@Inner
	public R<List<SysUser>> userListByRoleCode(@RequestParam("roleCode") String roleCode) {
		return R.ok(userService.userListByRoleCode(roleCode));
	}

	/**
	 * 根据角色ID获取用户信息
	 *
	 * @param id 岗位ID
	 * @return R<List < SysUser>>
	 */
	@GetMapping("/getUserListByPostId/{id}")
	@Inner
	public R<List<SysUser>> getUserListByPostId(@PathVariable("id") Long id) {
		return R.ok(userService.getUserListByPostId(id));
	}

	/**
	 * 批量查询-- 通过username查询
	 *
	 * @param username 用户名 逗号隔开
	 * @return R
	 */
	@GetMapping("/getUserNames")
	public R<Map<String, String>> getUserNames(@RequestParam("username") String username) {
		return R.ok(userService.getUserNames(username));
	}

	/**
	 * 批量查询-- 通过username查询
	 *
	 * @param username 用户名 逗号隔开
	 * @return R
	 */
	@Inner
	@GetMapping("/getTenantUserNames")
	public R<Map<String, String>> getTenantUserNames(@RequestParam("username") String username, @RequestParam("tenantId") String tenantId) {
		return R.ok(userService.getTenantUserNames(username, tenantId));
	}

	/**
	 * 通过条件查询用户
	 *
	 * @param sysUser 用户对象
	 * @return R
	 */
	@Inner
	@PostMapping("/seletUserList")
	public R<List<SysUser>> seletUserList(@RequestBody SysUser sysUser) {
		return R.ok(userService.list(Wrappers.<SysUser>lambdaQuery()
				.eq(ObjectUtil.isNotEmpty(sysUser.getGender()), SysUser::getGender, sysUser.getGender())
				.eq(ObjectUtil.isNotEmpty(sysUser.getMaritalStatus()), SysUser::getMaritalStatus, sysUser.getMaritalStatus())
				.eq(ObjectUtil.isNotEmpty(sysUser.getTenantId()), SysUser::getTenantId, sysUser.getTenantId())
		));
	}

	/**
	 * 获取当前租户的所有用户
	 *
	 * @return R
	 */
	@GetMapping("/getUserList")
	public R getUserList(SysUser sysUser) {
		List<SysUser> sysUsers = this.userService.list(Wrappers.<SysUser>lambdaQuery()
				.eq(sysUser.getDeptId() != null, SysUser::getDeptId, sysUser.getDeptId()));
		return R.ok(sysUsers);
	}

	/**
	 * 小程序更新密码
	 *
	 * @param userInfoDTO 用户信息
	 * @return {@link R}
	 */
	@ApiOperation(value = "修改密码", notes = "修改密码")
	@PutMapping("/updatePassword")
	public R updatePassword(@RequestBody UserInfoDTO userInfoDTO) {
		return userService.updatePassword(userInfoDTO);
	}

	/**
	 * 小程序修改手机号
	 *
	 * @param userInfoDTO 用户信息
	 * @return {@link R}
	 */
	@ApiOperation(value = "修改手机号", notes = "修改手机号")
	@PutMapping("/updatePhone")
	public R updatePhone(@RequestBody UserInfoDTO userInfoDTO) {
		return userService.updatePhone(userInfoDTO);
	}

	@GetMapping("/checkMobile/{phone}")
	@ApiOperation(value = "检验手机号是否唯一", notes = "检验手机号是否唯一")
	public R checkMobile(@PathVariable String phone) {
		if (CharSequenceUtil.isBlank(phone)) {
			return R.failed("手机号填写为空");
		}
		SysUser sysUserQuery = new SysUser();
		sysUserQuery.setPhone(phone);
		SysUser sysUser = userService.queryUserInfo(sysUserQuery);
		if (ObjectUtil.isNotEmpty(sysUser)) {
			return R.failed("手机号重复");
		}
		return R.ok();
	}

	/**
	 * 获取员工列表（离职使用）
	 *
	 * @return R
	 */
	@ApiOperation(value = "获取员工列表（离职使用）", notes = "获取员工列表（离职使用）")
	@GetMapping("/getListByQuit")
	public R getListByQuit(SysUser sysUser, Page page) {
		sysUser.setTenantId(SecurityUtils.getUser().getTenantId());
		return R.ok(this.userService.getListByQuit(page, sysUser));
	}

	/**
	 * 根据用户 获取文件外链
	 *
	 * @param name 用户名
	 */
	@Inner
	@GetMapping("/url")
	public R<Map<String, String>> getUrl(@RequestParam("name") String name, @RequestParam("tenantId") String tenantId) {
		return R.ok(userService.getUrl(name, tenantId));
	}

	@Inner
	@GetMapping("/getNameByDeptIdAndRoleId")
	public R<List<String>> getNameByDeptIdAndRoleId(@RequestParam("deptId") String deptId, @RequestParam("roleId") String roleId) {
		return R.ok(this.userService.getNameByDeptIdAndRoleId(deptId, roleId));
	}

	/**
	 * 检查当前用户是否是管理员部门-小程序
	 *
	 * @return {@link R}
	 */
	@GetMapping("/checkUserRole")
	public R checkUserRole() {
		Integer[] roleArray = {10, 11};
		List<Integer> rolesList = Arrays.stream(roleArray).collect(Collectors.toList());
		List<Integer> roles = SecurityUtils.getRoles();
		List<Integer> clone = (List<Integer>) ((ArrayList<Integer>) roles).clone();
		roles.removeAll(rolesList);
		clone.removeAll(roles);
		return R.ok(ObjectUtils.isNotEmpty(clone));
	}

	/**
	 * 获取分公司下该角色的人
	 *
	 * @param deptId 分公司下部门
	 * @param roleId 角色ID
	 * @return R<List < String>>
	 */
	@Inner
	@ApiOperation(value = "获取分公司下该角色的人")
	@GetMapping("/getUserNameByRoleId")
	public R<List<String>> getUserNameByRoleId(@RequestParam("deptId") Integer deptId, @RequestParam("roleId") Integer roleId) {
		return R.ok(userService.getUserNameByRoleId(deptId, roleId));
	}

	/**
	 * 获取部门负责人
	 *
	 * @param deptId 部门ID
	 * @return R<List < SysUser>>
	 */
	@Inner
	@ApiOperation(value = "获取分公司下该角色的人")
	@GetMapping("/getDeptLeader")
	public R<List<SysUser>> getDeptLeader(@RequestParam("deptId") Integer deptId) {
		return R.ok(userService.getDeptLeader(deptId));
	}

	/**
	 * 获取部门下所有人员信息
	 *
	 * @param deptId 部门ID
	 * @return R<List < SysUser>>
	 */
	@Inner
	@ApiOperation(value = "获取部门下所有人员信息")
	@GetMapping("/getUserByDeptId")
	public R<List<SysUser>> getUserByDeptId(@RequestParam("deptId") String deptId) {
		return R.ok(this.userService.list(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getDeptId, deptId)));
	}

	/**
	 * 获取部门下所有人员信息
	 *
	 * @param ids 部门ID集合
	 * @return R<List < SysUser>>
	 */
	@ApiOperation(value = "根据部门ID集合获取部门下所有人员信息")
	@PostMapping("/getUserByDeptIdList")
	public R<List<SysUser>> getUserByDeptIdList(@RequestBody List<String> ids) {
		if (ObjectUtil.isEmpty(ids)) {
			return R.ok(new ArrayList<>());
		}
		return R.ok(this.userService.list(Wrappers.<SysUser>lambdaQuery().in(SysUser::getDeptId, ids)));
	}

	/**
	 * 获取部门下所有人员信息
	 *
	 * @param deptId 部门id
	 * @return R<List < SysUser>>
	 */
	@ApiOperation(value = "获取部门下所有人员信息-外部接口")
	@GetMapping("/getAllUserByDeptId")
	public R<List<SysUser>> getAllUserByDeptId(@RequestParam("deptId") String deptId) {
		return R.ok(this.userService.list(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getDeptId, deptId)));
	}

	/**
	 * 获取部门下所有人员信息
	 *
	 * @param deptIds 部门id集 ","分割
	 * @return R<List < SysUser>>
	 */
	@Inner
	@ApiOperation(value = "获取部门下所有人员信息")
	@GetMapping("/getAllUserByDeptIds")
	public R<List<UserRolePostVO>> getAllUserByDeptIds(@RequestParam("deptIds") String deptIds) {
		return R.ok(userService.listUserRolePost(StrUtil.split(deptIds, StringPool.COMMA.charAt(0))));
	}

	/**
	 * 根据部门ID和岗位编码获取用户信息
	 *
	 * @param postCode   岗位编码
	 * @param deptIdList 部门id列表
	 * @return {@link R<List<SysUser>>}
	 */
	@ApiOperation(value = "根据部门ID和岗位编码获取用户信息", notes = "根据部门ID和岗位编码获取用户信息")
	@PostMapping("/listUserByDept")
	@Inner
	public R<List<SysUser>> listUserByDept(@RequestParam("postCode") String postCode, @RequestBody List<Integer> deptIdList) {
		return R.ok(userService.listUserByDept(postCode, deptIdList));
	}

	/**
	 * 分页查询用户（不带数据权限）
	 *
	 * @param page    参数集
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@GetMapping("/getUserPageNoRole")
	@ApiOperation(value = "分页查询用户（不带数据权限）", notes = "分页查询用户（不带数据权限）")
	public R getUserPageNoRole(Page page, UserDTO userDTO) {
		return R.ok(userService.getUsersNoRolePage(page, userDTO));
	}

	/**
	 * 查询用户列表
	 *
	 * @param query 查询过滤条件
	 * @return 用户列表
	 */
	@Inner
	@GetMapping("/findUsers")
	@ApiOperation(value = "查询用户列表", notes = "查询用户列表")
	public R<List<SysUser>> findUsers(UsersQuery query) {
		//列表查询
		List<SysUser> list = userService.list(Wrappers.<SysUser>lambdaQuery()
				.eq(SysUser::getTenantId, query.getTenantId())
				.eq(ObjectUtil.isNotNull(query.getDeptId()), SysUser::getDeptId, query.getDeptId())
				.between(ObjectUtil.isNotNull(query.getJoinedDateStart()) && ObjectUtil.isNotNull(query.getJoinedDateEnd()), SysUser::getJoinedDate, query.getJoinedDateStart(), query.getJoinedDateEnd())
				.like(StrUtil.isNotBlank(query.getFullname()), SysUser::getFullname, query.getFullname()));
		return R.ok(list);
	}

	/**
	 * 判断登录人是否在某个岗位
	 *
	 * @param query 查询
	 * @return {@link R}
	 */
	@ApiOperation(value = "判断登录人是否在某个岗位", notes = "判断登录人是否在某个岗位")
	@GetMapping("/checkPostExistUser")
	public R checkPostExistUser(UserPostQuery query) {
		return userService.checkPostExistUser(query);
	}


	/**
	 * 根据岗位部门获取人员
	 *
	 * @return R<List < String>>
	 */
	@Inner
	@GetMapping("/getUserNamesByPost")
	@ApiOperation(value = "根据岗位部门获取人员")
	public R<List<String>> getUserNamesByPost(@RequestParam(value = "deptId", required = false) Integer deptId,
											  @RequestParam("postCode") String postCode) {
		return R.ok(this.userService.getUserNamesByPost(deptId, postCode));
	}

	/**
	 * 根据部门ID和岗位ID获取用户信息
	 *
	 * @param query 查询
	 * @return {@link R<List<SysUser>>}
	 */
	@ApiOperation(value = "根据部门ID和岗位ID获取用户信息", notes = "根据部门ID和岗位ID获取用户信息")
	@PostMapping("/listUserByPost")
	@Inner
	public R<List<SysUser>> listUserByPost(@RequestBody PostQuery query) {
		return R.ok(userService.listUserByPost(query));
	}

	/**
	 * 用户通过部门id查询列表
	 *
	 * @param query 查询
	 * @return {@link R<List<SysUser>>}
	 */
	@ApiOperation(value = "根据部门ID集合获取用户信息", notes = "根据部门ID集合获取用户信息")
	@PostMapping("/listUserByDeptIds")
	@Inner
	public R<List<SysUser>> listUserByDeptIds(@RequestBody UserDeptQuery query) {
		return R.ok(userService.listUserByDeptIds(query));
	}

	/**
	 * 根据角色标识及租户ID获取用户信息
	 *
	 * @param userRoleQuery 用户角色查询
	 * @return {@link R<List<SysUser>>}
	 */
	@ApiOperation(value = "根据角色标识及租户ID获取用户信息")
	@GetMapping("/listUserByRoleCode")
	@Inner
	public R<List<SysUser>> listUserByRoleCode(UserRoleQuery userRoleQuery) {
		return R.ok(userService.listUserByRoleCode(userRoleQuery));
	}

	/**
	 * 手机更新用户
	 *
	 * @param dto dto
	 * @return {@link R}<{@link Boolean}>
	 */
	@SysLog("移动端修改用户信息")
	@ApiOperation(value = "移动端修改用户信息", notes = "移动端修改用户信息")
	@PutMapping("/mobileUpdateUser")
	public R<Boolean> mobileUpdateUser(@RequestBody MobileUpdateUserDTO dto) {
		String username = SecurityUtils.getUser().getUsername();
		dto.setUsername(username);
		return userService.mobileUpdateUser(dto);
	}

	/**
	 * 根据登录用户名集获取用户集
	 *
	 * @param usernames 登录用户名
	 * @param tenantId  租户id
	 * @return 用户集
	 */
	@Inner
	@ApiOperation(value = "根据用户名集获取对应的用户信息集", notes = "根据用户名集获取对应的用户信息集")
	@GetMapping("/getUserByUsernames")
	public R<Map<String, SysUser>> getUserByUsernames(@RequestParam("usernames") String usernames, @RequestParam("tenantId") String tenantId) {
		return R.ok(userService.getUserByUsernames(usernames, tenantId));
	}

	/**
	 * 根据用户id集获取对应的用户信息
	 *
	 * @param userIds  用户id集
	 * @param tenantId 租户id
	 * @return 用户信息集
	 */
	@Inner
	@ApiOperation(value = "根据用户id集获取对应的用户信息", notes = "根据用户id集获取对应的用户信息")
	@GetMapping("/getUserByUserIds")
	R<Map<String, SysUser>> getUserByUserIds(@RequestParam("userIds") String userIds, @RequestParam("tenantId") String tenantId) {
		return R.ok(userService.getUserByUserIds(userIds, tenantId));
	}

	/**
	 * 根据用户名批量查询用户
	 *
	 * @param userNameList 用户名单
	 * @return {@link R}<{@link List}<{@link SysUser}>>
	 */
	@Inner
	@PostMapping("/selectAmibaUserName")
	@ApiOperation(value = "阿米巴根据用户名批量查询用户", notes = "阿米巴根据用户名批量查询用户")
	public R<List<SysUser>> selectAmibaUserName(@RequestBody List<String> userNameList) {
		return R.ok(userService.list(Wrappers.<SysUser>lambdaQuery().in(CollUtil.isNotEmpty(userNameList), SysUser::getUsername, userNameList)));
	}

	/**
	 * 根据员工编号批量查询用户
	 *
	 * @param userNumbers 用户数量
	 * @return {@link R}<{@link Map}<{@link String}, {@link SysUser}>>
	 */
	@Inner
	@GetMapping("/listUserByUserNumber")
	@ApiOperation(value = "根据员工编号批量查询用户", notes = "根据员工编号批量查询用户")
	public R<Map<String, SysUser>> listUserByUserNumber(@RequestParam("userNumbers") String userNumbers) {
		String[] userNumberArray = userNumbers.split(StringPool.COMMA);
		List<SysUser> userList = userService.list(Wrappers.<SysUser>lambdaQuery().in(SysUser::getUsernumber, Arrays.stream(userNumberArray).collect(Collectors.toList())));
		return R.ok(userList.stream().collect(Collectors.toMap(SysUser::getUsernumber, Function.identity())));
	}

	/**
	 * 根据用户名批量查询用户
	 *
	 * @param userNameList 用户名单
	 * @return {@link R}<{@link List}<{@link SysUser}>>
	 */
	@Inner
	@PostMapping("/selectBatchUserByUserName")
	@ApiOperation(value = "根据用户名批量查询用户", notes = "根据用户名批量查询用户")
	public R<List<SysUser>> selectBatchUserByUserName(@RequestBody List<String> userNameList) {
		return R.ok(userService.list(Wrappers.<SysUser>lambdaQuery().in(CollUtil.isNotEmpty(userNameList), SysUser::getUsername, userNameList)));
	}

	/**
	 * 根据部门id 姓名/邮箱/手机号 查询用户列表
	 *
	 * @param deptId    部门id
	 * @param queryName 查询条件
	 * @return 用户信息集
	 */
	@Inner
	@ApiOperation(value = "根据部门id 姓名/邮箱/手机号 查询用户列表", notes = "根据部门id 姓名/邮箱/手机号 查询用户列表")
	@GetMapping("/getUserListByQuery")
	R<List<SysUser>> getUserListByQuery(@RequestParam("deptId") Integer deptId, @RequestParam(value = "queryName", required = false) String queryName) {
		return R.ok(userService.getUserListByQuery(deptId, queryName));
	}

	/**
	 * 根据角色标识查询用户取最新时间
	 *
	 * @param role 角色标识
	 * @return 用户信息集
	 */
	@Inner
	@ApiOperation(value = "根据角色标识查询用户取最新时间", notes = "根据角色标识查询用户取最新时间")
	@GetMapping("/getUserListByRoleDesc")
	R<List<SysUser>> getUserListByRoleDesc(@RequestParam("role") String role, @RequestParam("tenantId") Integer tenantId) {
		return R.ok(userService.getUserListByRole(role, tenantId));
	}

	/**
	 * 根据角色标识分页查询用户支持模糊搜索用户名称
	 *
	 * @param userListByRolePageDTO 	查询条件
	 * @return 用户信息集
	 */
	@Inner
	@ApiOperation(value = "根据角色标识分页查询用户支持模糊搜索用户名称", notes = "根据角色标识分页查询用户支持模糊搜索用户名称")
	@PostMapping("/getUserListByRolePage")
	R<SysUserPageVO> getUserListByRolePage(@RequestBody UserListByRolePageDTO userListByRolePageDTO) {
		return R.ok(userService.getUserListByRolePage(userListByRolePageDTO));
	}


	/**
	 * 根据用户Id获取角色code集合
	 *
	 * @param userId 用户Id
	 * @return 用户角色code集合
	 */
	@Inner
	@ApiOperation(value = "根据用户Id获取角色code集合", notes = "根据用户Id获取角色code集合")
	@GetMapping("/getRoleCodeListByUserId")
	public R<List<String>> getRoleCodeListByUserId(@RequestParam("userId") String userId) {
		return R.ok(userService.getRoleCodeListByUserId(userId));
	}

	/**
	 * 获取上级部门下的所有人员信息
	 *
	 * @param deptId 部门id
	 * @return R<List < SysUser>>
	 */
	@ApiOperation(value = "获取上级部门下的所有人员信息")
	@GetMapping("/getSupperAllUserByDeptId")
	public R<List<SysUser>> getSupperAllUserByDeptId(@RequestParam("deptId") String deptId) {
		return R.ok(this.userService.getSupperAllUserByDeptId(deptId));
	}

	/**
	 * 分页查询用户(获取管理小组的成员用户)
	 *
	 * @param page    参数集
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@ApiOperation(value = "分页查询用户(获取管理小组的成员用户)", notes = "分页查询用户(获取管理小组的成员用户)")
	@GetMapping("/userPageByManagementTeamRole")
	public R<IPage<UserVO>> userPageByManagementTeamRole(Page page, UserDTO userDTO) {
		List<String> roleCodes = new ArrayList<>();
		// 获取管理小组的成员角色
		roleCodes.add("MANAGEMENT_TEAM");
		// 分页查询用户(获取指定角色的用户)
		return R.ok(userService.getUsersWithRolePageOnRoleCodes(page, userDTO, roleCodes));
	}

	/**
	 * 分页查询用户(获取采购品类初审的角色用户)
	 *
	 * @param page    参数集
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@ApiOperation(value = "分页查询用户(获取采购品类初审的角色用户)", notes = "分页查询用户(获取采购品类初审的角色用户)")
	@GetMapping("/userPageByRoleOperationPreRole")
	public R<IPage<UserVO>> userPageByRoleOperationPreRole(Page page, UserDTO userDTO) {
		List<String> roleCodes = new ArrayList<>();
		// 获取采购品类初审角色
		roleCodes.add("ROLE_OPERATION_PRE");
		// 分页查询用户(获取指定角色的用户)
		return R.ok(userService.getUsersWithRolePageOnRoleCodes(page, userDTO, roleCodes));
	}

	/**
	 * 分页查询用户(获取采购品类复核的角色用户)
	 *
	 * @param page    参数集
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@ApiOperation(value = "分页查询用户(获取采购品类复核的角色用户)", notes = "分页查询用户(获取采购品类复核的角色用户)")
	@GetMapping("/userPageByRoleOperationRevRole")
	public R<IPage<UserVO>> userPageByRoleOperationRevRole(Page page, UserDTO userDTO) {
		List<String> roleCodes = new ArrayList<>();
		// 获取采购品类复核角色
		roleCodes.add("ROLE_OPERATION_REV");
		// 分页查询用户(获取指定角色的用户)
		return R.ok(userService.getUsersWithRolePageOnRoleCodes(page, userDTO, roleCodes));
	}

	/**
	 * 分页查询用户(获取采购品类备审的角色用户)
	 *
	 * @param page    参数集
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@ApiOperation(value = "分页查询用户(获取采购品类备审的角色用户)", notes = "分页查询用户(获取采购品类备审的角色用户)")
	@GetMapping("/userPageByRoleOperationReaRole")
	public R<IPage<UserVO>> userPageByRoleOperationReaRole(Page page, UserDTO userDTO) {
		List<String> roleCodes = new ArrayList<>();
		// 获取采购品类备审角色
		roleCodes.add("ROLE_OPERATION_REA");
		// 分页查询用户(获取指定角色的用户)
		return R.ok(userService.getUsersWithRolePageOnRoleCodes(page, userDTO, roleCodes));
	}

	/**
	 * 获取指定角色的成员用户
	 *
	 * @param roleCodes    参数集
	 * @return 用户集合
	 */
	@ApiOperation(value = "获取指定角色的成员用户", notes = "获取指定角色的成员用户")
	@PostMapping("/userByRoleCodes")
	@Inner
	public R<List<UserVO>> userByRoleCodes(@RequestBody List<String> roleCodes) {
		return R.ok(userService.getUsersOnRoleCodes(roleCodes));
	}


	/**
	 * 获取用户列表
	 *
	 * @param sysUser 用户查询条件
	 * @return 用户集合
	 */
	@ApiOperation(value = "获取用户列表", notes = "获取用户列表")
	@GetMapping("/getSysUserList")
	public R<List<SysUser>> getSysUserList(SysUser sysUser) {
		return R.ok(userService.list(Wrappers.<SysUser>lambdaQuery()
				.select(SysUser::getUserId, SysUser::getUsername, SysUser::getFullname, SysUser::getDeptId)
				.eq(ObjectUtil.isNotNull(sysUser.getDeptId()), SysUser::getDeptId, sysUser.getDeptId())
		));
	}

	/**
	 * 分页查询用户无权限
	 *
	 * @param page    参数集
	 * @param userDTO 查询参数列表
	 * @return 用户集合
	 */
	@GetMapping("/pageNoPermission")
	public R pageNoPermission(Page page, UserDTO userDTO) {
		return R.ok(userService.getUsersWithRolePageNoPermission(page, userDTO));
	}

	/**
	 * 查询当前运营管理员下的所有业务员
	 *
	 * @param mapJson
	 * @return R
	 */
	@Inner(value = false)
	@GetMapping("/getSalesmanList")
	public List<UserVO> getSalesmanList(@RequestParam("mapJson") String mapJson) {
		return userService.getSalesmanList(mapJson);
	}

	@ApiOperation(value = "excel批量导入用户", notes = "excel批量导入用户")
	@SysLog("excel批量导入用户")
	@PostMapping("/importUser")
	public R<Void> importUser( @RequestPart("file") MultipartFile upload) {
		userService.importUser(upload);
		return R.ok();
	}
}