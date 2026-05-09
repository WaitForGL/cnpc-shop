package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.SeCommunicationEditLog;

import java.util.List;

/**
 * 订单对账状态（争议订单、人工取消订单）修改记录
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
public interface SeCommunicationEditLogService extends IService<SeCommunicationEditLog> {

    void physicalDelByBatchCode(String reconciliationBatchCode);

    /**
     * 查询争议审核数量
     * @param orderIdList 订单ids
     * @return 订单商品争议审核数量
     */
    List<SeCommunicationEditLog> queryDisputedReviewsNumberByOrderIds(List<Long> orderIdList);
}
