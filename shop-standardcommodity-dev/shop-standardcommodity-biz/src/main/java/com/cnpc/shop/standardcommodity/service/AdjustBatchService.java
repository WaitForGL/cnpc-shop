package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.dto.adjustbatch.AddAdjustBatchDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustBatch;
import com.cnpc.shop.standardcommodity.entity.OperationPublishBatch;
import com.cnpc.shop.standardcommodity.query.adjustbatch.AdjustBatchQuery;
import com.cnpc.shop.standardcommodity.query.operationbatchpublish.OperationBatchPublishQuery;

/**
 * 调价-调价批次表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
public interface AdjustBatchService extends IService<AdjustBatch> {

    Page<AdjustBatch> getBatchPage(Page<AdjustBatch> page, AdjustBatchQuery query);

    /**
     * 组长单位使用调价批次分页列表，只查询流程经过了组长单位审核通过的
     *
     * @param page
     * @param query
     * @return
     */
    Page<AdjustBatch> getBatchPageOnEvaluationNum(Page<AdjustBatch> page, AdjustBatchQuery query);

    /**
     * 物装部使用调价批次分页列表，只查询流程经过了武装部待审核的
     *
     * @param page
     * @param query
     * @return
     */
    Page<AdjustBatch> getBatchPageOnEvaluationNumByEquipment(Page<AdjustBatch> page, AdjustBatchQuery query);

    Boolean addBatch(AddAdjustBatchDTO dto);

    IPage<OperationPublishBatch> publishPage(Page<OperationPublishBatch> page, OperationBatchPublishQuery query);

//    Boolean confirmBatch(Long id);

    Page<AdjustBatch> canAddAdjustBatchPage(Page<AdjustBatch> page, AdjustBatchQuery query);

    Boolean confirmPublishBatch(Long publishBatchId);
}
