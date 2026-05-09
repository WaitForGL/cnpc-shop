package com.cnpc.shop.admin.mapper;

import com.cnpc.shop.admin.api.entity.SysUserRole;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户角色表 Mapper 接口
 * </p>
 *
 * @author shop
 * @since 2017-10-29
 */
@Mapper
public interface SysUserRoleMapper extends ShopBaseMapper<SysUserRole> {

	/**
	 * 根据用户Id删除该用户的角色关系
	 * @param userId 用户ID
	 * @return boolean
	 * @author 寻欢·李
	 * @date 2017年12月7日 16:31:38
	 */
	Boolean deleteByUserId(@Param("userId") Integer userId);

	/**
	 * 根据用户Id获取角色code集合
	 *
	 * @param userId 用户Id
	 * @return 用户角色code集合
	 */
    List<String> getRoleCodeListByUserId(@Param("userId")String userId);
}
