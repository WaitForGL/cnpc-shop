package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.entity.ProductImportPublishBatch;

/**
 * 商品导入发布批次
 *
 * @author yangmingquan
 * @date 2025-09-10 14:20:48
 */
public interface ProductImportPublishBatchService extends IService<ProductImportPublishBatch> {

    /**
     * 分页查询
     * @param page
     * @param query
     * @return
     */
    IPage<ProductImportPublishBatch> getProductImportPublishBatchPage(Page<ProductImportPublishBatch> page, ProductImportPublishBatch query);
}
