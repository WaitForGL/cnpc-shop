package com.cnpc.shop.standardcommodity.service;

import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustEvaluationAuditDTO;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.CreateAdjustEvaluationDTO;
import com.cnpc.shop.standardcommodity.dto.evaluationreview.AddProductToBatchDTO;
import com.cnpc.shop.standardcommodity.dto.evaluationreview.EvaluationAuditDTO;
import com.cnpc.shop.standardcommodity.dto.evaluationreview.MemberReviewCompletedDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustEvaluationBatchMember;
import com.cnpc.shop.standardcommodity.entity.EvaluationBatchMember;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 调价评审Service
 *
 * @author zjw
 * @date 2025-02-19 08:45:34
 */
public interface AdjustEvaluationReviewService {
    /**
     * 创建调价评审
     * @param createAdjustEvaluationDTO
     * @return
     */
    Boolean createEvaluation(CreateAdjustEvaluationDTO createAdjustEvaluationDTO);

    /**
     * 开始评审
     * @param batchCode
     * @return
     */
    Boolean startReview(String batchCode);

    /**
     * 商品审核
     * @param adjustEvaluationAuditDTO
     * @return
     */
    Boolean productAudit(AdjustEvaluationAuditDTO adjustEvaluationAuditDTO);

    /**
     * 物装部审核设置上下架状态
     * @param adjustEvaluationAuditDTO
     * @return
     */
    Boolean equipmentReview(AdjustEvaluationAuditDTO adjustEvaluationAuditDTO);

    /**
     * 评审批次批量提交至总部
     * @param batchCode
     * @return
     */
    Boolean batchSubmit(String batchCode);

    /**
     * 查询批次下的成员
     * @param code
     * @return
     */
    List<AdjustEvaluationBatchMember> queryMemberByCode(String code);

    void exportMemberByCode(String batchCode, HttpServletRequest req, HttpServletResponse resp);

    /**
     * 管理小组成员评审完成
     * @param memberReviewCompletedDTO
     * @return
     */
    Boolean memberReviewCompleted(MemberReviewCompletedDTO memberReviewCompletedDTO);

//    /**
//     * 添加商品到评审批次中
//     * @param addProductToBatchDTO
//     * @return
//     */
//    @Deprecated
//    Boolean addProductToBatch(AddProductToBatchDTO addProductToBatchDTO);

    /**
     * 确认会审完成
     * @param evaluationBatchCode 评审code
     * @return
     */
    Boolean confirmFinish(String evaluationBatchCode);

}
