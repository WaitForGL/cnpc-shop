package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.dto.pendingmdgrecord.NeedsRequestPendingMdgRecordAddDTO;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestPendingMdgRecord;
import com.cnpc.shop.standardcommodity.query.pendingmdgrecord.NeedsRequestPendingMdgRecordListQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestPendingMdgRecordService;
import com.cnpc.shop.standardcommodity.vo.pendingmdgrecord.NeedsRequestPendingMdgRecordListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;


/**
 * 商品mdg特性值待申请记录表
 *
 * @author yangmingquan
 * @date 2025-06-30 15:45:42
 */
@RestController
@AllArgsConstructor
@RequestMapping("/pendingMdgRecord" )
@Api(value = "pendingMdgRecord", tags = "商品mdg特性值待申请记录表管理")
public class NeedsRequestPendingMdgRecordController {

    private final  NeedsRequestPendingMdgRecordService needsRequestPendingMdgRecordService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param query 商品mdg特性值待申请记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<Page<NeedsRequestPendingMdgRecordListVO>> getPage(Page<NeedsRequestPendingMdgRecordListVO>page, NeedsRequestPendingMdgRecordListQuery query) {
        return R.ok(needsRequestPendingMdgRecordService.getPage(page, query));
    }


    /**
     * 通过id查询商品mdg特性值待申请记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}" )
    public R<NeedsRequestPendingMdgRecord> getById(@PathVariable("id" ) Long id) {
        return R.ok(needsRequestPendingMdgRecordService.getById(id));
    }

    /**
     * 修改商品mdg特性值待申请记录表
     * @param dto 商品mdg特性值待申请记录表
     * @return R
     */
    @ApiOperation(value = "修改商品mdg特性值待申请记录表", notes = "修改商品mdg特性值待申请记录表")
    @SysLog("修改商品mdg特性值待申请记录表" )
    @PostMapping("/update")
    public R<Boolean> updateById(@RequestBody @Validated NeedsRequestPendingMdgRecordAddDTO dto) {
        NeedsRequestPendingMdgRecord update = new NeedsRequestPendingMdgRecord();
        update.setId(dto.getRecordId());
        update.setApplyStatus(dto.getApplyStatus());
        update.setRemark(dto.getRemark());
        return R.ok(needsRequestPendingMdgRecordService.updateById(update));
    }

    /**
     * 导出
     * @return R
     */
    @ApiOperation(value = "导出", notes = "导出")
    @SysLog("导出" )
    @PostMapping("/exprot")
    public void exprot(HttpServletRequest req, HttpServletResponse resp,@RequestBody NeedsRequestPendingMdgRecordListQuery query) throws IOException {
        needsRequestPendingMdgRecordService.exprot(req,resp,query);
    }


}
