package com.cnpc.shop.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.constant.DeptConstant;
import com.cnpc.shop.admin.api.dto.*;
import com.cnpc.shop.admin.api.entity.*;
import com.cnpc.shop.admin.api.query.*;
import com.cnpc.shop.admin.api.vo.*;
import com.cnpc.shop.admin.api.vo.excel.AddUserExcelImportVO;
import com.cnpc.shop.admin.listener.AsyncSysUserBatchListener;
import com.cnpc.shop.admin.mapper.SysFileMapper;
import com.cnpc.shop.admin.mapper.SysUserMapper;
import com.cnpc.shop.admin.service.*;
import com.cnpc.shop.common.core.constant.CacheConstants;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.constant.enums.LoginTypeEnum;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.data.datascope.DataScope;
import com.cnpc.shop.common.data.tenant.TenantContextHolder;
import com.cnpc.shop.common.oss.service.OssTemplate;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author shop
 * @date 2017/10/31
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

	/**
	 * 强制修改密码的时间间隔
	 */
	@Value("${shop.upms.passwordChangeInterval:90}")
	private Integer passwordChangeInterval;

	private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder();

	private final SysMenuService sysMenuService;

	private final SysRoleService sysRoleService;

	private final SysDeptService sysDeptService;

	private final SysUserRoleService sysUserRoleService;

	private final SysDeptRelationService sysDeptRelationService;

	private final RedisTemplate redisTemplate;

	private final SysUserMapper sysUserMapper;

	private final SysFileMapper sysFileMapper;

	private final OssTemplate minioTemplate;

	private final SysUserPostService sysUserPostService;

	private final SysPostService sysPostService;

	/**
	 * 保存用户信息
	 * @param userDto DTO 对象
	 * @return success/fail
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean saveUser(UserDTO userDto) {
		// 校验手机号是否重复
		if (CharSequenceUtil.isBlank(userDto.getPhone())) {
			throw new NullPointerException("手机号不能为空！");
		}
		if (CharSequenceUtil.isBlank(userDto.getEmail())) {
			throw new NullPointerException("邮箱不能为空！");
		}
		if (!Validator.isMobile(userDto.getPhone())) {
			throw new ValidateCodeException("手机号格式不正确！");
		}
		SysUser sysUserQuery = new SysUser();
		sysUserQuery.setPhone(userDto.getPhone());
		SysUser sysUserPhone = this.sysUserMapper.queryUserInfo(sysUserQuery);
		if (ObjectUtil.isNotEmpty(sysUserPhone)) {
			throw new ValidateCodeException("手机号重复！");
		}
		if (!Validator.isEmail(userDto.getEmail())) {
			throw new ValidateCodeException("邮箱格式不正确！");
		}

		// 密码强度校验
		String password = userDto.getPassword();
		if (StringUtils.isBlank(password)) {
			throw new ValidateCodeException("密码不能为空！");
		}
		// 英文大小写、特殊字符、数字、四个满足三个
		// 长度不小于8位
		if (password.length() < 8) {
			throw new ValidateCodeException("密码长度不能小于八位！");
		}
        checkPasswordRule(password);


        SysUser sysUser = new SysUser();
		BeanUtils.copyProperties(userDto, sysUser);
		sysUser.setDelFlag(CommonConstants.STATUS_NORMAL);
		sysUser.setPassword(ENCODER.encode(userDto.getPassword()));
		baseMapper.insert(sysUser);
		List<SysUserRole> userRoleList = userDto.getRole().stream().map(roleId -> {
			SysUserRole userRole = new SysUserRole();
			userRole.setUserId(sysUser.getUserId());
			userRole.setRoleId(roleId);
			return userRole;
		}).collect(Collectors.toList());
		if (CollUtil.isNotEmpty(userDto.getPost())) {
			// 添加岗位信息
			List<SysUserPost> sysUserPosts = userDto.getPost().stream().map(postId -> {
				SysUserPost sysUserPost = new SysUserPost();
				sysUserPost.setUserId(Long.parseLong(sysUser.getUserId().toString()));
				sysUserPost.setPostId(postId);
				return sysUserPost;
			}).collect(Collectors.toList());
			sysUserPostService.saveBatch(sysUserPosts);
		}
		return sysUserRoleService.saveBatch(userRoleList);


	}

	/**
	 * 通过查用户的全部信息
	 * @param sysUser 用户
	 * @return
	 */
	@Override
	public UserInfo findUserInfo(SysUser sysUser) {
		UserInfo userInfo = new UserInfo();
		// 设置角色列表 （ID）
		List<Integer> roleIds = sysRoleService.findRolesByUserId(sysUser.getUserId()).stream().map(SysRole::getRoleId)
				.collect(Collectors.toList());
		userInfo.setRoles(ArrayUtil.toArray(roleIds, Integer.class));
		// 获取角色信息
		List<SysRole> sysRoleList = sysRoleService.listByIds(roleIds);
		String roleName = sysRoleList.stream().map(entity -> entity.getRoleName()).collect(Collectors.joining(","));
		sysUser.setRoleName(roleName);
		// 设置权限列表（menu.permission）
		Set<String> permissions = new HashSet<>();
		roleIds.forEach(roleId -> {
			List<String> permissionList = sysMenuService.findMenuByRoleId(roleId).stream()
					.filter(menuVo -> StringUtils.isNotEmpty(menuVo.getPermission())).map(MenuVO::getPermission)
					.collect(Collectors.toList());
			permissions.addAll(permissionList);
		});
		userInfo.setPermissions(ArrayUtil.toArray(permissions, String.class));
		// 部门信息
		SysDept sysDept = sysDeptService.getById(sysUser.getDeptId());
		sysUser.setDeptName(sysDept.getName());
		//公司组织名称
		SysDept organization = sysDeptService.getById(sysDept.getParentId());
		if(ObjectUtils.isNotNull(organization)){
			sysUser.setOrganizationName(organization.getName());
		}
		// 获取当前用户关联岗位
		List<SysUserPost> sysUserPostList = sysUserPostService.list(Wrappers.<SysUserPost>lambdaQuery()
				.eq(SysUserPost::getUserId, sysUser.getUserId()));
		// 获取岗位信息
		List<Long> postIdList = sysUserPostList.stream().map(entity -> entity.getPostId()).collect(Collectors.toList());
		if (ObjectUtils.isNotEmpty(postIdList) && postIdList.size() > 0) {
			List<SysPost> sysPostList = sysPostService.listByIds(postIdList);
			String postNames = sysPostList.stream().map(entity -> entity.getPostName()).collect(Collectors.joining(","));
			String postCodes = sysPostList.stream().map(entity -> entity.getPostCode()).collect(Collectors.joining(","));
			sysUser.setPostName(postNames);
			sysUser.setPostCode(postCodes);
		}
		userInfo.setSysUser(sysUser);
		return userInfo;
	}

	/**
	 * 分页查询用户信息（含有角色信息）
	 * @param page 分页对象
	 * @param userDTO 参数列表
	 * @return
	 */
	@Override
	public IPage getUsersWithRolePage(Page page, UserDTO userDTO) {
		return baseMapper.getUserVosPage(page, userDTO, new DataScope());
	}

	/**
	 * 通过ID查询用户信息
	 * @param id 用户ID
	 * @return 用户信息
	 */
	@Override
	public UserVO selectUserVoById(Integer id) {
		return baseMapper.getUserVoById(id);
	}

	/**
	 * 删除用户
	 * @param sysUser 用户
	 * @return Boolean
	 */
	@Override
	@CacheEvict(value = CacheConstants.USER_DETAILS, key = "#sysUser.username")
	public Boolean deleteUserById(SysUser sysUser) {
		sysUserRoleService.deleteByUserId(sysUser.getUserId());
		this.removeById(sysUser.getUserId());
		return Boolean.TRUE;
	}

	@Override
	@CacheEvict(value = CacheConstants.USER_DETAILS, key = "#userDto.username.toLowerCase()")
	public R<Boolean> updateUserInfo(UserDTO userDto) {
		UserVO userVO = baseMapper.getUserVoByUsername(userDto.getUsername());
		if (CharSequenceUtil.isBlank(userDto.getPhone()) || !Validator.isMobile(userDto.getPhone())) {
			return R.failed("手机号格式不正确！");
		}
		if (CharSequenceUtil.isBlank(userDto.getEmail())) {
			return R.failed("邮箱不能为空！");
		}
		if (!Validator.isEmail(userDto.getEmail())) {
			return R.failed("邮箱格式不正确！");
		}
		SysUser sysUser = new SysUser();
		if (CharSequenceUtil.isNotBlank(userDto.getNewpassword1())) {
			if (!ENCODER.matches(userDto.getPassword(), userVO.getPassword())) {
				log.info("原密码错误，修改个人信息失败:{}", userDto.getUsername());
				return R.failed("原密码错误，修改个人信息失败");
			}
			// 密码重复性校验
			if (ENCODER.matches(userDto.getNewpassword1(), userVO.getPassword())) {
				throw new ValidateCodeException("新密码不能与旧密码相同！");
			}
			// 密码强度校验
			// 英文大小写、特殊字符、数字、四个满足三个
			// 长度不小于8位
			if (userDto.getNewpassword1().length() < 8) {
				throw new ValidateCodeException("密码长度不能小于八位！");
			}
            checkPasswordRule(userDto.getNewpassword1());
            sysUser.setPassword(ENCODER.encode(userDto.getNewpassword1()));
			sysUser.setLastPasswordChange(LocalDate.now());
		}
		sysUser.setPhone(userDto.getPhone());
		sysUser.setUserId(userVO.getUserId());
		sysUser.setAvatar(userDto.getAvatar());
		sysUser.setSignAvatar(userDto.getSignAvatar());
		sysUser.setFullname(userDto.getFullname());
		sysUser.setUsernumber(userDto.getUsernumber());
		return R.ok(this.updateById(sysUser));
	}

	@Override
	@CacheEvict(value = CacheConstants.USER_DETAILS, key = "#userDto.username.toLowerCase()")
	public Boolean updateUser(UserDTO userDto) {
		if (CharSequenceUtil.isBlank(userDto.getPhone())) {
			throw new NullPointerException("手机号不能为空！");
		}
		if (CharSequenceUtil.isBlank(userDto.getEmail())) {
			throw new NullPointerException("邮箱不能为空！");
		}
		if (!Validator.isMobile(userDto.getPhone())) {
			throw new ValidateCodeException("手机号格式不正确！");
		}
		SysUser sysUserQuery = new SysUser();
		sysUserQuery.setPhone(userDto.getPhone());
		SysUser sysUserPhone = this.sysUserMapper.queryUserInfo(sysUserQuery);
		//根据用户名查询用户
		SysUser sysUserNameQuery = new SysUser();
		sysUserNameQuery.setUsername(userDto.getUsername());
		SysUser sysUserName = this.sysUserMapper.queryUserInfo(sysUserNameQuery);
		if (ObjectUtil.isNotEmpty(sysUserPhone) && !sysUserPhone.getUserId().equals(userDto.getUserId())) {
			throw new ValidateCodeException("手机号重复！");
		}
		if (!Validator.isEmail(userDto.getEmail())) {
			throw new ValidateCodeException("邮箱格式不正确！");
		}
		// 密码强度校验
		String password = userDto.getPassword();
		if (StringUtils.isNotBlank(password)) {
			// 英文大小写、特殊字符、数字、四个满足三个
			// 长度不小于8位
			if (password.length() < 8) {
				throw new ValidateCodeException("密码长度不能小于八位！");
			}
            checkPasswordRule(password);
        }
		// 新增：校验新旧密码不能重复
		SysUser sysUser = new SysUser();
		BeanUtils.copyProperties(userDto, sysUser);
		sysUser.setUpdateTime(LocalDateTime.now());

		if (CharSequenceUtil.isNotBlank(userDto.getPassword())) {
			if (ENCODER.matches(password, sysUserName.getPassword())) {
				throw new ValidateCodeException("新密码不能与旧密码相同！");
			}
			sysUser.setPassword(ENCODER.encode(userDto.getPassword()));
			sysUser.setLastPasswordChange(LocalDate.now());
		}
		this.updateById(sysUser);

		sysUserRoleService
				.remove(Wrappers.<SysUserRole>update().lambda().eq(SysUserRole::getUserId, userDto.getUserId()));
		userDto.getRole().forEach(roleId -> {
			SysUserRole userRole = new SysUserRole();
			userRole.setUserId(sysUser.getUserId());
			userRole.setRoleId(roleId);
			userRole.insert();
		});
		sysUserPostService.remove(Wrappers.<SysUserPost>lambdaQuery().eq(SysUserPost::getUserId, userDto.getUserId()));
		userDto.getPost().forEach(postId -> {
			SysUserPost sysUserPost = new SysUserPost();
			sysUserPost.setUserId(Long.parseLong(sysUser.getUserId().toString()));
			sysUserPost.setPostId(postId);
			sysUserPost.insert();
		});
		return Boolean.TRUE;
	}

	/**
	 * 查询上级部门的用户信息
	 * @param username 用户名
	 * @return R
	 */
	@Override
	public List<SysUser> listAncestorUsers(String username) {
		SysUser sysUser = this.getOne(Wrappers.<SysUser>query().lambda().eq(SysUser::getUsername, username));

		SysDept sysDept = sysDeptService.getById(sysUser.getDeptId());
		if (sysDept == null) {
			return null;
		}

		Integer parentId = sysDept.getParentId();
		return this.list(Wrappers.<SysUser>query().lambda().eq(SysUser::getDeptId, parentId));
	}

	/**
	 * 获取当前用户的子部门信息
	 * @return 子部门列表
	 */
	private List<Integer> getChildDepts() {
		Integer deptId = SecurityUtils.getUser().getDeptId();
		// 获取当前部门的子部门
		return sysDeptRelationService
				.list(Wrappers.<SysDeptRelation>query().lambda().eq(SysDeptRelation::getAncestor, deptId)).stream()
				.map(SysDeptRelation::getDescendant).collect(Collectors.toList());
	}

	/**
	 * 分页查询用户信息
	 *
	 * @param page   分页对象
	 * @param roleId 角色id
	 * @return
	 */
	@Override
	public IPage userListByRoleId(Page page, String roleId) {
		return baseMapper.userListByRoleId(page, roleId);
	}

	/**
	 * 查询用户信息
	 *
	 * @param roleId 角色id
	 * @return
	 */
	@Override
	public List<SysUser> getUserListByRoleId(String roleId) {
		return baseMapper.getUserListByRoleId(roleId);
	}

	@Override
	public List<SysUser> getUserListByPostId(Long id) {
		return baseMapper.getUserListByPostId(id);
	}

	@Override
	public Map<String, String> getUserNames(String username) {
		Map<String, String> userNames = new HashMap<>(16);
		Integer tenantId = SecurityUtils.getUser().getTenantId();
		List<SysUser> sysUrls = baseMapper.getUserNames(username, tenantId);
		if (CollectionUtils.isNotEmpty(sysUrls)) {
			sysUrls.forEach(x -> userNames.put(x.getUsername(), org.apache.commons.lang3.StringUtils.isNotBlank(x.getFullname()) ? x.getFullname() : ""));
		}
		log.info("SysUserServiceImpl/getUserNames resp is : {}", JSON.toJSONString(userNames));
		return userNames;
	}

	/**
	 * 小程序更新密码
	 *
	 * @param userInfoDTO 用户信息
	 * @return {@link R}
	 */
	@Override
	@CacheEvict(value = CacheConstants.USER_DETAILS, key = "#result.data.toLowerCase()" , condition = "#result.code == 0")
	public R updatePassword(UserInfoDTO userInfoDTO) {
		if (CharSequenceUtil.isBlank(userInfoDTO.getOldPassword())) {
			return R.failed("原密码输入为空");
		}
		if (CharSequenceUtil.isBlank(userInfoDTO.getNewPassword()) && CharSequenceUtil.isBlank(userInfoDTO.getAckPassword())) {
			return R.failed("新密码填写为空");
		}
		if (!userInfoDTO.getNewPassword().equals(userInfoDTO.getAckPassword())) {
			return R.failed("新密码填写不一致");
		}
		if (userInfoDTO.getOldPassword().equals(userInfoDTO.getAckPassword())) {
			return R.failed("新密码不能与原密码相同");
		}
		String username = SecurityUtils.getUser().getUsername();
		SysUser sysUser = baseMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
				.eq(SysUser::getUsername, username));
		if (!ENCODER.matches(userInfoDTO.getOldPassword(),sysUser.getPassword())) {
			log.info("原密码错误，修改密码失败:{}", sysUser.getUsername());
			return R.failed("原密码输入错误，修改失败");
		}

		// 密码强度校验
		String password = userInfoDTO.getNewPassword();
		if (StringUtils.isNotBlank(password)) {
			// 英文大小写、特殊字符、数字、四个满足三个
			// 长度不小于8位
			if (password.length() < 8) {
				throw new ValidateCodeException("密码长度不能小于八位！");
			}
            checkPasswordRule(password);
        }

		sysUser.setPassword(ENCODER.encode(userInfoDTO.getNewPassword()));
		//设置密码修改时间
		sysUser.setLastPasswordChange(LocalDate.now());
		this.updateById(sysUser);
		log.info(username + "密码修改成功");
		return R.ok(sysUser.getUsername());
	}

	/**
	 * 小程序修改手机号
	 *
	 * @param userInfoDTO 用户信息
	 * @return {@link R}
	 */
	@Override
	public R updatePhone(UserInfoDTO userInfoDTO) {
		if (CharSequenceUtil.isBlank(userInfoDTO.getNewPhone())) {
			return R.failed("新手机号填写为空");
		}
		if (CharSequenceUtil.isBlank(userInfoDTO.getCode())) {
			return R.failed("验证码填写为空");
		}
		Object codeObject = redisTemplate.opsForValue().get(CacheConstants.DEFAULT_CODE_KEY + LoginTypeEnum.SMS.getType() + StringPool.AT + userInfoDTO.getNewPhone());
		if (ObjectUtil.isEmpty(codeObject)) {
			return R.failed("验证码已过期");
		}
		String verificationCode = String.valueOf(codeObject);

		if (!userInfoDTO.getCode().equals(verificationCode)) {
			return R.failed("验证码填写有误");
		}
		String username = SecurityUtils.getUser().getUsername();
		SysUser sysUser = baseMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
				.eq(SysUser::getUsername, username));
		sysUser.setPhone(userInfoDTO.getNewPhone());
		this.updateById(sysUser);
		log.info(sysUser.getUsername() + "手机号修改成功");
		return R.ok(sysUser.getUsername());
	}

	/**
	 * 查询员工列表
	 * @param sysUser 租户ID
	 * @return List<SysUser>
	 */
	@Override
	public IPage<SysUser> getListByQuit(Page page, SysUser sysUser){
		return this.sysUserMapper.getListByQuit(page, sysUser);
	}

	/**
	 * 不区分租户查询用户信息
	 * @param sysUser 查询条件
	 * @return SysUser
	 */
	@Override
	public SysUser queryUserInfo(SysUser sysUser) {
		return this.sysUserMapper.queryUserInfo(sysUser);
	}
	@Override
	public Map<String, String> getUrl(String names,String tenantId) {
		Map<String, String> urls = new HashMap<>(16);
		log.info("SysUserServiceImpl/getUrl req is : {}", JSON.toJSONString(names));

		List<SysUser> sysUrls = baseMapper.queryUrls(names, Integer.parseInt(tenantId));
		log.info("SysUserServiceImpl/getUrl/getSysUser resp is : {}", JSON.toJSONString(sysUrls));
		if (CollectionUtils.isEmpty(sysUrls)) {
			return urls;
		}
		for (SysUser sysUrl : sysUrls) {
			if (org.apache.commons.lang3.StringUtils.isNotBlank(sysUrl.getSignAvatar())) {
				String fileName = sysUrl.getSignAvatar().split("/")[sysUrl.getSignAvatar().split("/").length - 1];
				if (ObjectUtils.isEmpty(fileName)) {
					return urls;
				}
				SysFile sysFiles = sysFileMapper.queryOneUrls(fileName);
				log.info("SysUserServiceImpl/getUrl/getSysFile resp is : {}", JSON.toJSONString(sysFiles));
				if (ObjectUtils.isNotEmpty(sysFiles)) {
						String url = minioTemplate.getObjectURL(sysFiles.getBucketName(), sysFiles.getFileName(), 1);
						urls.put(sysUrl.getUsername(), url);
				}
			}
		}
		log.info("SysUserServiceImpl/getUrl resp is : {}", JSON.toJSONString(urls));
		return urls;
	}

	@Override
	public Map<String, String> getTenantUserNames(String username, String tenantId) {

		Map<String, String> userNames = new HashMap<>(16);
		List<SysUser> sysUrls = baseMapper.getUserNames(username, Integer.parseInt(tenantId));
		if (CollectionUtils.isNotEmpty(sysUrls)) {
			sysUrls.forEach(x -> userNames.put(x.getUsername(), org.apache.commons.lang3.StringUtils.isNotBlank(x.getFullname()) ? x.getFullname() : ""));
		}
		log.info("SysUserServiceImpl/getUserNames resp is : {}", JSON.toJSONString(userNames));
		return userNames;
	}

	@Override
	public List<String> getNameByDeptIdAndRoleId(String deptId, String roleId) {
		return this.sysUserMapper.getNameByDeptIdAndRoleId(deptId, roleId);
	}

	@Override
	public List<String> getUserNameByRoleId(Integer deptId, Integer roleId) {
		// 查询当前部门信息
		SysDept sysDept = this.sysDeptService.getById(deptId);

		List<Integer> depts = new ArrayList<>();
		if ("4".equals(sysDept.getDeptType())) {
			// 查询分公司信息
			SysDept sysDeptParent = this.sysDeptService.getById(sysDept.getParentId());
			// 查询所有分公司下部门
			List<SysDept> sysDepts  =this.sysDeptService.list(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getParentId, sysDeptParent.getDeptId()));
			depts = sysDepts.stream().map(SysDept::getDeptId).collect(Collectors.toList());
			depts.add(sysDeptParent.getDeptId());
		} else if ("3".equals(sysDept.getDeptType())) {
			// 查询所有分公司下部门
			List<SysDept> sysDepts  =this.sysDeptService.list(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getParentId, sysDept.getDeptId()));
			depts = sysDepts.stream().map(SysDept::getDeptId).collect(Collectors.toList());
			depts.add(sysDept.getDeptId());
		}
		return this.sysUserMapper.getUserNameByRoleId(depts, roleId);
	}

	@Override
	public List<SysUser> getDeptLeader(Integer deptId) {
		return this.sysUserMapper.getDeptLeader(deptId);
	}

	@Override
	public List<String> getUserRoleinfo(UserRoleQuery userRoleQuery) {
		return	sysUserMapper.getUserRoleinfo(userRoleQuery);

	}

	/**
	 * 根据部门ID和岗位编码获取用户信息
	 *
	 * @param postCode   岗位编码
	 * @param deptIdList 部门id列表
	 * @return {@link List<SysUser>}
	 */
	@Override
	public List<SysUser> listUserByDept(String postCode, List<Integer> deptIdList) {
		// 获取部门下所有用户
		List<SysUser> userList = baseMapper.selectList(Wrappers.<SysUser>lambdaQuery()
				.in(ObjectUtils.isNotEmpty(deptIdList) && deptIdList.size() > 0, SysUser::getDeptId, deptIdList));
		// 根据岗位编码获取岗位信息
		List<SysPost> postList = sysPostService.list(Wrappers.<SysPost>lambdaQuery()
				.eq(CharSequenceUtil.isNotBlank(postCode), SysPost::getPostCode, postCode));
		// 获取岗位id集合
		List<Long> postIdList = postList.stream().map(entity -> entity.getId()).collect(Collectors.toList());
		// 获取用户、岗位关联信息
		List<SysUserPost> userPostList = sysUserPostService.list(Wrappers.<SysUserPost>lambdaQuery()
				.in(CharSequenceUtil.isNotBlank(postCode), SysUserPost::getPostId, postIdList));
		// 获取用户ID
		List<Integer> userIdList = userPostList.stream().map(entity -> Integer.parseInt(entity.getUserId().toString())).collect(Collectors.toList());
		// 过滤用户
		userList = userList.stream().filter(entity -> userIdList.contains(entity.getUserId())).collect(Collectors.toList());
		return userList;
	}

	/**
	 * 分页查询用户信息（含有角色信息-不含数据权限）
	 * @param page 分页对象
	 * @param userDTO 参数列表
	 * @return
	 */
	@Override
	public IPage getUsersNoRolePage(Page page, UserDTO userDTO) {
		return baseMapper.getUserVosPageNoRole(page, userDTO);
	}

	/**
	 * 判断登录人是否在某个岗位
	 *
	 * @param query 查询
	 * @return {@link R}
	 */
	@Override
	public R checkPostExistUser(UserPostQuery query) {
		// 根据岗位编码获取岗位信息
		SysPost sysPost = sysPostService.getOne(Wrappers.<SysPost>lambdaQuery()
				.eq(SysPost::getPostCode, query.getPostCode()));
		// 获取用户、岗位关联信息
		List<SysUserPost> userPostList = sysUserPostService.list(Wrappers.<SysUserPost>lambdaQuery()
				.eq(SysUserPost::getPostId, sysPost.getId()));
		// 获取用户ID
		List<Integer> userIdList = userPostList.stream().map(entity -> Integer.parseInt(entity.getUserId().toString())).collect(Collectors.toList());
		// 获取当前用户
		Integer curUserId = SecurityUtils.getUser().getId();
		boolean flag = userIdList.contains(curUserId);
		return R.ok(flag);
	}

	@Override
	public List<String> getUserNamesByPost(Integer deptId, String postCode) {

		List<Integer> deptIds;

		if (deptId != null) {
			// 查询公司信息
			SysDept sysDept = this.sysDeptService.getById(deptId);
			// 判断是否为分公司
			if (!DeptConstant.DEPT_TYPE_THREE.equals(sysDept.getDeptType())) {
				return this.sysUserMapper.getUserNamesByPost(deptId, postCode);
			}

			// 分为公司时查询分公司下的岗位
			List<SysDept> sysDepts = new ArrayList<>();
			sysDepts.add(sysDept);
			getChildrenDept(sysDept.getDeptId(), sysDepts);

			// 查询分公司下的岗位
			deptIds = sysDepts.stream().map(SysDept::getDeptId).collect(Collectors.toList());
		} else {
			deptIds = null;
		}

		return this.sysUserMapper.getUserNamesByDepts(deptIds, postCode);
	}

	/**
	 * 获取子级部门
	 * @param deptId 父级部门ID
	 * @param sysDepts 子级部门集合
	 */
	void getChildrenDept(Integer deptId, List<SysDept> sysDepts) {
		// 查询是否存在子级部门
		List<SysDept> childrenSysdepts = this.sysDeptService.list(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getParentId, deptId));
		sysDepts.addAll(childrenSysdepts);
		// 循环遍历查询下一节点
		if (CollectionUtils.isNotEmpty(childrenSysdepts)) {
			for (SysDept sysDept : childrenSysdepts) {
				getChildrenDept(sysDept.getDeptId(), sysDepts);
			}
		}

	}

	/**
	 * 根据部门ID和岗位ID获取用户信息
	 *
	 * @param query 查询
	 * @return {@link List<SysUser>}
	 */
	@Override
	public List<SysUser> listUserByPost(PostQuery query) {
		List<Integer> deptIdList = query.getDeptIdList();
		List<String> postIdList = query.getPostIdList();
		// 获取部门下所有用户
		List<SysUser> userList = baseMapper.selectList(Wrappers.<SysUser>lambdaQuery()
				.in(ObjectUtils.isNotEmpty(deptIdList) && deptIdList.size() > 0, SysUser::getDeptId, deptIdList));
		// 获取用户、岗位关联信息
		List<SysUserPost> userPostList = sysUserPostService.list(Wrappers.<SysUserPost>lambdaQuery()
				.in(ObjectUtils.isNotEmpty(postIdList) && postIdList.size() > 0, SysUserPost::getPostId, postIdList));
		// 获取用户ID
		List<Integer> userIdList = userPostList.stream().map(entity -> Integer.parseInt(entity.getUserId().toString())).collect(Collectors.toList());
		// 过滤用户
		userList = userList.stream().filter(entity -> userIdList.contains(entity.getUserId())).collect(Collectors.toList());
		return userList;
	}

	/**
	 * 用户通过部门id查询列表
	 *
	 * @param query 查询
	 * @return {@link List<SysUser>}
	 */
	@Override
	public List<SysUser> listUserByDeptIds(UserDeptQuery query) {
		return baseMapper.listUserByDeptIds(query);
	}

	/**
	 * 根据角色标识及租户ID获取用户信息
	 *
	 * @param userRoleQuery 用户角色查询
	 * @return {@link List<SysUser>}
	 */
	@Override
	public List<SysUser> listUserByRoleCode(UserRoleQuery userRoleQuery) {
		return baseMapper.listUserByRoleCode(userRoleQuery);
	}

	/**
	 * 移动端-通讯录列表
	 *
	 * @param page
	 * @param query
	 * @return
	 */
	@Override
	public Page<SysUser> pageMobile(Page page, UsersQuery query) {
		//查询条件
		String name = query.getFullname();
		List<SysDept> deptList = new ArrayList<>();
		if(StringUtils.isNotBlank(name)){
			deptList = sysDeptService.list(Wrappers.<SysDept>lambdaQuery()
					.eq(SysDept::getTenantId, TenantContextHolder.getTenantId())
					.like(SysDept::getName, name)
					.orderByDesc(SysDept::getCreateTime));
		}
		//模糊查询部门名称列表
		List<Integer> deptIds = new ArrayList<>();
		if(!deptList.isEmpty()){
			deptIds = deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
		}
		List<Integer> finalDeptIds = deptIds;
		//分页查询
		Page<SysUser> pageResult = baseMapper.selectPage(page, Wrappers.<SysUser>lambdaQuery()
				.eq(SysUser::getTenantId, TenantContextHolder.getTenantId())
				.eq(StringUtils.isNotBlank(query.getDeptId()), SysUser::getDeptId, query.getDeptId())
				.and(StringUtils.isNotBlank(name), wp -> wp.like(StringUtils.isNotBlank(name), SysUser::getFullname, name)
						.or().in(ObjectUtils.isNotEmpty(finalDeptIds),SysUser::getDeptId, finalDeptIds))
				.orderByDesc(SysUser::getCreateTime));

		//部门名称
		pageResult.convert(e ->{
			SysDept sysDept = sysDeptService.getById(e.getDeptId());
			e.setDeptName(sysDept.getName());
			// 获取当前用户关联岗位
			List<SysUserPost> sysUserPostList = sysUserPostService.list(Wrappers.<SysUserPost>lambdaQuery()
					.eq(SysUserPost::getUserId, e.getUserId()));
			// 获取岗位信息
			List<Long> postIdList = sysUserPostList.stream().map(entity -> entity.getPostId()).collect(Collectors.toList());
			if (ObjectUtils.isNotEmpty(postIdList) && postIdList.size() > 0) {
				List<SysPost> sysPostList = sysPostService.listByIds(postIdList);
				String postNames = sysPostList.stream().map(entity -> entity.getPostName()).collect(Collectors.joining(","));
				e.setPostName(postNames);
			}
			return e;
		});
		return pageResult;
	}

	/**
	 * 手机更新用户
	 *
	 * @param userDto dto
	 * @return {@link R}<{@link Boolean}>
	 */
	@Override
	@CacheEvict(value = CacheConstants.USER_DETAILS, key = "#userDto.username")
	public R<Boolean> mobileUpdateUser(MobileUpdateUserDTO userDto) {
		if (CharSequenceUtil.isNotBlank(userDto.getPhone()) && !Validator.isMobile(userDto.getPhone())) {
			return R.failed("手机号格式不正确！");
		}
		if (CharSequenceUtil.isNotBlank(userDto.getEmail()) && !Validator.isEmail(userDto.getEmail())) {
			return R.failed("邮箱格式不正确！");
		}
		if (CharSequenceUtil.isNotBlank(userDto.getPhone())) {
			Integer count = baseMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
					.ne(SysUser::getUserId, SecurityUtils.getUser().getId())
					.eq(SysUser::getPhone, userDto.getPhone()));
			if (count > 0) {
				return R.failed("手机号已存在！");
			}
		}
		// 修改信息
		int update = baseMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
				.eq(SysUser::getUserId, SecurityUtils.getUser().getId())
				.set(CharSequenceUtil.isNotBlank(userDto.getPhone()), SysUser::getPhone, userDto.getPhone())
				.set(CharSequenceUtil.isNotBlank(userDto.getAvatar()), SysUser::getAvatar, userDto.getAvatar())
				.set(CharSequenceUtil.isNotBlank(userDto.getEmail()), SysUser::getEmail, userDto.getEmail())
				.set(CharSequenceUtil.isNotBlank(userDto.getFullname()), SysUser::getFullname, userDto.getFullname()));
		return R.ok();
	}

    /**
     * 根据登录用户名获取用户集
     *
     * @param usernames 登录用户名
     * @param tenantId  租户id
     * @return 用户集
     */
    @Override
    public Map<String, SysUser> getUserByUsernames(String usernames, String tenantId) {
        //获取用户集
        List<SysUser> sysUsers = baseMapper.getUsersByName(usernames, Integer.parseInt(tenantId));
        return sysUsers.stream().collect(Collectors.toMap(SysUser::getUsername, Function.identity()));
    }

	/**
	 * 获取用户职位及角色信息
	 * @param deptIds 部门id集
	 * @return 用户信息
	 */
	@Override
	public List<UserRolePostVO> listUserRolePost(List<String> deptIds) {
		return sysUserMapper.listUserRolePost(deptIds);
	}

    /**
     * 根据登录用户名获取用户集
     *
     * @param userIds  用户id
     * @param tenantId 租户id
     * @return 用户集
     */
    @Override
    public Map<String, SysUser> getUserByUserIds(String userIds, String tenantId) {
        //查询用户信息
        List<SysUser> sysUsers = baseMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                .in(SysUser::getUserId, StrUtil.split(userIds,StringPool.COMMA.charAt(0)))
                .eq(SysUser::getTenantId, Integer.parseInt(tenantId)));
		List<String> userNames = sysUsers.stream().map(s -> s.getUsername()).collect(Collectors.toList());
		sysUsers = baseMapper.getUsersByName(StrUtil.join(StrUtil.COMMA, userNames), Integer.parseInt(tenantId));
		return sysUsers.stream().collect(Collectors.toMap(u -> u.getUserId().toString(), Function.identity()));
    }



	@Override
	public Page<AppraiseUserInfoVO> appraiseUserpage(Page page, AppraiseUserDTO userDTO) {
    	//分页查询用户列表
		Page<AppraiseUserInfoVO> appraiseUserInfoVOPage = baseMapper.appraiseUserpage(page, userDTO, new DataScope());
		return appraiseUserInfoVOPage;
	}

	@Override
	public Page<SuperviseUserInfoVO> superviseUserPage(Page page, AppraiseUserDTO userDTO) {
		//分页查询用户列表
		Page<SuperviseUserInfoVO> superviseUserInfoVOPage = baseMapper.superviseUserpage(page, userDTO, new DataScope());
		return superviseUserInfoVOPage;
	}

	@Override
	public List<SuperviseUserInfoVO> superviseUserList(AppraiseUserDTO userDTO) {
		List<SuperviseUserInfoVO> superviseUserInfoVOS = baseMapper.superviseUserList(userDTO);
		return superviseUserInfoVOS;
	}

	/**
	 * 根据部门id 姓名/邮箱/手机号 查询用户列表
	 *
	 * @param deptId 部门id
	 * @param queryName 查询条件名称
	 * @return 用户集
	 */
	@Override
	public List<SysUser> getUserListByQuery(Integer deptId, String queryName) {

		//查询用户信息
		return  baseMapper.selectList(Wrappers.<SysUser>lambdaQuery()
				.eq(ObjectUtil.isNotNull(deptId),SysUser::getDeptId, deptId)
				.and(StringUtils.isNotBlank(queryName),s->s.like(SysUser::getFullname,queryName)
						.or().like(SysUser::getEmail,queryName)
						.or().like(SysUser::getPhone,queryName))
				.orderByDesc(SysUser::getUpdateTime)
		);
	}

	/**
	 * 根据角色标识查询用户列表
	 *
	 * @param role 角色
	 * @return 用户列表
	 */
	@Override
	public List<SysUser> getUserListByRole(String role, Integer tenantId) {
		//校验角色
		if(StringUtils.isNotBlank(role)){
			//查询用户列表
			return baseMapper.selectUserListByRole(role,tenantId);

		}

		return null;
	}

	/**
	 * 分页查询
	 *
	 * @param dto 用户dto
	 * @return 分页列表
	 */
	@Override
	public QueryUserVO getRemoteUserPage( QueryUserDTO dto) {
		UserDTO userDTO = new UserDTO();
		//设置fullName
		userDTO.setFullName(dto.getFullName());

		Page<SysUser> page = new Page<>();
		page.setSize(dto.getSize());
		page.setCurrent(dto.getCurrent());

		IPage<UserVO> userVosPage = baseMapper.getUserVosPage(page, userDTO, new DataScope());

		//创建返回vo
		QueryUserVO queryUserVO = new QueryUserVO();
		//设置参数
		queryUserVO.setSize(userVosPage.getSize());
		//设置参数
		queryUserVO.setCurrent(userVosPage.getCurrent());
		//设置total
		queryUserVO.setTotal(userVosPage.getTotal());
		//设置
		queryUserVO.setRecord(userVosPage.getRecords());

		return  queryUserVO;
	}

	/**
	 * 根据用户Id获取角色code集合
	 *
	 * @param userId 用户Id
	 * @return 用户角色code集合
	 */
	@Override
	public List<String> getRoleCodeListByUserId(String userId) {
		return sysUserRoleService.getRoleCodeListByUserId(userId);
	}

	@Override
	public List<SysUser> getSupperAllUserByDeptId(String deptId) {
		Map<Integer, String> deptMap = sysDeptService.getDeptInfoByDeptId(deptId);
		String deptIds = deptMap.get(Integer.valueOf(deptId));
		if (StringUtils.isBlank(deptIds)){
			throw new ValidateCodeException("部门信息有误！");
		}
		List<String> deptIdList = Arrays.asList(deptIds.split(","));
		List<String> s = new ArrayList<>(deptIdList);
		s.add(deptId);
		return this.list(Wrappers.<SysUser>lambdaQuery().in(SysUser::getDeptId, s));
	}

	@Override
	public IPage<UserVO> getUsersWithRolePageOnRoleCodes(Page page, UserDTO userDTO, List<String> roleCodes) {
		if (CollectionUtils.isEmpty(roleCodes)){
			throw new ValidateCodeException("角色编码不能为空！");
		}
		return baseMapper.getUsersWithRolePageOnRoleCodes(page, userDTO, roleCodes, new DataScope());
	}

	@Override
	public List<UserVO> getUsersOnRoleCodes(List<String> roleCodes) {
		if (CollectionUtils.isEmpty(roleCodes)){
			throw new ValidateCodeException("角色编码不能为空！");
		}
		return baseMapper.getUsersOnRoleCodes(roleCodes);
	}

	@Override
	public IPage getUsersWithRolePageNoPermission(Page page, UserDTO userDTO) {
		return baseMapper.getUserVosPage(page, userDTO, null);
	}

	/**
	 * 查询当前运营管理员下的所有业务员
	 *
	 * @param mapJson
	 * @return R
	 */
	@Override
	public List<UserVO> getSalesmanList(String mapJson) {
		//转出json
		Map<String, Object> map = JSON.parseObject(mapJson, HashMap.class);
		//获取map中传来的参数
		Object userObject = map.get("user");
		Object pageObject = map.get("page");
		//转换类型
		UsersQuery usersQuery = null;
		Page page = null;
		if (userObject instanceof JSONObject) {
			JSONObject userJson = (JSONObject) userObject;
			usersQuery = userJson.toJavaObject(UsersQuery.class);
		}
		if (pageObject instanceof JSONObject) {
			JSONObject pageJson = (JSONObject) pageObject;
			page = pageJson.toJavaObject(Page.class);
		}
		return sysUserMapper.getSalesmanList(page,usersQuery);
	}

	@Override
	public List<SysUser> userListByRoleCode(String roleCode) {
		SysRole sysRole = sysRoleService.getOne(Wrappers.<SysRole>lambdaQuery().eq(SysRole::getRoleCode, roleCode));
		if (ObjectUtil.isNull(sysRole)){
			return new ArrayList<>();
		}
		return sysUserMapper.getUserListByRoleId(sysRole.getRoleId().toString());

	}

	/**
	 * 根据角色标识查询用户取最新时间
	 *
	 * @param userListByRolePageDTO 	查询条件
	 * @return 用户信息集
	 */
    @Override
    public SysUserPageVO getUserListByRolePage(UserListByRolePageDTO userListByRolePageDTO) {
    	//判断角色标识不可为空
		if (StringUtils.isBlank(userListByRolePageDTO.getRoleCode())){
			throw new ValidateCodeException("角色标识不可为空");
		}
		//创建分页参数
		Page<SysUser> sysUserPage = new Page<>();
		sysUserPage.setCurrent(userListByRolePageDTO.getCurrent());
		sysUserPage.setSize(userListByRolePageDTO.getSize());
		//根据角色标识获取角色id
		IPage<SysUser> userListByRolePage = sysUserMapper.getUserListByRolePage(sysUserPage, userListByRolePageDTO);
		SysUserPageVO sysUserPageVO = new SysUserPageVO();
		if (CollUtil.isEmpty(userListByRolePage.getRecords())){
			return sysUserPageVO;
		}
		sysUserPageVO.setCurrent(userListByRolePageDTO.getCurrent());
		sysUserPageVO.setSize(userListByRolePageDTO.getSize());
		sysUserPageVO.setTotal(userListByRolePage.getTotal());
		sysUserPageVO.setSysUserList(userListByRolePage.getRecords());
		return sysUserPageVO;
    }

	/**
	 * 密码修改检测
	 *
	 * @return R
	 */
	@Override
	public CheckPasswordStatusVO checkStatus() {
		//获取当前登录人
		ShopUser user = SecurityUtils.getUser();
		//校验是否登录成功
		if (BeanUtil.isEmpty(user)){
			throw new ValidateCodeException("登录失败请先登录");

		}
		//根据当前登录人查询人员信息
		SysUser sysUser = sysUserMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
				.eq(SysUser::getUsername, user.getUsername())
		);
		CheckPasswordStatusVO checkPasswordStatusVO = new CheckPasswordStatusVO();
		// 1. 首次登录未修改密码
		if (sysUser.getLastPasswordChange() == null) {
			checkPasswordStatusVO.setRequireChange(true);
			checkPasswordStatusVO.setReason("首次登录请修改密码");
			return checkPasswordStatusVO;
		}
		// 2. 超过90天未修改
		LocalDateTime now = LocalDateTime.now();
		long days = ChronoUnit.DAYS.between(sysUser.getLastPasswordChange(), now);

		if (days >= passwordChangeInterval) {
			checkPasswordStatusVO.setRequireChange(true);
			checkPasswordStatusVO.setReason(" 密码已过期（" + passwordChangeInterval + "天未修改），请立即更新");
			return checkPasswordStatusVO;
		}
		// 3. 无需修改
		checkPasswordStatusVO.setRequireChange(false);
		checkPasswordStatusVO.setReason("无需修改");
		return checkPasswordStatusVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void importUser(MultipartFile upload) {
		List<AddUserExcelImportVO> dataList = new ArrayList<>();
		try(InputStream inputStream1 = upload.getInputStream()){
			EasyExcelFactory.read(inputStream1, AddUserExcelImportVO.class
							,new AsyncSysUserBatchListener())
					.autoCloseStream(true)
					.ignoreEmptyRow(true)
					.useScientificFormat(false)
					.headRowNumber(1)
					.sheet(0)
					.doRead();
		} catch (Exception e){
			log.error("用户Excel文件导入异常", e);
			throw new ValidateCodeException("导入Excel文件出现异常: " + e.getMessage());
		}finally {
			// 更新导入记录信息表状态为已结束
			log.info("导入结束");
		}
	}

	@Override
	public void batchAddUsers(List<AddUserExcelImportVO> vos) {
		//遍历校验
		vos.forEach(SysUserServiceImpl::checkUserNullFields);
		//插入记录重复校验
		List<String> usernames = new ArrayList<>();
		List<String> usernumbers = new ArrayList<>();
		List<String> phones = new ArrayList<>();
		vos.forEach(v -> {
			if(usernames.contains(v.getUsername())){
				throw new ValidateCodeException("导入记录用户名中存在重复");
			}
			usernames.add(v.getUsername());
			if(usernumbers.contains(v.getUsernumber())){
				throw new ValidateCodeException("导入记录员工编码中存在重复");
			}
			usernumbers.add(v.getUsernumber());
			if(phones.contains(v.getPhone())){
				throw new ValidateCodeException("导入记录手机号中存在重复");
			}
			phones.add(v.getPhone());
		});
		//重复校验
		int count = baseMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
				.in(SysUser::getUsername, vos.stream().map(AddUserExcelImportVO::getUsername).collect(Collectors.toList()))
		);
		if (count>0) {
			throw new ValidateCodeException("与现有用户名重复！");
		}
		int count2 = baseMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
				.in(SysUser::getUsernumber, vos.stream().map(AddUserExcelImportVO::getUsernumber).collect(Collectors.toList()))
		);
		if (count2>0) {
			throw new ValidateCodeException("与现有员工编号重复！");
		}
		int count3 = baseMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
				.in(SysUser::getPhone, vos.stream().map(AddUserExcelImportVO::getPhone).collect(Collectors.toList()))
		);
		if (count3>0) {
			throw new ValidateCodeException("与现有手机号重复！");
		}
		List<SysUser> sysUserList = new ArrayList<>();
		//遍历
		vos.forEach(importVo -> {
			SysUser sysUser = new SysUser();
			BeanUtils.copyProperties(importVo, sysUser);
			sysUser.setIsLeader("0");
			if("上级".equals(importVo.getIsLeader())){
				sysUser.setIsLeader("1");
			}
			sysUser.setLockFlag("0");
			if("锁定".equals(importVo.getLockFlag())){
				sysUser.setLockFlag("9");
			}
			sysUser.setDelFlag(CommonConstants.STATUS_NORMAL);
			sysUser.setPassword(ENCODER.encode(importVo.getPassword()));
			sysUser.setDelFlag(CommonConstants.STATUS_NORMAL);
			sysUser.setPassword(ENCODER.encode(importVo.getPassword()));
			sysUserList.add(sysUser);
		});
		//保存
		saveBatch(sysUserList);
		//角色初始化
		List<SysUserRole> roleList = new ArrayList<>();
		//查询所有角色
		List<SysRole> roles = sysRoleService.list();
		Map<String, Integer> roleMap = roles.stream().collect(Collectors.toMap(SysRole::getRoleName, SysRole::getRoleId,(e,r)->e));
		Map<String, Integer> map = sysUserList.stream().collect(Collectors.toMap(SysUser::getUsername, SysUser::getUserId, (e,r)->e));
		vos.forEach(vo -> {
			List<SysUserRole> userRoleList = Arrays.asList(vo.getRole().split(StrUtil.COMMA)).stream().map(roleName -> {
				SysUserRole userRole = new SysUserRole();
				userRole.setUserId(map.get(vo.getUsername()));
				Integer roleId = roleMap.get(roleName);
				if(ObjectUtil.isNull(roleId)){
					throw new ValidateCodeException(String.format("该用户角色不存在：%s",roleName));
				}
				userRole.setRoleId(roleMap.get(roleName));
				return userRole;
			}).collect(Collectors.toList());
			roleList.addAll(userRoleList);
		});
		if(CollUtil.isNotEmpty(roleList)){
			sysUserRoleService.saveBatch(roleList);
		}
	}

	/**
	 * 用户信息空校验
	 * @param importVo i
	 */
	private static void checkUserNullFields(AddUserExcelImportVO importVo) {
		if(CharSequenceUtil.isBlank(importVo.getUsername())){
			throw new ValidateCodeException("用户名不能为空");
		}
		if(CharSequenceUtil.isBlank(importVo.getPassword())){
			throw new ValidateCodeException("密码不能为空");
		}
		if(CharSequenceUtil.isBlank(importVo.getUsernumber())){
			throw new ValidateCodeException("员工编号");
		}
		// 校验手机号是否重复
		if (CharSequenceUtil.isBlank(importVo.getPhone())) {
			throw new ValidateCodeException("手机号不能为空！");
		}
		if (CharSequenceUtil.isBlank(importVo.getEmail())) {
			throw new ValidateCodeException("邮箱不能为空！");
		}
		if (!Validator.isMobile(importVo.getPhone())) {
			throw new ValidateCodeException("手机号格式不正确！");
		}
		if (!Validator.isEmail(importVo.getEmail())) {
			throw new ValidateCodeException("邮箱格式不正确！");
		}
		if (CharSequenceUtil.isBlank(importVo.getIsLeader())) {
			throw new ValidateCodeException("身份不能为空！");
		}
		if (CharSequenceUtil.isBlank(importVo.getLockFlag())) {
			throw new ValidateCodeException("状态不能为空！");
		}
		// 密码强度校验
		String password = importVo.getPassword();
		if (StringUtils.isBlank(password)) {
			throw new ValidateCodeException("密码不能为空！");
		}
		// 英文大小写、特殊字符、数字、四个满足三个
		// 长度不小于8位
		if (password.length() < 8) {
			throw new ValidateCodeException("密码长度不能小于八位！");
		}
		//密码复杂性校验
		checkPasswordRule(password);
	}

	/**
	 * 密码格式校验
	 * @param password 密码
	 */
    private static void checkPasswordRule(String password) {
        boolean hasUpperCase = password.matches(".*[A-Z].*");
        boolean hasLowerCase = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecialChar = password.matches(".*[!@#$%&*.?:|].*");
        int conditionsMet = 0;
        if (hasUpperCase) conditionsMet++;
        if (hasLowerCase) conditionsMet++;
        if (hasDigit) conditionsMet++;
        if (hasSpecialChar) conditionsMet++;
        if (conditionsMet < 3) {
            throw new ValidateCodeException("密码强度要求满足:英文字母大小写、特殊字符、数字中任意三个！");
        }
    }

}
