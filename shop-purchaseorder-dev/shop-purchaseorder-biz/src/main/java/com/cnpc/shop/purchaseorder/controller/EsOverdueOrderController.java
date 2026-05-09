package com.cnpc.shop.purchaseorder.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.biz.ShopSAPageInfo;
import com.cnpc.shop.purchaseorder.dto.ReconciliationPackageParamDTO;
import com.cnpc.shop.purchaseorder.dto.esoverdueorder.EsOverdueOrderReasonDTO;
import com.cnpc.shop.purchaseorder.dto.overdueorder.OverdueOrderImport;
import com.cnpc.shop.purchaseorder.dto.overdueorder.OverdueOrderImportResult;
import com.cnpc.shop.purchaseorder.entity.EsOverduePurchaseOrder;
import com.cnpc.shop.purchaseorder.query.overdueorder.NewOverdueOrderPageQuery;
import com.cnpc.shop.purchaseorder.query.overdueorder.OverdueOrderPageQuery;
import com.cnpc.shop.purchaseorder.service.OverduePurchaseOrderService;
import com.cnpc.shop.purchaseorder.vo.SupplierOrderQuantityResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * @program: 超时订单管理
 * @description: 超时订单管理
 * @author: lxt
 * @create: 2025-4-18 10:15
 **/
@RestController
@AllArgsConstructor
@RequestMapping("/esOverdueOrder")
@Api(value = "esOverdueOrder", tags = "超时订单管理")
public class EsOverdueOrderController {

    private final OverduePurchaseOrderService overduePurchaseOrderService;

    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<ShopSAPageInfo<EsOverduePurchaseOrder>> page(OverdueOrderPageQuery query) {
        return R.ok(overduePurchaseOrderService.getEsOverdueOrderPage(query));
    }

    @ApiOperation(value = "超时订单管理-采购订单计数", notes = "超时订单管理-采购订单计数")
    @GetMapping("/getEsOverdueOrderCount")
    public R<Integer> getEsOverdueOrderCount(OverdueOrderPageQuery query) {
        return R.ok(overduePurchaseOrderService.getEsOverdueOrderCount(query));
    }

    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/export")
    public void export(HttpServletRequest req, HttpServletResponse resp, @RequestBody OverdueOrderPageQuery query) throws Exception {
        overduePurchaseOrderService.export(req, resp, query);
    }

    @ApiOperation(value = "错误信息导出", notes = "错误信息导出")
    @PostMapping("/errorExport")
    public void errorExport(HttpServletRequest req, HttpServletResponse resp, @RequestBody List<OverdueOrderImport> errorList) throws Exception {
        overduePurchaseOrderService.errorExport(req, resp, errorList);
    }

    @ApiOperation(value = "处理", notes = "处理")
    @PostMapping("/handle")
    public R<Boolean> handle(@Validated @RequestBody EsOverdueOrderReasonDTO dto) throws IOException {
        return R.ok(overduePurchaseOrderService.handleReason(dto));
    }

    @ApiOperation(value = "导入超时原因接口", notes = "导入超时原因接口")
    @PostMapping("/importReason")
    public R<OverdueOrderImportResult> importReason(@RequestParam("file") MultipartFile file) throws Exception {
        return R.ok(overduePurchaseOrderService.importReason(file));
    }

    @ApiOperation(value = "没有对账的订单分页查询", notes = "没有对账的订单分页查询")
    @GetMapping("/ordersWithoutReconciliationPage")
    public R<ShopSAPageInfo<EsOverduePurchaseOrder>> ordersWithoutReconciliationPage(NewOverdueOrderPageQuery query) {
        return R.ok(overduePurchaseOrderService.ordersWithoutReconciliationPage(query));
    }

    @ApiOperation(value = "查询未对账的订单数量", notes = "查询未进行对账的订单数量")
    @GetMapping("/queryUnbalancedOrderNumberBySupplier")
    public R<List<SupplierOrderQuantityResult>> queryUnbalancedOrderNumber(ReconciliationPackageParamDTO query) {
        if (CollectionUtils.isEmpty(query.getSupplierCodes())) {
            return R.ok(Collections.emptyList());
        }
        return R.ok(overduePurchaseOrderService.queryUnbalancedOrderNumber(query));
    }
}
