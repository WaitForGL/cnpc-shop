package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.entity.SeRefundDetails;
import com.cnpc.shop.purchaseorder.service.SeRefundDetailsService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 退款单明细
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@RestController
@AllArgsConstructor
@RequestMapping("/seRefundDetails" )
@Api(value = "seRefundDetails", tags = "退款单明细管理")
public class SeRefundDetailsController {

    private final  SeRefundDetailsService seRefundDetailsService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param seRefundDetails 退款单明细
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('purchaseorder_serefunddetails_view')" )
    public R getSeRefundDetailsPage(Page page, SeRefundDetails seRefundDetails) {
        return R.ok(seRefundDetailsService.page(page, Wrappers.query(seRefundDetails)));
    }


    /**
     * 通过id查询退款单明细
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('purchaseorder_serefunddetails_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(seRefundDetailsService.getById(id));
    }

    /**
     * 新增退款单明细
     * @param seRefundDetails 退款单明细
     * @return R
     */
    @ApiOperation(value = "新增退款单明细", notes = "新增退款单明细")
    @SysLog("新增退款单明细" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('purchaseorder_serefunddetails_add')" )
    public R save(@RequestBody SeRefundDetails seRefundDetails) {
        return R.ok(seRefundDetailsService.save(seRefundDetails));
    }

    /**
     * 修改退款单明细
     * @param seRefundDetails 退款单明细
     * @return R
     */
    @ApiOperation(value = "修改退款单明细", notes = "修改退款单明细")
    @SysLog("修改退款单明细" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('purchaseorder_serefunddetails_edit')" )
    public R updateById(@RequestBody SeRefundDetails seRefundDetails) {
        return R.ok(seRefundDetailsService.updateById(seRefundDetails));
    }

    /**
     * 通过id删除退款单明细
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除退款单明细", notes = "通过id删除退款单明细")
    @SysLog("通过id删除退款单明细" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('purchaseorder_serefunddetails_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(seRefundDetailsService.removeById(id));
    }

}
