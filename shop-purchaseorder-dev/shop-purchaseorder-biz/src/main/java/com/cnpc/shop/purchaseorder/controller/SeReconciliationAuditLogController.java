package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationAuditLog;
import com.cnpc.shop.purchaseorder.service.SeReconciliationAuditLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 对账审批记录表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@RestController
@AllArgsConstructor
@RequestMapping("/reconciliationAuditLog")
@Api(value = "reconciliationAuditLog", tags = "对账审批记录表管理")
public class SeReconciliationAuditLogController {

    private final SeReconciliationAuditLogService seReconciliationAuditLogService;

    @ApiOperation(value = "对账审批记录列表", notes = "对账审批记录列表")
    @GetMapping("/AuditRecordList")
    public R<List<SeReconciliationAuditLog>> AuditRecordList(SeReconciliationAuditLog query) {
        return R.ok(seReconciliationAuditLogService.list(Wrappers.lambdaQuery(query).eq(SeReconciliationAuditLog::getReconciliationOrderId, query.getReconciliationOrderId()).orderByDesc(SeReconciliationAuditLog::getAuditTime)));
    }

//    /**
//     * 分页查询
//     * @param page 分页对象
//     * @param seReconciliationAuditLog 对账审批记录表
//     * @return
//     */
//    @ApiOperation(value = "分页查询", notes = "分页查询")
//    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('purchaseorder_sereconciliationauditlog_view')" )
//    public R getSeReconciliationAuditLogPage(Page page, SeReconciliationAuditLog seReconciliationAuditLog) {
//        return R.ok(seReconciliationAuditLogService.page(page, Wrappers.query(seReconciliationAuditLog)));
//    }
//
//
//    /**
//     * 通过id查询对账审批记录表
//     * @param id id
//     * @return R
//     */
//    @ApiOperation(value = "通过id查询", notes = "通过id查询")
//    @GetMapping("/{id}" )
//    @PreAuthorize("@pms.hasPermission('purchaseorder_sereconciliationauditlog_view')" )
//    public R getById(@PathVariable("id" ) Long id) {
//        return R.ok(seReconciliationAuditLogService.getById(id));
//    }
//
//    /**
//     * 新增对账审批记录表
//     * @param seReconciliationAuditLog 对账审批记录表
//     * @return R
//     */
//    @ApiOperation(value = "新增对账审批记录表", notes = "新增对账审批记录表")
//    @SysLog("新增对账审批记录表" )
//    @PostMapping
//    @PreAuthorize("@pms.hasPermission('purchaseorder_sereconciliationauditlog_add')" )
//    public R save(@RequestBody SeReconciliationAuditLog seReconciliationAuditLog) {
//        return R.ok(seReconciliationAuditLogService.save(seReconciliationAuditLog));
//    }
//
//    /**
//     * 修改对账审批记录表
//     * @param seReconciliationAuditLog 对账审批记录表
//     * @return R
//     */
//    @ApiOperation(value = "修改对账审批记录表", notes = "修改对账审批记录表")
//    @SysLog("修改对账审批记录表" )
//    @PutMapping
//    @PreAuthorize("@pms.hasPermission('purchaseorder_sereconciliationauditlog_edit')" )
//    public R updateById(@RequestBody SeReconciliationAuditLog seReconciliationAuditLog) {
//        return R.ok(seReconciliationAuditLogService.updateById(seReconciliationAuditLog));
//    }
//
//    /**
//     * 通过id删除对账审批记录表
//     * @param id id
//     * @return R
//     */
//    @ApiOperation(value = "通过id删除对账审批记录表", notes = "通过id删除对账审批记录表")
//    @SysLog("通过id删除对账审批记录表" )
//    @DeleteMapping("/{id}" )
//    @PreAuthorize("@pms.hasPermission('purchaseorder_sereconciliationauditlog_del')" )
//    public R removeById(@PathVariable Long id) {
//        return R.ok(seReconciliationAuditLogService.removeById(id));
//    }

}
