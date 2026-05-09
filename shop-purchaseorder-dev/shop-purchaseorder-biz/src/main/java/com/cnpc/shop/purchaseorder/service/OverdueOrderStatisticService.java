package com.cnpc.shop.purchaseorder.service;

import com.cnpc.shop.purchaseorder.query.overdueorder.OverduePokExcelVO;
import com.cnpc.shop.purchaseorder.query.overdueorder.OverdueStatisticQuery;
import com.cnpc.shop.purchaseorder.query.overdueorder.TimelyDeliveryQuery;
import com.cnpc.shop.purchaseorder.vo.statistic.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/7/23 15:33
 * @description: 超时订单看板
 */
public interface OverdueOrderStatisticService {

    /**
     * 合计新增、超时已发货、待跟进订单数量
     * @param query 查询参数
     * @return 统计vo
     */
    List<OverdueTimeScopeProportionVO> getOverdueOrderCount(OverdueStatisticQuery query);

    /**
     * 历史折线图-超时新增
     * @param query 范围参数
     * @return 日期计数列表
     */
    List<OverdueCountHistoryVO> getOverdueCountHistoryAdd(OverdueStatisticQuery query);

    /**
     * 历史折线图-超时已发货
     * @param query 范围参数
     * @return 日期计数列表
     */
    List<OverdueCountHistoryVO> getOverdueCountHistoryShipped(OverdueStatisticQuery query);

    /**
     * 历史折线图-待跟进订单
     * @param query 范围参数
     * @return 日期计数列表
     */
    List<OverdueCountHistoryVO> getOverdueCountHistoryFollow(OverdueStatisticQuery query);

    /**
     * 超时订单看板支持数据导出
     * @param query 范围参数
     * @return list
     */
    List<OverduePokExcelVO> exportOverduePok(OverdueStatisticQuery query);

    /**
     * 超时天数在所有超时订单中的占比
     * @param query 范围参数
     * @return 超时天数占比
     */
    List<OverdueTimeScopeProportionVO> getOverdueTimeScopeProportion(OverdueStatisticQuery query);

    /**
     * 超时原因（类型）在所有超时订单中的占比
     * @param query 范围参数
     * @return 超时订单类型占比
     */
    List<OverdueTimeScopeProportionVO> getOverdueReasonProportion(OverdueStatisticQuery query);

    /**
     * 获取top商品列表
     * @param query 范围参数
     * @return top商品统计列表
     */
    List<TopItemRankingVO> getTopItemRankingVos(OverdueStatisticQuery query);

    /**
     * 到货及时率同比环比列表
     * @param query 范围参数
     * @return 到货及时率同比环比列表
     */
    List<TimelyDeliveryHistoryVO> getTimelyDeliveryHistory(TimelyDeliveryQuery query);
}
