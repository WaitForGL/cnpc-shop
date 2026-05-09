package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.standardcommodity.dto.adjustbatch.AddAdjustBatchDTO;
import com.cnpc.shop.standardcommodity.dto.adjustbatch.ConfirmDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustBatch;
import com.cnpc.shop.standardcommodity.entity.OperationPublishBatch;
import com.cnpc.shop.standardcommodity.query.adjustbatch.AdjustBatchQuery;
import com.cnpc.shop.standardcommodity.query.operationbatchpublish.OperationBatchPublishQuery;
import com.cnpc.shop.standardcommodity.service.AdjustBatchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;


/**
 * 调价批次表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustBatch")
@Api(value = "adjustBatch", tags = "调价批次表")
public class AdjustBatchController {

    private final AdjustBatchService adjustBatchService;

    /**
     * 分页列表
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "分页列表", notes = "分页列表")
    public R<Page<AdjustBatch>> page(Page<AdjustBatch> page, AdjustBatchQuery query) {
        return R.ok(adjustBatchService.getBatchPage(page, query));
    }

    /**
     * 可发布分页列表
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/canAddAdjustBatchPage")
    @ApiOperation(value = "可发布分页列表", notes = "可发布分页列表")
    public R<Page<AdjustBatch>> canAddAdjustBatchPage(Page<AdjustBatch> page, AdjustBatchQuery query) {
        return R.ok(adjustBatchService.canAddAdjustBatchPage(page, query));
    }

    /**
     * 新增批次
     *
     * @param dto
     * @return
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增批次", notes = "新增批次")
    @PreventDuplicateSubmit(prefix = "standardCommodity/adjustBatch/add")
    public R<Boolean> add(@RequestBody @Validated AddAdjustBatchDTO dto) {
        return R.ok(adjustBatchService.addBatch( dto));
    }


    /**
     * 发布批次列表查询
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/publishPage")
    @ApiOperation(value = "发布批次列表查询", notes = "发布批次列表查询")
    public R<IPage<OperationPublishBatch>> publishPage(Page<OperationPublishBatch> page, OperationBatchPublishQuery query) {
        return R.ok(adjustBatchService.publishPage(page, query));
    }

    /**
     * 发布批次确认
     *
     * @param dto
     * @return
     */
    @PostMapping("/confirmBatch")
    @ApiOperation(value = "发布批次确认", notes = "发布批次确认")
    @PreventDuplicateSubmit(prefix = "standardCommodity/adjustBatch/confirmBatch",timeUnit = TimeUnit.MINUTES)
    public R<Boolean> confirmBatch(@RequestBody @Validated ConfirmDTO dto) {
        return R.ok(adjustBatchService.confirmPublishBatch(dto.getBatchId()));
    }


}
