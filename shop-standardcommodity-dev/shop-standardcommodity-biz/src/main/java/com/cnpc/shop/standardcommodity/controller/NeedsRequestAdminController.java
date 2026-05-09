package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.dto.needsrequest.*;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.vo.ProductInMdmInfoVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestAdminListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


/**
 * 采购需求管理-需求汇总审核
 *
 * @author yangmingquan
 * @date 2024-12-09 18:35:52
 */
@RestController
@AllArgsConstructor
@RequestMapping("/needsrequestAdmin")
@Api(value = "needsrequestAdmin", tags = "采购需求管理-需求汇总审核")
public class NeedsRequestAdminController {

    private final NeedsRequestService needsRequestService;

    /**
     * 已通过、已提交分页查询
     *
     * @param page            分页对象
     * @param needsRequestPre 
     * @return
     */
    @ApiOperation(value = "已通过、已提交分页查询", notes = "已通过、已提交分页查询")
    @GetMapping("/page")
    public R<IPage<NeedsRequestListVO>>getPage(Page<NeedsRequestListVO>page, @Validated NeedsRequestQueryDTO needsRequestPre) {
        return R.ok(needsRequestService.getAdminPage(page, needsRequestPre));
    }

    /**
     * 未审核分页查询
     *
     * @param page 分页对象
     * @param dto  
     * @return
     */
    @ApiOperation(value = "未审核分页查询", notes = "未审核分页查询")
    @GetMapping("/page/unaudited")
    public R<IPage<NeedsRequestAdminListVO>>getUnauditedPage(Page<NeedsRequestAdminListVO>page, @Validated NeedsRequestAdminUnauditedQueryDTO dto) {
        return R.ok(needsRequestService.getAdminUnauditedPage(page, dto));
    }

    /**
     * 根据id提交审核
     *
     * @param dto 提报id
     * @return R
     */
    @ApiOperation(value = "根据id提交审核", notes = "根据id提交审核")
    @SysLog("根据id提交审核")
    @PostMapping("/submit")
    public R<List<ProductInMdmInfoVO>> submit(@RequestBody @Validated NeedsRequestAdminAuditDTO dto) {
        return needsRequestService.adminSubmit(dto);
    }

    /**
     * 合并提交审核
     *
     * @param dto 入参
     * @return R
     */
    @ApiOperation(value = "合并提交审核", notes = "合并提交审核")
    @SysLog("合并提交审核")
    @PostMapping("/mergeSubmit")
    public R<List<ProductInMdmInfoVO>> mergeSubmit(@RequestBody @Validated NeedsRequestAdminMergeAuditDTO dto) {
        return needsRequestService.mergeSubmit(dto);
    }


    /**
     * 查询合并列表
     *
     * @param dto 入参
     * @return R
     */
    @ApiOperation(value = "查询合并列表", notes = "查询合并列表")
    @SysLog("查询合并列表")
    @GetMapping("/mergeList")
    public R<Page<NeedsRequestListVO>> mergeList(Page<NeedsRequestListVO>page, @Validated NeedsRequestMergeQueryDTO dto) {
        return needsRequestService.mergeList(page,dto);
    }

    /**
     * 通过id取消采购申请表
     *
     * @param dto
     * @return R
     */
    @ApiOperation(value = "通过id取消采购申请表", notes = "通过id取消采购申请表")
    @SysLog("通过id取消采购申请表")
    @PostMapping("/cancel")
    public R<Boolean> cancel(@RequestBody @Validated NeedsRequestAdminAuditDTO dto) {
        return R.ok(needsRequestService.cancel(dto));
    }

    /**
     * 经营台账导出
     *
     * @param query
     * @param req
     * @param resp
     * @throws IOException
     */
    @ApiOperation(value = "需求填报导出", notes = "需求填报导出")
    @SysLog("需求填报导出")
    @PostMapping("/adminExport")
    public void export(@RequestBody NeedsRequestQueryDTO query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        //构建内容
        needsRequestService.adminExport(query,req,resp);
    }
}
