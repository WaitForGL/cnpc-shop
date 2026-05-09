package com.cnpc.shop.standardcommodity.controller;

import com.cnpc.shop.common.core.util.R;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequestAlphaCodeRecord;
import com.cnpc.shop.standardcommodity.service.AdjustNeedsRequestAlphaCodeRecordService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * rpa系统A码查询记录表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustneedsrequestalphacoderecord" )
@Api(value = "adjustneedsrequestalphacoderecord", tags = "rpa系统A码查询记录表管理")
public class AdjustNeedsRequestAlphaCodeRecordController {

    private final AdjustNeedsRequestAlphaCodeRecordService adjustNeedsRequestAlphaCodeRecordService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param adjustNeedsRequestAlphaCodeRecord rpa系统A码查询记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequestalphacoderecord_view')" )
    public R getAdjustNeedsRequestAlphaCodeRecordPage(Page page, AdjustNeedsRequestAlphaCodeRecord adjustNeedsRequestAlphaCodeRecord) {
        return R.ok(adjustNeedsRequestAlphaCodeRecordService.page(page, Wrappers.query(adjustNeedsRequestAlphaCodeRecord)));
    }


    /**
     * 通过id查询rpa系统A码查询记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequestalphacoderecord_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(adjustNeedsRequestAlphaCodeRecordService.getById(id));
    }

    /**
     * 新增rpa系统A码查询记录表
     * @param adjustNeedsRequestAlphaCodeRecord rpa系统A码查询记录表
     * @return R
     */
    @ApiOperation(value = "新增rpa系统A码查询记录表", notes = "新增rpa系统A码查询记录表")
    @SysLog("新增rpa系统A码查询记录表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequestalphacoderecord_add')" )
    public R save(@RequestBody AdjustNeedsRequestAlphaCodeRecord adjustNeedsRequestAlphaCodeRecord) {
        return R.ok(adjustNeedsRequestAlphaCodeRecordService.save(adjustNeedsRequestAlphaCodeRecord));
    }

    /**
     * 修改rpa系统A码查询记录表
     * @param adjustNeedsRequestAlphaCodeRecord rpa系统A码查询记录表
     * @return R
     */
    @ApiOperation(value = "修改rpa系统A码查询记录表", notes = "修改rpa系统A码查询记录表")
    @SysLog("修改rpa系统A码查询记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequestalphacoderecord_edit')" )
    public R updateById(@RequestBody AdjustNeedsRequestAlphaCodeRecord adjustNeedsRequestAlphaCodeRecord) {
        return R.ok(adjustNeedsRequestAlphaCodeRecordService.updateById(adjustNeedsRequestAlphaCodeRecord));
    }

    /**
     * 通过id删除rpa系统A码查询记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除rpa系统A码查询记录表", notes = "通过id删除rpa系统A码查询记录表")
    @SysLog("通过id删除rpa系统A码查询记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequestalphacoderecord_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(adjustNeedsRequestAlphaCodeRecordService.removeById(id));
    }

}
