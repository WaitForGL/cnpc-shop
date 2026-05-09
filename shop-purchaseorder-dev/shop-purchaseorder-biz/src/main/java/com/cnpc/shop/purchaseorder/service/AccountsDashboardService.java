package com.cnpc.shop.purchaseorder.service;

import com.cnpc.shop.purchaseorder.query.AccountsStatisticQuery;
import com.cnpc.shop.purchaseorder.vo.accounts.AccountsCountVO;
import com.cnpc.shop.purchaseorder.vo.accounts.AccountsHistoryVO;
import com.cnpc.shop.purchaseorder.vo.accounts.AccountsSumVO;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/8/6 9:38
 * @description: 账款看板
 */
public interface AccountsDashboardService {

    /**
     * 账款单统计
     * @param query 查询统计
     * @return 账款统计vo
     */
    AccountsCountVO getAccountsCount(AccountsStatisticQuery query);

    /**
     * 账款金额统计
     * @param query 查询统计
     * @return 账款统计vo
     */
    AccountsSumVO getAccountsSum(AccountsStatisticQuery query);

    /**
     * 对账应收金额趋势
     * @param query 查询统计
     * @return list
     */
    List<AccountsHistoryVO> receivableTrend(AccountsStatisticQuery query);

    /**
     * 结算单金额趋势
     * @param query 查询统计
     * @return list
     */
    List<AccountsHistoryVO> settlementTrend(AccountsStatisticQuery query);

    /**
     * 回款单金额趋势
     * @param query 查询统计
     * @return list
     */
    List<AccountsHistoryVO> retrieveTrend(AccountsStatisticQuery query);
}
