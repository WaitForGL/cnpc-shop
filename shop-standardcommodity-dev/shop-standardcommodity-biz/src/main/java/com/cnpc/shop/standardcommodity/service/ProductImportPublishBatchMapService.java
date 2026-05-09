package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.ProductImportPublishBatch;
import com.cnpc.shop.standardcommodity.entity.ProductImportPublishBatchMap;

/**
 * 商品导入发布批次商品关系
 *
 * @author yangmingquan
 * @date 2025-09-10 14:20:48
 */
public interface ProductImportPublishBatchMapService extends IService<ProductImportPublishBatchMap> {

    IPage<ProductImportPublishBatchMap> getProductPage(Page<ProductImportPublishBatchMap> page, ProductImportPublishBatch query);
}
