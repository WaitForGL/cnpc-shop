package com.cnpc.shop.purchaseorder.service;

import com.cnpc.shop.purchaseorder.query.order.OrderMonthTransactionVolumeQuery;
import com.cnpc.shop.purchaseorder.query.order.OrderStatisticQuery;
import com.cnpc.shop.purchaseorder.query.order.OrderTransactionVolumeSortQuery;
import com.cnpc.shop.purchaseorder.vo.accountsddashboard.OrderAmountGoodsTypeVO;
import com.cnpc.shop.purchaseorder.vo.order.GoodsTypeAmountPage;
import com.cnpc.shop.purchaseorder.vo.order.GoodsTypeAmountStaticVO;
import com.cnpc.shop.purchaseorder.vo.order.MonthAmountVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/7/23 15:33
 * @description: 超时订单看板
 */
public interface OrderStatisticService {

    /**
     * 物资分类分析
     *
     * @param query 范围参数
     * @return 日期计数列表
     */
    OrderAmountGoodsTypeVO getTransactionVolumeStatistics(OrderStatisticQuery query);


    /**
     * 物资mdm 8位码分类统计
     *
     * @param query 范围参数
     * @return 日期计数列表
     */
    GoodsTypeAmountPage getTransactionVolumeSort(OrderTransactionVolumeSortQuery query);

    /**
     * 物资mdm 8位码分类统计 导出
     *
     * @param query
     */
    void exportTransactionVolumeSort(HttpServletRequest req, HttpServletResponse resp, OrderTransactionVolumeSortQuery query) throws IOException;

    /**
     * 累计交易额度统计
     *
     * @param query
     * @return
     */
    List<MonthAmountVO> getMonthTransactionVolumeStatistics(OrderMonthTransactionVolumeQuery query);

    /**
     * 累计交易额度统计导出
     *
     * @param req
     * @param resp
     * @param query
     */
    void exportMonthTransactionVolumeStatistics(HttpServletRequest req, HttpServletResponse resp, OrderMonthTransactionVolumeQuery query) throws IOException;
}
