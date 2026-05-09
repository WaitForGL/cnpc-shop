package com.cnpc.shop.purchaseorder.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.purchaseorder.dto.invoice.ApplyInvoiceBatchDTO;
import com.cnpc.shop.purchaseorder.dto.invoice.IssueInvoiceDTO;
import com.cnpc.shop.purchaseorder.entity.SeInvoice;
import com.cnpc.shop.purchaseorder.entity.SeInvoiceApply;
import com.cnpc.shop.purchaseorder.query.invoice.InvoiceApplyListQuery;
import com.cnpc.shop.purchaseorder.service.SeInvoiceApplyService;
import com.cnpc.shop.purchaseorder.service.SeInvoiceService;
import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 开票
 *
 * @author lxt
 * @date 2025-10-30 09:32:28
 */
@RestController
@AllArgsConstructor
@RequestMapping("/invoiceApply")
@Api(value = "invoiceApply", tags = "开票申请管理")
public class SeInvoiceApplyController {

    private final SeInvoiceApplyService seInvoiceApplyService;
    private final SeInvoiceService seInvoiceService;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query 开票
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<IPage<SeInvoiceApply>> getSeInvoiceApplyPage(Page<SeInvoiceApply> page, InvoiceApplyListQuery query) {
        return R.ok(seInvoiceApplyService.getSeInvoiceApplyPage(page, query));
    }


    /**
     * 通过id查询开票
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}")
    public R<SeInvoiceApply> getById(@PathVariable("id") Long id) {
        List<SeInvoice> invoiceList = seInvoiceService.list(Wrappers.<SeInvoice>lambdaQuery().in(SeInvoice::getInvoiceApplyId, id));
        invoiceList.forEach(seInvoice -> {
            if (StringUtils.isNotBlank(seInvoice.getInvoiceUrls())) {
                seInvoice.setInvoiceFileList(JSON.parseArray(seInvoice.getInvoiceUrls(), SupportingDocument.class));
            }
        });
        SeInvoiceApply apply = seInvoiceApplyService.getById(id);
        apply.setInvoiceList(invoiceList);
        return R.ok(apply);
    }

    /**
     * 申请发票
     *
     * @param dto 入参
     * @return R
     */
    @ApiOperation(value = "申请发票", notes = "申请发票")
    @SysLog("申请发票")
    @PostMapping("applyInvoice")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/invoiceApply/applyInvoice")
    public R<Boolean> allocationInvoice(@RequestBody @Validated ApplyInvoiceBatchDTO dto) {
        return R.ok(seInvoiceApplyService.applyInvoice(dto));
    }

    /**
     * 补充发票
     *
     * @param dto 入参
     * @return R
     */
    @ApiOperation(value = "补充发票", notes = "补充发票")
    @SysLog("补充发票")
    @PostMapping("issueInvoice")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/invoiceApply/issueInvoice")
    public R<Boolean> issueInvoice(@RequestBody @Validated IssueInvoiceDTO dto) {
        return R.ok(seInvoiceApplyService.issueInvoice(dto));
    }

    /**
     * 删除申请
     *
     * @return R
     */
    @ApiOperation(value = "删除申请", notes = "删除申请")
    @SysLog("删除申请")
    @DeleteMapping("/delete/{id}")
    public R<Boolean> deleteById(@PathVariable("id") Long applyId) {
        return R.ok(seInvoiceApplyService.deleteById(applyId));
    }

}
