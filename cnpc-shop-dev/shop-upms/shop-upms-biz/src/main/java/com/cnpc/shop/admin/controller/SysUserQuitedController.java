package com.cnpc.shop.admin.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.*;
import com.cnpc.shop.admin.service.*;
import com.cnpc.shop.common.core.util.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 员工离职
 * @author zhaosida
 * @date 2021年07月08日08:58:36
 */
@RestController
@AllArgsConstructor
@RequestMapping("/userQuit")
@Api(value = "userQuit", tags = "用户离职管理模块")
public class SysUserQuitedController {

	private final SysUserQuitedService sysUserQuitedService;

	private final SysUserService sysUserService;

	private final SysDeptService sysDeptService;

	private final SysUserRoleService sysUserRoleService;

	private final SysRoleService sysRoleService;

	/**
	 * 分页查询
	 *
	 * @param page      分页对象
	 * @param sysUserQuited 资产信息表
	 * @return R
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/page")
	public R getSysUserQuitedPage(Page page, SysUserQuited sysUserQuited) {
		return R.ok(this.sysUserQuitedService.getSysUserQuiteds(page, sysUserQuited));
	}

	/**
	 * 详情查询
	 * @param id 主键
	 * @return R
	 */
	@ApiOperation(value = "详情查询")
	@GetMapping("/{id}")
	public R getById(@PathVariable("id") Integer id) {
		SysUserQuited sysUserQuited = this.sysUserQuitedService.getById(id);
		SysUser sysUser = this.sysUserService.getById(sysUserQuited.getUserId());
		sysUserQuited.setUserName(sysUser.getUsername());
		sysUserQuited.setFullName(sysUser.getFullname());
		SysDept sysDept = this.sysDeptService.getById(sysUser.getDeptId());
		sysUserQuited.setDeptName(sysDept.getName());

		List<SysUserRole> sysUserRoles = this.sysUserRoleService.list(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, sysUser.getUserId()));

		String roleName = "";
		for (SysUserRole sysUserRole : sysUserRoles) {
			SysRole sysRole = this.sysRoleService.getById(sysUserRole.getRoleId());
			roleName += sysRole.getRoleName() + ",";
		}

		sysUserQuited.setUserRoleName(roleName.substring(0, roleName.length() - 1));
		return R.ok(sysUserQuited);
	}

	/**
	 * 重新入职
	 * @return R
	 */
	@ApiOperation(value = "重新入职", notes = "重新入职")
	@PostMapping("/reEntry")
	public R reEntry(@RequestBody SysUserQuited sysUserQuited) {
		this.sysUserQuitedService.reEntry(sysUserQuited);
		return R.ok();
	}





}
