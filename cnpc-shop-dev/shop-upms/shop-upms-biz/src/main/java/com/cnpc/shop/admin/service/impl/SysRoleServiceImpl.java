package com.cnpc.shop.admin.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.constant.DeptConstant;
import com.cnpc.shop.admin.api.dto.UserByRoleDTO;
import com.cnpc.shop.admin.api.entity.*;
import com.cnpc.shop.admin.api.vo.RoleVO;
import com.cnpc.shop.admin.api.vo.SysUserRoleVO;
import com.cnpc.shop.admin.mapper.*;
import com.cnpc.shop.admin.service.SysRoleMenuService;
import com.cnpc.shop.admin.service.SysRoleService;
import com.cnpc.shop.common.core.constant.CacheConstants;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author shop
 * @since 2017-10-29
 */
@Service
@AllArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

	private SysRoleMenuService roleMenuService;

	/**
	 * 角色用户关联表Mapper
	 */
	private SysUserRoleMapper sysUserRoleMapper;


	/**
	 * 角色Mapper
	 */
	private SysRoleMapper sysRoleMapper;

	/**
	 * 用户Mapper
	 */
	private SysUserMapper sysUserMapper;

	/**
	 * 岗位关联表
	 */
	private SysUserPostMapper sysUserPostMapper;

	/**
	 * 部门mapper
	 */
	private SysDeptMapper sysDeptMapper;

	/**
	 * 通过用户ID，查询角色信息
	 * @param userId
	 * @return
	 */
	@Override
	public List findRolesByUserId(Integer userId) {
		return baseMapper.listRolesByUserId(userId);
	}

	/**
	 * 根据角色ID 查询角色列表，注意缓存删除
	 * @param roleIdList 角色ID列表
	 * @param key 缓存key
	 * @return
	 */
	@Override
	@Cacheable(value = CacheConstants.ROLE_DETAILS, key = "#key")
	public List<SysRole> findRolesByRoleIds(List<Integer> roleIdList, String key) {
		return baseMapper.selectBatchIds(roleIdList);
	}

	/**
	 * 通过角色ID，删除角色,并清空角色菜单缓存
	 * @param id
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean removeRoleById(Integer id) {
		roleMenuService.remove(Wrappers.<SysRoleMenu>update().lambda().eq(SysRoleMenu::getRoleId, id));
		return this.removeById(id);
	}

	/**
	 * 根据角色菜单列表
	 * @param roleVo 角色&菜单列表
	 * @return
	 */
	@Override
	public Boolean updateRoleMenus(RoleVO roleVo) {
		SysRole sysRole = baseMapper.selectById(roleVo.getRoleId());
		return roleMenuService.saveRoleMenus(sysRole.getRoleCode(), roleVo.getRoleId(), roleVo.getMenuIds());
	}

	/**
	 * 根据角色CODE查询该角色下的所有用户(若传部门id,则为该部门下的,该角色下的所有用户,支持多角色)
	 * @param userByRoleDTO 	DTO
	 * @return					某角色下的所有用户
	 */
    @Override
    public List<SysUserRoleVO> getUserByRole(UserByRoleDTO userByRoleDTO) {

    	//根据角色编码查询角色id
		return sysRoleMapper.selectUserByRole(userByRoleDTO);

	}

	/**
	 * 根据角色CODE与部门查询该角色下的所有用户(若传部门id,则为该部门（包括下级部门）下的,该角色下的所有用户,支持多角色)
	 * @param userByRoleDTO 	DTO
	 * @return					某角色下的所有用户
	 */
	@Override
	public List<SysUserRoleVO> selectUserByRoleAndDepts(UserByRoleDTO userByRoleDTO) {
		List<SysDept> sysDepts = new ArrayList<>();
		//鉴空
		if(CharSequenceUtil.isBlank(userByRoleDTO.getDeptId())){
			return sysRoleMapper.selectUserByRole(userByRoleDTO);
		}
		// 获取当前登录人的部门信息
		Integer deptId = Integer.parseInt(userByRoleDTO.getDeptId());
		SysDept sysDept = sysDeptMapper.selectById(deptId);
		// 判断部门是否为总公司或者分公司
		if (DeptConstant.DEPT_TYPE_ONE.equals(sysDept.getDeptType())
				|| DeptConstant.DEPT_TYPE_THREE.equals(sysDept.getDeptType())) {
			getChildrenDept(deptId, sysDepts, sysDept.getDeptType());

			if (DeptConstant.DEPT_TYPE_THREE.equals(sysDept.getDeptType())) {
				sysDepts.add(sysDept);
			}
		}
		//部门id列表
		List<Integer> deptIds = sysDepts.stream().map(SysDept::getDeptId).distinct().collect(Collectors.toList());
		//原部门id添加到列表中
		deptIds.add(Integer.parseInt(userByRoleDTO.getDeptId()));
		return sysRoleMapper.selectUserByRoleAndDepts(userByRoleDTO, deptIds);
	}

	/**
	 * 获取子级部门
	 * @param deptId 父级部门ID
	 * @param sysDepts 子级部门集合
	 */
	void getChildrenDept(Integer deptId, List<SysDept> sysDepts, String deptType) {
		// 查询是否存在子级部门
		List<SysDept> childrenSysdepts = sysDeptMapper.selectList(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getParentId, deptId));
		// 循环遍历查询下一节点
		if (CollectionUtils.isNotEmpty(childrenSysdepts)) {
			for (SysDept sysDept : childrenSysdepts) {
				if (DeptConstant.DEPT_TYPE_ONE.equals(deptType) && DeptConstant.DEPT_TYPE_THREE.equals(sysDept.getDeptType())) {
					continue;
				}
				sysDepts.add(sysDept);
				getChildrenDept(sysDept.getDeptId(), sysDepts, deptType);
			}
		}
	}
}
