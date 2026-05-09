package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.EvaluationReviewRecord;
import com.cnpc.shop.standardcommodity.service.EvaluationReviewRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 评审意见记录表
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:34
 */
@RestController
@AllArgsConstructor
@RequestMapping("/evaluationreviewrecord")
@Api(value = "evaluationreviewrecord", tags = "评审意见记录表管理")
public class EvaluationReviewRecordController {

    private final EvaluationReviewRecordService evaluationReviewRecordService;

    /**
     * 分页查询
     *
     * @param page                   分页对象
     * @param evaluationReviewRecord 评审意见记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<Page<EvaluationReviewRecord>> getEvaluationReviewRecordPage(Page<EvaluationReviewRecord> page, EvaluationReviewRecord evaluationReviewRecord) {
        return R.ok(evaluationReviewRecordService.page(page, Wrappers.query(evaluationReviewRecord)));
    }

    /**
     * 通过id查询评审意见记录表
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}")
    public R<EvaluationReviewRecord> getById(@PathVariable("id") Long id) {
        return R.ok(evaluationReviewRecordService.getById(id));
    }

    /**
     * 新增评审意见记录表
     *
     * @param evaluationReviewRecord 评审意见记录表
     * @return R
     */
    @ApiOperation(value = "新增评审意见记录表", notes = "新增评审意见记录表")
    @SysLog("新增评审意见记录表")
    @PostMapping
    public R<Object> save(@RequestBody EvaluationReviewRecord evaluationReviewRecord) {
        return R.ok(evaluationReviewRecordService.save(evaluationReviewRecord));
    }

    /**
     * 修改评审意见记录表
     *
     * @param evaluationReviewRecord 评审意见记录表
     * @return R
     */
    @ApiOperation(value = "修改评审意见记录表", notes = "修改评审意见记录表")
    @SysLog("修改评审意见记录表")
    @PutMapping
    public R<Object> updateById(@RequestBody EvaluationReviewRecord evaluationReviewRecord) {
        return R.ok(evaluationReviewRecordService.updateById(evaluationReviewRecord));
    }

    /**
     * 通过id删除评审意见记录表
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除评审意见记录表", notes = "通过id删除评审意见记录表")
    @SysLog("通过id删除评审意见记录表")
    @DeleteMapping("/{id}")
    public R<Object> removeById(@PathVariable Long id) {
        return R.ok(evaluationReviewRecordService.removeById(id));
    }

}
