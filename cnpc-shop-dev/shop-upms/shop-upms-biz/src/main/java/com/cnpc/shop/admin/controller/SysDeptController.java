package com.cnpc.shop.admin.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.constant.DeptConstant;
import com.cnpc.shop.admin.api.dto.SubordinateDeptTreeDTO;
import com.cnpc.shop.admin.api.dto.TransferDeptTreeDTO;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.entity.SysDeptRelation;
import com.cnpc.shop.admin.api.entity.SysPost;
import com.cnpc.shop.admin.api.entity.SysUserPost;
import com.cnpc.shop.admin.api.query.DeptQuery;
import com.cnpc.shop.admin.api.vo.*;
import com.cnpc.shop.admin.service.*;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.common.security.util.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 部门管理 前端控制器
 * </p>
 *
 * @author shop
 * @since 2018-01-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("/dept")
@Api(value = "dept", tags = "部门管理模块")
public class SysDeptController {

	private final SysDeptRelationService relationService;

	private final SysDeptService sysDeptService;
	private final SysTenantService sysTenantService;

	private final SysUserPostService sysUserPostService;
	private final SysPostService sysPostService;

	/**
	 * 通过ID查询
	 * @param id ID
	 * @return SysDept
	 */
	@GetMapping("/{id}")
	public R getById(@PathVariable Integer id) {
		return R.ok(sysDeptService.getById(id));
	}

	@GetMapping("/getDeptById/{id}")
	@Inner
	public R getDeptById(@PathVariable Integer id){
		return R.ok(sysDeptService.getById(id));
	}

	/**
	 * 返回树形菜单集合
	 * @return 树形菜单
	 */
	@GetMapping(value = "/tree")
	public R getTree() {
		return R.ok(sysDeptService.selectTree());
	}

	/**
	 * 外部接口-返回树形菜单集合
	 * @return 树形菜单
	 */
	@Inner(value = false)
	@GetMapping(value = "/treeOut")
	public R getTreeOut() {
		return R.ok(sysDeptService.selectTreeOut());
	}

	/**
	 * 根据条件查询部门树形结构
	 *
	 * @param query 查询
	 * @return {@link R} 树形菜单
	 */
	@ApiOperation(value = "根据条件查询部门树形结构", notes = "根据条件查询部门树形结构")
	@GetMapping("/selectTreeByQuery")
	public R selectTreeByQuery(DeptQuery query) {
		return R.ok(sysDeptService.selectTreeByQuery(query));
	}

	/**
	 * 返回树形菜单集合（上报 下发报表模糊查询使用）
	 * @return 树形菜单
	 */
	@GetMapping(value = "/treeInvestment")
	public R getTreeInvestment() {
		return R.ok(sysDeptService.selectTreeInvestment());
	}


	/**
	 * 返回总公司部门 分公司列表
	 * @return
	 */
	@GetMapping(value = "/getDeptByDeptType")
	@Inner
	public R getDeptByDeptType() {
		return R.ok(sysDeptService.getDeptByDeptType());
	}


	/**
	 * 添加
	 * @param sysDept 实体
	 * @return success/false
	 */
	@SysLog("添加部门")
	@PostMapping
	@PreAuthorize("@pms.hasPermission('sys_dept_add')")
	public R save(@Valid @RequestBody SysDept sysDept) {
		return R.ok(sysDeptService.saveDept(sysDept));
	}

	/**
	 * 删除
	 * @param id ID
	 * @return success/false
	 */
	@SysLog("删除部门")
	@DeleteMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('sys_dept_del')")
	public R removeById(@PathVariable Integer id) {
		return R.ok(sysDeptService.removeDeptById(id));
	}

	/**
	 * 编辑
	 * @param sysDept 实体
	 * @return success/false
	 */
	@SysLog("编辑部门")
	@PutMapping
	@PreAuthorize("@pms.hasPermission('sys_dept_edit')")
	public R update(@Valid @RequestBody SysDept sysDept) {
		sysDept.setUpdateTime(LocalDateTime.now());
		return R.ok(sysDeptService.updateDeptById(sysDept));
	}

