package com.cnpc.shop.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.admin.api.dto.*;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.query.*;
import com.cnpc.shop.admin.api.vo.*;
import com.cnpc.shop.admin.api.vo.excel.AddUserExcelImportVO;
import com.cnpc.shop.common.core.util.R;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author shop
 * @date 2017/10/31
 */
public interface SysUserService extends IService<SysUser> {

	/**
	 * 查询用户信息
	 * @param sysUser 用户
	 * @return userInfo
	 */
	UserInfo findUserInfo(SysUser sysUser);

	/**
	 * 分页查询用户信息（含有角色信息）
	 * @param page 分页对象
	 * @param userDTO 参数列表
	 * @return
	 */
	IPage getUsersWithRolePage(Page page, UserDTO userDTO);

	/**
	 * 删除用户
	 * @param sysUser 用户
	 * @return boolean
	 */
	Boolean deleteUserById(SysUser sysUser);

	/**
	 * 更新当前用户基本信息
	 * @param userDto 用户信息
	 * @return Boolean
	 */
	R<Boolean> updateUserInfo(UserDTO userDto);

	/**
	 * 更新指定用户信息
	 * @param userDto 用户信息
	 * @return
	 */
	Boolean updateUser(UserDTO userDto);

	/**
	 * 通过ID查询用户信息
	 * @param id 用户ID
	 * @return 用户信息
	 */
	UserVO selectUserVoById(Integer id);

	/**
	 * 查询上级部门的用户信息
	 * @param username 用户名
	 * @return R
	 */
	List<SysUser> listAncestorUsers(String username);

	/**
	 * 保存用户信息
	 * @param userDto DTO 对象
	 * @return success/fail
	 */
	Boolean saveUser(UserDTO userDto);

	/**
	 * 分页查询用户信息
	 *
	 * @param page   分页对象
	 * @param roleId 角色id
	 * @return
	 */
	IPage userListByRoleId(Page page, String roleId);

	/**
	 * 通过角色ID获取角色信息
	 * @param roleId 角色ID
	 * @return List<SysUser>
	 */
	List<SysUser> getUserListByRoleId(String roleId);

	List<SysUser> getUserListByPostId(Long id);

	/**
	 * 批量查询用户 名称
	 *
	 * @param username 用户
	 * @return 中文名称
	 */
	Map<String, String> getUserNames(String username);

	/**
	 * 小程序更新密码
	 *
	 * @param userInfoDTO 用户信息
	 * @return {@link R}
	 */
	R updatePassword(UserInfoDTO userInfoDTO);

	/**
	 * 小程序修改手机号
	 *
	 * @param userInfoDTO 用户信息
	 * @return {@link R}
	 */
	R updatePhone(UserInfoDTO userInfoDTO);

	/**
	 * 查询员工列表
	 * @param sysUser 租户ID
	 * @return List<SysUser>
	 */
	IPage<SysUser> getListByQuit(Page page, SysUser sysUser);

	/**
	 * 不区分租户查询用户信息
	 * @param sysUser 查询条件
	 * @return SysUser
	 */
	SysUser queryUserInfo(SysUser sysUser);
	/**
	 * 文件外链
	 *
	 * @param names 用户
	 * @return 外链
	 */
	Map<String, String> getUrl(String names,String tenantId);

	Map<String, String> getTenantUserNames(String username, String tenantId);

	List<String> getNameByDeptIdAndRoleId(String deptId, String roleId);

	List<String> getUserNameByRoleId(Integer deptId, Integer roleId);

	List<SysUser> getDeptLeader(Integer deptId);

    List<String> getUserRoleinfo(UserRoleQuery userRoleQuery);

	/**
	 * 根据部门ID和岗位编码获取用户信息
	 *
	 * @param postCode   岗位编码
	 * @param deptIdList 部门id列表
	 * @return {@link List<SysUser>}
	 */
	List<SysUser> listUserByDept(String postCode,List<Integer> deptIdList);

	/**
	 * 分页查询用户信息（含有角色信息-不含数据权限）
	 * @param page 分页对象
	 * @param userDTO 参数列表
	 * @return
	 */
	IPage getUsersNoRolePage(Page page, UserDTO userDTO);


	/**
	 * 判断登录人是否在某个岗位
	 *
	 * @param query 查询
	 * @return {@link R}
	 */
	R checkPostExistUser(UserPostQuery query);

	List<String> getUserNamesByPost(Integer deptId, String postCode);

	/**
	 * 根据部门ID和岗位ID获取用户信息
	 *
	 * @param query 查询
	 * @return {@link List<SysUser>}
	 */
	List<SysUser> listUserByPost(PostQuery query);

