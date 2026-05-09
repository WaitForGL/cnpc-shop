package com.cnpc.shop.admin.api.feign;

import com.cnpc.shop.admin.api.dto.DeptTree;
import com.cnpc.shop.admin.api.dto.SubordinateDeptTreeDTO;
import com.cnpc.shop.admin.api.dto.TransferDeptTreeDTO;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.vo.DeptInfoVO;
import com.cnpc.shop.admin.api.vo.SubmitDeptVO;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.ServiceNameConstants;
import com.cnpc.shop.common.core.util.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author shop
 * @date 2018/6/22
 */
@FeignClient(contextId = "remoteDeptService", value = ServiceNameConstants.UPMS_SERVICE)
public interface RemoteDeptService {


    /**
     * 通过id获取部门
     *
     * @param id
     * @param from
     * @return {@link R<SysDept>}
     */
    @GetMapping("/dept/getDeptById/{id}")
    R<SysDept> getDeptById(@PathVariable("id") Integer id, @RequestHeader(SecurityConstants.FROM) String from);


    /**
     * 通过部门Id获取部门信息
     *
     * @param deptId
     * @param from
     * @return {@link R<SysDept>}
     */
    @GetMapping("/dept/getDeptId/{deptId}")
    R<SysDept> getDeptId(@PathVariable("deptId") Integer deptId, @RequestHeader(SecurityConstants.FROM) String from);


