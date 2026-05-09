package com.cnpc.shop.purchaseorder.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.MetaAfterSalesOrderGoods;
import com.cnpc.shop.purchaseorder.mapper.MetaAfterSalesOrderGoodsMapper;
import com.cnpc.shop.purchaseorder.service.MetaAfterSalesOrderGoodsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单的售后单-商品信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetaAfterSalesOrderGoodsServiceImpl extends ServiceImpl<MetaAfterSalesOrderGoodsMapper, MetaAfterSalesOrderGoods> implements MetaAfterSalesOrderGoodsService {

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpSalesGoodsIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpSalesGoodsIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MetaAfterSalesOrderGoods> metaAfterSalesOrderGoodsList) {
        if (CollectionUtils.isEmpty(metaAfterSalesOrderGoodsList)) {
            return;
        }
        List<String> allSourceIds = metaAfterSalesOrderGoodsList.stream().map(MetaAfterSalesOrderGoods::getSourceEcpSalesGoodsId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MetaAfterSalesOrderGoods> list = this.list(Wrappers.<MetaAfterSalesOrderGoods>lambdaQuery()
                .in(MetaAfterSalesOrderGoods::getSourceEcpSalesGoodsId, allSourceIds)
                .select(MetaAfterSalesOrderGoods::getSourceEcpSalesGoodsId, MetaAfterSalesOrderGoods::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MetaAfterSalesOrderGoods::getSourceEcpSalesGoodsId,
                    MetaAfterSalesOrderGoods::getId
            ));
            // 更新数据
            List<MetaAfterSalesOrderGoods> updateDatas = metaAfterSalesOrderGoodsList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpSalesGoodsId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpSalesGoodsId()));
            });
            this.updateBatchById(updateDatas);
            metaAfterSalesOrderGoodsList = metaAfterSalesOrderGoodsList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpSalesGoodsId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(metaAfterSalesOrderGoodsList);
    }
}
