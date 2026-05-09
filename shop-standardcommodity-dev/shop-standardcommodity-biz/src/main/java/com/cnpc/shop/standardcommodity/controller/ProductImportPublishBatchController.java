package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.ProductImportPublishBatch;
import com.cnpc.shop.standardcommodity.entity.ProductImportPublishBatchMap;
import com.cnpc.shop.standardcommodity.service.ProductImportPublishBatchMapService;
import com.cnpc.shop.standardcommodity.service.ProductImportPublishBatchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 商品导入发布批次
 *
 * @author yangmingquan
 * @date 2025-09-10 14:20:48
 */
@RestController
@AllArgsConstructor
@RequestMapping("/importPublishBatch")
@Api(value = "importPublishBatch", tags = "商品导入发布批次管理")
public class ProductImportPublishBatchController {

    private final ProductImportPublishBatchService productImportPublishBatchService;
    private final ProductImportPublishBatchMapService productImportPublishBatchMapService;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query 商品导入发布批次
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    public R<IPage<ProductImportPublishBatch>> getProductImportPublishBatchPage(Page<ProductImportPublishBatch> page, ProductImportPublishBatch query) {
        return R.ok(productImportPublishBatchService.getProductImportPublishBatchPage(page, query));
    }

    /**
     * 通过id查询商品导入发布批次
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getById/{id}")
    public R<ProductImportPublishBatch> getById(@PathVariable("id") Long id) {
        return R.ok(productImportPublishBatchService.getById(id));
    }

    /**
     * 通过id删除商品导入发布批次
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除商品导入发布批次", notes = "通过id删除商品导入发布批次")
    @SysLog("通过id删除商品导入发布批次")
    @DeleteMapping("/delete/{id}")
    public R<Boolean> removeById(@PathVariable Long id) {
        return R.ok(productImportPublishBatchService.removeById(id));
    }

    /**
     * 通过发布批次code查询商品信息
     *
     * @return R
     */
    @ApiOperation(value = "通过发布批次code查询商品信息", notes = "通过发布批次code查询商品信息")
    @GetMapping("/getProductPage")
    public R<IPage<ProductImportPublishBatchMap>> getProductPage(Page<ProductImportPublishBatchMap> page, ProductImportPublishBatch query) {
        if (StringUtils.isBlank(query.getImportPublishBatchCode())) {
            throw new ValidateCodeException("发布批次code不能为空！");
        }
        return R.ok(productImportPublishBatchMapService.getProductPage(page,query));
    }


}
