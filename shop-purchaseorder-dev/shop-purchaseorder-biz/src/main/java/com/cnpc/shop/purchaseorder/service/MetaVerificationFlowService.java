package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MetaVerificationFlow;

import java.util.List;

/**
 * 订单核销流水表
 *
 * @author yangmingquan
 * @date 2025-06-20 10:04:06
 */
public interface MetaVerificationFlowService extends IService<MetaVerificationFlow> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpVerificationFlowIds);

    void saveOrUpdateBatchBySourceIds(List<MetaVerificationFlow> verificationFlowList);
}
