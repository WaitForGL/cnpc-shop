package com.cnpc.shop.admin.mapper;

import com.cnpc.shop.admin.api.entity.SysMenu;
import com.cnpc.shop.admin.api.vo.MenuVO;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 菜单权限表 Mapper 接口
 * </p>
 *
 * @author shop
 * @since 2017-10-29
 */
@Mapper
public interface SysMenuMapper extends ShopBaseMapper<SysMenu> {

	/**
	 * 通过角色编号查询菜单
	 * @param roleId 角色ID
	 * @return
	 */
	List<MenuVO> listMenusByRoleId(Integer roleId);

	/**
	 * 通过角色ID查询权限
	 * @param roleIds Ids
	 * @return
	 */
	List<String> listPermissionsByRoleIds(String roleIds);

	/**
	 * 通过角色编号查询菜单 待系统编号
	 * @param roleId 角色ID
	 * @return
	 */
	List<MenuVO> listMenusByRoleIdAndSystem(@Param("roleId") Integer roleId,@Param("systemCode") String systemCode);
}
