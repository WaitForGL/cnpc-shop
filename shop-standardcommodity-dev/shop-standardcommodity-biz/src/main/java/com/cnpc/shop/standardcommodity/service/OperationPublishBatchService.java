package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.dto.operationbatchpublish.ImportPublishProductAddCodeResult;
import com.cnpc.shop.standardcommodity.dto.operationbatchpublish.OperationBatchPublishAddDTO;
import com.cnpc.shop.standardcommodity.dto.operationbatchpublish.PublishProductDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustBatch;
import com.cnpc.shop.standardcommodity.entity.OperationBatch;
import com.cnpc.shop.standardcommodity.entity.OperationPublishBatch;
import com.cnpc.shop.standardcommodity.query.operationbatchpublish.OperationBatchPublishQuery;
import org.springframework.web.multipart.MultipartFile;

/**
 * 调价-发布批次
 *
 * @author yangmingquan
 * @date 2025-08-14 08:40:21
 */
public interface OperationPublishBatchService extends IService<OperationPublishBatch> {

    /**
     * 新增批次
     * @param dto
     * @return
     */
    Boolean addBatch(OperationBatchPublishAddDTO dto);

    /**
     * 分页列表
     * @param page
     * @param query
     * @return
     */
    IPage<OperationPublishBatch> getBatchPage(Page<OperationPublishBatch> page, OperationBatchPublishQuery query);

    /**
     * 查询可以选择的评审批次列表
     * @param page
     * @param query
     * @return
     */
    IPage<OperationBatch> canAddEvaluationPage(Page<OperationBatch> page, OperationBatchPublishQuery query);

    OperationPublishBatch getAddEvaluation(Page<OperationBatch> page, Long publishBatchId);

    IPage<OperationPublishBatch> publishPage(Page<OperationPublishBatch> page, OperationBatchPublishQuery query);
}
