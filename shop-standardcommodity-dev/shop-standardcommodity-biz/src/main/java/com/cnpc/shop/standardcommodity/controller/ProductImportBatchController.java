package com.cnpc.shop.standardcommodity.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.entity.ProductImportBatch;
import com.cnpc.shop.standardcommodity.entity.es.MdmProductImportErrorMsg;
import com.cnpc.shop.standardcommodity.query.MdmProductEsQuery;
import com.cnpc.shop.standardcommodity.service.ProductImportBatchService;
import org.dromara.easyes.core.biz.SAPageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 商品导入批次
 *
 * @author yangmingquan
 * @date 2024-12-28 16:47:14
 */
@RestController
@AllArgsConstructor
@RequestMapping("/productimportbatch" )
@Api(value = "productimportbatch", tags = "商品导入批次管理")
public class ProductImportBatchController {

    private final ProductImportBatchService productImportBatchService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param importBatchCode 商品导入批次编码
     * @param importBatchName 商品导入批次名称
     * @return page
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<Page<ProductImportBatch>> getProductImportBatchPage(Page<ProductImportBatch> page, @RequestParam(required = false)String importBatchCode, @RequestParam(required = false)String importBatchName) {
        String username = SecurityUtils.getUser().getUsername();
        return R.ok(productImportBatchService.page(page, Wrappers.<ProductImportBatch>lambdaQuery()
                .eq(ProductImportBatch::getCreatedBy, username)
                .like(CharSequenceUtil.isNotBlank(importBatchCode), ProductImportBatch::getImportBatchCode, importBatchCode)
                .like(CharSequenceUtil.isNotBlank(importBatchName), ProductImportBatch::getImportBatchName, importBatchName)
                .orderByDesc(ProductImportBatch::getCreatedTime)
        ));
    }

    /**
     * 导入错误记录明细分页查询
     * @param query 查询参数
     * @return page
     */
    @ApiOperation(value = "导入错误记录明细分页查询", notes = "导入错误记录明细分页查询")
    @GetMapping("/getBatchImportErrorPage" )
    public R<SAPageInfo<MdmProductImportErrorMsg>> getBatchImportErrorPage(MdmProductEsQuery query){
        return R.ok(productImportBatchService.getBatchImportErrorPage(query));
    }

    /**
     * 通过id查询商品导入批次
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}" )
    public R<ProductImportBatch> getById(@PathVariable("id") Long id) {
        return R.ok(productImportBatchService.getById(id));
    }

    /**
     * 通过id删除商品导入批次
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除商品导入批次", notes = "通过id删除商品导入批次")
    @SysLog("通过id删除商品导入批次" )
    @DeleteMapping("/removeById/{id}" )
    public R<Boolean> removeById(@PathVariable Long id) {
        return R.ok(productImportBatchService.removeById(id));
    }

}
