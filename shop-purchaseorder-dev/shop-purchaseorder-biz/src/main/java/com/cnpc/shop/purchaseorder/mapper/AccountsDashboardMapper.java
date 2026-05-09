package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.purchaseorder.query.AccountsStatisticQuery;
import com.cnpc.shop.purchaseorder.vo.accounts.AccountsHistoryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/8/6 16:47
 * @description: 账款统计mapper
 */
@Mapper
public interface AccountsDashboardMapper {


    /**
     * 结算金额历史趋势
     * @param query 自定义条件
     * @return list
     */
    List<AccountsHistoryVO> getSettlementAccountsHistory(@Param("query") AccountsStatisticQuery query);

    /**
     * 回款金额历史趋势
     * @param query 自定义条件
     * @return list
     */
    List<AccountsHistoryVO> getRetrieveAccountsHistory(@Param("query") AccountsStatisticQuery query);

    /**
     * 对账应收金额历史趋势
     * @param query 自定义条件
     * @return list
     */
    List<AccountsHistoryVO> getReceivableTrendAccountsHistory(@Param("query") AccountsStatisticQuery query);

}
