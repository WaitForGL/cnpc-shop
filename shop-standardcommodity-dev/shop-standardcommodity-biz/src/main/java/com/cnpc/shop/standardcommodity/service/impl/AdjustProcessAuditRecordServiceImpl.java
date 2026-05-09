package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.entity.AdjustProcessAuditRecord;
import com.cnpc.shop.standardcommodity.entity.ProcessAuditRecord;
import com.cnpc.shop.standardcommodity.mapper.AdjustProcessAuditRecordMapper;
import com.cnpc.shop.standardcommodity.service.AdjustProcessAuditRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 流程审核记录表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@Service
@RequiredArgsConstructor
public class AdjustProcessAuditRecordServiceImpl extends ServiceImpl<AdjustProcessAuditRecordMapper, AdjustProcessAuditRecord> implements AdjustProcessAuditRecordService {


    /**
     * 插入审核记录表
     *
     * @param businessId    业务id
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    @Override
    public AdjustProcessAuditRecord buildAuditRecord(Long businessId, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName) {
        AdjustProcessAuditRecord processAuditRecord = new AdjustProcessAuditRecord();
        processAuditRecord.setAuditStatus(status);
        processAuditRecord.setAuditUserRoleName(auditUserRoleName);
        processAuditRecord.setAuditStatusName(statusName);
        processAuditRecord.setAuditor(SecurityUtils.getUser().getUsername());
        processAuditRecord.setAuditorUserId(SecurityUtils.getUser().getId());
        processAuditRecord.setAuditorFullName(SecurityUtils.getUser().getFullname());
        processAuditRecord.setAuditTime(LocalDateTime.now());
        processAuditRecord.setAuditRemark(auditRemark);
        processAuditRecord.setBusinessTable(businessTable);
        processAuditRecord.setBusinessId(businessId);
        processAuditRecord.setRevision(0);
        processAuditRecord.setDelFlag(0);
        return processAuditRecord;
    }

    @Override
    public void insertAuditRecordList(List<Long> businessIds, String auditUserRoleName , String businessTable, String auditRemark, String status, String statusName) {
        List<AdjustProcessAuditRecord> processAuditRecords = buildAuditRecordList(businessIds,auditUserRoleName,businessTable,auditRemark,status,statusName);
        baseMapper.insertBatchSomeColumn(processAuditRecords);
    }

    /**
     * 插入审核记录表
     *
     * @param businessIds   业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    public List<AdjustProcessAuditRecord> buildAuditRecordList(List<Long> businessIds,String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName) {
        List<AdjustProcessAuditRecord> processAuditRecords = new ArrayList<>();
        for (Long businessId : businessIds) {
            processAuditRecords.add(buildAuditRecord(businessId,auditUserRoleName, businessTable, auditRemark, status, statusName));
        }
        return processAuditRecords;
    }
}
