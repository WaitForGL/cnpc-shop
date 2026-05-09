package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.AdjustProcessAuditRecord;
import com.cnpc.shop.standardcommodity.service.AdjustProcessAuditRecordService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 流程审核记录表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustprocessauditrecord" )
@Api(value = "adjustprocessauditrecord", tags = "流程审核记录表管理")
public class AdjustProcessAuditRecordController {

    private final AdjustProcessAuditRecordService adjustProcessAuditRecordService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param adjustProcessAuditRecord 流程审核记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_adjustprocessauditrecord_view')" )
    public R getAdjustProcessAuditRecordPage(Page page, AdjustProcessAuditRecord adjustProcessAuditRecord) {
        return R.ok(adjustProcessAuditRecordService.page(page, Wrappers.query(adjustProcessAuditRecord)));
    }


    /**
     * 通过id查询流程审核记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustprocessauditrecord_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(adjustProcessAuditRecordService.getById(id));
    }

    /**
     * 新增流程审核记录表
     * @param adjustProcessAuditRecord 流程审核记录表
     * @return R
     */
    @ApiOperation(value = "新增流程审核记录表", notes = "新增流程审核记录表")
    @SysLog("新增流程审核记录表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustprocessauditrecord_add')" )
    public R save(@RequestBody AdjustProcessAuditRecord adjustProcessAuditRecord) {
        return R.ok(adjustProcessAuditRecordService.save(adjustProcessAuditRecord));
    }

    /**
     * 修改流程审核记录表
     * @param adjustProcessAuditRecord 流程审核记录表
     * @return R
     */
    @ApiOperation(value = "修改流程审核记录表", notes = "修改流程审核记录表")
    @SysLog("修改流程审核记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustprocessauditrecord_edit')" )
    public R updateById(@RequestBody AdjustProcessAuditRecord adjustProcessAuditRecord) {
        return R.ok(adjustProcessAuditRecordService.updateById(adjustProcessAuditRecord));
    }

    /**
     * 通过id删除流程审核记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除流程审核记录表", notes = "通过id删除流程审核记录表")
    @SysLog("通过id删除流程审核记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustprocessauditrecord_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(adjustProcessAuditRecordService.removeById(id));
    }

}
