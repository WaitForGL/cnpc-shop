package com.cnpc.shop.purchaseorder.service;

import com.cnpc.shop.purchaseorder.dto.OnTimeDeliveryRateStatisticsListDTO;
import com.cnpc.shop.purchaseorder.query.overdueorder.TimelyDeliveryQuery;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/7/23 15:33
 * @description: 到货及时率统计
 */
public interface OnTimeDeliveryRateStatisticsService {
    /**
     * 到货及时率供应商统计列表
     * @param query 查询参数
     * @return 返回值
     */
    List<OnTimeDeliveryRateStatisticsListDTO> supplierStatisticsList(TimelyDeliveryQuery query);

    /**
     * 导出
     * @param query
     * @param req
     * @param resp
     */
    void export(TimelyDeliveryQuery query, HttpServletRequest req, HttpServletResponse resp);

    /**
     * 累计到货及时率-导出
     * @param query
     * @param req
     * @param resp
     */
    void exportCumulative(TimelyDeliveryQuery query, HttpServletRequest req, HttpServletResponse resp);

    /**
     * 累计到货及时率统计列表
     * @param query 查询参数
     * @return 返回值
     */
    List<OnTimeDeliveryRateStatisticsListDTO> cumulativeSupplierStatisticsList(TimelyDeliveryQuery query);

    /**
     * 超时订单/有效订单导出
     * @param query 查询参数
     * @param req
     * @param resp
     */
    void overdueOrValidOrdersExport(TimelyDeliveryQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException;
}
