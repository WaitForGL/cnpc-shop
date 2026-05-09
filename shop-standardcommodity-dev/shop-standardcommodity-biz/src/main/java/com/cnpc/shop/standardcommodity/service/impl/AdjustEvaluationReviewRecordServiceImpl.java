package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustEvaluationAuditDTO;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustManagemenGoodsDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustEvaluationReviewRecord;
import com.cnpc.shop.standardcommodity.mapper.AdjustEvaluationReviewRecordMapper;
import com.cnpc.shop.standardcommodity.service.AdjustEvaluationReviewRecordService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 调价-评审意见表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Service
public class AdjustEvaluationReviewRecordServiceImpl extends ServiceImpl<AdjustEvaluationReviewRecordMapper, AdjustEvaluationReviewRecord> implements AdjustEvaluationReviewRecordService {

    @Override
    public List<AdjustManagemenGoodsDTO> queryManagemenGoods(String evaluationBatchCode, String evaluationState, String userName) {
        return baseMapper.queryManagemenGoods(evaluationBatchCode, evaluationState, userName);
    }
}