    /**
     * 获取分公司ID
     *
     * @param deptId 部门ID
     * @return R<Integer>
     */
    @GetMapping("/dept/getHeadDeptId/{deptId}")
    R<Integer> getHeadDeptId(@PathVariable("deptId") Integer deptId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 获取总公司下所有部门Id
     *
     * @return R<Integer>
     */
    @GetMapping("/dept/getXFInfo")
    R<List<SysDept>> getXFInfo(@RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 获取分公司下所有部门Id
     *
     * @return R<Integer>
     */
    @GetMapping("/dept/getXFFInfo")
    R<List<SysDept>> getXFFInfo(@RequestHeader(SecurityConstants.FROM) String from);


    /**
     * 获取分公司ID
     *
     * @return R<Integer>
     */
    @GetMapping("/dept/getDeptByDeptType")
    R<List<SysDept>> getDeptByDeptType(@RequestHeader(SecurityConstants.FROM) String from);


    /**
     * 根据部门id获取分公司或总公司所有部门
     *
     * @param deptId
     * @param from
     * @return {@link R<List<SysDept>>}
     */
    @GetMapping("/dept/getDeptListByCompany/{deptId}")
    R<List<SysDept>> getDeptListByCompany(@PathVariable("deptId") Integer deptId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 获取分公司部门
     *
     * @param deptId 分公司ID
     * @param from   Y
     * @return 分公司部门集合
     */
    @GetMapping("/dept/getBranchDept/{deptId}")
    R<List<SysDept>> getBranchDept(@PathVariable("deptId") Integer deptId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 获取部门及其上级的名称
     *
     * @param deptIds
     * @param tenantId
     * @param from
     * @return
     */
    @GetMapping("/dept/getDeptNameMap")
    R<Map<Integer, String>> getDeptNameMap(@RequestParam("deptIds") String deptIds, @RequestParam("tenantId") String tenantId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据部门名称获取部门id
     *
     * @param deptNames
     * @param tenantId
     * @param from
     * @return
     */
    @GetMapping("/dept/getDeptIdMap")
    R<Map<String, Integer>> getDeptIdMap(@RequestParam("deptNames") String deptNames, @RequestParam("tenantId") String tenantId, @RequestHeader(SecurityConstants.FROM) String from);


    /**
     * 根据部门Id集合获取部门信息集合
     *
     * @param deptIds
     * @param from
     * @return
     */
    @GetMapping("/dept/getDeptInfoList")
    R<List<DeptInfoVO>> getDeptInfoList(@RequestParam("deptIds") String deptIds, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 获取所有部门名称
     *
     * @param from 从
     * @return {@link R}<{@link Map}<{@link String}, {@link String}>>
     */
    @GetMapping("/dept/getAllDeptName")
    @ApiOperation(value = "获取所有部门名称", notes = "获取所有部门名称")
    R<Map<Integer, String>> getAllDeptName(@RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据部门Id集合获取部门信息集合
     *
     * @param deptIds
     * @param from
     * @return
     */
    @GetMapping("/dept/getAppraiseDeptInfoList")
    R<List<DeptInfoVO>> getAppraiseDeptInfoList(@RequestParam("deptIds") String deptIds, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 获取当前登录人有权限的部门List-内部
     *
     * @param from
     * @return
     */
    @GetMapping("/dept/getAppraiseDeptInfoList")
    R<List<SysDept>> getDeptByRoleInner(@RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 批量获取部门名称
     *
     * @param deptIds  部门id
     * @param from     内部调用
     * @param tenantId 租户
     * @return {@link R}<{@link Map}<{@link Integer}, {@link String}>>
     */
    @ApiOperation(value = "批量获取部门名称", notes = "批量获取部门名称")
    @GetMapping("/dept/getDeptNameByDeptIds")
    R<Map<Integer, String>> getDeptNameByDeptIds(@RequestParam("deptIds") String deptIds, @RequestParam("tenantId") String tenantId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据部门ID批量获取部门名称——包括上一级名称
     *
     * @param deptIds  部门id
     * @param tenantId 承租者id
     * @param from     从
     * @return {@link R}<{@link Map}<{@link Integer}, {@link String}>>
     */
    @ApiOperation(value = "根据部门ID批量获取部门名称——包括上一级名称", notes = "根据部门ID批量获取部门名称——包括上一级名称")
    @GetMapping("/dept/getDeptParentNameMap")
    R<Map<Integer, String>> getDeptParentNameMap(@RequestParam("deptIds") String deptIds, @RequestParam("tenantId") String tenantId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据部门ID获取本级及父级或子级
     *
     * @param deptId 部门id
     * @param from
     * @return
     */
    @GetMapping("/dept/getDeptInfoByDeptId")
    R<Map<Integer, String>> getDeptInfoByDeptId(@RequestParam("deptId") String deptId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据部门ID获取本级及父级或子级
     *
     * @param deptId 部门id
     * @param from
     * @return
     */
    @GetMapping("/dept/getSameLevelDept")
    R<List<SysDept>> getSameLevelDept(@RequestParam("deptId") Integer deptId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据部门ID获取本级及父级或子级
     *
     * @param deptId 部门id
     * @param from
     * @return
     */
    @GetMapping("/dept/getBelongBureauDept")
    R<SysDept> getBelongBureauDept(@RequestParam("deptId") Integer deptId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据部门ID获取本级及父级或子级
     *
     * @param deptId 部门id
     * @param from
     * @return
     */
    @GetMapping("/dept/getBelongBureauDeptBranchDept")
    R<List<SysDept>> getBelongBureauDeptBranchDept(@RequestParam("deptId") Integer deptId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据部门ID获取本级及父级或子级
     *
     * @param deptId 部门id
     * @param from
     * @return
     */
    @GetMapping("/dept/getDeptFullPath")
    R<String> getDeptFullPath(@RequestParam("deptId") Integer deptId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 查询当前部门所属的顶级部门
     *
     * @param deptIdList 部门id
     * @param from
     * @return
     */
    @PostMapping("/dept/selectTopDeptName")
    R<Map<Integer,String>> selectTopDeptName(@RequestBody List<Integer> deptIdList, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 查询当前部门的下级部门树
     * @param dto
     * @return
     */
    @PostMapping("/dept/querySubordinateDeptTree")
    R<List<TransferDeptTreeDTO>> querySubordinateDeptTree(@RequestBody SubordinateDeptTreeDTO dto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 获取提报单位
     * @param deptIds 部门Id集合
     * @return
     */
    @PostMapping(value = "/dept/getSubmittingUnit")
    R<List<SubmitDeptVO>> getSubmittingUnit(@RequestBody List<Integer> deptIds, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 根据部门id集合获取部门列表
     * @param deptIds 部门id集合
     * @return 部门列表
     */
    @GetMapping("/dept/getDeptListByDeptIds")
    R<List<SysDept>> getDeptListByDeptIds(@RequestParam("deptIds") String deptIds, @RequestHeader(SecurityConstants.FROM) String from);
}
