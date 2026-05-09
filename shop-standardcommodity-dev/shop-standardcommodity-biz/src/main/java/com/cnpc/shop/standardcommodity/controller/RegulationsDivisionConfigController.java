package com.cnpc.shop.standardcommodity.controller;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.dto.RegulationsDivisionConfigDTO;
import com.cnpc.shop.standardcommodity.entity.RegulationsDivisionConfig;
import com.cnpc.shop.standardcommodity.service.RegulationsDivisionConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 局级单位多级审核配置表
 *
 * @author yangmingquan
 * @date 2025-06-04 09:53:36
 */
@RestController
@AllArgsConstructor
@RequestMapping("/regulationsDivisionConfig")
@Api(value = "regulationsDivisionConfig", tags = "局级单位多级审核配置表管理")
public class RegulationsDivisionConfigController {

    private final RemoteUserService remoteUserService;

    private final RegulationsDivisionConfigService regulationsDivisionConfigService;

    @ApiOperation(value = "列表查询", notes = "列表查询")
    @GetMapping("/queryListByDeptId")
    public R<List<RegulationsDivisionConfig>> queryListByDeptId(@RequestParam("deptId") Integer deptId) {
        List<RegulationsDivisionConfig> regulationsDivisionConfigs = regulationsDivisionConfigService.list(Wrappers.<RegulationsDivisionConfig>lambdaQuery()
                .eq(RegulationsDivisionConfig::getRegulationsDeptId, deptId)
                .orderByAsc(RegulationsDivisionConfig::getLevel)
        );
        String createBy = regulationsDivisionConfigs.stream().map(RegulationsDivisionConfig::getCreatedBy).distinct().collect(Collectors.joining(","));
        Map<String, SysUser> createMap = remoteUserService.getUserByUsernames(createBy, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
        regulationsDivisionConfigs.forEach(config -> {
            SysUser sysUser = createMap.get(config.getCreatedBy());
            if (ObjectUtils.isNotEmpty(sysUser)) {
                config.setCreatedByName(sysUser.getFullname());
            }
        });
        return R.ok(regulationsDivisionConfigs);
    }

    @ApiOperation(value = "新增局级单位多级审核配置表", notes = "新增局级单位多级审核配置表")
    @SysLog("新增局级单位多级审核配置表")
    @PostMapping("/addApprovalConfig")
    public R<Boolean> addApprovalConfig(@RequestBody RegulationsDivisionConfigDTO divisionConfigDTO) {
        if (ObjectUtils.isEmpty(divisionConfigDTO.getRegulationsDeptId())) {
            return R.failed("局级单位参数不能为空！");
        }
        if (StringUtils.isEmpty(divisionConfigDTO.getAuditUserNames())) {
            return R.failed("审核用户不能为空！");
        }
        if (ObjectUtils.isEmpty(divisionConfigDTO.getLevel())) {
            return R.failed("审核层级不能为空！");
        }
        divisionConfigDTO.setId(null);
        return R.ok(regulationsDivisionConfigService.addApprovalConfig(divisionConfigDTO));
    }

    @ApiOperation(value = "修改局级单位多级审核配置表", notes = "修改局级单位多级审核配置表")
    @SysLog("修改局级单位多级审核配置表")
    @PostMapping("/updateApprovalConfig")
    public R<Boolean> updateApprovalConfig(@RequestBody RegulationsDivisionConfigDTO divisionConfigDTO) {
        if (ObjectUtils.isEmpty(divisionConfigDTO.getId())) {
            return R.failed("请选择要修改的流程配置！");
        }
        if (StringUtils.isEmpty(divisionConfigDTO.getAuditUserNames())) {
            return R.failed("审核用户不能为空！");
        }
        return R.ok(regulationsDivisionConfigService.updateApprovalConfig(divisionConfigDTO));
    }

    @ApiOperation(value = "通过id批量删除局级单位多级审核配置表", notes = "通过id批量删除局级单位多级审核配置表")
    @SysLog("通过id批量删除局级单位多级审核配置表")
    @PostMapping("/delById")
    public R<Boolean> delById(@RequestBody RegulationsDivisionConfigDTO dto) {
        return R.ok(regulationsDivisionConfigService.delById(dto.getId()));
    }
}
