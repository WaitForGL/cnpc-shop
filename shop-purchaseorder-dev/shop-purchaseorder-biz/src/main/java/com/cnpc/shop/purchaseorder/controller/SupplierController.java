package com.cnpc.shop.purchaseorder.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.purchaseorder.annotation.PreventDuplicateSubmit;
import com.cnpc.shop.purchaseorder.dto.SupplierDTO;
import com.cnpc.shop.purchaseorder.entity.Supplier;
import com.cnpc.shop.purchaseorder.entity.SupplierContact;
import com.cnpc.shop.purchaseorder.query.SupplierPageQuery;
import com.cnpc.shop.purchaseorder.service.SupplierContactService;
import com.cnpc.shop.purchaseorder.service.SupplierService;
import com.cnpc.shop.purchaseorder.vo.SupplierVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 供应商表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@RestController
@AllArgsConstructor
@RequestMapping("/supplier")
@Api(value = "supplier", tags = "供应商表管理")
public class SupplierController {

    private final SupplierService supplierService;
    private final SupplierContactService supplierContactService;

    @PreventDuplicateSubmit(prefix = "/purchaseorder/supplier/saveSupplier")
    @ApiOperation(value = "供应商新增/编辑", notes = "供应商新增/编辑")
    @PostMapping("/saveSupplier")
    @SysLog("供应商新增/编辑")
    public R<Boolean> saveSupplier(@Validated @RequestBody SupplierDTO supplierDto) {
        return R.ok(supplierService.saveSupplier(supplierDto));
    }

    @ApiOperation(value = "删除供应商", notes = "删除供应商")
    @DeleteMapping("/deleteSupplierById/{id}")
    public R<Boolean> deleteSupplierById(@PathVariable Long id) {
        supplierService.removeById(id);
        supplierContactService.remove(Wrappers.<SupplierContact>lambdaQuery().eq(SupplierContact::getSupplierId, id));
        return R.ok(true);
    }

    @ApiOperation(value = "供应商分页查询", notes = "供应商分页查询")
    @GetMapping("/getSupplierPage")
    public R<IPage<SupplierVO>> getSupplierPage(Page<Supplier> page, SupplierPageQuery query) {
        return R.ok(supplierService.getSupplierPage(page, query));
    }

    @ApiOperation(value = "供应商列表查询", notes = "供应商列表查询")
    @GetMapping("/getSupplierList")
    public R<List<Supplier>> getSupplierList(SupplierPageQuery query) {
        return R.ok(supplierService.list(Wrappers.<Supplier>lambdaQuery()
                .select(Supplier::getSupplierCode,Supplier::getSupplierName)
                .like(CharSequenceUtil.isNotBlank(query.getSupplierName()),Supplier::getSupplierName, query.getSupplierName())
                .orderByDesc(Supplier::getCreatedTime)
        ));
    }

    @ApiOperation(value = "根据供应商查询联系人", notes = "根据供应商查询联系人")
    @GetMapping("/getContactsBySupplier")
    public R<List<SupplierContact>> getContactsBySupplier(@RequestParam("supplierCode") String supplierCode) {
        return R.ok(supplierContactService.list(Wrappers.<SupplierContact>lambdaQuery()
                .eq(SupplierContact::getSupplierCode, supplierCode)
                .orderByDesc(SupplierContact::getCreatedTime)
        ));
    }
}