	/**
	 * 用户通过部门id查询列表
	 *
	 * @param query 查询
	 * @return {@link List<SysUser>}
	 */
	List<SysUser> listUserByDeptIds(UserDeptQuery query);

	/**
	 * 根据角色标识及租户ID获取用户信息
	 *
	 * @param userRoleQuery 用户角色查询
	 * @return {@link List<SysUser>}
	 */
	List<SysUser> listUserByRoleCode(UserRoleQuery userRoleQuery);

	/**
	 * 移动端-通讯录列表
	 * @param page
	 * @param query
	 * @return
	 */
	Page<SysUser> pageMobile(Page page, UsersQuery query);

	/**
	 * 手机更新用户
	 *
	 * @param dto dto
	 * @return {@link R}<{@link Boolean}>
	 */
	R<Boolean> mobileUpdateUser(MobileUpdateUserDTO dto);

	/**
	 * 根据登录用户名获取用户集
	 * @param usernames 登录用户名
	 * @param tenantId 租户id
	 * @return 用户集
	 */
	Map<String, SysUser> getUserByUsernames(String usernames,String tenantId);

	/**
	 * 获取用户职位及角色信息
	 * @param deptIds 部门id集
	 * @return 用户信息
	 */
	List<UserRolePostVO> listUserRolePost(List<String> deptIds);

	/**
	 * 根据登录用户名获取用户集
	 * @param userIds 用户id
	 * @param tenantId 租户id
	 * @return 用户集
	 */
	Map<String, SysUser> getUserByUserIds(String userIds,String tenantId);

	/**
	 * 人事测评用户列表查询
	 * @param page
	 * @param userDTO
	 * @return
	 */
	Page<AppraiseUserInfoVO> appraiseUserpage(Page page, AppraiseUserDTO userDTO);

	/**
	 * 智慧监督用户列表查询
	 * @param page
	 * @param userDTO
	 * @return
	 */
	Page<SuperviseUserInfoVO> superviseUserPage(Page page, AppraiseUserDTO userDTO);

	/**
	 * 智慧监督用户列表查询
	 * @param userDTO
	 * @return
	 */
	List<SuperviseUserInfoVO> superviseUserList(AppraiseUserDTO userDTO);

	/**
	 * 根据部门id 姓名/邮箱/手机号 查询用户列表
	 *
	 * @param deptId 部门id
	 * @param queryName 查询条件名称
	 * @return 用户集合
	 */
    List<SysUser> getUserListByQuery(Integer deptId, String queryName);

	/**
	 * 根据角色标识查询用户取最新时间
	 *
	 * @param role 角色
	 * @return 用户集合
	 */
	List<SysUser> getUserListByRole(String role, Integer tenantId);

	/**
	 * 远程获取用户
	 *
	 * @param dto 用户dto
	 * @return 分页参数
	 */
	QueryUserVO getRemoteUserPage(QueryUserDTO dto);

	/**
	 * 根据用户Id获取角色code集合
	 *
	 * @param userId 用户Id
	 * @return 用户角色code集合
	 */
    List<String> getRoleCodeListByUserId(String userId);

	/**
	 * 获取上级部门下的所有人员信息
	 * @return
	 */
    List<SysUser> getSupperAllUserByDeptId(String deptId);

	/**
	 * 分页查询用户(获取指定角色的用户)
	 * @param page
	 * @param userDTO
	 * @param roleCodes
	 * @return
	 */
	IPage<UserVO> getUsersWithRolePageOnRoleCodes(Page page, UserDTO userDTO, List<String> roleCodes);

	/**
	 * 获取指定角色的成员用户
	 * @param roleCodes
	 * @return
	 */
	List<UserVO> getUsersOnRoleCodes(List<String> roleCodes);

	IPage getUsersWithRolePageNoPermission(Page page, UserDTO userDTO);

	/**
	 * 查询当前运营管理员下的所有业务员
	 * @param mapJson
	 * @return R
	 */
	List<UserVO> getSalesmanList(String mapJson);

    List<SysUser> userListByRoleCode(String roleCode);

	/**
	 * 根据角色标识查询用户取最新时间
	 *
	 * @param userListByRolePageDTO 	查询条件
	 * @return 用户信息集
	 */
	SysUserPageVO getUserListByRolePage(UserListByRolePageDTO userListByRolePageDTO);

	/**
	 * 密码修改检测
	 *
	 * @return R
	 */
	CheckPasswordStatusVO checkStatus();

	/**
	 * 导入用户
	 * @param upload 上传文件
	 */
	void importUser(MultipartFile upload);

	/**
	 * 新增用户
	 * @param vos list
	 */
	void batchAddUsers(List<AddUserExcelImportVO> vos);
}
