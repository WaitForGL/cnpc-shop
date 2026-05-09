package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestMerge;
import com.cnpc.shop.standardcommodity.service.NeedsRequestMergeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:35
 */
@RestController
@AllArgsConstructor
@RequestMapping("/needsrequestmerge" )
@Api(value = "needsrequestmerge", tags = "管理")
public class NeedsRequestMergeController {

    private final  NeedsRequestMergeService needsRequestMergeService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param needsRequestMerge 
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<Page<NeedsRequestMerge>> getNeedsRequestMergePage(Page<NeedsRequestMerge> page, NeedsRequestMerge needsRequestMerge) {
        return R.ok(needsRequestMergeService.page(page, Wrappers.query(needsRequestMerge)));
    }


    /**
     * 通过id查询
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    public R<NeedsRequestMerge> getById(@PathVariable("id" ) Long id) {
        return R.ok(needsRequestMergeService.getById(id));
    }

    /**
     * 新增
     * @param needsRequestMerge 
     * @return R
     */
    @ApiOperation(value = "新增", notes = "新增")
    @SysLog("新增" )
    @PostMapping
    public R<Object> save(@RequestBody NeedsRequestMerge needsRequestMerge) {
        return R.ok(needsRequestMergeService.save(needsRequestMerge));
    }

    /**
     * 修改
     * @param needsRequestMerge 
     * @return R
     */
    @ApiOperation(value = "修改", notes = "修改")
    @SysLog("修改" )
    @PutMapping
    public R<Object> updateById(@RequestBody NeedsRequestMerge needsRequestMerge) {
        return R.ok(needsRequestMergeService.updateById(needsRequestMerge));
    }

    /**
     * 通过id删除
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除", notes = "通过id删除")
    @SysLog("通过id删除" )
    @DeleteMapping("/{id}" )
    public R<Object> removeById(@PathVariable Long id) {
        return R.ok(needsRequestMergeService.removeById(id));
    }

}
