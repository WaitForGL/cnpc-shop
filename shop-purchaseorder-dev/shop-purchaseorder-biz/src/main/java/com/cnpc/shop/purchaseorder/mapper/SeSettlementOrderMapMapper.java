package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationOrder;
import com.cnpc.shop.purchaseorder.entity.SeSettlementOrderMap;
import com.cnpc.shop.purchaseorder.query.settlement.SettlementOrderQuery;
import com.cnpc.shop.purchaseorder.vo.SettlementOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 结算单关联订单行项目
 *
 * @author yangmingquan
 * @date 2025-08-11 16:53:42
 */
@Mapper
public interface SeSettlementOrderMapMapper extends ShopBaseMapper<SeSettlementOrderMap> {


    Page<SettlementOrderVO> getSettlementOrderPage(Page<SeReconciliationOrder> page, @Param("query") SettlementOrderQuery query);

//    Page<SeReconciliationOrder> getCanSettlementOrderPage(Page<SeReconciliationOrder> page, @Param("query") CanSettlementOrderQuery query);

//    List<UsedBatchOrderVO> countUsedBatchOrder(@Param("batchCodes") List<String> batchCodes);


    /**
     * 查询对账批次已结算订单的数量
     * @param reconciliationBatchId
     * @return
     */
    List<SeSettlementOrderMap> selectOrderSettleCount(@Param("reconciliationBatchId") Long reconciliationBatchId);

    BigDecimal selectSettleTotalPrice(@Param("reconciliationBatchId") Long reconciliationBatchId,
                                      @Param("settlementId") Long settlementId);
}
