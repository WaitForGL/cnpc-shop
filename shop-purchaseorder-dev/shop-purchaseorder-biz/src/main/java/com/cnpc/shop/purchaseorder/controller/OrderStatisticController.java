package com.cnpc.shop.purchaseorder.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.purchaseorder.query.order.OrderMonthTransactionVolumeQuery;
import com.cnpc.shop.purchaseorder.query.order.OrderStatisticQuery;
import com.cnpc.shop.purchaseorder.query.order.OrderTransactionVolumeSortQuery;
import com.cnpc.shop.purchaseorder.service.OrderStatisticService;
import com.cnpc.shop.purchaseorder.vo.accountsddashboard.OrderAmountGoodsTypeVO;
import com.cnpc.shop.purchaseorder.vo.order.GoodsTypeAmountPage;
import com.cnpc.shop.purchaseorder.vo.order.GoodsTypeAmountStaticVO;
import com.cnpc.shop.purchaseorder.vo.order.MonthAmountVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author lxt
 * @date 2025/7/23 16:32
 * @description: 订单看板
 */
@RestController
@AllArgsConstructor
@RequestMapping("/orderStatistic")
@Api(value = "orderStatistic", tags = "订单交易额看板")
public class OrderStatisticController {

    private final OrderStatisticService orderStatisticService;

    @ApiOperation(value = "物资分类分析", notes = "物资分类分析")
    @GetMapping("/getTransactionVolumeStatistics")
    public R<OrderAmountGoodsTypeVO> getTransactionVolumeStatistics(OrderStatisticQuery query) {
        OrderAmountGoodsTypeVO data = orderStatisticService.getTransactionVolumeStatistics(query);
        return R.ok(data);
    }

    @ApiOperation(value = "8位码交易额排序统计", notes = "8位码交易额排序统计")
    @GetMapping("/getTransactionVolumeSort")
    public R<GoodsTypeAmountPage> getTransactionVolumeSort(OrderTransactionVolumeSortQuery query) {
        GoodsTypeAmountPage data = orderStatisticService.getTransactionVolumeSort(query);
        return R.ok(data);
    }

    @ApiOperation(value = "8位码交易额排序导出", notes = "8位码交易额排序导出")
    @GetMapping("/exportTransactionVolumeSort")
    public void exportTransactionVolumeSort(HttpServletRequest req, HttpServletResponse resp, OrderTransactionVolumeSortQuery query) throws IOException {
        orderStatisticService.exportTransactionVolumeSort(req, resp, query);
    }

    @ApiOperation(value = "累计交易额度统计", notes = "累计交易额度统计")
    @GetMapping("/getMonthTransactionVolumeStatistics")
    public R<List<MonthAmountVO>> getMonthTransactionVolumeStatistics(OrderMonthTransactionVolumeQuery query) {
        List<MonthAmountVO> data = orderStatisticService.getMonthTransactionVolumeStatistics(query);
        return R.ok(data);
    }


    @ApiOperation(value = "累计交易额度统计导出", notes = "累计交易额度统计导出")
    @GetMapping("/exportMonthTransactionVolumeStatistics")
    public void exportMonthTransactionVolumeStatistics(HttpServletRequest req, HttpServletResponse resp, OrderMonthTransactionVolumeQuery query) throws IOException {
        orderStatisticService.exportMonthTransactionVolumeStatistics(req, resp, query);
    }
}
