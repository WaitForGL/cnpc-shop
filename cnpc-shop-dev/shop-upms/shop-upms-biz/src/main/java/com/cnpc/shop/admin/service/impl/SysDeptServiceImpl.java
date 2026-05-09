package com.cnpc.shop.admin.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.constant.DeptConstant;
import com.cnpc.shop.admin.api.dto.DeptTree;
import com.cnpc.shop.admin.api.dto.SubordinateDeptTreeDTO;
import com.cnpc.shop.admin.api.dto.TransferDeptTreeDTO;
import com.cnpc.shop.admin.api.dto.TreeNode;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.entity.SysDeptRelation;
import com.cnpc.shop.admin.api.entity.SysTenant;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.query.DeptQuery;
import com.cnpc.shop.admin.api.util.TreeUtil;
import com.cnpc.shop.admin.api.vo.*;
import com.cnpc.shop.admin.mapper.SysDeptMapper;
import com.cnpc.shop.admin.mapper.SysRoleMapper;
import com.cnpc.shop.admin.mapper.SysTenantMapper;
import com.cnpc.shop.admin.mapper.SysUserMapper;
import com.cnpc.shop.admin.service.SysDeptRelationService;
import com.cnpc.shop.admin.service.SysDeptService;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.data.datascope.DataScope;
import com.cnpc.shop.common.data.tenant.TenantContextHolder;
import com.cnpc.shop.common.security.util.SecurityUtils;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 部门管理 服务实现类
 * </p>
 *
 * @author shop
 * @since 2018-01-20
 */
