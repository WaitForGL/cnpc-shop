package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.standardcommodity.entity.ProductImportPublishBatch;
import com.cnpc.shop.standardcommodity.entity.ProductImportPublishBatchMap;
import com.cnpc.shop.standardcommodity.entity.es.CnpcMdmProduct;
import com.cnpc.shop.standardcommodity.mapper.ProductImportPublishBatchMapMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcMdmProductMapper;
import com.cnpc.shop.standardcommodity.service.ProductImportPublishBatchMapService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 商品导入发布批次商品关系
 *
 * @author yangmingquan
 * @date 2025-09-10 14:20:48
 */
@Service
@RequiredArgsConstructor
public class ProductImportPublishBatchMapServiceImpl extends ServiceImpl<ProductImportPublishBatchMapMapper, ProductImportPublishBatchMap> implements ProductImportPublishBatchMapService {

    private final EsCnpcMdmProductMapper esCnpcMdmProductMapper;

    @Override
    public IPage<ProductImportPublishBatchMap> getProductPage(Page<ProductImportPublishBatchMap> page, ProductImportPublishBatch query) {
        Page<ProductImportPublishBatchMap> result = baseMapper.selectPage(page, Wrappers.<ProductImportPublishBatchMap>lambdaQuery()
                .eq(ProductImportPublishBatchMap::getImportPublishBatchCode, query.getImportPublishBatchCode())
                .orderByDesc(ProductImportPublishBatchMap::getCreatedTime)
                .orderByDesc(ProductImportPublishBatchMap::getId)
        );
        Map<String,CnpcMdmProduct> productMap = new HashMap<>();
        if (!result.getRecords().isEmpty()) {
           List<CnpcMdmProduct> products  = esCnpcMdmProductMapper.selectBatchIds(result.getRecords().stream().map(ProductImportPublishBatchMap::getMdmEsId).collect(Collectors.toList()));
            productMap = products.stream().collect(Collectors.toMap(CnpcMdmProduct::getId, Function.identity()));
        }
        Map<String, CnpcMdmProduct> finalProductMap = productMap;
        return result.convert(vo ->{
            vo.setMdmProduct(finalProductMap.get(vo.getMdmEsId()));
            return vo;
        });
    }
}
