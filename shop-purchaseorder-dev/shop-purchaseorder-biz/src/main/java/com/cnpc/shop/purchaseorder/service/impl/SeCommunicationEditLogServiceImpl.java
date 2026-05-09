package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.SeCommunicationEditLog;
import com.cnpc.shop.purchaseorder.mapper.SeCommunicationEditLogMapper;
import com.cnpc.shop.purchaseorder.service.SeCommunicationEditLogService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 订单对账状态（争议订单、人工取消订单）修改记录
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Service
public class SeCommunicationEditLogServiceImpl extends ServiceImpl<SeCommunicationEditLogMapper, SeCommunicationEditLog> implements SeCommunicationEditLogService {

    @Override
    public void physicalDelByBatchCode(String reconciliationBatchCode) {
        baseMapper.physicalDelByBatchCode(reconciliationBatchCode);
    }

    @Override
    public List<SeCommunicationEditLog> queryDisputedReviewsNumberByOrderIds(List<Long> orderIdList) {
        return baseMapper.queryDisputedReviewsNumberByOrderIds(orderIdList);
    }
}
