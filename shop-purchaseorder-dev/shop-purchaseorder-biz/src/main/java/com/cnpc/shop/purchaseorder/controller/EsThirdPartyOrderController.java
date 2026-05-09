package com.cnpc.shop.purchaseorder.controller;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.dto.orderimport.PurchaseOrderImport;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.entity.OfflineDownloadTask;
import com.cnpc.shop.purchaseorder.query.OverdueOrderQuery;
import com.cnpc.shop.purchaseorder.query.PurchaseOrderListQuery;
import com.cnpc.shop.purchaseorder.query.PurchaseOrderPageQuery;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.service.PurchaseOrderService;
import com.cnpc.shop.purchaseorder.vo.EsPurchaseOrderVO;
import com.cnpc.shop.purchaseorder.vo.OverdueStatisticVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;


/**
 * @program: 第三方商品
 * @description: es查询第三方商品
 * @author: liu2Y
 * @create: 2025-4-18 10:15
 **/
@RestController
@AllArgsConstructor
@RequestMapping("/order")
@Api(value = "order", tags = "采购订单")
public class EsThirdPartyOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/getEsPurchaseOrderPage")
    public R<SAPageInfo<EsPurchaseOrder>> getEsPurchaseOrderPage(PurchaseOrderPageQuery query){
        return R.ok(purchaseOrderService.getEsPurchaseOrderPage(query));
    }

    @ApiOperation(value = "订单总数", notes = "订单总数")
    @GetMapping("/getEsOrderCount")
    public R<Integer> getEsOrderCount(PurchaseOrderPageQuery query){
        return R.ok(purchaseOrderService.getEsOrderCount(query));
    }

    @ApiOperation(value = "电商订单数据差异导出", notes = "电商订单数据差异导出")
    @PostMapping("/queryOrderCount")
    public void queryCount1(@RequestBody PurchaseOrderPageQuery query, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        List<EsPurchaseOrderVO> esPurchaseOrderVOS = purchaseOrderService.queryOrderCount(query);
        FileUtils.writeExcel(req, resp, esPurchaseOrderVOS, "订单信息.xlsx", "订单列表", EsPurchaseOrderVO.class);
    }

    @ApiOperation(value = "导出商品列表", notes = "导出商品列表")
    @PostMapping("/exportExcel")
    public R<Object> exportExcel(@RequestBody PurchaseOrderPageQuery query, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        //获取列表
        //List<PurchaseOrderImport> supplierList = purchaseOrderService.exportExcelList(query);
        //FileUtils.writeExcel(req, resp, supplierList, "订单信息.xlsx", "订单列表", PurchaseOrderImport.class);
        purchaseOrderService.generateOrderExcel(query);
        return R.ok();
    }

    @ApiOperation(value = "订单索引创建", notes = "订单索引创建")
    @GetMapping("/createPurchaseOrderIndex")
    public R<Boolean> createPurchaseOrderIndex(){
        return R.ok(purchaseOrderService.createPurchaseOrderIndex());
    }


    /**
     * 获取订单列表
     * @param query 搜索条件
     * @return List<EsPurchaseOrder>
     */
    @ApiOperation(value = "获取订单列表", notes = "获取订单列表")
    @GetMapping("/getOrderList")
    public R<List<EsPurchaseOrder>> getOrderList(PurchaseOrderListQuery query) {
        return R.ok(purchaseOrderService.getOrderList(query));
    }

    /**
     * 用id列表获取订单列表
     * @param idList 查询的id列表
     * @return List<EsPurchaseOrder>
     */
    @ApiOperation(value = "获取订单列表", notes = "获取订单列表")
    @PostMapping("/getOrderListByIds")
    @Inner
    public R<List<EsPurchaseOrder>> getOrderListByIds(@RequestBody List<String> idList) {
        return R.ok(purchaseOrderService.getOrderListByIds(idList));
    }

    @GetMapping("/getOverdueOrderGroupByUser")
    @ApiOperation(value = "采购用户统计", notes = "采购用户统计")
    public R<OverdueStatisticVO> getOverdueOrderGroupByUser(OverdueOrderQuery query){
        dealQueryStartDate(query);
        return R.ok(purchaseOrderService.getOverdueOrderGroupByUser(query));
    }

    @GetMapping("/getOverdueOrderGroupBySupplier")
    @ApiOperation(value = "供应商统计", notes = "供应商统计")
    public R<OverdueStatisticVO> getOverdueOrderGroupBySupplier(OverdueOrderQuery query){
        dealQueryStartDate(query);
        return R.ok(purchaseOrderService.getOverdueOrderGroupBySupplier(query));
    }

    @GetMapping("/getOverdueOrderGroupCenter")
    @ApiOperation(value = "集团超时订单统计", notes = "集团超时订单统计")
    public R<OverdueStatisticVO> getOverdueOrderGroupCenter(OverdueOrderQuery query){
        dealQueryStartDate(query);
        return R.ok(purchaseOrderService.getOverdueOrderGroupCenter(query));
    }

    @ApiOperation(value = "超时订单-分页查询", notes = "超时订单-分页查询")
    @GetMapping("/getEsOverdueOrderPage")
    public R<SAPageInfo<EsPurchaseOrder>> getEsOverdueOrderPage(OverdueOrderQuery query){
        dealQueryStartDate(query);
        return R.ok(purchaseOrderService.getEsOverdueOrderPage(query));
    }

    private void dealQueryStartDate(OverdueOrderQuery query) {
        if(ObjectUtil.isNull(query.getOrderConfirmationDateStart())){
            query.setOrderConfirmationDateStart(OverdueStatisticConstant.OVERDUE_START_DATE);
        }
        if(ObjectUtil.isNull(query.getOrderConfirmationDateEnd())){
            query.setOrderConfirmationDateEnd(LocalDate.now());
        }
    }

    @ApiOperation(value = "查询导出生成结果")
    @GetMapping("/queryDownloadTask")
    public R<Page<OfflineDownloadTask>> queryDownloadTask(Page<OfflineDownloadTask> page){
        return R.ok(purchaseOrderService.queryDownloadTask(page));
    }
}
