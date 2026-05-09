package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.AdjustProcessAuditRecord;

import java.util.List;

/**
 * 流程审核记录表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
public interface AdjustProcessAuditRecordService extends IService<AdjustProcessAuditRecord> {

    AdjustProcessAuditRecord buildAuditRecord(Long businessId, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName);

    /**
     * 插入审核记录表集合
     *
     * @param businessIds    业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    void insertAuditRecordList(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName);
}
