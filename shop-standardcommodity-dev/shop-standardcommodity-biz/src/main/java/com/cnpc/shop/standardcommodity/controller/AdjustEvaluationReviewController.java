package com.cnpc.shop.standardcommodity.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustEvaluationAuditDTO;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustManagementGroupBatchPageQueryDTO;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.CreateAdjustEvaluationDTO;
import com.cnpc.shop.standardcommodity.dto.evaluationreview.MemberReviewCompletedDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.query.adjustbatch.AdjustBatchQuery;
import com.cnpc.shop.standardcommodity.service.AdjustBatchService;
import com.cnpc.shop.standardcommodity.service.AdjustEvaluationBatchService;
import com.cnpc.shop.standardcommodity.service.AdjustEvaluationReviewService;
import com.cnpc.shop.standardcommodity.vo.AdjustBatchRelevancyEvaluationBatchVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.data.repository.query.Param;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zjw
 * @description 调价评审Controller
 * @date Created in 2025/02/18 16:16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustEvaluationReview")
@Api(value = "adjustEvaluationReview", tags = "调价评审")
public class AdjustEvaluationReviewController {

    private final AdjustEvaluationReviewService adjustEvaluationReviewService;

    private final AdjustBatchService adjustBatchService;

    private final AdjustEvaluationBatchService adjustEvaluationBatchService;

