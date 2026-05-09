package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeCommunicationEditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单对账状态（争议订单、人工取消订单）修改记录
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Mapper
public interface SeCommunicationEditLogMapper extends ShopBaseMapper<SeCommunicationEditLog> {

    void physicalDelByBatchCode(@Param("batchCode") String reconciliationBatchCode);

    List<SeCommunicationEditLog> queryDisputedReviewsNumberByOrderIds(@Param("orderIdList") List<Long> orderIdList);
}