	/**
	 * 查收子级列表
	 * @return 返回子级
	 */
	@GetMapping(value = "/getDescendantList/{deptId}")
	public R getDescendantList(@PathVariable Integer deptId) {
		return R.ok(
				relationService.list(Wrappers.<SysDeptRelation>lambdaQuery().eq(SysDeptRelation::getAncestor, deptId)));
	}

	/**
	 * 获取部门List
	 * @return
	 */
	@ApiModelProperty(value = "获取部门List", notes = "获取部门List")
	@GetMapping("/getDeptList")
	public R getDeptList() {
		return R.ok(this.sysDeptService.list());
	}

	/**
	 * 获取各租户下部门List
	 * @return
	 */
	@ApiModelProperty(value = "获取各租户下部门List", notes = "获取各租户下部门List")
	@GetMapping("/getTenantDeptList")
	public R<List<TenantDeptTreeVO>> getTenantDeptList() {
		List<TenantDeptTreeVO> list=sysDeptService.getTenantDeptList();
		return R.ok(list);
	}

	/**
	 * 根据登录角色查询调入调出单位
	 * @return
	 */
	@ApiModelProperty(value = "根据登录角色查询调入调出单位", notes = "根据登录角色查询调入调出单位")
	@GetMapping("/getTenantDeptListByRole")
	public R<TenantDeptVO> getTenantDeptListByRole() {
		TenantDeptVO tenantDept=sysDeptService.getTenantDeptListByRole();
		return R.ok(tenantDept);
	}

	/**
	 * 获取当前登录人有权限的部门List
	 * @return R
	 */
	@ApiModelProperty(value = "获取当前登录人有权限的部门List", notes = "获取当前登录人有权限的部门List")
	@GetMapping("/getDeptByRole")
	public R getDeptByRole() {
		return R.ok(sysDeptService.getDeptByRole());
	}

	/**
	 * 获取当前登录人有权限的部门List-内部
	 * @return R
	 */
	@Inner
	@GetMapping("/getDeptByRoleInner")
	public R<List<SysDept>> getDeptByRoleInner() {
		return R.ok(sysDeptService.getDeptByRole());
	}

	/**
	 * 获取分公司ID
	 * @param deptId 部门ID
	 * @return R<Integer>
	 */
	@Inner
	@ApiModelProperty(value = "获取分公司ID")
	@GetMapping("/getHeadDeptId/{deptId}")
	public R<Integer> getHeadDeptId(@PathVariable("deptId") Integer deptId) {
		return R.ok(getParentDeptId(this.sysDeptService.getById(deptId)));
	}

