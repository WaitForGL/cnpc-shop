package com.cnpc.shop.admin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysUserQuited;
import com.cnpc.shop.admin.mapper.SysDeptMapper;
import com.cnpc.shop.admin.mapper.SysUserMapper;
import com.cnpc.shop.admin.mapper.SysUserQuitedMapper;
import com.cnpc.shop.admin.service.SysUserQuitedService;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.common.sequence.sequence.Sequence;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class SysUserQuitedServiceImpl extends ServiceImpl<SysUserQuitedMapper, SysUserQuited> implements SysUserQuitedService {

	@Autowired
	private SysUserQuitedMapper sysUserQuitedMapper;

	@Autowired
	private SysUserMapper sysUserMapper;

	@Autowired
	private SysDeptMapper sysDeptMapper;

	@Autowired
	private Sequence sequence;

	/**
	 * 获取员工离职列表
	 * @param sysUserQuited 员工离职查询信息
	 * @return List<SysUserQuited>
	 */
	@Override
	public IPage<SysUserQuited> getSysUserQuiteds(Page page, SysUserQuited sysUserQuited) {
		sysUserQuited.setTenantId(SecurityUtils.getUser().getTenantId());
		return this.sysUserQuitedMapper.getSysUserQuiteds(page, sysUserQuited);
	}

	/**
	 * 重新入职
	 * @param sysUserQuited 员工离职信息
	 */
	@Override
	public void reEntry(SysUserQuited sysUserQuited) {
		this.sysUserMapper.updateDelFlag(sysUserQuited.getUserId(), "0");
	}
}
