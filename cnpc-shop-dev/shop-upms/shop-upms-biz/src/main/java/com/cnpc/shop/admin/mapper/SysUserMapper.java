package com.cnpc.shop.admin.mapper;

import com.baomidou.mybatisplus.annotation.SqlParser;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.dto.AppraiseUserDTO;
import com.cnpc.shop.admin.api.dto.UserDTO;
import com.cnpc.shop.admin.api.dto.UserListByRolePageDTO;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.query.UserDeptQuery;
import com.cnpc.shop.admin.api.query.UserRoleQuery;
import com.cnpc.shop.admin.api.query.UsersQuery;
import com.cnpc.shop.admin.api.vo.*;
import com.cnpc.shop.common.data.datascope.DataScope;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author shop
 * @since 2017-10-29
 */
@Mapper
public interface SysUserMapper extends ShopBaseMapper<SysUser> {

	/**
	 * 通过用户名查询用户信息（含有角色信息）
	 * @param username 用户名
	 * @return userVo
	 */
	UserVO getUserVoByUsername(String username);

	/**
	 * 分页查询用户信息（含角色）
	 * @param page 分页
	 * @param userDTO 查询参数
	 * @param dataScope
	 * @return list
	 */
	IPage<UserVO> getUserVosPage(Page page, @Param("query") UserDTO userDTO, DataScope dataScope);

	/**
	 * 人事测评分页查询
	 * @param page 分页
	 * @param userDTO 查询参数
	 * @param dataScope
	 * @return list
	 */
	Page<AppraiseUserInfoVO> appraiseUserpage(Page page, @Param("query") AppraiseUserDTO userDTO, DataScope dataScope);

	/**
	 * 智慧监督分页查询
	 * @param page 分页
	 * @param userDTO 查询参数
	 * @param dataScope
	 * @return list
	 */
	Page<SuperviseUserInfoVO> superviseUserpage(Page page, @Param("query") AppraiseUserDTO userDTO, DataScope dataScope);

	/**
	 * 智慧监督列表查询
	 * @param userDTO 查询参数
	 * @return list
	 */
	List<SuperviseUserInfoVO> superviseUserList( @Param("query") AppraiseUserDTO userDTO);


	/**
	 * 分页查询用户信息（含角色）
	 * @return list<UsersVO>
	 */
	IPage<UsersVO> getUserAssetPage(Page page, @Param("query") UsersQuery usersQuery);

	/**
	 * 查询用户信息（含角色）详情
	 * @return UsersVO
	 */
	UsersVO getUserAssetInfo( @Param("query") UsersQuery usersQuery);


	/**
	 * 通过ID查询用户信息
	 * @param id 用户ID
	 * @return userVo
	 */
	UserVO getUserVoById(Integer id);

	/**
	 * 分页查询用户信息
	 *
	 * @param page   分页
	 * @param roleId 角色id
	 * @return list
	 */
	IPage<List<SysUser>> userListByRoleId(Page page, @Param("roleId") String roleId);

	/**
	 * 获取用户信息 通过角色ID
	 * @param roleId 角色ID
	 * @return List<SysUser>
	 */
	List<SysUser> getUserListByRoleId(@Param("roleId") String roleId);

	List<SysUser> getUserListByPostId(@Param("id") Long id );

	/**
	 * 批量用户查询
	 *
	 * @param username 用户账户集合
	 * @return 用户
	 */
	@SqlParser(filter = true)
	List<SysUser> getUserNames(@Param("username") String username, @Param("tenantId") Integer tenantId);

	/**
	 * 批量用户查询
	 * @param username 登录用户名集
	 * @param tenantId 租户id
	 * @return 用户列表
	 */
	@SqlParser(filter = true)
	List<SysUser> getUsersByName(@Param("username") String username, @Param("tenantId") Integer tenantId);
	/**
	 * 获取员工列表
	 * @return List<SysUser>
	 */
	@SqlParser(filter = true)
	IPage<SysUser> getListByQuit(Page page, @Param("sysUser") SysUser sysUser);

	@SqlParser(filter = true)
	void updateDelFlag(@Param("userId") Integer userId, @Param("delFlag") String delFlag);

