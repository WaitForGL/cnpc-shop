package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.dto.needsrequestall.NeedsRequestAllMergeQuery;
import com.cnpc.shop.standardcommodity.dto.needsrequestall.NeedsRequestAllQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestAllService;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 * 采购需求全量数据查询
 *
 * @author liuxingtao
 * @date 2024-11-15 10:22:23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/needsRequestAll")
@Api(value = "needsRequestAll", tags = "采购需求全量数据查询")
public class NeedsRequestAllController {


    private final NeedsRequestAllService needsRequestAllService;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query 查询参数
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<IPage<NeedsRequestListVO>> getNeedsRequestPage(Page<NeedsRequestListVO> page, @Validated NeedsRequestAllQuery query) {
        return R.ok(needsRequestAllService.getNeedsRequestPage(page, query));
    }

    /**
     * 查询合并列表
     *
     * @param query 入参
     * @return R
     */
    @ApiOperation(value = "查询合并列表", notes = "查询合并列表")
    @SysLog("查询合并列表")
    @GetMapping("/mergeList")
    public R<Page<NeedsRequestListVO>> mergeList(Page<NeedsRequestListVO> page, @Validated NeedsRequestAllMergeQuery query) {
        return needsRequestAllService.mergeList(page, query);
    }

    /**
     * 导出
     *
     * @param query 查询参数
     * @return
     */
    @ApiOperation(value = "导出", notes = "导出")
    @GetMapping("/export")
    public void export(@Validated NeedsRequestAllQuery query, HttpServletRequest req, HttpServletResponse resp) {
        needsRequestAllService.export(query, req, resp);
    }
}
