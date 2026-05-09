package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustEvaluationAuditDTO;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustManagemenGoodsDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustEvaluationReviewRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 调价-评审意见表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Mapper
public interface AdjustEvaluationReviewRecordMapper extends ShopBaseMapper<AdjustEvaluationReviewRecord> {

    List<AdjustManagemenGoodsDTO> queryManagemenGoods(@Param("evaluationBatchCode") String evaluationBatchCode, @Param("evaluationState") String evaluationState, @Param("userName") String userName);
}
