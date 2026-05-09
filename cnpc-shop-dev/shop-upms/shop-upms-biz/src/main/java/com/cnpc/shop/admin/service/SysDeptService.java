package com.cnpc.shop.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.admin.api.dto.DeptTree;
import com.cnpc.shop.admin.api.dto.SubordinateDeptTreeDTO;
import com.cnpc.shop.admin.api.dto.TransferDeptTreeDTO;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.query.DeptQuery;
import com.cnpc.shop.admin.api.vo.*;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.admin.api.vo.DeptStructureTreeVO;
import com.cnpc.shop.admin.api.vo.TenantDeptTreeVO;
import com.cnpc.shop.admin.api.vo.TenantDeptVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 部门管理 服务类
 * </p>
 *
 * @author shop
 * @since 2018-01-20
 */
public interface SysDeptService extends IService<SysDept> {

	/**
	 * 查询部门树菜单
	 * @return 树
	 */
	List<DeptTree> selectTree();

	/**
	 * 外部查询-查询部门树菜单
	 * @return 树
	 */
	List<DeptTree> selectTreeOut();

	/**
	 * 查询部门树菜单
	 * @return 树
	 */
	List<DeptTree> selectTreeInvestment();

	/**
	 * 添加信息部门
	 * @param sysDept
	 * @return
	 */
	Boolean saveDept(SysDept sysDept);

	/**
	 * 删除部门
	 * @param id 部门 ID
	 * @return 成功、失败
	 */
	Boolean removeDeptById(Integer id);

	/**
	 * 更新部门
	 * @param sysDept 部门信息
	 * @return 成功、失败
	 */
	Boolean updateDeptById(SysDept sysDept);

	/**
	 * 获取各租户下部门List
	 * @return
	 */
	List<TenantDeptTreeVO> getTenantDeptList();

	/**
	 * 根据登录角色查询调入调出单位
	 * @return
	 */
	TenantDeptVO getTenantDeptListByRole();

	/**
	 * 获取当前登录人有权限的部门列表
	 * @return List<SysDept>
	 */
	List<SysDept> getDeptByRole();

	/**
	 * 获取总公司部门，分公司 列表信息
	 * @return List<SysDept>
	 */
	List<SysDept> getDeptByDeptType();

	/**
	 * 根据登录人获取所在的公司带出公司下的部门
	 * @return R<SysDept>
	 */
	List<SysDept> getDeptByUser();

	/**
	 * 根据条件查询部门树形结构
	 *
	 * @param query 查询
	 * @return {@link List<DeptTree>}
	 */
	List<DeptTree> selectTreeByQuery(DeptQuery query);

	/**
	 * 移动办公通讯录部门组织架构
	 *
	 * @param query 查询
	 * @return {@link List}<{@link DeptStructureTreeVO}>
	 */
	List<DeptStructureTreeVO> organizationStructureTree(DeptQuery query);

	/**
	 * 获取总公司及分公司部门
	 *
	 * @return {@link List}<{@link DeptStructureTreeVO}>
	 */
	List<DeptStructureTreeVO> getParentAndBranchDept();

	/**
	 * 获取部门名称组合
	 * @param deptIds
	 * @param tenantId
	 * @return
	 */
	Map<Integer, String> getDeptNameMap(String deptIds, String tenantId);

	/**
	 * 根据部门名称获取部门id
	 * @param deptNames
	 * @param tenantId
	 * @return
	 */
	Map<String, Integer> getDeptIdMap(String deptNames, String tenantId);

	/**
	 * 根据部门Id集合获取部门信息集合
	 * @param deptIds 部门Id
	 * @return {@link R}<{@link List}<{@link DeptInfoVO}>>
	 */
	List<DeptInfoVO> getDeptInfoList(String deptIds);

	/**
	 * 根据部门Id集合获取部门信息集合
	 * @param deptIds 部门Id
	 * @return {@link R}<{@link List}<{@link DeptInfoVO}>>
	 */
	List<DeptInfoVO> getAppraiseDeptInfoList(String deptIds);

	/**
	 * 批量获取部门名称
	 *
	 * @param deptIds  部门id
	 * @param tenantId 租户
	 * @return {@link Map}<{@link Integer}, {@link String}>
	 */
	Map<Integer, String> getDeptNameByDeptIds(String deptIds, String tenantId);

	/**
	 * 获取所有中心部门及子部门
	 * @return {@link R}<{@link List}<{@link SysDeptCenter}>>
	 */
	SysDeptCenter getSysDeptCenter();

	/**
	 * 获取所有总公司及部门
	 * @return {@link R}<{@link List}<{@link SysDeptCenter}>>
	 */
	SysDeptCenterVO getShopDepartment();


	/**
	 * 根据部门ID批量获取部门名称——包括上一级名称
	 *
	 * @param deptIds  部门id
	 * @param tenantId 承租者id
	 * @return {@link Map}<{@link Integer}, {@link String}>
	 */
	Map<Integer, String> getDeptParentNameMap(String deptIds, String tenantId);

	/**
	 * 根据部门ID获取本级及父级或子级
	 *
	 * @param deptId  部门id
	 * @return {@link R}<{@link Map}<{@link Integer}, {@link String}>>
	 */
	Map<Integer, String> getDeptInfoByDeptId(String deptId);

	/**
	 * 获取当前部门所属局级所有的下属部门
	 * @param deptId
	 * @return
	 */
	List<SysDept> getBelongBureauDeptBranchDept(Integer deptId);

	/**
	 * 获取当前提报单位的父子全名称【例如：上海分公司-招标一处】
	 *
	 * @param deptId
	 * @return
	 */
	String getDeptFullPath(Integer deptId);

	/**
	 * 查询当前部门所属的顶级部门
	 * @param deptIds
	 * @return
	 */
	Map<Integer,String> selectTopDeptName(List<Integer> deptIds);

	/**
	 * 查询当前部门的下级部门树
	 * @param dto
	 * @return
	 */
	List<TransferDeptTreeDTO> querySubordinateDeptTree(SubordinateDeptTreeDTO dto);

    List<SubmitDeptVO> getSubmittingUnit(List<Integer> deptIds);
}
