package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.AdjustAuditReferencePrice;
import com.cnpc.shop.standardcommodity.service.AdjustAuditReferencePriceService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 商品审核参考价格
 *
 * @author shop.standardcommodity
 * @date 2025-08-11 17:00:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/adjustauditreferenceprice" )
@Api(value = "adjustauditreferenceprice", tags = "商品审核参考价格管理")
public class AdjustAuditReferencePriceController {

    private final AdjustAuditReferencePriceService adjustAuditReferencePriceService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param adjustAuditReferencePrice 商品审核参考价格
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_adjustauditreferenceprice_view')" )
    public R getAdjustAuditReferencePricePage(Page page, AdjustAuditReferencePrice adjustAuditReferencePrice) {
        return R.ok(adjustAuditReferencePriceService.page(page, Wrappers.query(adjustAuditReferencePrice)));
    }


    /**
     * 通过id查询商品审核参考价格
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustauditreferenceprice_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(adjustAuditReferencePriceService.getById(id));
    }

    /**
     * 新增商品审核参考价格
     * @param adjustAuditReferencePrice 商品审核参考价格
     * @return R
     */
    @ApiOperation(value = "新增商品审核参考价格", notes = "新增商品审核参考价格")
    @SysLog("新增商品审核参考价格" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustauditreferenceprice_add')" )
    public R save(@RequestBody AdjustAuditReferencePrice adjustAuditReferencePrice) {
        return R.ok(adjustAuditReferencePriceService.save(adjustAuditReferencePrice));
    }

    /**
     * 修改商品审核参考价格
     * @param adjustAuditReferencePrice 商品审核参考价格
     * @return R
     */
    @ApiOperation(value = "修改商品审核参考价格", notes = "修改商品审核参考价格")
    @SysLog("修改商品审核参考价格" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_adjustauditreferenceprice_edit')" )
    public R updateById(@RequestBody AdjustAuditReferencePrice adjustAuditReferencePrice) {
        return R.ok(adjustAuditReferencePriceService.updateById(adjustAuditReferencePrice));
    }

    /**
     * 通过id删除商品审核参考价格
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除商品审核参考价格", notes = "通过id删除商品审核参考价格")
    @SysLog("通过id删除商品审核参考价格" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_adjustauditreferenceprice_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(adjustAuditReferencePriceService.removeById(id));
    }

}
