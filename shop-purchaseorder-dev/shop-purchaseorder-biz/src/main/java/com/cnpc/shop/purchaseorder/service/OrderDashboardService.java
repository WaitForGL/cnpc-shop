package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.purchaseorder.query.CommodityTransactionVolumeQuery;
import com.cnpc.shop.purchaseorder.query.accountsddashboard.OrderDashboardQuery;
import com.cnpc.shop.purchaseorder.vo.accountsddashboard.*;
import com.cnpc.shop.purchaseorder.vo.order.CnpcTransactionVolumeVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/9/18 11:24
 * @description: 订单看板统计
 */
public interface OrderDashboardService {

    /**
     * 供应商分析
     * @param query 查询参数
     * @return list
     */
    List<OrderAmountStatisticVO> getVendorAnalysis(OrderDashboardQuery query);

    /**
     * 采购单位分析
     * @param query 查询参数
     * @return list
     */
    List<OrderUserCountVO> getPurchasingUnitAnalysis(OrderDashboardQuery query);

    /**
     * 采购用户数统计
     * @param query 查询参数
     * @return list
     */
    List<OrderUserCountVO> getOrderUserCountList(OrderDashboardQuery query);

    /**
     * 按照采购单位（局级）交易额排名前10的局级单位进行柱状图展示（详见图1）。
     * @param query q
     * @return list
     */
    OrderUserAmountSummary getOrderUserAmountList(OrderDashboardQuery query);

    /**
     * 商品交易额统计
     * @return list
     */
    List<GrossMerchandiseVolumeVO> getGrossMerchandiseVolumeList(String yearMonth);

    /**
     * 商品交易额统计-分页
     * @param yearMonth 年份
     * @param page page
     * @return page
     */
    GrossMerchandiseVolumeSumVO getGrossMerchandiseVolumePage(String yearMonth, Page page);

    /**
     * 商品交易额统计-导出
     * @return list
     */
    List<GrossMerchandiseVolumeExcelVO> exportVolumeList(String yearMonth);

    /**
     * 商品交易额统计(CPNC码交易额统计)
     * @param query
     * @return
     */
    CnpcTransactionVolumeVO commodityTransactionVolume(CommodityTransactionVolumeQuery query);

    /**
     * 导出商品交易额统计(CPNC码交易额统计)
     * @param query
     */
    void exportGrossMerchandiseVolume(CommodityTransactionVolumeQuery query, HttpServletRequest req, HttpServletResponse resp) throws Exception;
}
