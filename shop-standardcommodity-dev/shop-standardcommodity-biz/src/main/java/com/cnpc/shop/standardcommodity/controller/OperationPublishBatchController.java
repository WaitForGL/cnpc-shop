package com.cnpc.shop.standardcommodity.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.dto.operationbatchpublish.*;
import com.cnpc.shop.standardcommodity.entity.AdjustBatch;
import com.cnpc.shop.standardcommodity.entity.OperationBatch;
import com.cnpc.shop.standardcommodity.entity.OperationPublishBatch;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.query.operationbatchpublish.OperationBatchPublishQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.service.OperationAuditService;
import com.cnpc.shop.standardcommodity.service.OperationBatchService;
import com.cnpc.shop.standardcommodity.service.OperationPublishBatchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 发布批次表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/operationPublishBatch")
@Api(value = "operationPublishBatch", tags = "发布批次表")
public class OperationPublishBatchController {

    private final OperationPublishBatchService operationPublishBatchService;

    private final NeedsRequestService needsRequestService;
    private final OperationBatchService operationBatchService;
    private final OperationAuditService operationAuditService;

    /**
     * 分页列表
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "分页列表", notes = "分页列表")
    public R<IPage<OperationPublishBatch>> page(Page<OperationPublishBatch> page, OperationBatchPublishQuery query) {
        return R.ok(operationPublishBatchService.getBatchPage(page, query));
    }

    /**
     * 已发布分页列表
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/publishPage")
    @ApiOperation(value = "已发布分页列表", notes = "已发布分页列表")
    public R<IPage<OperationPublishBatch>> publishPage(Page<OperationPublishBatch> page, OperationBatchPublishQuery query) {
        return R.ok(operationPublishBatchService.publishPage(page, query));
    }

    /**
     * 新增批次
     *
     * @param dto
     * @return
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增批次", notes = "新增批次")
    @PreventDuplicateSubmit(prefix = "standardCommodity/operationPublishBatch/add",timeout = 10)
    public R<Boolean> add(@RequestBody @Validated OperationBatchPublishAddDTO dto) {
        return R.ok(operationPublishBatchService.addBatch(dto));
    }

//    /**
//     * 发布批次
//     *
//     * @param dto
//     * @return
//     */
//    @PostMapping("/publish")
//    @ApiOperation(value = "发布批次", notes = "发布批次")
//    @PreventDuplicateSubmit(prefix = "standardCommodity/operationPublishBatch/publish")
//    public R<Boolean> publish(@RequestBody @Validated PublishProductDTO dto) {
//        return R.ok(operationPublishBatchService.publishBatch(dto));
//    }

    /**
     * 可发布评审分页列表
     *
     * @param page
     * @param query
     * @return
     */
    @GetMapping("/canAddEvaluationPage")
    @ApiOperation(value = "可发布评审分页列表", notes = "可发布评审分页列表")
    public R<IPage<OperationBatch>> canAddEvaluationPage(Page<OperationBatch> page, OperationBatchPublishQuery query) {
        return R.ok(operationPublishBatchService.canAddEvaluationPage(page, query));
    }

    /**
     * 查看详情
     *
     * @return
     */
    @GetMapping("/getById/{publishBatchId}")
    @ApiOperation(value = "查看详情", notes = "查看详情")
    public R<OperationPublishBatch> getById(@PathVariable("publishBatchId") Long publishBatchId) {
        return R.ok(operationPublishBatchService.getById(publishBatchId));
    }

    /**
     * 查看详情（带添加的评审列表）
     *
     * @param page
     * @param publishBatchId
     * @return
     */
    @GetMapping("/getAddEvaluation")
    @ApiOperation(value = "查看详情（带添加的评审列表）", notes = "查看详情（带添加的评审列表）")
    public R<OperationPublishBatch> getAddEvaluation(Page<OperationBatch> page, Long publishBatchId) {
        return R.ok(operationPublishBatchService.getAddEvaluation(page, publishBatchId));
    }

}
