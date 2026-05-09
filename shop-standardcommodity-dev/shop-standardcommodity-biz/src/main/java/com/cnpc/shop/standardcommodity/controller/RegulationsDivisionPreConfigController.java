package com.cnpc.shop.standardcommodity.controller;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.dto.SubordinateDeptTreeDTO;
import com.cnpc.shop.admin.api.dto.TransferDeptTreeDTO;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.dto.RegulationsDivisionPreConfigDTO;
import com.cnpc.shop.standardcommodity.entity.RegulationsDivisionPreConfig;
import com.cnpc.shop.standardcommodity.service.RegulationsDivisionPreConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 局级单位前置多级审核配置表-二级、三级单位
 *
 * @author yangmingquan
 * @date 2025-06-04 09:53:36
 */
@RestController
@AllArgsConstructor
@RequestMapping("/regulationsDivisionPreConfig")
@Api(value = "regulationsDivisionPreConfig", tags = "局级单位前置多级审核配置表-二级、三级单位")
public class RegulationsDivisionPreConfigController {

    private final RegulationsDivisionPreConfigService regulationsDivisionPreConfigService;

    @ApiOperation(value = "列表查询", notes = "列表查询")
    @GetMapping("/queryListByDeptId")
    public R<List<RegulationsDivisionPreConfig>> queryListByDeptId(@RequestParam("deptId") Integer deptId) {
        List<RegulationsDivisionPreConfig> regulationsDivisionConfigs = regulationsDivisionPreConfigService.list(Wrappers.<RegulationsDivisionPreConfig>lambdaQuery()
                .eq(RegulationsDivisionPreConfig::getAuditDeptId, deptId)
        );
        return R.ok(regulationsDivisionConfigs);
    }

    @ApiOperation(value = "新增局级单位多级审核配置表", notes = "新增局级单位多级审核配置表")
    @SysLog("新增局级单位多级审核配置表")
    @PostMapping("/addApprovalConfig")
    public R<Boolean> addApprovalConfig(@RequestBody RegulationsDivisionPreConfigDTO divisionPreConfigDTO) {
        if (StringUtils.isEmpty(divisionPreConfigDTO.getAuditUserNames())) {
            return R.failed("审核用户不能为空！");
        }
        if (ObjectUtils.isEmpty(divisionPreConfigDTO.getAuditDeptId())) {
            return R.failed("审核部门不能为空！");
        }
        divisionPreConfigDTO.setId(null);
        return R.ok(regulationsDivisionPreConfigService.addApprovalConfig(divisionPreConfigDTO));
    }

    @ApiOperation(value = "修改局级单位多级审核配置表", notes = "修改局级单位多级审核配置表")
    @SysLog("修改局级单位多级审核配置表")
    @PostMapping("/updateApprovalConfig")
    public R<Boolean> updateApprovalConfig(@RequestBody RegulationsDivisionPreConfigDTO divisionPreConfigDTO) {
        if (ObjectUtils.isEmpty(divisionPreConfigDTO.getId())) {
            return R.failed("请选择要修改的流程配置！");
        }
        if (StringUtils.isEmpty(divisionPreConfigDTO.getAuditUserNames())) {
            return R.failed("审核用户不能为空！");
        }
        return R.ok(regulationsDivisionPreConfigService.updateApprovalConfig(divisionPreConfigDTO));
    }

    @ApiOperation(value = "通过id批量删除局级单位多级审核配置表", notes = "通过id批量删除局级单位多级审核配置表")
    @SysLog("通过id批量删除局级单位多级审核配置表")
    @PostMapping("/delById")
    public R<Boolean> delById(@RequestBody RegulationsDivisionPreConfigDTO dto) {
        return R.ok(regulationsDivisionPreConfigService.delById(dto.getId()));
    }

    @ApiOperation(value = "获取指定单位的下级单位树", notes = "获取指定单位的下级单位树")
    @SysLog("获取指定单位的下级单位树")
    @PostMapping("/getUnitTreeOfSpecifiedUnit")
    public R<List<TransferDeptTreeDTO>> getUnitTreeOfSpecifiedUnit(@RequestBody SubordinateDeptTreeDTO dto) {
        if (ObjectUtils.isEmpty(dto.getCurrentDeptId())) {
            return R.failed("请选择当前所选单位！");
        }
        return R.ok(regulationsDivisionPreConfigService.getUnitTreeOfSpecifiedUnit(dto));
    }

    @ApiOperation(value = "获取上级审核部门id,包含当前部门", notes = "获取上级审核部门id,包含当前部门")
    @SysLog("获取上级审核部门id,包含当前部门")
    @GetMapping("/getSuperiorReviewDept")
    public R<Integer> getSuperiorReviewDept(@RequestParam("deptId") Integer deptId) {
        return R.ok(regulationsDivisionPreConfigService.getSuperiorReviewDept(deptId));
    }

    @ApiOperation(value = "获取上级审核部门id,不含当前部门", notes = "获取上级审核部门id,不含当前部门")
    @SysLog("获取上级审核部门id,不含当前部门")
    @GetMapping("/getSuperiorReviewDeptNotSelf")
    public R<Integer> getSuperiorReviewDeptNotSelf(@RequestParam("deptId") Integer deptId) {
        return R.ok(regulationsDivisionPreConfigService.getSuperiorReviewDeptNotSelf(deptId));
    }
}
