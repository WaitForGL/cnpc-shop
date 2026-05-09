package com.cnpc.shop.purchaseorder.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.entity.SupplierContact;
import com.cnpc.shop.purchaseorder.service.SupplierContactService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 供应商联系人表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@RestController
@AllArgsConstructor
@RequestMapping("/supplierContact" )
@Api(value = "supplierContact", tags = "供应商联系人表管理")
public class SupplierContactController {

    private final  SupplierContactService supplierContactService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param supplierContact 供应商联系人表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('purchaseorder_suppliercontact_view')" )
    public R getSupplierContactPage(Page page, SupplierContact supplierContact) {
        return R.ok(supplierContactService.page(page, Wrappers.query(supplierContact)));
    }


    /**
     * 通过id查询供应商联系人表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('purchaseorder_suppliercontact_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(supplierContactService.getById(id));
    }

    /**
     * 新增供应商联系人表
     * @param supplierContact 供应商联系人表
     * @return R
     */
    @ApiOperation(value = "新增供应商联系人表", notes = "新增供应商联系人表")
    @SysLog("新增供应商联系人表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('purchaseorder_suppliercontact_add')" )
    public R save(@RequestBody SupplierContact supplierContact) {
        return R.ok(supplierContactService.save(supplierContact));
    }

    /**
     * 修改供应商联系人表
     * @param supplierContact 供应商联系人表
     * @return R
     */
    @ApiOperation(value = "修改供应商联系人表", notes = "修改供应商联系人表")
    @SysLog("修改供应商联系人表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('purchaseorder_suppliercontact_edit')" )
    public R updateById(@RequestBody SupplierContact supplierContact) {
        return R.ok(supplierContactService.updateById(supplierContact));
    }

    /**
     * 通过id删除供应商联系人表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除供应商联系人表", notes = "通过id删除供应商联系人表")
    @SysLog("通过id删除供应商联系人表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('purchaseorder_suppliercontact_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(supplierContactService.removeById(id));
    }

}
