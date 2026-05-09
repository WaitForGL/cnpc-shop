package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.dto.SecondDeduplicationEndDTO;
import com.cnpc.shop.standardcommodity.dto.SecondDeduplicationMergeDTO;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.service.SecondDeduplicationService;
import com.cnpc.shop.standardcommodity.vo.OperationProductGroupVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author Created by gongzhenhuan
 * @description  运营机构专员二次排重
 * @date Created in 2025/2/21 10:42
 * @modified by ***
 */
@RestController
@AllArgsConstructor
@RequestMapping("/secondDeduplication" )
@Api(value = "secondDeduplication", tags = "运营机构专员二次排重")
public class SecondDeduplicationController {

    private SecondDeduplicationService secondDeduplicationService;

    /**
     * 电商运营专员二次排重分页查询
     *
     * @param page 分页参数
     * @param query 查询条件
     * @return 按排重规则分组分页
     */
    @GetMapping("/page/unaudited")
    @ApiOperation(value = "电商运营专员未审核分页查询", notes = "电商运营专员未审核分页查询")
    public R<Page<OperationProductGroupVO>> getOperationProductGroupPage(Page<OperationProductGroupVO>page, OperationProductQuery query) {
        return R.ok(secondDeduplicationService.getOperationProductGroupPage(page, query));
    }

    @GetMapping("/page/secondary")
    @ApiOperation(value = "电商运营专员二次排重批次查看详情", notes = "电商运营专员二次排重批次查看详情")
    public R<Page<OperationProductGroupVO>> getOperationProductGroup(Page<OperationProductGroupVO>page, OperationProductQuery query) {
        return R.ok(secondDeduplicationService.getOperationProductGroup(page, query));
    }

    /**
     * 电商运营专员审核分页查询
     *
     * @param page 分页参数
     * @param query 查询条件
     * @return 需求提报分页
     */
    @GetMapping("/page")
    @ApiOperation(value = "电商运营专员审核分页查询", notes = "电商运营专员审核分页查询")
    public R<IPage<NeedsRequestListVO>> getOperationRequestPage(Page<NeedsRequestListVO>page, OperationProductQuery query) {
        return R.ok(secondDeduplicationService.getNeedsRequestPage(page, query));
    }


    /**
     * 运营专员-合并通过
     * @param dto 合并提交对象
     * @return 成功标识
     */
    @ApiOperation(value = "运营专员-合并通过", notes = "运营专员-合并通过")
    @SysLog("运营专员-合并通过")
    @PostMapping("/toMergeApprove")
    public R<Boolean> toMergeApprove(@RequestBody @Validated SecondDeduplicationMergeDTO dto) {
        return secondDeduplicationService.toMergeApprove(dto);
    }

    /**
     * 排重结束
     * @param dto 排重结束对象
     * @return 成功标识
     */
    @ApiOperation(value = "排重结束", notes = "排重结束")
    @SysLog("排重结束")
    @PostMapping("/endDeduplication")
    public R<Boolean> endDeduplication(@RequestBody @Validated SecondDeduplicationEndDTO dto) {
        return R.ok(secondDeduplicationService.endDeduplication(dto));
    }

    /**
     * 导出需求提报
     * @param query 查询条件
     * @param req request
     * @param resp response
     */
    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/export")
    public void export(@RequestBody @Validated OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        secondDeduplicationService.export(query, req, resp);
    }

    @ApiOperation(value = "导出", notes = "导出")
    @PostMapping("/exportData")
    public void exportAll(@RequestBody @Validated OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        secondDeduplicationService.exportData(query, req, resp);
    }
}
