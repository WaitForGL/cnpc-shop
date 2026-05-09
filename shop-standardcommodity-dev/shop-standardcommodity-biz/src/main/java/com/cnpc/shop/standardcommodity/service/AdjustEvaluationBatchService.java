package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustManagementGroupBatchPageQueryDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustEvaluationBatch;

import java.util.List;

/**
 * 调价-评审批次表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
public interface AdjustEvaluationBatchService extends IService<AdjustEvaluationBatch> {

    /**
     * 根据调价批次查询涉及的评审批次
     * @param adjustBatchCodes 调价批次
     * @return
     */
    List<AdjustEvaluationBatch> getListOnAdjustBatchs(List<String> adjustBatchCodes);

    /**
     * 管理小组分页列表
     * @param page
     * @param dto
     * @return
     */
    IPage<AdjustEvaluationBatch> getManagementGroupBatchPage(Page<AdjustEvaluationBatch> page, AdjustManagementGroupBatchPageQueryDTO dto, String userName);
}
