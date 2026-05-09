package com.cnpc.shop.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.admin.api.dto.UserByRoleDTO;
import com.cnpc.shop.admin.api.entity.SysRole;
import com.cnpc.shop.admin.api.vo.RoleVO;
import com.cnpc.shop.admin.api.vo.SysUserRoleVO;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author shop
 * @since 2017-10-29
 */
public interface SysRoleService extends IService<SysRole> {

	/**
	 * 通过用户ID，查询角色信息
	 * @param userId
	 * @return
	 */
	List<SysRole> findRolesByUserId(Integer userId);

	/**
	 * 根据角色ID 查询角色列表
	 * @param roleIdList 角色ID列表
	 * @param key 缓存key
	 * @return
	 */
	List<SysRole> findRolesByRoleIds(List<Integer> roleIdList, String key);

	/**
	 * 通过角色ID，删除角色
	 * @param id
	 * @return
	 */
	Boolean removeRoleById(Integer id);

	/**
	 * 根据角色菜单列表
	 * @param roleVo 角色&菜单列表
	 * @return
	 */
	Boolean updateRoleMenus(RoleVO roleVo);

	/**
	 * 根据角色CODE查询该角色下的所有用户(若传部门id,则为该部门下的,该角色下的所有用户,支持多角色)
	 * @param userByRoleDTO 	DTO
	 * @return					某角色下的所有用户
	 */
	List<SysUserRoleVO> getUserByRole(UserByRoleDTO userByRoleDTO);

	/**
	 * 根据角色CODE与部门查询该角色下的所有用户(若传部门id,则为该部门(包括下级部门)下的,该角色下的所有用户,支持多角色)
	 * @param userByRoleDTO 	DTO
	 * @return					某角色下的所有用户
	 */
	List<SysUserRoleVO> selectUserByRoleAndDepts(UserByRoleDTO userByRoleDTO);
}
