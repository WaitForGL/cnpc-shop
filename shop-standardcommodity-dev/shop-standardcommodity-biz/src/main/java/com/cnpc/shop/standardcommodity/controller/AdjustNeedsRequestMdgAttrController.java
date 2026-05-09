package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequestMdgAttr;
import com.cnpc.shop.standardcommodity.service.AdjustNeedsRequestMdgAttrService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 采购申请关联mdg特性表
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustneedsrequestmdgattr" )
@Api(value = "adjustneedsrequestmdgattr", tags = "采购申请关联mdg特性表管理")
public class AdjustNeedsRequestMdgAttrController {

    private final AdjustNeedsRequestMdgAttrService adjustNeedsRequestMdgAttrService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param adjustNeedsRequestMdgAttr 采购申请关联mdg特性表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequestmdgattr_view')" )
    public R getAdjustNeedsRequestMdgAttrPage(Page page, AdjustNeedsRequestMdgAttr adjustNeedsRequestMdgAttr) {
        return R.ok(adjustNeedsRequestMdgAttrService.page(page, Wrappers.query(adjustNeedsRequestMdgAttr)));
    }


    /**
     * 通过id查询采购申请关联mdg特性表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequestmdgattr_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(adjustNeedsRequestMdgAttrService.getById(id));
    }

    /**
     * 新增采购申请关联mdg特性表
     * @param adjustNeedsRequestMdgAttr 采购申请关联mdg特性表
     * @return R
     */
    @ApiOperation(value = "新增采购申请关联mdg特性表", notes = "新增采购申请关联mdg特性表")
    @SysLog("新增采购申请关联mdg特性表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequestmdgattr_add')" )
    public R save(@RequestBody AdjustNeedsRequestMdgAttr adjustNeedsRequestMdgAttr) {
        return R.ok(adjustNeedsRequestMdgAttrService.save(adjustNeedsRequestMdgAttr));
    }

    /**
     * 修改采购申请关联mdg特性表
     * @param adjustNeedsRequestMdgAttr 采购申请关联mdg特性表
     * @return R
     */
    @ApiOperation(value = "修改采购申请关联mdg特性表", notes = "修改采购申请关联mdg特性表")
    @SysLog("修改采购申请关联mdg特性表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequestmdgattr_edit')" )
    public R updateById(@RequestBody AdjustNeedsRequestMdgAttr adjustNeedsRequestMdgAttr) {
        return R.ok(adjustNeedsRequestMdgAttrService.updateById(adjustNeedsRequestMdgAttr));
    }

    /**
     * 通过id删除采购申请关联mdg特性表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除采购申请关联mdg特性表", notes = "通过id删除采购申请关联mdg特性表")
    @SysLog("通过id删除采购申请关联mdg特性表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustneedsrequestmdgattr_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(adjustNeedsRequestMdgAttrService.removeById(id));
    }

}
