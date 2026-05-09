package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.ProductImportPublishBatch;
import com.cnpc.shop.standardcommodity.mapper.ProductImportPublishBatchMapper;
import com.cnpc.shop.standardcommodity.service.ProductImportPublishBatchService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 商品导入发布批次
 *
 * @author yangmingquan
 * @date 2025-09-10 14:20:48
 */
@Service
@AllArgsConstructor
public class ProductImportPublishBatchServiceImpl extends ServiceImpl<ProductImportPublishBatchMapper, ProductImportPublishBatch> implements ProductImportPublishBatchService {

    @Override
    public IPage<ProductImportPublishBatch> getProductImportPublishBatchPage(Page<ProductImportPublishBatch> page, ProductImportPublishBatch query) {
        Page<ProductImportPublishBatch> result = baseMapper.getProductImportPublishBatchPage(page,query);
        return result;
    }
}
