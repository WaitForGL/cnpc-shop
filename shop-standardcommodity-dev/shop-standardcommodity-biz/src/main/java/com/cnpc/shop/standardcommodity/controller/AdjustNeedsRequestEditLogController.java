package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequestEditLog;
import com.cnpc.shop.standardcommodity.service.AdjustNeedsRequestEditLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 需求填报员-需求填报表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustneedsrequesteditlog" )
@Api(value = "adjustneedsrequesteditlog", tags = "需求填报员-需求填报表管理")
public class AdjustNeedsRequestEditLogController {

    private final AdjustNeedsRequestEditLogService adjustNeedsRequestEditLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param adjustNeedsRequestEditLog 需求填报员-需求填报表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequesteditlog_view')" )
    public R getAdjustNeedsRequestEditLogPage(Page page, AdjustNeedsRequestEditLog adjustNeedsRequestEditLog) {
        return R.ok(adjustNeedsRequestEditLogService.page(page, Wrappers.query(adjustNeedsRequestEditLog)));
    }


    /**
     * 通过id查询需求填报员-需求填报表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequesteditlog_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(adjustNeedsRequestEditLogService.getById(id));
    }

    /**
     * 新增需求填报员-需求填报表
     * @param adjustNeedsRequestEditLog 需求填报员-需求填报表
     * @return R
     */
    @ApiOperation(value = "新增需求填报员-需求填报表", notes = "新增需求填报员-需求填报表")
    @SysLog("新增需求填报员-需求填报表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequesteditlog_add')" )
    public R save(@RequestBody AdjustNeedsRequestEditLog adjustNeedsRequestEditLog) {
        return R.ok(adjustNeedsRequestEditLogService.save(adjustNeedsRequestEditLog));
    }

    /**
     * 修改需求填报员-需求填报表
     * @param adjustNeedsRequestEditLog 需求填报员-需求填报表
     * @return R
     */
    @ApiOperation(value = "修改需求填报员-需求填报表", notes = "修改需求填报员-需求填报表")
    @SysLog("修改需求填报员-需求填报表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequesteditlog_edit')" )
    public R updateById(@RequestBody AdjustNeedsRequestEditLog adjustNeedsRequestEditLog) {
        return R.ok(adjustNeedsRequestEditLogService.updateById(adjustNeedsRequestEditLog));
    }

    /**
     * 通过id删除需求填报员-需求填报表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除需求填报员-需求填报表", notes = "通过id删除需求填报员-需求填报表")
    @SysLog("通过id删除需求填报员-需求填报表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequesteditlog_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(adjustNeedsRequestEditLogService.removeById(id));
    }

}
