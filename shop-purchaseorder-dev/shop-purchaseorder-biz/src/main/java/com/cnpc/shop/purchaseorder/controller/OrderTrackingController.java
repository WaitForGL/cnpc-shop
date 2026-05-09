package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.entity.*;
import com.cnpc.shop.purchaseorder.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/orderTracking")
@Api(value = "orderTracking", tags = "订单追踪")
public class OrderTrackingController {

    private final MainMetaOrderService mainMetaOrderService;
    private final MetaOrderGoodsService metaOrderGoodsService;
    private final MainMetaStatementService mainMetaStatementService;
    private final MetaStatementInvoiceService metaStatementInvoiceService;
    private final MainMetaLogisticsService mainMetaLogisticsService;
    private final MetaLogisticsTrackingService metaLogisticsTrackingService;
    private final MetaAfterSalesOrderService metaAfterSalesOrderService;
    private final MetaAfterSalesOrderGoodsService metaAfterSalesOrderGoodsService;
    private final MainMetaVerificationService mainMetaVerificationService;
    private final MetaVerificationFlowService metaVerificationFlowService;


    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/getOrderPage")
    public R<IPage<MainMetaOrder>> getOrderPage(Page<MainMetaOrder> page, MainMetaOrder mainMetaOrder ) {
        return R.ok(mainMetaOrderService.getOrderPage(page, mainMetaOrder));
    }

    @ApiOperation(value = "订单详情", notes = "订单详情")
    @GetMapping("/getOrderInfo")
    public R<MainMetaOrder> getOrderInfo(@Param("id") String id){
        return R.ok(mainMetaOrderService.getOrderInfo(id));
    }

    @ApiOperation(value = "商品列表", notes = "商品列表")
    @GetMapping("/getGoodsList")
    public R<List<MetaOrderGoods>> getGoodsList(@Param("sourceEcpOrderNo") String sourceEcpOrderNo){
        return R.ok(metaOrderGoodsService.getGoodsList(sourceEcpOrderNo));
    }

    @ApiOperation(value = "结算单详情", notes = "结算单详情")
    @GetMapping("/getStatementInfo")
    public R<List<MetaStatementInvoice>> getStatementInfo(@Param("sourceEcpOrderNo") String sourceEcpOrderNo){
        List<MetaStatementInvoice> result = new ArrayList<>();
        MainMetaStatement statements = mainMetaStatementService.getOne(Wrappers.<MainMetaStatement>lambdaQuery()
                .like(MainMetaStatement::getSourceEcpOrderNos, sourceEcpOrderNo)
                .last("limit 1"));
        if (ObjectUtils.isNotEmpty(statements) && StringUtils.isNotBlank(statements.getSourceEcpStatementNo())) {
            result = metaStatementInvoiceService.list(Wrappers.<MetaStatementInvoice>lambdaQuery()
                    .eq(MetaStatementInvoice::getSourceEcpStatementNo, statements.getSourceEcpStatementNo()));
        }
        return R.ok(result);
    }

    @ApiOperation(value = "发票列表", notes = "发票列表")
    @GetMapping("/getInvoiceList")
    public R<List<MetaStatementInvoice>> getInvoiceList(@Param("sourceEcpStatementNo") String sourceEcpStatementNo){
        return R.ok(metaStatementInvoiceService.list(Wrappers.<MetaStatementInvoice>lambdaQuery()
                .eq(MetaStatementInvoice::getSourceEcpStatementNo, sourceEcpStatementNo)));
    }

    @ApiOperation(value = "物流列表", notes = "物流列表")
    @GetMapping("/getLogisticsList")
    public R<List<MainMetaLogistics>> getLogisticsList(@Param("sourceEcpOrderNo") String sourceEcpOrderNo){
        return R.ok(mainMetaLogisticsService.list(Wrappers.<MainMetaLogistics>lambdaQuery()
                .eq(MainMetaLogistics::getAssociatedIdentifier, sourceEcpOrderNo)));
    }

    @ApiOperation(value = "物流节点列表", notes = "物流节点列表")
    @GetMapping("/getLogisticsTrackList")
    public R<List<MetaLogisticsTracking>> getLogisticsTrackList(@Param("sourceEcpLogisticsNo") String sourceEcpLogisticsNo, @Param("logisticsNumber") String logisticsNumber){
        return R.ok(metaLogisticsTrackingService.list(Wrappers.<MetaLogisticsTracking>lambdaQuery()
                .eq(MetaLogisticsTracking::getSourceEcpLogisticsNo, sourceEcpLogisticsNo)
                .eq(MetaLogisticsTracking::getLogisticsNumber, logisticsNumber)
                .orderByDesc(MetaLogisticsTracking::getOperateTime)));
    }

    @ApiOperation(value = "售后单列表", notes = "售后单列表")
    @GetMapping("/getAfterSalesOrderList")
    public R<List<MetaAfterSalesOrder>> getAfterSalesOrderList(@Param("sourceEcpOrderNo") String sourceEcpOrderNo){
        return R.ok(metaAfterSalesOrderService.list(Wrappers.<MetaAfterSalesOrder>lambdaQuery()
                .eq(MetaAfterSalesOrder::getSourceEcpOrderNo, sourceEcpOrderNo)));
    }

    @ApiOperation(value = "售后单商品列表", notes = "售后单商品列表")
    @GetMapping("/getAfterSalesOrderGoodsList")
    public R<List<MetaAfterSalesOrderGoods>> getAfterSalesOrderGoodsList(@Param("sourceEcpSalesOrderNo") String sourceEcpSalesOrderNo){
        return R.ok(metaAfterSalesOrderGoodsService.list(Wrappers.<MetaAfterSalesOrderGoods>lambdaQuery()
                .eq(MetaAfterSalesOrderGoods::getSourceEcpSalesOrderNo, sourceEcpSalesOrderNo)));
    }

    @ApiOperation(value = "订单核销详情", notes = "订单核销详情")
    @GetMapping("/getVerificationInfo")
    public R<MainMetaVerification> getVerificationInfo(@Param("sourceEcpOrderNo") String sourceEcpOrderNo){
        return R.ok(mainMetaVerificationService.getOne(Wrappers.<MainMetaVerification>lambdaQuery()
                .like(MainMetaVerification::getOrderNumbers, sourceEcpOrderNo)));
    }

    @ApiOperation(value = "订单核销列表查询", notes = "订单核销详情")
    @GetMapping("/getVerificationInfoList")
    public R<List<MainMetaVerification>> getVerificationInfoList(@Param("esOrderNumber") String esOrderNumber){
        return R.ok(mainMetaVerificationService.getVerificationInfoList(esOrderNumber));
    }

    @ApiOperation(value = "订单核销流水", notes = "订单核销流水")
    @GetMapping("/getVerificationFlow")
    public R<List<MetaVerificationFlow>> getVerificationFlow(@Param("sourceEcpVerificationNo") String sourceEcpVerificationNo){
        return R.ok(metaVerificationFlowService.list(Wrappers.<MetaVerificationFlow>lambdaQuery()
                .eq(MetaVerificationFlow::getSourceEcpVerificationNo, sourceEcpVerificationNo)));
    }
}