	/**
	 * 获取公司信息
	 *
	 * @param deptId 部门ID
	 * @return R<SysDept>
	 */
	@Inner
	@ApiModelProperty(value = "获取公司信息")
	@GetMapping("/getDeptId/{deptId}")
	public R<SysDept> getDeptId(@PathVariable("deptId") Integer deptId) {
		SysDept byId = this.sysDeptService.getOne(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getDeptId,deptId));
		return R.ok(byId);
	}

	/**
	 * 获取所有同级部门
	 *
	 * @param deptId 部门ID
	 * @return R<SysDept>
	 */
	@Inner
	@ApiModelProperty(value = "获取所有同级部门")
	@GetMapping("/getSameLevelDept")
	public R<List<SysDept>> getSameLevelDept(@RequestParam("deptId") Integer deptId) {
		SysDept sysDept = sysDeptService.getById(deptId);
		if (null == sysDept){
			return R.failed("没有该部门！");
		}
		List<SysDept> depts = sysDeptService.list(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getParentId, sysDept.getParentId()));
		return R.ok(depts);
	}

	/**
	 * 获取当前提报单位的父子全名称【例如：上海分公司-招标一处】
	 *
	 * @param deptId 部门ID
	 * @return R<SysDept>
	 */
	@Inner
	@ApiModelProperty(value = "获取当前提报单位的父子全名称【例如：上海分公司-招标一处】")
	@GetMapping("/getDeptFullPath")
	public R<String> getDeptFullPath(@RequestParam("deptId") Integer deptId) {
		SysDept sysDept = sysDeptService.getById(deptId);
		if (null == sysDept){
			return R.failed("没有该部门！");
		}

		String fullPath = sysDeptService.getDeptFullPath(deptId);
		return R.ok(fullPath);
    }

	/**
	 * 查询当前部门所属的顶级部门
	 *
	 * @param deptIdList 部门ID
	 * @return R<SysDept>
	 */
	@Inner
	@ApiModelProperty(value = "查询当前部门所属的顶级部门")
	@PostMapping("/selectTopDeptName")
	public R<Map<Integer,String>> selectTopDeptName(@RequestBody List<Integer> deptIdList) {
		Map<Integer,String> topDeptName = sysDeptService.selectTopDeptName(deptIdList);
		return R.ok(topDeptName);
	}

	/**
	 * 获取分公司 及 本公司部门
	 * @return R
	 */
	@ApiModelProperty(value = "获取分公司 及 本公司部门")
	@GetMapping("/getBDInfo")
	public R getBDInfo() {
		List<String> deptTypes = new ArrayList<>();
		deptTypes.add("2");
		deptTypes.add("3");
		List<SysDept> sysDepts = this.sysDeptService.list(Wrappers.<SysDept>lambdaQuery().in(SysDept::getDeptType, deptTypes));
		return R.ok(sysDepts);
	}

	/**
	 * 获取总公司下部门信息
	 *
	 * @return R
	 */
	@Inner
	@ApiModelProperty(value = "获取总公司下部门信息")
	@GetMapping("/getXFInfo")
	public R getXFInfo() {
		List<String> deptTypes = new ArrayList<>();
		deptTypes.add("2");
		deptTypes.add("1");
		deptTypes.add("3");
		List<SysDept> sysDepts = this.sysDeptService.list(Wrappers.<SysDept>lambdaQuery().in(SysDept::getDeptType, deptTypes));
		return R.ok(sysDepts);
	}

	/**
	 * 分公司下部门信息
	 *
	 * @return R
	 */
	@Inner
	@ApiModelProperty(value = "分公司下部门信息")
	@GetMapping("/getXFFInfo")
	public R getXFFInfo() {
		List<String> deptTypes = new ArrayList<>();
		deptTypes.add("4");
		List<SysDept> sysDepts = this.sysDeptService.list(Wrappers.<SysDept>lambdaQuery().in(SysDept::getDeptType, deptTypes));
		return R.ok(sysDepts);
	}


	/**
	 * 获取上级分公司部门ID
	 * @param sysDept sysDept
	 * @return Integer
	 */
	Integer getParentDeptId(SysDept sysDept) {

		if ("3".equals(sysDept.getDeptType())) {
			return sysDept.getDeptId();
		}
		// 查询上级公司信息
		SysDept sysDeptParent = this.sysDeptService.getById(sysDept.getParentId());

		Integer parentId = sysDeptParent == null ? sysDept.getDeptId() : sysDeptParent.getDeptId();

		if (sysDeptParent != null && !"3".equals(sysDeptParent.getDeptType())) {
			parentId = getParentDeptId(sysDeptParent);
		}

		return parentId;
	}

	/**
	 * 根据部门id获取分公司或总公司所有部门
	 *
	 * @param deptId 部门id
	 * @return {@link R<List<SysDept>>}
	 */
	@GetMapping("/getDeptListByCompany/{deptId}")
	@Inner
	public R<List<SysDept>> getDeptListByCompany(@PathVariable("deptId")Integer deptId){
		SysDept sysDept = sysDeptService.getById(deptId);
		Integer parentId = null;
		String notInTypeStr = null;
		if (DeptConstant.DEPT_TYPE_ONE.equals(sysDept.getDeptType())) {
			// 总公司
			parentId = deptId;
			notInTypeStr = DeptConstant.DEPT_TYPE_THREE;
		} else if (DeptConstant.DEPT_TYPE_THREE.equals(sysDept.getDeptType())) {
			//分公司
			parentId = deptId;
		}  else if (DeptConstant.DEPT_TYPE_TWO.equals(sysDept.getDeptType())) {
			//总公司部门
			parentId = sysDept.getParentId();
			notInTypeStr = DeptConstant.DEPT_TYPE_THREE;
		}  else if (DeptConstant.DEPT_TYPE_FOUR.equals(sysDept.getDeptType())) {
			//分公司部门
			parentId = sysDept.getParentId();
		}
		Integer finalParentId = parentId;
		List<SysDept> list = sysDeptService.list(Wrappers.<SysDept>lambdaQuery()
				.and(consumer -> {
					consumer.or().eq(SysDept::getParentId, finalParentId)
							.or().eq(SysDept::getDeptId, finalParentId);
				})
				.ne(StrUtil.isNotBlank(notInTypeStr), SysDept::getDeptType, notInTypeStr));
		return R.ok(list);
	}

	/**
	 * 获取当前部门所属局级
	 * @param deptId 分公司部门ID
	 * @return 分公司下部门
	 */
	@GetMapping("/getBelongBureauDept")
	@Inner
	public R<SysDept> getBelongBureauDept(@RequestParam("deptId") Integer deptId) {
		SysDept sysDept = sysDeptService.getById(deptId);
		if (null == sysDept){
			return R.failed("没有该部门！");
		}
		SysDept bureauDept;//局级单位
		if (0 == sysDept.getParentId()) {
			bureauDept = sysDept;
		}else {
			do {
				bureauDept = sysDeptService.getOne(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getDeptId, sysDept.getParentId()));
				if (null == bureauDept) {
					return R.failed("部门数据有问题，请联系管理员!");
				}
				sysDept = bureauDept;
			}while (0 != bureauDept.getParentId());
		}
		return R.ok(bureauDept);
	}

    /**
     * 获取当前部门所属局级所有的下属部门
     * @param deptId 部门id
     * @return 分局级单位下部门
     */
    @GetMapping("/getBelongBureauDeptBranchDept")
    @Inner
    public R<List<SysDept>> getBelongBureauDeptBranchDept(@RequestParam("deptId") Integer deptId) {
		List<SysDept> deptList = sysDeptService.getBelongBureauDeptBranchDept(deptId);
		if (deptList.isEmpty()) {
			return R.failed("部门数据有问题，请联系管理员!");
		}
        return R.ok(deptList);
    }

	/**
	 * 获取分公司下部门ID
	 * @param deptId 分公司部门ID
	 * @return 分公司下部门
	 */
	@GetMapping("/getBranchDept/{deptId}")
	@Inner
	public R<List<SysDept>> getBranchDept(@PathVariable("deptId") Integer deptId) {
		List<SysDept> sysDepts = this.sysDeptService.list(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getParentId, deptId));
		// 递归查询下级机构
		for (SysDept sysDept : sysDepts) {
			getBranchDeptTint(sysDept.getDeptId(), sysDepts);
		}

		return R.ok(sysDepts);
	}

	/**
	 * 递归循环下级机构
	 * @param deptId 部门ID
	 * @param sysDepts 部门集合
	 */
	void getBranchDeptTint(Integer deptId, List<SysDept> sysDepts) {
		List<SysDept> sysDeptChildren = this.sysDeptService.list(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getParentId, deptId));

		if (CollectionUtil.isNotEmpty(sysDeptChildren)) {
			for (SysDept sysDept : sysDeptChildren) {
				sysDepts.add(sysDept);
				getBranchDeptTint(sysDept.getDeptId(), sysDepts);
			}
		}
	}

	/**
	 * 获取当前单位及部门
	 *
	 * @return {@link R<DeptVO>}
	 */
	@GetMapping("/getCurDept")
	@ApiOperation(value = "获取当前单位及部门",notes = "获取当前单位及部门")
	public R<DeptVO> getCurDept() {
		DeptVO resp = new DeptVO();
		Integer deptId = SecurityUtils.getUser().getDeptId();
		// 当前部门信息
		SysDept sysDept = sysDeptService.getById(deptId);
		resp.setApplyDeptId(sysDept.getDeptId().toString());
		resp.setApplyDeptName(sysDept.getName());
		resp.setDeptType(sysDept.getDeptType());
		resp.setParentId(sysDept.getParentId().toString());
		if (DeptConstant.DEPT_TYPE_TWO.equals(sysDept.getDeptType()) || DeptConstant.DEPT_TYPE_FOUR.equals(sysDept.getDeptType()) ) {
			// 获取所属公司信息
			SysDept parentDept = sysDeptService.getById(sysDept.getParentId());
			resp.setApplyUnitsId(parentDept.getDeptId().toString());
			resp.setApplyUnitsName(parentDept.getName());
			return R.ok(resp);
		}
		resp.setApplyUnitsId(sysDept.getDeptId().toString());
		resp.setApplyUnitsName(sysDept.getName());
		return R.ok(resp);
	}

	/**
	 * 根据部门id获取分公司或总公司所有部门
	 *
	 * @param deptId 部门id
	 * @return {@link R<List<SysDept>>}
	 */
	@GetMapping("/listDeptListByCompany/{deptId}")
	public R<String> listDeptListByCompany(@PathVariable("deptId")Integer deptId){
		List<SysDept> list = sysDeptService.list(Wrappers.<SysDept>lambdaQuery().apply(" FIND_IN_SET(dept_type, (\n" +
				"    select case  when t1.dept_type = 2 or t1.dept_type = 1 then '1,2'\n" +
				"               when t1.dept_type = 4 or t1.dept_type = 3 then '3,4' end\n" +
				"           dept_type\n" +
				"    from sys_dept t1\n" +
				"    where t1.dept_id = {0}))", deptId));
		String deptIdStr = list.stream().map(entity -> String.valueOf(entity.getDeptId())).collect(Collectors.joining(","));
		return R.ok(deptIdStr);
	}

	/**
	 * 根据登录人获取所在的公司带出公司下的部门
	 * @return R<SysDept>
	 */
	@GetMapping("/getDeptByUser")
	public R<List<SysDept>> getDeptByUser() {
		return R.ok(this.sysDeptService.getDeptByUser());
	}

	/**
	 * 计划上报查询部门接口，实物管理部门的上报单位能够查看当前部门所在的单位和自己的部门
	 * @return R<List<SysDept>>
	 */
	@ApiModelProperty(value = "计划上报查询部门接口")
	@GetMapping("/getDeptForReport")
	public R<List<SysDept>> getDeptForReport() {
		List<SysDept> sysDepts = new ArrayList<>();

		// 获取登录人部门
		SysDept sysDept = this.sysDeptService.getById(SecurityUtils.getUser().getDeptId());

		sysDepts.add(sysDept);

		if (!DeptConstant.DEPT_TYPE_FOUR.equals(sysDept.getDeptType())) {
			return R.ok(sysDepts);
		}

		// 获取登录人的岗位
		List<SysUserPost> sysUserPosts =
				this.sysUserPostService.list(Wrappers.<SysUserPost>lambdaQuery()
						.eq(SysUserPost::getUserId, SecurityUtils.getUser().getId()));

		for (SysUserPost sysUserPost : sysUserPosts) {
			SysPost sysPost = this.sysPostService.getById(sysUserPost.getPostId());
			if ("GW2021092800003".equals(sysPost.getPostCode()) || "GW2021092802001".equals(sysPost.getPostCode())
					|| "GW2021101100001".equals(sysPost.getPostCode()) || "GW2021101100002".equals(sysPost.getPostCode())) {
				Integer deptId = getParentDeptId(sysDept);
				sysDepts.add(this.sysDeptService.getById(deptId));
				break;
			}
		}

		return R.ok(sysDepts);
	}

	/**
	 * 移动办公通讯录部门组织架构
	 *
	 * @param query 查询
	 * @return {@link R}<{@link List}<{@link DeptStructureTreeVO}>>
	 */
	@GetMapping("/organizationStructureTree")
	@ApiOperation(value = "移动办公通讯录部门组织架构", notes = "移动办公通讯录部门组织架构")
	public R<List<DeptStructureTreeVO>> organizationStructureTree(DeptQuery query) {
		return R.ok(sysDeptService.organizationStructureTree(query));
	}

	/**
	 * 获取总公司及分公司部门
	 *
	 * @return {@link R}<{@link List}<{@link DeptStructureTreeVO}>>
	 */
	@GetMapping("/getParentAndBranchDept")
	@ApiOperation(value = "获取总公司及分公司部门", notes = "获取总公司及分公司部门")
	public R<List<DeptStructureTreeVO>> getParentAndBranchDept() {
		return R.ok(sysDeptService.getParentAndBranchDept());
	}

	/**
	 * 获取部门及其上级的名称
	 * @param deptIds
	 * @return
	 */
	@Inner
	@GetMapping("/getDeptNameMap")
	public R<Map<Integer, String>> getDeptNameMap(@RequestParam("deptIds") String deptIds, @RequestParam("tenantId") String tenantId){
		return R.ok(sysDeptService.getDeptNameMap(deptIds, tenantId));
	}

	/**
	 * 批量获取部门名称
	 *
	 * @param deptIds  部门id
	 * @param tenantId 承租者id
	 * @return {@link R}<{@link Map}<{@link Integer}, {@link String}>>
	 */
	@Inner
	@GetMapping("/getDeptNameByDeptIds")
	public R<Map<Integer, String>> getDeptNameByDeptIds(@RequestParam("deptIds") String deptIds, @RequestParam("tenantId") String tenantId){
		return R.ok(sysDeptService.getDeptNameByDeptIds(deptIds, tenantId));
	}

	/**
	 * 根据部门名称获取部门id
	 * @param deptNames
	 * @return
	 */
	@Inner
	@GetMapping("/getDeptIdMap")
	public R<Map<String, Integer>> getDeptIdMap(@RequestParam("deptNames") String deptNames, @RequestParam("tenantId") String tenantId){
		return R.ok(sysDeptService.getDeptIdMap(deptNames, tenantId));
	}

	/**
	 * 根据部门Id集合获取部门信息集合
	 * @param deptIds 部门Id
	 * @return {@link R}<{@link List}<{@link DeptInfoVO}>>
	 */
	@GetMapping("/getDeptInfoList")
	@ApiOperation(value = "根据部门Id集合获取部门信息集合", notes = "根据部门Id集合获取部门信息集合")
	@Inner
	public R<List<DeptInfoVO>> getDeptInfoList(String deptIds) {

		return R.ok(sysDeptService.getDeptInfoList(deptIds));
	}

	/**
	 * 获取所有部门名称
	 *
	 * @return {@link R}<{@link Map}<{@link Integer}, {@link String}>>
	 */
	@GetMapping("/getAllDeptName")
	@ApiOperation(value = "获取所有部门名称", notes = "获取所有部门名称")
	@Inner
	public R<Map<Integer, String>> getDeptInfoList() {
		List<SysDept> list = sysDeptService.list();
		Map<Integer, String> map = list.stream().collect(Collectors.toMap(SysDept::getDeptId, SysDept::getName));
		return R.ok(map);
	}

	/**
	 * 根据部门Id集合获取部门信息集合
	 * @param deptIds 部门Id
	 * @return {@link R}<{@link List}<{@link DeptInfoVO}>>
	 */
	@GetMapping("/getAppraiseDeptInfoList")
	@ApiOperation(value = "人事测评根据部门Id集合获取部门信息集合", notes = "根据部门Id集合获取部门信息集合")
	@Inner
	public R<List<DeptInfoVO>> getAppraiseDeptInfoList(String deptIds) {

		return R.ok(sysDeptService.getAppraiseDeptInfoList(deptIds));
	}

	/**
	 * 获取所有中心部门及子部门
	 * @return {@link R}<{@link List}<{@link SysDeptCenter}>>
	 */
	@GetMapping("/getCenterDepartment")
	@ApiOperation(value = "获取所有中心部门及子部门", notes = "获取所有中心部门及子部门")
	public R<SysDeptCenter> getSysDeptCenter() {
		return R.ok(sysDeptService.getSysDeptCenter());
	}

	/**
	 * 获取所有总公司及部门
	 * @return {@link R}<{@link List}<{@link SysDeptCenter}>>
	 */
	@GetMapping("/getShopDepartment")
	@ApiOperation(value = "获取所有中心部门及子部门", notes = "获取所有中心部门及子部门")
	public R<SysDeptCenterVO> getShopDepartment() {
		return R.ok(sysDeptService.getShopDepartment());
	}

	/**
	 * 根据部门ID批量获取部门名称——包括上一级名称
	 *
	 * @param deptIds  部门id
	 * @param tenantId 承租者id
	 * @return {@link R}<{@link Map}<{@link Integer}, {@link String}>>
	 */
	@ApiOperation(value = "根据部门ID批量获取部门名称——包括上一级名称", notes = "根据部门ID批量获取部门名称——包括上一级名称")
	@GetMapping("/getDeptParentNameMap")
	@Inner
	public R<Map<Integer, String>> getDeptParentNameMap(@RequestParam("deptIds") String deptIds, @RequestParam("tenantId") String tenantId) {
		return R.ok(sysDeptService.getDeptParentNameMap(deptIds, tenantId));
	}

	/**
	 * 根据部门ID获取本级及父级或子级
	 *
	 * @param deptId  部门id
	 * @return {@link R}<{@link Map}<{@link Integer}, {@link String}>>
	 */
	@ApiOperation(value = "根据部门ID获取本级及父级或子级", notes = "根据部门ID获取本级及父级或子级")
	@GetMapping("/getDeptInfoByDeptId")
	@Inner
	public R<Map<Integer, String>> getDeptInfoByDeptId(@RequestParam("deptId") String deptId) {
		return R.ok(sysDeptService.getDeptInfoByDeptId(deptId));
	}

	/**
	 * 返回所有局级部门列表
	 * @return
	 */
	@GetMapping(value = "/bureauLevelDeptList")
	public R<List<SysDept>> bureauLevelDeptList(String deptName) {
		return R.ok(sysDeptService.list(Wrappers.<SysDept>lambdaQuery()
				.eq(SysDept::getDeptType, "4")
				.like(StringUtils.isNotBlank(deptName), SysDept::getName, deptName)
		));
	}

	/**
	 * 查询当前部门的下级部门树
	 * @param dto
	 * @return
	 */
	@PostMapping(value = "/querySubordinateDeptTree")
	@Inner
	public R<List<TransferDeptTreeDTO>> querySubordinateDeptTree(@RequestBody SubordinateDeptTreeDTO dto) {
		return R.ok(sysDeptService.querySubordinateDeptTree(dto));
	}

    /**
     * 获取提报单位
     * @param deptIds 部门Id集合
     * @return
     */
    @PostMapping(value = "/getSubmittingUnit")
    @Inner
    public R<List<SubmitDeptVO>> getSubmittingUnit(@RequestBody List<Integer> deptIds) {
        return R.ok(sysDeptService.getSubmittingUnit(deptIds));
    }

	/**
	 * 根据部门id集合获取部门列表
	 * @param deptIds 部门id集合
	 * @return 部门列表
	 */
	@Inner
	@GetMapping("/getDeptListByDeptIds")
	public R<List<SysDept>> getDeptListByDeptIds(@RequestParam("deptIds") String deptIds) {
		if(CharSequenceUtil.isBlank(deptIds)){
			return R.ok(new ArrayList<>());
		}
		List<Integer> deptIdList = new ArrayList<>();
		String[] deptIdArray = deptIds.split(",");
		for (String deptId : deptIdArray) {
			deptIdList.add(Integer.valueOf(deptId));
		}
		List<SysDept> sysDepts = sysDeptService.list(Wrappers.<SysDept>lambdaQuery()
				.in(SysDept::getDeptId, deptIdList)
		);
		return R.ok(sysDepts);
	}
}