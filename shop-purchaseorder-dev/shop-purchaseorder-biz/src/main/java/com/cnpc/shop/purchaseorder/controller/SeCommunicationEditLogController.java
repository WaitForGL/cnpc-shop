package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.entity.SeCommunicationEditLog;
import com.cnpc.shop.purchaseorder.service.SeCommunicationEditLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 订单对账状态（争议订单、人工取消订单）修改记录
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@RestController
@AllArgsConstructor
@RequestMapping("/communicationEditLog")
@Api(value = "communicationEditLog", tags = "订单对账状态（争议订单、人工取消订单）修改记录管理")
public class SeCommunicationEditLogController {

    private final SeCommunicationEditLogService seCommunicationEditLogService;

    @ApiOperation(value = "对账操作记录列表", notes = "对账操作记录列表")
    @GetMapping("/operatingRecordList")
    public R<List<SeCommunicationEditLog>> operatingRecordList(SeCommunicationEditLog query) {
        return R.ok(seCommunicationEditLogService.list(Wrappers.lambdaQuery(query).eq(SeCommunicationEditLog::getReconciliationOrderId, query.getReconciliationOrderId()).orderByDesc(SeCommunicationEditLog::getReconciliationTime)));
    }

//    /**
//     * 分页查询
//     * @param page 分页对象
//     * @param seCommunicationEditLog 订单对账状态（争议订单、人工取消订单）修改记录
//     * @return
//     */
//    @ApiOperation(value = "分页查询", notes = "分页查询")
//    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('purchaseorder_secommunicationeditlog_view')" )
//    public R getSeCommunicationEditLogPage(Page page, SeCommunicationEditLog seCommunicationEditLog) {
//        return R.ok(seCommunicationEditLogService.page(page, Wrappers.query(seCommunicationEditLog)));
//    }


    /**
     * 通过id查询订单对账状态（争议订单、人工取消订单）修改记录
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}")
    @PreAuthorize("@pms.hasPermission('purchaseorder_secommunicationeditlog_view')")
    public R getById(@PathVariable("id") Long id) {
        return R.ok(seCommunicationEditLogService.getById(id));
    }

    /**
     * 新增订单对账状态（争议订单、人工取消订单）修改记录
     *
     * @param seCommunicationEditLog 订单对账状态（争议订单、人工取消订单）修改记录
     * @return R
     */
    @ApiOperation(value = "新增订单对账状态（争议订单、人工取消订单）修改记录", notes = "新增订单对账状态（争议订单、人工取消订单）修改记录")
    @SysLog("新增订单对账状态（争议订单、人工取消订单）修改记录")
    @PostMapping
    @PreAuthorize("@pms.hasPermission('purchaseorder_secommunicationeditlog_add')")
    public R save(@RequestBody SeCommunicationEditLog seCommunicationEditLog) {
        return R.ok(seCommunicationEditLogService.save(seCommunicationEditLog));
    }

    /**
     * 修改订单对账状态（争议订单、人工取消订单）修改记录
     *
     * @param seCommunicationEditLog 订单对账状态（争议订单、人工取消订单）修改记录
     * @return R
     */
    @ApiOperation(value = "修改订单对账状态（争议订单、人工取消订单）修改记录", notes = "修改订单对账状态（争议订单、人工取消订单）修改记录")
    @SysLog("修改订单对账状态（争议订单、人工取消订单）修改记录")
    @PutMapping
    @PreAuthorize("@pms.hasPermission('purchaseorder_secommunicationeditlog_edit')")
    public R updateById(@RequestBody SeCommunicationEditLog seCommunicationEditLog) {
        return R.ok(seCommunicationEditLogService.updateById(seCommunicationEditLog));
    }

    /**
     * 通过id删除订单对账状态（争议订单、人工取消订单）修改记录
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除订单对账状态（争议订单、人工取消订单）修改记录", notes = "通过id删除订单对账状态（争议订单、人工取消订单）修改记录")
    @SysLog("通过id删除订单对账状态（争议订单、人工取消订单）修改记录")
    @DeleteMapping("/{id}")
    @PreAuthorize("@pms.hasPermission('purchaseorder_secommunicationeditlog_del')")
    public R removeById(@PathVariable Long id) {
        return R.ok(seCommunicationEditLogService.removeById(id));
    }

}