	/**
	 * 根据用户名获取用户信息 - 全平台
	 * @param sysUser 用户查询信息
	 * @return 用户信息
	 */
	@SqlParser(filter = true)
	SysUser queryUserInfo(SysUser sysUser);


	/**
	 * 根据岗位编码查询用户信息 - 全平台
	 * @param sysUser 用户查询信息
	 * @return 用户信息
	 */
	@SqlParser(filter = true)
	List<SysUser> queryUserInfoByPostCode(SysUser sysUser);
	/**
	 * 获取用户头像路径
	 *
	 * @param names    用户账户
	 * @param tenantId
	 * @return 路径
	 */
	List<SysUser> queryUrls(@Param("names") String names, @Param("tenantId") Integer tenantId);

	List<String> getNameByDeptIdAndRoleId(@Param("deptId") String deptId, @Param("roleId") String roleId);

	/**
	 * 查询部门下角色
	 * @param depts   部门集合
	 * @param roleId  角色ID
	 * @return List<String>
	 */
	List<String> getUserNameByRoleId(@Param("depts") List<Integer> depts, @Param("roleId") Integer roleId);

	/**
	 * 获取部门领导信息
	 * @param deptId 部门ID
	 * @return List<SysUser>
	 */
	List<SysUser> getDeptLeader(@Param("deptId") Integer deptId);

    List<String> getUserRoleinfo(@Param("userRoleQuery") UserRoleQuery userRoleQuery);

	/**
	 * 分页查询用户信息（含角色-不含数据权限）
	 * @param page 分页
	 * @param userDTO 查询参数
	 * @return list
	 */
	IPage<UserVO> getUserVosPageNoRole(Page page, @Param("query") UserDTO userDTO);

	/**
	 * 根据部门岗位查询人员
	 * @param postDeptVO  根据部门岗位查询人员
	 * @return List<String>
	 */
	List<String> getUserNamesByPost(@Param("deptId") Integer deptId, @Param("postCode") String postCode);

	/**
	 * 根据部门岗位查询人员
	 * @param deptIds  根据部门岗位查询人员
	 * @return List<String>
	 */
	List<String> getUserNamesByDepts(@Param("deptIds") List<Integer> deptIds, @Param("postCode") String postCode);

	/**
	 * 用户通过部门id查询列表
	 *
	 * @param query 查询
	 * @return {@link List<SysUser>}
	 */
	@SqlParser(filter = true)
	List<SysUser> listUserByDeptIds(@Param("query") UserDeptQuery query);

	/**
	 * 根据角色标识及租户ID获取用户信息
	 *
	 * @param userRoleQuery 用户角色查询
	 * @return {@link List<SysUser>}
	 */
	@SqlParser(filter = true)
	List<SysUser> listUserByRoleCode(UserRoleQuery userRoleQuery);

	/**
	 * 根据部门id集查询用户角色及职位信息
	 * @param deptIds 部门id集
	 * @return 用户角色及职位信息
	 */
	@SqlParser(filter = true)
	List<UserRolePostVO> listUserRolePost(@Param("deptIds") List<String> deptIds);


	/**
	 * 根据角色标识查询用户集合
	 *
	 * @param role 角色
	 * @param tenantId 租户id
	 * @return 用户集合
	 */
    List<SysUser> selectUserListByRole(@Param("role") String role, @Param("tenantId") Integer tenantId);

	IPage<UserVO> getUsersWithRolePageOnRoleCodes(Page page, @Param("query") UserDTO userDTO, @Param("roleCodes") List<String> roleCodes, DataScope dataScope);

	List<UserVO> getUsersOnRoleCodes(@Param("roleCodes") List<String> roleCodes);

	List<UserVO> getSalesmanList(Page page,@Param("query") UsersQuery usersQuery);

	/**
	 * 根据角色标识获取角色id
	 * @param sysUserPage			 	分页参数
	 * @param userListByRolePageDTO		查询条件
	 * @return							用户分页
	 */
	IPage<SysUser> getUserListByRolePage(Page<SysUser> sysUserPage, @Param("query")UserListByRolePageDTO userListByRolePageDTO);
}
