package com.cnpc.shop.admin.mapper;

import com.cnpc.shop.admin.api.dto.UserByRoleDTO;
import com.cnpc.shop.admin.api.entity.SysRole;
import com.cnpc.shop.admin.api.vo.SysUserRoleVO;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author shop
 * @since 2017-10-29
 */
@Mapper
public interface SysRoleMapper extends ShopBaseMapper<SysRole> {

	/**
	 * 通过用户ID，查询角色信息
	 * @param userId
	 * @return
	 */
	List<SysRole> listRolesByUserId(Integer userId);

    SysRole selectRoleInfo(@Param("id") Integer id);

	/**
	 * 根据角色查询用户信息
	 * @param userByRoleDTO	查询条件
	 * @return				角色信息
	 */
	List<SysUserRoleVO> selectUserByRole(@Param("query")UserByRoleDTO userByRoleDTO);

	/**
	 * 根据角色与部门查询用户信息
	 * @param userByRoleDTO
	 * @param deptIds
	 * @return  角色信息
	 */
	List<SysUserRoleVO> selectUserByRoleAndDepts(@Param("query")UserByRoleDTO userByRoleDTO, @Param("deptIds") List<Integer> deptIds);

}
