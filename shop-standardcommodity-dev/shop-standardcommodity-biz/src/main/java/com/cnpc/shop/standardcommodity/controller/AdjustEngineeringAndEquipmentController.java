package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.entity.AdjustBatch;
import com.cnpc.shop.standardcommodity.entity.AdjustEvaluationBatch;
import com.cnpc.shop.standardcommodity.query.adjustbatch.AdjustBatchQuery;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.vo.AdjustBatchRelevancyEvaluationBatchVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 集团工程和物装管理部审批审核
 *
 * @author：wq
 * @date：2025/2/18/周二 17:22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustEngineeringAndEquipment")
@Api(value = "adjustEngineeringAndEquipment", tags = "集团工程和物装管理部审批审核")
public class AdjustEngineeringAndEquipmentController {

    private final AdjustNeedsRequestService adjustNeedsRequestService;

    private final AdjustBatchService adjustBatchService;

    private final AdjustEvaluationBatchService adjustEvaluationBatchService;

    /**
     * 集团工程和物装管理部调价分页列表
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "集团工程和物装管理部调价分页列表", notes = "集团工程和物装管理部调价分页列表")
    public R<IPage<AdjustBatchRelevancyEvaluationBatchVO>> page(Page<AdjustBatch> page, AdjustBatchQuery query) {
        Page<AdjustBatch> batchPage = adjustBatchService.getBatchPageOnEvaluationNumByEquipment(page, query);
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

    /**
     * 物装部对调价批次公示
     * @param adjustBatch
     */
    @ApiOperation(value = "物装部对调价批次公示", notes = "物装部对调价批次公示")
    @PostMapping("/equipmentPubliclyDisplayed")
    public R<Boolean> equipmentPubliclyDisplayed(@RequestBody AdjustBatch adjustBatch){
//        if (StringUtils.isBlank(adjustBatch.getBatchCode())){
//            return R.failed("请选择调价批次！");
//        }
//        if (StringUtils.isBlank(adjustBatch.getPublishBatchCode())){
//            return R.failed("请输入发布批次号！");
//        }
        return R.ok(adjustNeedsRequestService.equipmentPubliclyDisplayed(adjustBatch));
    }

//    /**
//     * 商品最终评审结果导出
//     *
//     * @param operationBatchDetailQuery
//     * @param req
//     * @param resp
//     * @throws IOException
//     */
//    @ApiOperation(value = "商品最终评审结果导出", notes = "商品最终评审结果导出")
//    @PostMapping("/export")
//    public void export(@RequestBody OperationBatchDetailQuery operationBatchDetailQuery, HttpServletRequest req, HttpServletResponse resp) throws IOException {
//        //构建内容
//        operationBatchService.export(operationBatchDetailQuery,req,resp);
//    }
}
