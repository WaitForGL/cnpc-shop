package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.purchaseorder.dto.invoice.AllocationInvoiceDTO;
import com.cnpc.shop.purchaseorder.dto.invoice.InvoiceQuery;
import com.cnpc.shop.purchaseorder.entity.SeInvoice;
import com.cnpc.shop.purchaseorder.service.SeInvoiceService;
import com.cnpc.shop.purchaseorder.vo.invoice.InvoiceListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


/**
 * 开票
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@RestController
@AllArgsConstructor
@RequestMapping("/seInvoice")
@Api(value = "seInvoice", tags = "开票管理")
public class SeInvoiceController {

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
    public R<IPage<InvoiceListVO>> getSeInvoicePage(Page<SeInvoice> page, InvoiceQuery query) {
        return R.ok(seInvoiceService.getSeInvoicePage(page, query));
    }


    /**
     * 通过id查询开票
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getInvoiceById/{id}")
    public R<SeInvoice> getInvoiceById(@PathVariable("id") Long id) {
        return R.ok(seInvoiceService.getInvoiceById(id));
    }


    /**
     * 通过id删除开票
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除开票", notes = "通过id删除开票")
    @SysLog("通过id删除开票" )
    @DeleteMapping("/deleteById/{id}" )
    public R<Boolean> deleteById(@PathVariable Long id) {
        return R.ok(seInvoiceService.deleteById(id));
    }

    /**
     * 分配发票
     *
     * @param dto 回款单
     * @return R
     */
    @ApiOperation(value = "分配发票", notes = "分配发票")
    @SysLog("分配发票")
    @PostMapping("allocationInvoice")
    @PreventDuplicateSubmit(prefix = "/purchaseOrder/seInvoice/allocationInvoice")
    public R<Boolean> allocationInvoice(@RequestBody @Validated AllocationInvoiceDTO dto) {
        return R.ok(seInvoiceService.allocationInvoice(dto));
    }

}
