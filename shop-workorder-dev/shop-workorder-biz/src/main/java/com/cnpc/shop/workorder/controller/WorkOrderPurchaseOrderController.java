package com.cnpc.shop.workorder.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.workorder.entity.WorkOrderPurchaseOrder;
import com.cnpc.shop.workorder.service.WorkOrderPurchaseOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 工单采购订单表
 *
 * @author yangmingquan
 * @date 2025-05-20 08:31:44
 */
@RestController
@AllArgsConstructor
@RequestMapping("/workorderpurchaseorder")
@Api(value = "workorderpurchaseorder", tags = "工单采购订单表管理")
public class WorkOrderPurchaseOrderController {

    private final WorkOrderPurchaseOrderService workOrderPurchaseOrderService;

    @ApiOperation(value = "查询列表", notes = "查询列表")
    @GetMapping("/queryList")
    public R<List<WorkOrderPurchaseOrder>> queryList(WorkOrderPurchaseOrder query) {
        LambdaQueryWrapper<WorkOrderPurchaseOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtils.isNotEmpty(query.getWorkOrderId()), WorkOrderPurchaseOrder::getWorkOrderId, query.getWorkOrderId())
                .eq(StringUtils.isNotBlank(query.getWorkOrderCode()), WorkOrderPurchaseOrder::getWorkOrderCode, query.getWorkOrderCode())
                .eq(StringUtils.isNotBlank(query.getPurchaseOrderId()), WorkOrderPurchaseOrder::getPurchaseOrderId, query.getPurchaseOrderId());
        return R.ok(workOrderPurchaseOrderService.list(wrapper));
    }
}
