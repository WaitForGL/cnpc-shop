package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationAuditLog;

import java.util.List;

/**
 * 对账审批记录表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
public interface SeReconciliationAuditLogService extends IService<SeReconciliationAuditLog> {

    /**
     * 根据审核状态查询审核数量
     * @param orderIds 商品行项目id
     * @param auditStatus 审核状态
     * @return
     */
    List<SeReconciliationAuditLog> queryCancelAuditQuantity(List<Long> orderIds, String auditStatus);
}