@Service
@AllArgsConstructor
@Log4j2
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

	private final SysDeptRelationService sysDeptRelationService;

	private final SysDeptMapper deptMapper;
	private final SysTenantMapper sysTenantMapper;
	private final SysRoleMapper sysRoleMapper;
	private final SysUserMapper sysUserMapper;

	/**
	 * 添加信息部门
	 * @param dept 部门
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean saveDept(SysDept dept) {
		// 校验是否父部门是否存在，如果不存在，则不处理
		Integer parentId = dept.getParentId();
		if (ObjectUtils.isEmpty(parentId)) {
			throw new ValidateCodeException("父节点部门不能为空！");
		}
		Integer count = deptMapper.selectCount(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getDeptId, parentId));
		if (0 != dept.getParentId() && count == 0) {
			throw new ValidateCodeException("父节点部门有误，请刷新页面后重新添加！");
		}
		// 校验同级部门下名称不能重复
		List<SysDept> sysDeptList = deptMapper.selectList(Wrappers.<SysDept>lambdaQuery()
				.eq(SysDept::getParentId, parentId)
				.select(SysDept::getName)
		);
		if (CollectionUtils.isNotEmpty(sysDeptList)) {
			Set<String> deptNames = sysDeptList.stream().map(SysDept::getName).collect(Collectors.toSet());
			if (deptNames.contains(dept.getName())) {
				throw new ValidateCodeException("同一层级下，部门名称不能存在重复！");
			}
		}
		SysDept sysDept = new SysDept();
		BeanUtils.copyProperties(dept, sysDept);
		this.save(sysDept);
		sysDeptRelationService.insertDeptRelation(sysDept);
		return Boolean.TRUE;
	}

	/**
	 * 删除部门
	 * @param id 部门 ID
	 * @return 成功、失败
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean removeDeptById(Integer id) {
		// 级联删除部门
		List<Integer> idList = sysDeptRelationService
				.list(Wrappers.<SysDeptRelation>query().lambda().eq(SysDeptRelation::getAncestor, id)).stream()
				.map(SysDeptRelation::getDescendant).collect(Collectors.toList());

		if (CollUtil.isNotEmpty(idList)) {
			this.removeByIds(idList);
		}

		// 删除部门级联关系
		sysDeptRelationService.deleteAllDeptRealtion(id);
		return Boolean.TRUE;
	}

	/**
	 * 更新部门
	 * @param sysDept 部门信息
	 * @return 成功、失败
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean updateDeptById(SysDept sysDept) {
		// 更新部门状态
		this.updateById(sysDept);
		// 更新部门关系
		SysDeptRelation relation = new SysDeptRelation();
		relation.setAncestor(sysDept.getParentId());
		relation.setDescendant(sysDept.getDeptId());
		sysDeptRelationService.updateDeptRealtion(relation);
		return Boolean.TRUE;
	}

	/**
	 * 获取各租户下部门List
	 * @return
	 */
	@Override
	public List<TenantDeptTreeVO> getTenantDeptList() {
		List<SysTenant> list = sysTenantMapper.selectList(Wrappers.<SysTenant>lambdaQuery().eq(SysTenant::getStatus, CommonConstants.STATUS_NORMAL));
		log.debug("查询租户list==="+list);
		List<TenantDeptTreeVO> deptList=new ArrayList<>();
		list.stream().forEach(sysTenant -> {
			//根据租户查询租户下部门
			TenantDeptTreeVO tenantDeptTree=new TenantDeptTreeVO();
			SysTenantVO tenant=new SysTenantVO();
			BeanUtils.copyProperties(sysTenant,tenant);
			//租户级别
			tenant.setDeptLevel("0");
			tenantDeptTree.setTenantV0(tenant);
			TenantContextHolder.setTenantId(sysTenant.getId());
			// 查询全部部门
			List<SysDept> deptAllList = deptMapper.selectList(Wrappers.emptyWrapper());
			if(ObjectUtils.isNotEmpty(deptAllList)){
				// 查询数据权限内部门
				List<Integer> deptOwnIdList = deptMapper.selectListByScope(Wrappers.emptyWrapper(), new DataScope()).stream()
						.map(SysDept::getDeptId).collect(Collectors.toList());

				// 权限内部门
				List<DeptTreeVO> collect = deptAllList.stream().filter(dept -> dept.getDeptId().intValue() != dept.getParentId())
						.sorted(Comparator.comparingInt(SysDept::getSort)).map(dept -> {
							DeptTreeVO node = new DeptTreeVO();
							node.setId(dept.getDeptId());
							node.setParentId(dept.getParentId());
							node.setName(dept.getName());

							// 有权限不返回标识
							if (deptOwnIdList.contains(dept.getDeptId())) {
								node.setIsLock(Boolean.FALSE);
							}
							return node;
						}).collect(Collectors.toList());
				List<DeptTreeVO> build = TreeUtil.build(collect, 0);
				tenantDeptTree.setTreeVo(build);
			}
			//添加集合
			deptList.add(tenantDeptTree);

		});

		return deptList;
	}

	/**
	 * 根据登录角色查询调入调出单位
	 * @return
	 */
	@Override
	public TenantDeptVO getTenantDeptListByRole() {
		Integer parentId=0;
		String deptType="2";
		TenantDeptVO vo = new TenantDeptVO();
		Integer deptId = SecurityUtils.getUser().getDeptId();
		SysDept sysDept = deptMapper.selectOne(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getDeptId, deptId));
		List<SysDept> deptAllList = new ArrayList<>();
		if(sysDept.getParentId() .equals( parentId)){
			//顶级父节点查询所有分公司
			deptAllList = deptMapper.selectList(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getDeptType,deptType));
		}else {
			deptAllList = deptMapper.getDeptListById(deptId);
			deptAllList = deptAllList.stream().filter(dept -> !dept.getDeptId().equals(deptId)).collect(Collectors.toList());

		}

		if (ObjectUtils.isNotEmpty(deptAllList)) {
			// 查询数据权限内部门
			List<Integer> deptOwnIdList = deptMapper.selectListByScope(Wrappers.emptyWrapper(), new DataScope()).stream()
					.map(SysDept::getDeptId).collect(Collectors.toList());

			// 权限内部门
			List<DeptTreeVO> collect = deptAllList.stream().filter(dept -> dept.getDeptId().intValue() != dept.getParentId())
					.sorted(Comparator.comparingInt(SysDept::getSort)).map(dept -> {
						DeptTreeVO node = new DeptTreeVO();
						node.setId(dept.getDeptId());
						node.setParentId(dept.getParentId());
						node.setName(dept.getName());
						// 有权限不返回标识
						if (deptOwnIdList.contains(dept.getDeptId())) {
							node.setIsLock(Boolean.FALSE);
						}
						return node;
					}).collect(Collectors.toList());
			List<DeptTreeVO> build = TreeUtil.build(collect, deptId);

			vo.setDeptTreeVo(build);
		}
		return vo;
	}

	/**
	 * 获取当前登录人有权限的部门列表
	 * @return List<SysDept>
	 */
	@Override
	public List<SysDept> getDeptByRole() {
		return deptMapper.selectListByScope(Wrappers.emptyWrapper(), new DataScope());
	}


	/**
	 * 查询总公司下部门和分公司列表
	 * @return List<SysDept>
	 */
	@Override
	public List<SysDept> getDeptByDeptType() {

		return deptMapper.getDeptListByDeptType();
	}

	@Override
	public List<SysDept> getDeptByUser() {
		List<SysDept> sysDepts = new ArrayList<>();
		// 获取当前登录人的部门信息
		Integer deptId = SecurityUtils.getUser().getDeptId();
		SysDept sysDept = this.deptMapper.selectById(deptId);
		// 判断部门是否为总公司或者分公司
		if (DeptConstant.DEPT_TYPE_ONE.equals(sysDept.getDeptType())
				|| DeptConstant.DEPT_TYPE_THREE.equals(sysDept.getDeptType())) {
			getChildrenDept(deptId, sysDepts, sysDept.getDeptType());

			if (DeptConstant.DEPT_TYPE_THREE.equals(sysDept.getDeptType())) {
				sysDepts.add(sysDept);
			}
			return sysDepts;
		}

		// 查询分公司或者总公司
		sysDept = getHeaderDept(sysDept.getParentId());

		getChildrenDept(sysDept.getDeptId(), sysDepts, sysDept.getDeptType());

		if (DeptConstant.DEPT_TYPE_THREE.equals(sysDept.getDeptType())) {
			sysDepts.add(sysDept);
		}

		return sysDepts;
	}

	/**
	 * 根据条件查询部门树形结构
	 *
	 * @param query 查询
	 * @return {@link List<DeptTree>}
	 */
	@Override
	public List<DeptTree> selectTreeByQuery(DeptQuery query) {
		// 查询全部部门
		List<SysDept> deptAllList = deptMapper.selectList(Wrappers.emptyWrapper());
		// 查询数据权限内部门
		List<Integer> deptOwnIdList = deptMapper.selectListByScope(Wrappers.emptyWrapper(), new DataScope()).stream()
				.map(SysDept::getDeptId).collect(Collectors.toList());

		// 权限内部门
		List<DeptTree> collect = deptAllList.stream().filter(dept -> conditionDept(dept, query))
				.sorted(Comparator.comparingInt(SysDept::getSort)).map(dept -> {
					DeptTree node = new DeptTree();
					node.setId(dept.getDeptId());
					node.setParentId(dept.getParentId());
					node.setName(dept.getName());
					node.setDeptType(dept.getDeptType());

					// 有权限不返回标识
					if (deptOwnIdList.contains(dept.getDeptId())) {
						node.setIsLock(Boolean.FALSE);
					}
					return node;
				}).collect(Collectors.toList());
		return TreeUtil.build(collect, 0);
	}

	/**
	 * 移动办公通讯录部门组织架构
	 *
	 * @param query 查询
	 * @return {@link List}<{@link DeptStructureTreeVO}>
	 */
	@Override
	public List<DeptStructureTreeVO> organizationStructureTree(DeptQuery query) {
		// 查询全部部门
		List<SysDept> deptAllList = new ArrayList<>();
		if (CharSequenceUtil.isNotBlank(query.getDeptId())) {
			//deptAllList = deptMapper.selectList(Wrappers.<SysDept>lambdaQuery()
			//		.and(consumer -> {
			//			consumer.eq(SysDept::getParentId, query.getDeptId());
			//			consumer.or().eq(SysDept::getDeptId, query.getDeptId());
			//		}));
			deptAllList = deptMapper.selectDept(query.getDeptId());
		} else {
			deptAllList = deptMapper.selectList(Wrappers.emptyWrapper());
		}
		Map<Integer, List<SysUser>> userMap = new HashMap<>();
		//获得所有部门的id
		if (CollectionUtil.isNotEmpty(deptAllList)){
			List<Integer> deptId = deptAllList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
			List<SysUser> userList = sysUserMapper.selectList(Wrappers.<SysUser>lambdaQuery().in(SysUser::getDeptId,deptId));
			//根据部门id进行分组
			 userMap = userList.stream().collect(Collectors.groupingBy(SysUser::getDeptId));
		}
		// 查询数据权限内部门
		Map<Integer, List<SysUser>> finalUserMap = userMap;
		List<DeptStructureTreeVO> collect = deptAllList.stream()
				.sorted(Comparator.comparingInt(SysDept::getSort)).map(dept -> {
					DeptStructureTreeVO node = new DeptStructureTreeVO();
					node.setId(dept.getDeptId());
					node.setParentId(dept.getParentId());
					node.setName(dept.getName());
					Integer count = sysUserMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getDeptId, node.getId()));
					node.setMemberNum(count);
					node.setDeptNum(count);
					node.setDeptType(dept.getDeptType());
					// 获取公司下面的人员信息
					List<SysUser> sysUsers = finalUserMap.get(node.getId());
					//List<SysUser> userList = sysUserMapper.selectList(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getDeptId, node.getId()));
					node.setUserList(sysUsers);
                    /*if (DeptConstant.DEPT_TYPE_ONE.equals(dept.getDeptType()) || DeptConstant.DEPT_TYPE_THREE.equals(dept.getDeptType())) {
						List<SysUser> userList = sysUserMapper.selectList(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getDeptId, node.getId()));
						node.setUserList(userList);
					}*/
					return node;
				}).collect(Collectors.toList());
		Boolean deptIdFlag = CharSequenceUtil.isNotBlank(query.getDeptId());
		//递归设置子集
		List<DeptStructureTreeVO> list = collect.stream()
				.filter(node -> 0 == node.getParentId() || (deptIdFlag && node.getId() == Integer.parseInt(query.getDeptId())))
				.map(node -> {
					node.setChildren(streamPeekGetTree(node, collect, query));
					return node;
				})
				.collect(Collectors.toList());
		if (ObjectUtils.isNotEmpty(query) && StrUtil.isNotBlank(query.getDeptName())) {
			treeMatch(list, query.getDeptName());
		}
		return list;
	}

	/**
	 * 获取总公司及分公司部门
	 *
	 * @return {@link List}<{@link DeptStructureTreeVO}>
	 */
	@Override
	public List<DeptStructureTreeVO> getParentAndBranchDept() {
		List<SysDept> deptAllList = deptMapper.selectList(Wrappers.<SysDept>lambdaQuery()
				.and(consumer -> {
					consumer.or().eq(SysDept::getDeptType, DeptConstant.DEPT_TYPE_ONE);
					consumer.or().eq(SysDept::getDeptType, DeptConstant.DEPT_TYPE_THREE);
				}));
		// 数据转换
		List<DeptStructureTreeVO> collect = deptAllList.stream()
				.sorted(Comparator.comparingInt(SysDept::getSort)).map(dept -> {
					DeptStructureTreeVO node = new DeptStructureTreeVO();
					node.setId(dept.getDeptId());
					node.setParentId(dept.getParentId());
					node.setName(dept.getName());
					node.setDeptType(dept.getDeptType());
					return node;
				}).collect(Collectors.toList());
		List<DeptStructureTreeVO> list = collect.stream()
				.filter(node -> 0 == node.getParentId())
				.map(node -> {
					node.setChildren(streamPeekGetTree(node, collect, null));
					return node;
				})
				.collect(Collectors.toList());
		return list;
	}

	/**
	 * 根据部门Id集合获取部门信息集合
	 * @param deptIds 部门Id
	 * @return {@link R}<{@link List}<{@link DeptInfoVO}>>
	 */
	@Override
	public List<DeptInfoVO> getDeptInfoList(String deptIds) {
		//去除重复的部门Id
		List<String> deptIdList = Arrays.asList(deptIds.split(",")).stream().distinct().collect(Collectors.toList());
		//获取部门信息集合
		List<DeptInfoVO> deptInfoList = deptMapper.getDeptInfoList(deptIdList);
		//顶级部门父级id赋值0
		deptInfoList.stream().forEach(d ->{
			if(ObjectUtil.isNull(d.getParentId())){
				d.setParentId("0");
			}
		});
		//根据父级Id分组
		Map<String, List<DeptInfoVO>> collect = deptInfoList.stream()
				//过滤父级为空的
				.filter(d -> StringUtils.isNotBlank(d.getParentId()))
				.collect(Collectors.groupingBy(DeptInfoVO::getParentId));
		Set<Map.Entry<String, List<DeptInfoVO>>> entries = collect.entrySet();
		Iterator<Map.Entry<String, List<DeptInfoVO>>> iterator = entries.iterator();
		List<DeptInfoVO> list = new ArrayList<>();
		while (iterator.hasNext()) {
			Map.Entry<String, List<DeptInfoVO>> next = iterator.next();
			List<DeptInfoVO> value = next.getValue();
			//获取所有子级Id
			String deptId = String.join(",", value.stream().map(n -> n.getDeptId()).collect(Collectors.toList()));
			int i = 0 ;
			for (DeptInfoVO deptInfo : value) {
				if(i == 0){
					DeptInfoVO deptInfoVO = new DeptInfoVO();
					deptInfoVO.setDeptId(deptId);
					deptInfoVO.setDeptName(deptInfo.getParentName());
					deptInfoVO.setParentId("0");
					deptInfoVO.setParentName(null);
					list.add(deptInfoVO);
				}
				deptInfo.setDeptName(deptInfo.getParentName()+"-"+deptInfo.getDeptName());
				list.add(deptInfo);
				i++;
			}
		}
		log.info(JSON.toJSONString(list));
		return list;
	}

	@Override
	public List<DeptInfoVO> getAppraiseDeptInfoList(String deptIds) {
		//去除重复的部门Id
		List<String> deptIdList = Arrays.asList(deptIds.split(",")).stream().distinct().collect(Collectors.toList());
		//获取部门信息集合
		List<DeptInfoVO> deptInfoList = deptMapper.getDeptInfoList(deptIdList);
		//根据父级Id分组
		Map<String, List<DeptInfoVO>> collect = deptInfoList.stream().collect(Collectors.groupingBy(DeptInfoVO::getParentId));
		Set<Map.Entry<String, List<DeptInfoVO>>> entries = collect.entrySet();
		Iterator<Map.Entry<String, List<DeptInfoVO>>> iterator = entries.iterator();
		List<DeptInfoVO> list = new ArrayList<>();
		while (iterator.hasNext()) {
			Map.Entry<String, List<DeptInfoVO>> next = iterator.next();
			List<DeptInfoVO> value = next.getValue();
			for (DeptInfoVO deptInfo : value) {
				deptInfo.setDeptName(deptInfo.getParentName()+"-"+deptInfo.getDeptName());
				list.add(deptInfo);
			}
		}
		log.info(JSON.toJSONString(list));
		return list;
	}


	/**
	 * 获取所有中心部门及子部门
	 * @return {@link R}<{@link List}<{@link SysDeptCenter}>>
	 */
    @Override
    public SysDeptCenter getSysDeptCenter() {

    	//查询所有总公司的部门
		List<SysDept> sysDeptList = deptMapper.selectList(Wrappers.<SysDept>lambdaQuery()
				//查询所有总公司和其下的部门
				.and(wq -> wq.eq(SysDept::getDeptType, "1").or().eq(SysDept::getDeptType, "2"))
				//排序
				.orderByAsc(SysDept::getSort)
		);
		//校验
		if (CollectionUtils.isEmpty(sysDeptList)){
			return new SysDeptCenter();
		}
		//获得所有id集合
		return getSysDeptCenter(sysDeptList);
	}

	/**
	 * 获取所有总公司及部门
	 * @return {@link R}<{@link List}<{@link SysDeptCenter}>>
	 */
	@Override
	public SysDeptCenterVO getShopDepartment() {

		//查询所有总公司的部门
		List<SysDept> sysDeptList = deptMapper.selectList(Wrappers.<SysDept>lambdaQuery()
				//查询所有总公司和其下的部门
				.and(wq -> wq.eq(SysDept::getDeptType, "1").or().eq(SysDept::getDeptType, "2"))
		);
		//校验
		if (CollectionUtils.isEmpty(sysDeptList)){
			return new SysDeptCenterVO();
		}
		//获得所有id集合
		List<Integer> deptId = sysDeptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
		//创建返回值集合
		SysDeptCenterVO sysDeptCenter = new SysDeptCenterVO();
		//判断第一层级
		sysDeptList.forEach(n -> {
			//判断没有父级id的则为第一层
			if (!deptId.contains(n.getParentId())) {
				//设置部门id
				sysDeptCenter.setId(n.getDeptId());
				//设置部门名称
				sysDeptCenter.setName(n.getName());
				//设置父id
				sysDeptCenter.setParentId(n.getParentId());
				//设置部门类型
				sysDeptCenter.setDeptType(n.getDeptType());
			}
		});
		//创建集合接收子集
		List<SysDeptCenterVO> sysDeptCenters = new ArrayList<>();
		//排除id为一级id
		sysDeptList.forEach(m -> {
			//设置子集
			if (m.getParentId().equals(sysDeptCenter.getId())) {
				//创建返回vo
				SysDeptCenterVO sysDeptCenterSon = new SysDeptCenterVO();
				//设置部门id
				sysDeptCenterSon.setId(m.getDeptId());
				//设置部门名称
				sysDeptCenterSon.setName(m.getName());
				//设置父id
				sysDeptCenterSon.setParentId(m.getParentId());
				//设置部门类型
				sysDeptCenterSon.setDeptType(m.getDeptType());
				//添加到集合中
				sysDeptCenters.add(sysDeptCenterSon);
			}
		});
		//设置子集
		sysDeptCenter.setChildren(sysDeptCenters);
		//获得部门
		List<SysDept> sysDeptListBranch = deptMapper.selectList(Wrappers.<SysDept>lambdaQuery()
				//添加条件
				.eq(SysDept::getDeptType, "3")
		);

		//遍历组装数据
		if (CollectionUtils.isNotEmpty(sysDeptListBranch)){
			//遍历
			sysDeptListBranch.forEach(n->{
				//创建
				SysDeptCenterVO sysDeptCenter1 = new SysDeptCenterVO();
				if (n.getParentId().equals(sysDeptCenter.getId())) {
					//父级部门ID
					sysDeptCenter1.setParentId(n.getParentId());
					//部门ID
					sysDeptCenter1.setId(n.getDeptId());
					//部门名称
						sysDeptCenter1.setName(n.getName());
					//添加到集合中
					sysDeptCenters.add(sysDeptCenter1);
				}
			});
		}
		//返回
		return sysDeptCenter;
	}

	/**
	 * 组装数据
	 * @param sysDeptList	部门集合
	 * @return				设置好的数据
	 */
	private SysDeptCenter getSysDeptCenter(List<SysDept> sysDeptList) {
		//获得所有id集合
		List<Integer> deptId = sysDeptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
		//创建返回值集合
		SysDeptCenter sysDeptCenter = new SysDeptCenter();
		//判断第一层级
		sysDeptList.forEach(n -> {
			//判断没有父级id的则为第一层
			if (!deptId.contains(n.getParentId())) {
				//设置部门id
				sysDeptCenter.setDeptId(n.getDeptId());
				//设置部门名称
				sysDeptCenter.setName(n.getName());
				//设置父id
				sysDeptCenter.setParentId(n.getParentId());
			}
		});
		//创建集合接收子集
		List<SysDeptCenter> sysDeptCenters = new ArrayList<>();
		//排除id为一级id
		sysDeptList.forEach(m -> {
			//设置子集
			if (m.getParentId().equals(sysDeptCenter.getDeptId())) {
				//创建返回vo
				SysDeptCenter sysDeptCenterSon = new SysDeptCenter();
				//设置部门id
				sysDeptCenterSon.setDeptId(m.getDeptId());
				//设置部门名称
				sysDeptCenterSon.setName(m.getName());
				//设置父id
				sysDeptCenterSon.setParentId(m.getParentId());
				//添加到集合中
				sysDeptCenters.add(sysDeptCenterSon);
			}
		});
		//设置子集
		sysDeptCenter.setSysDeptCenters(sysDeptCenters);
		//返回
		return sysDeptCenter;
	}


	/**
	 * 批量获取部门名称
	 *
	 * @param deptIds  部门id
	 * @param tenantId 租户
	 * @return {@link Map}<{@link Integer}, {@link String}>
	 */
	@Override
	public Map<Integer, String> getDeptNameByDeptIds(String deptIds, String tenantId) {
		//获取部门列表
		List<SysDept> deptList = baseMapper.getDeptsByIds(deptIds, Integer.valueOf(tenantId));
		return deptList.stream().collect(Collectors.toMap(SysDept::getDeptId, SysDept::getName));
	}

	/**
	 * 根据部门ID批量获取部门名称——包括上一级名称
	 *
	 * @param deptIds  部门id
	 * @param tenantId 承租者id
	 * @return {@link Map}<{@link Integer}, {@link String}>
	 */
	@Override
    public Map<Integer, String> getDeptParentNameMap(String deptIds, String tenantId) {
		//获取部门列表
		List<SysDept> deptList = baseMapper.getDeptsByIds(deptIds, Integer.valueOf(tenantId));
		//获取全部部门
		List<SysDept> deptAll = this.list();
		Map<Integer, String> deptAllNameMap = deptAll.stream().collect(Collectors.toMap(SysDept::getDeptId, SysDept::getName));
		//组转部门名称
		//初始化
		Map<Integer, String> deptNameMap = new HashMap<>(16);
		//遍历处理
		deptList.forEach(d ->{
			String deptName = "";
			// 获取上级名称
			String parentName = deptAllNameMap.get(d.getParentId());
			if (CharSequenceUtil.isNotBlank(parentName)) {
				deptName += parentName + StringPool.PIPE;
			}
			deptName += d.getName();
			deptNameMap.put(d.getDeptId(), deptName);
		});
		return deptNameMap;
    }

	/**
	 * 根据部门ID获取本级及父级或子级
	 *
	 * @param deptId  部门id
	 * @return {@link R}<{@link Map}<{@link Integer}, {@link String}>>
	 */
	@Override
	public Map<Integer, String> getDeptInfoByDeptId(String deptId) {
		//初始化
		Map<Integer, String> deptInfoMap = new HashMap<>(16);
		//初始化部门Id集合
		List<String> deptIds = new ArrayList<>();
		SysDept sysDept = baseMapper.selectById(deptId);
		if(ObjectUtils.isNotEmpty(sysDept)){
			//判断类型为总公司
			if(sysDept.getDeptType().equals("1")){
				deptIds.add(String.valueOf(sysDept.getDeptId()));
				//获取子级数据
				buildChildrenDeptInfo(sysDept,deptIds);
				deptInfoMap.put(sysDept.getDeptId(), String.join(",",deptIds));
			}
			//判断类型为总公司部门
			if(sysDept.getDeptType().equals("2")){
				//获取总公司数据
				SysDept assembleCompanyDept = baseMapper.selectOne(Wrappers.<SysDept>lambdaQuery()
						.eq(SysDept::getDeptType, "1")
				);
				if(ObjectUtils.isNotEmpty(assembleCompanyDept)){
					deptIds.add(String.valueOf(assembleCompanyDept.getDeptId()));
					//获取子级数据
					buildChildrenDeptInfo(assembleCompanyDept,deptIds);
					deptInfoMap.put(sysDept.getDeptId(), String.join(",",deptIds));
				}
			}
			//判断类型为分公司
			if(sysDept.getDeptType().equals("3")){
				deptIds.add(String.valueOf(sysDept.getDeptId()));
				//获取子级数据
				buildChildrenDeptInfo(sysDept,deptIds);
			}
			//判断类型为分公司部门
			if(sysDept.getDeptType().equals("4")){
				//获取分公司数据
				SysDept divideCompanyDept = baseMapper.selectOne(Wrappers.<SysDept>lambdaQuery()
						.eq(SysDept::getDeptId,sysDept.getParentId())
				);
				// 2024-07-05 孙浩提出需要修改
				// 使用ParentId进行查找上级部门，判断DeptType是否等于3，如果等于4，则继续查找上级部门，一直到找到DeptType等于4的部门，往下执行
				if (ObjectUtils.isEmpty(divideCompanyDept)){
					return deptInfoMap;
				}
				while ("4".equals(divideCompanyDept.getDeptType())){
					divideCompanyDept = baseMapper.selectOne(Wrappers.<SysDept>lambdaQuery()
							.eq(SysDept::getDeptId,divideCompanyDept.getParentId())
					);
					if (ObjectUtils.isEmpty(divideCompanyDept)){
						return deptInfoMap;
					}
				}
				if(ObjectUtils.isNotEmpty(divideCompanyDept) && "3".equals(divideCompanyDept.getDeptType())){
					deptIds.add(String.valueOf(divideCompanyDept.getDeptId()));
					//获取子级数据
					buildChildrenDeptInfo(divideCompanyDept,deptIds);
					deptInfoMap.put(sysDept.getDeptId(), String.join(",",deptIds));
				}
			}
		}
		return deptInfoMap;
	}


	/**
	 * 获取总公司部门信息
	 * @param sysDept
	 * @param deptIds
	 */
	private List<String> buildChildrenDeptInfo(SysDept sysDept, List<String> deptIds) {
		List<SysDept> childrenDeptList = new ArrayList<>();
		//判断部门类型为1 说明为总公司 只查询总公司部门的
		if("1".equals(sysDept.getDeptType())){
			childrenDeptList = baseMapper.selectList(Wrappers.<SysDept>lambdaQuery()
					.eq(SysDept::getParentId, sysDept.getDeptId())
					.eq(SysDept::getDeptType,"2")
			);
		}
		else{
			childrenDeptList = baseMapper.selectList(Wrappers.<SysDept>lambdaQuery()
					.eq(SysDept::getParentId, sysDept.getDeptId())
			);
		}
		if(CollectionUtils.isNotEmpty(childrenDeptList)){
			for (SysDept dept : childrenDeptList) {
				if(DeptConstant.DEPT_TYPE_ONE.equals(sysDept.getDeptType()) && DeptConstant.DEPT_TYPE_THREE.equals(sysDept.getDeptType())){
					continue;
				}
				deptIds.add(String.valueOf(dept.getDeptId()));
				buildChildrenDeptInfo(dept,deptIds);
			}
		}
		return deptIds;
	}

	/**
	 * 获取部门名称组合
	 *
	 * @param deptIds
	 * @return
	 */
	public Map<Integer, String> getDeptNameMap2(String deptIds, String tenantId) {
		//获取部门列表
		List<SysDept> deptList = baseMapper.getDeptsByIds(deptIds, Integer.valueOf(tenantId));
		//获取上级部门列表
		List<Integer> deptParentIds = deptList.stream().map(SysDept::getParentId).collect(Collectors.toList());
		List<SysDept> deptParents = baseMapper.selectList(Wrappers.<SysDept>lambdaQuery().in(SysDept::getDeptId, deptParentIds));
		//组转部门名称
		//初始化
		Map<Integer, String> deptNameMap = new HashMap<>(16);
		//遍历处理
		deptList.forEach(d ->{
			deptParents.stream().filter(dp -> d.getParentId().equals(dp.getDeptId()))
					.findFirst()
					.ifPresent(r -> deptNameMap.put(d.getDeptId(), r.getName() + "|" + d.getName()));
		});
		//总公司无上级单独处理
		SysDept sysDept = baseMapper.selectById(1);
		if(ObjectUtils.isNotNull(sysDept)){
			deptNameMap.put(1, sysDept.getName());
		}
		return deptNameMap;
	}

	/**
	 * 获取部门名称组合
	 *
	 * @param deptIds
	 * @return
	 */
	@Override
	public Map<Integer, String> getDeptNameMap(String deptIds, String tenantId) {
		//获取部门列表
		List<SysDept> deptList = baseMapper.getDeptsByIds(deptIds, Integer.valueOf(tenantId));
		//获取全部部门
		List<SysDept> deptAll = this.list();
		//组转部门名称
		//初始化
		Map<Integer, String> deptNameMap = new HashMap<>(16);
		//遍历处理
		deptList.forEach(d ->{
			String nameGroup = nameConcatRecursion(deptAll, d, d.getName());
			if(StringUtils.isNotBlank(nameGroup)){
				deptNameMap.put(d.getDeptId(), nameGroup);
			}
		});

		return deptNameMap;
	}

	/**
	 * 递归拼接部门名称
	 * @param deptAllList
	 * @param dept
	 * @param nameGroup
	 * @return
	 */
	private String nameConcatRecursion(List<SysDept> deptAllList, SysDept dept, String nameGroup){
		//查询父级部门
		Optional<SysDept> optional = deptAllList.stream().filter(d -> dept.getParentId().equals(d.getDeptId())).findFirst();
		//校验是否上溯到总部或者分公司，否则继续上溯
		if(!optional.isPresent() || DeptConstant.DEPT_TYPE_ONE.equals(dept.getDeptType())
				|| DeptConstant.DEPT_TYPE_THREE.equals(dept.getDeptType())){
			//返回多级部门名称
			return nameGroup;
		} else {
			//往前添加
			nameGroup = optional.get().getName().concat("|").concat(nameGroup);
			return nameConcatRecursion(deptAllList, optional.get(), nameGroup);
		}
	}

	/**
	 * 根据部门名称获取部门id
	 * @param deptNames
	 * @param tenantId
	 * @return
	 */
	@Override
	public Map<String, Integer> getDeptIdMap(String deptNames, String tenantId) {
		//初始化返回结果map
		Map<String, Integer> resultMap = new HashMap<>(32);
		//部门名称组合按逗号分割
		List<String> deptName = Arrays.asList(deptNames.split(StrUtil.COMMA));
		//鉴空
		if(ObjectUtil.isEmpty(deptName)){
			return resultMap;
		}
		//组装全部的多级部门名称
		List<SysDept> deptAll = baseMapper.getDeptsByIds(null, Integer.valueOf(tenantId));
		//遍历处理
		deptAll.forEach(d ->{
			String nameGroup = nameConcatRecursion(deptAll, d, d.getName());
			if(StringUtils.isNotBlank(nameGroup) && deptName.contains(nameGroup)){
				resultMap.put(nameGroup, d.getDeptId());
			}
		});
		return resultMap;
	}

	/**
	 * stream流查询树
	 *
	 * @param root        根节点
	 * @param allNodeList 所有节点列表
	 * @param query       查询
	 * @return {@link List}<{@link DeptStructureTreeVO}>
	 */
	private List<DeptStructureTreeVO> streamPeekGetTree(DeptStructureTreeVO root, List<DeptStructureTreeVO> allNodeList, DeptQuery query) {
		List<DeptStructureTreeVO> childNodeList = allNodeList.stream()
				.filter(node -> node.getParentId() == root.getId())
				.peek(node ->
						node.setChildren(streamPeekGetTree(node, allNodeList, query))
				)
				.collect(Collectors.toList());
		int sum = childNodeList.stream().mapToInt(DeptStructureTreeVO::getMemberNum).sum();
		root.setMemberNum(root.getMemberNum() + sum);
		return childNodeList;
	}

	/**
	 * 递归方法
	 * @param anyLevelCategoryList 任意层级的目录集合
	 * @param keyword 关键字
	 */
	public static void treeMatch(List<DeptStructureTreeVO> anyLevelCategoryList, String keyword){
		Iterator<DeptStructureTreeVO> iter = anyLevelCategoryList.iterator();
		while (iter.hasNext()){
			// 获取当前遍历到的目录
			DeptStructureTreeVO category = iter.next();
			// 如果当前目录名称包含关键字，则什么也不做（不移除），否则就看下一级
			if(!category.getName().contains(keyword)){
				// 取出下一级目录集合
				List<DeptStructureTreeVO> childrenCategoryList = category.getChildren();
				// 递归
				if(!CollectionUtils.isEmpty(childrenCategoryList)){
					treeMatch(childrenCategoryList,keyword);
				}
				// 下一级目录看完了，如果下一级目录全部被移除，则移除当前目录
				if(CollectionUtils.isEmpty(category.getChildren())){
					iter.remove();
					category.setMemberNum(0);
				} else {
					int sum = category.getChildren().stream().mapToInt(DeptStructureTreeVO::getMemberNum).sum();
					category.setMemberNum(category.getDeptNum() + sum);
				}
			} else {
				int sum = category.getChildren().stream().mapToInt(DeptStructureTreeVO::getMemberNum).sum();
				category.setMemberNum(category.getDeptNum() + sum);
			}
		}
	}


	private Boolean conditionDept(SysDept dept, DeptQuery query) {
		Boolean parentIdFlag = dept.getDeptId().intValue() != dept.getParentId();
		Boolean deptNameFlag = CharSequenceUtil.isNotEmpty(query.getDeptName()) && dept.getParentId().intValue() != 0 ? dept.getName().contains(query.getDeptName()) : true;
		return parentIdFlag && deptNameFlag;
	}

	/**
	 * 获取子级部门
	 * @param deptId 父级部门ID
	 * @param sysDepts 子级部门集合
	 */
	void getChildrenDept(Integer deptId, List<SysDept> sysDepts, String deptType) {
		// 查询是否存在子级部门
		List<SysDept> childrenSysdepts = this.deptMapper.selectList(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getParentId, deptId));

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

	/**
	 * 查询总公司 或者 分公司
	 * @param deptId 部门ID
	 * @return SysDept
	 */
	SysDept getHeaderDept(Integer deptId) {
		SysDept sysDept = this.deptMapper.selectById(deptId);

		// 判断是否为总公司 或者分公司
		if (DeptConstant.DEPT_TYPE_ONE.equals(sysDept.getDeptType())
				|| DeptConstant.DEPT_TYPE_THREE.equals(sysDept.getDeptType())) {
			return sysDept;
		}

		sysDept = getHeaderDept(sysDept.getParentId());

		return sysDept;
	}


	/**
	 * 查询全部部门树
	 * @return 树
	 */
	@Override
	public List<DeptTree> selectTree() {
		// 查询全部部门
		List<SysDept> deptAllList = deptMapper.selectList(Wrappers.emptyWrapper());
		// 查询数据权限内部门
		List<Integer> deptOwnIdList = deptMapper.selectListByScope(Wrappers.emptyWrapper(), new DataScope()).stream()
				.map(SysDept::getDeptId).collect(Collectors.toList());

		// 权限内部门
		List<DeptTree> collect = deptAllList.stream().filter(dept -> dept.getDeptId().intValue() != dept.getParentId())
				.sorted(Comparator.comparingInt(SysDept::getSort)).map(dept -> {
					DeptTree node = new DeptTree();
					node.setId(dept.getDeptId());
					node.setParentId(dept.getParentId());
					node.setName(dept.getName());
					node.setDeptAbbreviationName(dept.getDeptAbbreviationName());
					node.setDeptType(dept.getDeptType());

					// 有权限不返回标识
					if (deptOwnIdList.contains(dept.getDeptId())) {
						node.setIsLock(Boolean.FALSE);
					}
					return node;
				}).collect(Collectors.toList());
		return TreeUtil.build(collect, 0);
	}

	/**
	 * 查询全部部门树
	 * @return 树
	 */
	@Override
	public List<DeptTree> selectTreeOut() {
		// 查询全部部门
		List<SysDept> deptAllList = deptMapper.selectList(Wrappers.emptyWrapper());

		// 权限内部门
		List<DeptTree> collect = deptAllList.stream().filter(dept -> dept.getDeptId().intValue() != dept.getParentId())
				.sorted(Comparator.comparingInt(SysDept::getSort)).map(dept -> {
					DeptTree node = new DeptTree();
					node.setId(dept.getDeptId());
					node.setParentId(dept.getParentId());
					node.setName(dept.getName());
					node.setDeptAbbreviationName(dept.getDeptAbbreviationName());
					node.setDeptType(dept.getDeptType());

					// 有权限不返回标识
//					if (deptOwnIdList.contains(dept.getDeptId())) {
//						node.setIsLock(Boolean.FALSE);
//					}
					return node;
				}).collect(Collectors.toList());
		return TreeUtil.build(collect, 0);
	}

	@Override
	public List<DeptTree> selectTreeInvestment() {
		// 查询全部部门
		List<SysDept> deptAllList = deptMapper.getDeptListByDeptTypeTz();
		// 查询数据权限内部门
		List<Integer> deptOwnIdList = deptMapper.selectListByScope(Wrappers.emptyWrapper(), new DataScope()).stream()
				.map(SysDept::getDeptId).collect(Collectors.toList());

		// 权限内部门
		List<DeptTree> collect = deptAllList.stream().filter(dept -> dept.getDeptId().intValue() != dept.getParentId())
				.sorted(Comparator.comparingInt(SysDept::getSort)).map(dept -> {
					DeptTree node = new DeptTree();
					node.setId(dept.getDeptId());
					node.setParentId(dept.getParentId());
					node.setName(dept.getName());
					node.setDeptType(dept.getDeptType());

					// 有权限不返回标识
					if (deptOwnIdList.contains(dept.getDeptId())) {
						node.setIsLock(Boolean.FALSE);
					}
					return node;
				}).collect(Collectors.toList());
		return TreeUtil.build(collect, 0);
	}

	@Override
	public List<SysDept> getBelongBureauDeptBranchDept(Integer deptId) {
		// 查询当前部门所属的局级单位
		SysDept sysDept = new SysDept();
		sysDept.setDeptId(deptId);
		sysDept.setDeptType(DeptConstant.DEPT_TYPE_SECONDARY_UNIT);
		SysDept bureauDept= deptMapper.getBelongBureauDept(sysDept);
		if (bureauDept == null) {
			return Collections.emptyList();
		}
		//查询局级单位下所有的部门
		return deptMapper.getBelongBureauDeptBranchDept(bureauDept.getDeptId());
	}

	@Override
	public String getDeptFullPath(Integer deptId) {
		SysDept query = new SysDept();
		query.setDeptId(deptId);
		query.setDeptType(DeptConstant.DEPT_TYPE_SECONDARY_UNIT);
        return deptMapper.getDeptFullPath(query);
	}

	@Override
    public Map<Integer,String> selectTopDeptName(List<Integer> deptIds) {
		List<SysDeptTopVO> deptTopVOS = deptMapper.selectTopDeptName(deptIds);
		return deptTopVOS.stream().collect(Collectors.toMap(SysDeptTopVO::getOriginDeptId,SysDeptTopVO::getName,
				(exist,replace)->exist));
	}

	@Override
	public List<TransferDeptTreeDTO> querySubordinateDeptTree(SubordinateDeptTreeDTO dto) {
		// 1. 参数校验
		if (dto == null || dto.getCurrentDeptId() == null) {
			return Collections.emptyList();
		}
		Integer currentDeptId = dto.getCurrentDeptId();
		List<Integer> excludedDeptIds = dto.getExcludedDeptIds() == null ? new ArrayList<>() : dto.getExcludedDeptIds();

		// 2. 查询当前部门下的所有下级部门
		List<Map<String, Object>> deptMapList = deptMapper.selectSubordinateDept(currentDeptId, excludedDeptIds);
		if (CollectionUtils.isEmpty(deptMapList)) {
			return Collections.emptyList();
		}

		// 3. 转换为 DeptTree 列表
		List<TransferDeptTreeDTO> deptTreeList = deptMapList.stream().map(map -> {
			TransferDeptTreeDTO deptTree = new TransferDeptTreeDTO();
			deptTree.setId(Integer.parseInt(map.get("dept_id").toString()));
			deptTree.setParentId(Integer.parseInt(map.get("parent_id").toString()));
			deptTree.setName(map.get("name").toString());
			deptTree.setDeptType(map.get("dept_type") == null ? "" : map.get("dept_type").toString());
			return deptTree;
		}).collect(Collectors.toList());

		// 4. 构建树形结构
		return buildDeptTree(currentDeptId, deptTreeList);
	}

	private List<TransferDeptTreeDTO> buildDeptTree(Integer parentId, List<TransferDeptTreeDTO> deptTreeList) {
		List<TransferDeptTreeDTO> treeNodeList = new ArrayList<>();
		for (TransferDeptTreeDTO deptTree : deptTreeList) {
			if (Integer.valueOf(deptTree.getParentId()).equals(parentId)) {
				// 1. 递归获取子节点（List<DeptTree>）
				List<TransferDeptTreeDTO> childDeptTrees = buildDeptTree(deptTree.getId(), deptTreeList);
				// 2. 转换为List<TreeNode>
				List<TransferDeptTreeDTO> childTreeNodes = new ArrayList<>(childDeptTrees);
				// 3. 赋值给父节点的children（List<TreeNode>）
				deptTree.setChildren(childTreeNodes);
				treeNodeList.add(deptTree);
			}
		}
		treeNodeList.sort(Comparator.comparingInt(TransferDeptTreeDTO::getId));
		return treeNodeList;
	}

    @Override
    public List<SubmitDeptVO> getSubmittingUnit(List<Integer> deptIds) {
        return deptMapper.selectSubmittingUnit(deptIds);
    }
}
