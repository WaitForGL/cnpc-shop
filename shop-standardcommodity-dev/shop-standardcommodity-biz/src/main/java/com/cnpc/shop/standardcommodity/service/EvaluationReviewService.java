package com.cnpc.shop.standardcommodity.service;

import com.cnpc.shop.standardcommodity.dto.evaluationreview.*;
import com.cnpc.shop.standardcommodity.entity.EvaluationBatchMember;
import com.cnpc.shop.standardcommodity.vo.EquipmentApprovedVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.BusinessDataVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 评审Service
 *
 * @author zjw
 * @date 2025-02-19 08:45:34
 */
public interface EvaluationReviewService {
    /**
     * 创建评审
     * @param createEvaluationDTO
     * @return
     */
    Boolean createEvaluation(CreateEvaluationDTO createEvaluationDTO);

    /**
     * 评审前驳回
     * @param evaluationAuditDTO
     * @return
     */
    Boolean rejectionBeforeReview(EvaluationAuditDTO evaluationAuditDTO);

    /**
     * 物装部导入批量驳回
     * @param equipmentApprovedVOList 驳回对象
     * @return 成功标识
     */
    Boolean rejectionEquipment(List<EquipmentApprovedVO> equipmentApprovedVOList);

    /**
     * 商品审核
     * @param evaluationAuditDTO
     * @return
     */
    Boolean productAudit(EvaluationAuditDTO evaluationAuditDTO);

//    /**
//     * 评审批次批量提交至总部
//     * @param batchCode
//     * @return
//     */
//    Boolean batchSubmit(String batchCode);

    /**
     * 查询批次下的成员
     * @param code
     * @return
     */
    List<EvaluationBatchMember> queryMemberByCode(String code);

    void exportMemberByCode(String batchCode, HttpServletRequest req, HttpServletResponse resp);

    /**
     * 管理小组成员评审完成
     * @param memberReviewCompletedDTO
     * @return
     */
    Boolean memberReviewCompleted(MemberReviewCompletedDTO memberReviewCompletedDTO);

    /**
     * 开始评审
     * @param batchCode
     * @return
     */
    Boolean startReview(String batchCode);

    /**
     * 添加商品到评审批次中
     * @param addProductToBatchDTO
     * @return
     */
    @Deprecated
    Boolean addProductToBatch(AddProductToBatchDTO addProductToBatchDTO);

    /**
     * 编辑评审人员
     * @param editEvaluationMemberDTO
     * @return
     */
    Boolean addEvaluationBatchMember(EditEvaluationMemberDTO editEvaluationMemberDTO);

    /**
     * 查询驳回的评审商品
     * @param batchCode 评审批次
     * @return
     */
    List<BusinessDataVO> queryRejectedGoods(String batchCode);

    Boolean reviewCompleted(String batchCode);
}
