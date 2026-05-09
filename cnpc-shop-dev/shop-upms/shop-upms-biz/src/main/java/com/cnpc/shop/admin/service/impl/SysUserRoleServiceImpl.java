package com.cnpc.shop.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysUserRole;
import com.cnpc.shop.admin.mapper.SysUserRoleMapper;
import com.cnpc.shop.admin.service.SysUserRoleService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 用户角色表 服务实现类
 * </p>
 *
 * @author shop
 * @since 2017-10-29
 */
@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRole> implements SysUserRoleService {

	/**
	 * 根据用户Id删除该用户的角色关系
	 * @param userId 用户ID
	 * @return boolean
	 * @author 寻欢·李
	 * @date 2017年12月7日 16:31:38
	 */
	@Override
	public Boolean deleteByUserId(Integer userId) {
		return baseMapper.deleteByUserId(userId);
	}

	/**
	 * 根据用户Id获取角色code集合
	 *
	 * @param userId 用户Id
	 * @return 用户角色code集合
	 */
	@Override
	public List<String> getRoleCodeListByUserId(String userId) {
		return baseMapper.getRoleCodeListByUserId(userId);
	}

}
