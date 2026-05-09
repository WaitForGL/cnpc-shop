package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustEvaluationAuditDTO;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustManagemenGoodsDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustEvaluationReviewRecord;

import java.util.List;

/**
 * 调价-评审意见表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
public interface AdjustEvaluationReviewRecordService extends IService<AdjustEvaluationReviewRecord> {

    /**
     * 查询管理小组的评审商品
     * @param evaluationBatchCode
     * @param evaluationState
     * @return
     */
    List<AdjustManagemenGoodsDTO> queryManagemenGoods(String evaluationBatchCode, String evaluationState, String userName);
}
