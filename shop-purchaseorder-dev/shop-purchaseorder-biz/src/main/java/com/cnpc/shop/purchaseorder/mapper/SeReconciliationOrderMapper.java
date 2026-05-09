package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationOrder;
import com.cnpc.shop.purchaseorder.entity.SeYmzAftermarket;
import com.cnpc.shop.purchaseorder.vo.statistic.BatchPageStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 对账批次订单表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Mapper
public interface SeReconciliationOrderMapper extends ShopBaseMapper<SeReconciliationOrder> {

    void physicalDeletionByIds(@Param("ids") List<Long> reconciliationOrderIds);

    void physicalDelByBatchCode(@Param("batchCode") String reconciliationBatchCode);

    List<BatchPageStatisticsVO> batchStatistics(@Param("batchCodes") List<String> batchCodes);

    IPage<SeReconciliationOrder> queryOrderPageOnYmzAfterMatchQuery(Page<SeYmzAftermarket> page, @Param("batchCode") String batchCode);
}
