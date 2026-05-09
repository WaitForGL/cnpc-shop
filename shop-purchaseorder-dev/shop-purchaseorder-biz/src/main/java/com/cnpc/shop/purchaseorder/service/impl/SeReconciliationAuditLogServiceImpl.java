package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationAuditLog;
import com.cnpc.shop.purchaseorder.mapper.SeReconciliationAuditLogMapper;
import com.cnpc.shop.purchaseorder.service.SeReconciliationAuditLogService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 对账审批记录表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Service
public class SeReconciliationAuditLogServiceImpl extends ServiceImpl<SeReconciliationAuditLogMapper, SeReconciliationAuditLog> implements SeReconciliationAuditLogService {

    @Override
    public List<SeReconciliationAuditLog> queryCancelAuditQuantity(List<Long> orderIds, String auditStatus) {
        return baseMapper.queryCancelAuditQuantity(orderIds, auditStatus);
    }
}