    /**
     * 组长单位调价分页列表
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "组长单位调价分页列表", notes = "组长单位调价分页列表")
    public R<IPage<AdjustBatchRelevancyEvaluationBatchVO>> page(Page<AdjustBatch> page, AdjustBatchQuery query) {
        Page<AdjustBatch> batchPage = adjustBatchService.getBatchPageOnEvaluationNum(page, query);
        List<AdjustBatch> records = batchPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            Page<AdjustBatchRelevancyEvaluationBatchVO> resultPage = new Page<>();
            BeanUtils.copyProperties(page, resultPage);
            return R.ok(resultPage);
        }

        // 查询评审批次，进行关联
        List<String> batchCodes = records.stream().map(AdjustBatch::getBatchCode).collect(Collectors.toList());
        List<AdjustEvaluationBatch> evaluationBatches = adjustEvaluationBatchService.getListOnAdjustBatchs(batchCodes);
        Map<String, List<AdjustEvaluationBatch>> evaluationBatchMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(evaluationBatches)) {
            for (AdjustEvaluationBatch evaluationBatch : evaluationBatches) {
                if (evaluationBatchMap.containsKey(evaluationBatch.getAdjustBatchCode())) {
                    evaluationBatchMap.get(evaluationBatch.getAdjustBatchCode()).add(evaluationBatch);
                } else {
                    evaluationBatchMap.put(evaluationBatch.getAdjustBatchCode(), new ArrayList<AdjustEvaluationBatch>(){{add(evaluationBatch);}});
                }
            }
        }
        return R.ok(batchPage.convert(n -> {
            AdjustBatchRelevancyEvaluationBatchVO vo = new AdjustBatchRelevancyEvaluationBatchVO();
            BeanUtils.copyProperties(n, vo);
            if (ObjectUtils.isNotEmpty(evaluationBatchMap) && evaluationBatchMap.containsKey(n.getBatchCode())){
                vo.setEvaluationsBatch(evaluationBatchMap.get(n.getBatchCode()));
            }
            return vo;
        }));
    }

    @ApiOperation(value = "管理小组分页查询", notes = "管理小组分页查询")
    @GetMapping("/getManagementGroupBatchPage" )
    public R<IPage<AdjustEvaluationBatch>> getManagementGroupBatchPage(Page<AdjustEvaluationBatch> page, AdjustManagementGroupBatchPageQueryDTO dto) {
        ShopUser user = SecurityUtils.getUser();
        return R.ok(adjustEvaluationBatchService.getManagementGroupBatchPage(page, dto, user.getUsername()));
    }

    @PostMapping("/createEvaluation")
    @ApiOperation(value = "创建调价评审", notes = "创建调价评审")
    @PreventDuplicateSubmit(prefix = "standardCommodity/adjustEvaluationReview/createEvaluation",
            deleteFlag = false, currentUserCheck = false, suffix = "#createAdjustEvaluationDTO.evaluationBatchCode.toLowerCase()")
    public R<Boolean> createEvaluation(@RequestBody @Validated @Param("createAdjustEvaluationDTO") CreateAdjustEvaluationDTO createAdjustEvaluationDTO) {
        return R.ok(adjustEvaluationReviewService.createEvaluation(createAdjustEvaluationDTO));
    }

    @ApiOperation(value = "开始评审", notes = "开始评审")
    @PostMapping("/startReview")
    public R<Boolean> startReview(@RequestParam String batchCode) {
        return R.ok(adjustEvaluationReviewService.startReview(batchCode));
    }

    @PostMapping("/productAudit")
    @ApiOperation(value = "商品审核", notes = "商品审核")
    public R<Boolean> productAudit(@RequestBody @Validated AdjustEvaluationAuditDTO adjustEvaluationAuditDTO) {
        if (null == adjustEvaluationAuditDTO.getAuditRemark()) {
            adjustEvaluationAuditDTO.setAuditRemark(CharSequenceUtil.EMPTY);
        }
        if(CharSequenceUtil.isBlank(adjustEvaluationAuditDTO.getEvaluationDelistingRemark())){
            adjustEvaluationAuditDTO.setEvaluationDelistingRemark(CharSequenceUtil.EMPTY);
        }
        return R.ok(adjustEvaluationReviewService.productAudit(adjustEvaluationAuditDTO));
    }

    @ApiOperation(value = "物装部审核设置上下架", notes = "物装部审核设置上下架")
    @PostMapping("/equipmentReview")
    public R<Boolean> equipmentReview(@RequestBody @Validated AdjustEvaluationAuditDTO adjustEvaluationAuditDTO){
        if (null == adjustEvaluationAuditDTO.getAuditRemark()) {
            adjustEvaluationAuditDTO.setAuditRemark("");
        }
        return R.ok(adjustEvaluationReviewService.equipmentReview(adjustEvaluationAuditDTO));
    }

    @PostMapping("/confirmFinish")
    @ApiOperation(value = "确认会审完成", notes = "确认会审完成")
    public R<Boolean> confirmFinish(@RequestBody AdjustEvaluationAuditDTO adjustEvaluationAuditDTO) {
        if (!StringUtils.hasText(adjustEvaluationAuditDTO.getEvaluationBatchCode())) {
            return R.failed("请选择评审！");
        }
        return R.ok(adjustEvaluationReviewService.confirmFinish(adjustEvaluationAuditDTO.getEvaluationBatchCode()));
    }

    @PostMapping("/batchSubmit")
    @ApiOperation(value = "评审批次提交至总部", notes = "评审批次提交至总部")
    public R<Boolean> batchSubmit(@RequestParam String batchCode) {
        if (!StringUtils.hasText(batchCode)) {
            return R.failed("请选择需要提交至总部的评审批次！");
        }
        return R.ok(adjustEvaluationReviewService.batchSubmit(batchCode));
    }

    @GetMapping("/queryMemberByCode")
    @ApiOperation(value = "根据批次code查询评审批次成员", notes = "根据批次code查询评审批次成员")
    public R<List<AdjustEvaluationBatchMember>> queryMemberByCode(@RequestParam("code") String code) {
        return R.ok(adjustEvaluationReviewService.queryMemberByCode(code));
    }

    @ApiOperation(value = "根据评审批次导出评审成员", notes = "根据评审批次导出评审成员")
    @PostMapping("/exportMemberByCode")
    public void exportMemberByCode(@RequestBody OperationBatch operationBatch, HttpServletRequest req, HttpServletResponse resp) {
        if (!StringUtils.hasText(operationBatch.getBatchCode())) {
            throw new ValidateCodeException("批次编号不能为空！");
        }
        adjustEvaluationReviewService.exportMemberByCode(operationBatch.getBatchCode(), req, resp);
    }

    @ApiOperation(value = "管理小组成员评审完成", notes = "管理小组成员评审完成")
    @PostMapping("/memberReviewCompleted")
    public R<Boolean> memberReviewCompleted(@RequestBody @Validated MemberReviewCompletedDTO memberReviewCompletedDTO) {
        return R.ok(adjustEvaluationReviewService.memberReviewCompleted(memberReviewCompletedDTO));
    }

//    @ApiOperation(value = "添加商品到批次(不使用)", notes = "添加商品到批次(不使用)")
//    @PostMapping("/addProductToBatch")
//    public R<Boolean> addProductToBatch(@RequestBody @Validated AddProductToBatchDTO addProductToBatchDTO) {
//        return R.ok(adjustEvaluationReviewService.addProductToBatch(addProductToBatchDTO));
//    }
}
