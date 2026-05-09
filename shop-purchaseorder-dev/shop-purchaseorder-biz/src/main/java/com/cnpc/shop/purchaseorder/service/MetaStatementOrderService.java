package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MetaStatementOrder;

import java.util.List;

/**
 * 结算单订单关联表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
public interface MetaStatementOrderService extends IService<MetaStatementOrder> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpStatementIds);

    void saveOrUpdateBatchBySourceIds(List<MetaStatementOrder> statementOrderList);
}
