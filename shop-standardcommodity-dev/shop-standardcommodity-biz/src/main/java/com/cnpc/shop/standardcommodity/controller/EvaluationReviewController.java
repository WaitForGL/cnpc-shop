package com.cnpc.shop.standardcommodity.controller;

import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.standardcommodity.dto.evaluationreview.*;
import com.cnpc.shop.standardcommodity.entity.EvaluationBatchMember;
import com.cnpc.shop.standardcommodity.entity.OperationBatch;
import com.cnpc.shop.standardcommodity.service.EvaluationReviewService;
import com.cnpc.shop.standardcommodity.vo.needsrequest.BusinessDataVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.data.repository.query.Param;
/**
 * @author zjw
 * @description 评审会审Controller
 * @date Created in 2025/02/18 16:16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/evaluationReview")
@Api(value = "evaluationReview", tags = "评审会审")
public class EvaluationReviewController {

    private final EvaluationReviewService evaluationReviewService;

    @PostMapping("/createEvaluation")
    @ApiOperation(value = "组长单位创建评审", notes = "组长单位创建评审")
    @PreventDuplicateSubmit(prefix = "standardCommodity/evaluationReview/createEvaluation",
            deleteFlag = false, currentUserCheck = false, suffix = "#createEvaluationDTO.evaluationBatchCode.toLowerCase()")
    public R<Boolean> createEvaluation(@RequestBody @Validated @Param("createEvaluationDTO") CreateEvaluationDTO createEvaluationDTO) {
        return R.ok(evaluationReviewService.createEvaluation(createEvaluationDTO));
    }

    @PostMapping("/addEvaluationBatchMember")
    @ApiOperation(value = "编辑评审人员", notes = "编辑评审人员")
    @PreventDuplicateSubmit(prefix = "standardCommodity/evaluationReview/addEvaluationBatchMember")
    public R<Boolean> addEvaluationBatchMember(@RequestBody @Validated @Param("editEvaluationMemberDTO") EditEvaluationMemberDTO editEvaluationMemberDTO) {
        return R.ok(evaluationReviewService.addEvaluationBatchMember(editEvaluationMemberDTO));
    }

    @PostMapping("/rejectionBeforeReview")
    @ApiOperation(value = "评审前驳回", notes = "评审前驳回")
    @PreventDuplicateSubmit(prefix = "standardCommodity/evaluationReview/rejectionBeforeReview")
    public R<Boolean> rejectionBeforeReview(@RequestBody @Validated @Param("evaluationAuditDTO") EvaluationAuditDTO evaluationAuditDTO){
        if (!StringUtils.hasText(evaluationAuditDTO.getAuditRemark())){
            evaluationAuditDTO.setAuditRemark("");
        }
        return R.ok(evaluationReviewService.rejectionBeforeReview(evaluationAuditDTO));
    }

    @PostMapping("/productAudit")
    @ApiOperation(value = "商品审核", notes = "商品审核")
    public R<Boolean> productAudit(@RequestBody @Validated EvaluationAuditDTO evaluationAuditDTO){
        if (null == evaluationAuditDTO.getAuditRemark()){
            evaluationAuditDTO.setAuditRemark("");
        }
        return R.ok(evaluationReviewService.productAudit(evaluationAuditDTO));
    }

//    @PostMapping("/batchSubmit")
//    @ApiOperation(value = "评审批次提交至总部", notes = "评审批次提交至总部")
//    public R<Boolean> batchSubmit(@RequestParam String batchCode){
//        if (!StringUtils.hasText(batchCode)) {
//            return R.failed("请选择需要提交至总部的评审批次！");
//        }
//        return R.ok(evaluationReviewService.batchSubmit(batchCode));
//    }

    @PostMapping("/reviewCompleted")
    @ApiOperation(value = "评审批次会审完成", notes = "评审批次会审完成")
    public R<Boolean> reviewCompleted(@RequestParam("batchCode") String batchCode){
        return R.ok(evaluationReviewService.reviewCompleted(batchCode));
    }

    @GetMapping("/queryMemberByCode")
    @ApiOperation(value = "根据批次code查询评审批次成员", notes = "根据批次code查询评审批次成员")
    public R<List<EvaluationBatchMember>> queryMemberByCode(@RequestParam("code") String code){
        return R.ok(evaluationReviewService.queryMemberByCode(code));
    }

    @ApiOperation(value = "根据评审批次导出评审成员", notes = "根据评审批次导出评审成员")
    @PostMapping("/exportMemberByCode")
    public void exportMemberByCode(@RequestBody OperationBatch operationBatch, HttpServletRequest req, HttpServletResponse resp) {
        if (!StringUtils.hasText(operationBatch.getBatchCode())) {
            throw new ValidateCodeException("批次编号不能为空！");
        }
        evaluationReviewService.exportMemberByCode(operationBatch.getBatchCode(), req, resp);
    }

    @ApiOperation(value = "管理小组成员评审完成", notes = "管理小组成员评审完成")
    @PostMapping("/memberReviewCompleted")
    public R<Boolean> memberReviewCompleted(@RequestBody @Validated MemberReviewCompletedDTO memberReviewCompletedDTO) {
        return R.ok(evaluationReviewService.memberReviewCompleted(memberReviewCompletedDTO));
    }

//    @ApiOperation(value = "添加商品到批次(不使用)", notes = "添加商品到批次(不使用)")
//    @PostMapping("/addProductToBatch")
//    public R<Boolean> addProductToBatch(@RequestBody @Validated AddProductToBatchDTO addProductToBatchDTO) {
//        return R.ok(evaluationReviewService.addProductToBatch(addProductToBatchDTO));
//    }

    @ApiOperation(value = "查询驳回的评审商品", notes = "查询已驳回的评审商品")
    @GetMapping("/queryRejectedGoods")
    public R<List<BusinessDataVO>> queryRejectedGoods(@RequestParam("batchCode") String batchCode) {
        return R.ok(evaluationReviewService.queryRejectedGoods(batchCode));
    }

    @ApiOperation(value = "开始评审", notes = "开始评审")
    @PostMapping("/startReview")
    public R<Boolean> startReview(@RequestParam String batchCode) {
        return R.ok(evaluationReviewService.startReview(batchCode));
    }


}
