package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.AdjustOperationBatchAuditRecord;
import com.cnpc.shop.standardcommodity.service.AdjustOperationBatchAuditRecordService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 批次审批记录表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustoperationbatchauditrecord" )
@Api(value = "adjustoperationbatchauditrecord", tags = "批次审批记录表管理")
public class AdjustOperationBatchAuditRecordController {

    private final AdjustOperationBatchAuditRecordService adjustOperationBatchAuditRecordService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param adjustOperationBatchAuditRecord 批次审批记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_adjustoperationbatchauditrecord_view')" )
    public R getAdjustOperationBatchAuditRecordPage(Page page, AdjustOperationBatchAuditRecord adjustOperationBatchAuditRecord) {
        return R.ok(adjustOperationBatchAuditRecordService.page(page, Wrappers.query(adjustOperationBatchAuditRecord)));
    }


    /**
     * 通过id查询批次审批记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustoperationbatchauditrecord_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(adjustOperationBatchAuditRecordService.getById(id));
    }

    /**
     * 新增批次审批记录表
     * @param adjustOperationBatchAuditRecord 批次审批记录表
     * @return R
     */
    @ApiOperation(value = "新增批次审批记录表", notes = "新增批次审批记录表")
    @SysLog("新增批次审批记录表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustoperationbatchauditrecord_add')" )
    public R save(@RequestBody AdjustOperationBatchAuditRecord adjustOperationBatchAuditRecord) {
        return R.ok(adjustOperationBatchAuditRecordService.save(adjustOperationBatchAuditRecord));
    }

    /**
     * 修改批次审批记录表
     * @param adjustOperationBatchAuditRecord 批次审批记录表
     * @return R
     */
    @ApiOperation(value = "修改批次审批记录表", notes = "修改批次审批记录表")
    @SysLog("修改批次审批记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustoperationbatchauditrecord_edit')" )
    public R updateById(@RequestBody AdjustOperationBatchAuditRecord adjustOperationBatchAuditRecord) {
        return R.ok(adjustOperationBatchAuditRecordService.updateById(adjustOperationBatchAuditRecord));
    }

    /**
     * 通过id删除批次审批记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除批次审批记录表", notes = "通过id删除批次审批记录表")
    @SysLog("通过id删除批次审批记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustoperationbatchauditrecord_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(adjustOperationBatchAuditRecordService.removeById(id));
    }

}
