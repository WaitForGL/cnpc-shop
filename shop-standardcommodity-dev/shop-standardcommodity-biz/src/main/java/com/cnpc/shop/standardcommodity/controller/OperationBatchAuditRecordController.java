package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.operationbatch.SendBackBatchDTO;
import com.cnpc.shop.standardcommodity.entity.OperationBatchAuditRecord;
import com.cnpc.shop.standardcommodity.service.OperationBatchAuditRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 批次审批记录表
 *
 * @author yangmingquan
 * @date 2025-03-04 16:17:07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/operationbatchauditrecord" )
@Api(value = "operationbatchauditrecord", tags = "批次审批记录表管理")
public class OperationBatchAuditRecordController {

    private final  OperationBatchAuditRecordService operationBatchAuditRecordService;

    @ApiOperation(value = "集团工程与物装部批次驳回", notes = "集团工程与物装部批次驳回")
    @PostMapping("/sendBackBatch")
    public R<Boolean> sendBackBatch(@RequestBody SendBackBatchDTO sendBackBatchDto){
        return R.ok(operationBatchAuditRecordService.sendBackBatch(sendBackBatchDto));
    }

    @ApiOperation(value = "驳回记录列表", notes = "驳回记录列表")
    @GetMapping("/getBatchAuditRecordList")
    public R<List<OperationBatchAuditRecord>> getBatchAuditRecordList(@RequestParam("batchId")String batchId){
        return R.ok(operationBatchAuditRecordService.list(Wrappers.<OperationBatchAuditRecord>lambdaQuery()
                .eq(OperationBatchAuditRecord::getBatchId, batchId)
                .orderByDesc(OperationBatchAuditRecord::getCreatedTime)
        ));
    }
}
