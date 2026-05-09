package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.AdjustOperationAudit;
import com.cnpc.shop.standardcommodity.service.AdjustOperationAuditService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 业务审核扩展信息表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustoperationaudit" )
@Api(value = "adjustoperationaudit", tags = "业务审核扩展信息表管理")
public class AdjustOperationAuditController {

    private final AdjustOperationAuditService adjustOperationAuditService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param adjustOperationAudit 业务审核扩展信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_adjustoperationaudit_view')" )
    public R getAdjustOperationAuditPage(Page page, AdjustOperationAudit adjustOperationAudit) {
        return R.ok(adjustOperationAuditService.page(page, Wrappers.query(adjustOperationAudit)));
    }


    /**
     * 通过id查询业务审核扩展信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustoperationaudit_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(adjustOperationAuditService.getById(id));
    }

    /**
     * 新增业务审核扩展信息表
     * @param adjustOperationAudit 业务审核扩展信息表
     * @return R
     */
    @ApiOperation(value = "新增业务审核扩展信息表", notes = "新增业务审核扩展信息表")
    @SysLog("新增业务审核扩展信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustoperationaudit_add')" )
    public R save(@RequestBody AdjustOperationAudit adjustOperationAudit) {
        return R.ok(adjustOperationAuditService.save(adjustOperationAudit));
    }

    /**
     * 修改业务审核扩展信息表
     * @param adjustOperationAudit 业务审核扩展信息表
     * @return R
     */
    @ApiOperation(value = "修改业务审核扩展信息表", notes = "修改业务审核扩展信息表")
    @SysLog("修改业务审核扩展信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustoperationaudit_edit')" )
    public R updateById(@RequestBody AdjustOperationAudit adjustOperationAudit) {
        return R.ok(adjustOperationAuditService.updateById(adjustOperationAudit));
    }

    /**
     * 通过id删除业务审核扩展信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除业务审核扩展信息表", notes = "通过id删除业务审核扩展信息表")
    @SysLog("通过id删除业务审核扩展信息表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustoperationaudit_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(adjustOperationAuditService.removeById(id));
    }

}
