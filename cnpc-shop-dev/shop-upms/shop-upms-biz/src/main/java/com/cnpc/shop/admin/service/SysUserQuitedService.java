package com.cnpc.shop.admin.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.admin.api.entity.SysUserQuited;


public interface SysUserQuitedService extends IService<SysUserQuited> {

	/**
	 * 获取员工离职列表
	 * @param sysUserQuited 员工离职查询信息
	 * @return List<SysUserQuited>
	 */
	IPage<SysUserQuited> getSysUserQuiteds(Page page, SysUserQuited sysUserQuited);

	/**
	 * 重新入职
	 * @param sysUserQuited 员工离职信息
	 */
	void reEntry(SysUserQuited sysUserQuited);
}
