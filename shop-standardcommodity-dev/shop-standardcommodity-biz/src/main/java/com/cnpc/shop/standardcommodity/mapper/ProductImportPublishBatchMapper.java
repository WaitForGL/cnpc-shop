package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.ProductImportPublishBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品导入发布批次
 *
 * @author yangmingquan
 * @date 2025-09-10 14:20:48
 */
@Mapper
public interface ProductImportPublishBatchMapper extends ShopBaseMapper<ProductImportPublishBatch> {

    Page<ProductImportPublishBatch> getProductImportPublishBatchPage(Page<ProductImportPublishBatch> page, @Param("query") ProductImportPublishBatch query);
}
