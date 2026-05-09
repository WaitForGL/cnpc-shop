package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.dto.operationbatch.SendBackBatchDTO;
import com.cnpc.shop.standardcommodity.entity.OperationBatchAuditRecord;

/**
 * 批次审批记录表
 *
 * @author yangmingquan
 * @date 2025-03-04 16:17:07
 */
public interface OperationBatchAuditRecordService extends IService<OperationBatchAuditRecord> {


    /**
     * 集团工程与物装部批次驳回
     * @param sendBackBatchDto  dto
     * @return boolean
     */
    Boolean sendBackBatch(SendBackBatchDTO sendBackBatchDto);
}
