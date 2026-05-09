package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.purchaseorder.entity.MetaLogisticsGoods;
import com.cnpc.shop.purchaseorder.mapper.MetaLogisticsGoodsMapper;
import com.cnpc.shop.purchaseorder.service.MetaLogisticsGoodsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单物流商品表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Service
public class MetaLogisticsGoodsServiceImpl extends ServiceImpl<MetaLogisticsGoodsMapper, MetaLogisticsGoods> implements MetaLogisticsGoodsService {

    @Override
    public void physicalDelOnEcpIdAndSource(List<String> sourceEcpLogisticsGoodsIds) {
        baseMapper.physicalDelOnEcpIdAndSource(sourceEcpLogisticsGoodsIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateBatchBySourceIds(List<MetaLogisticsGoods> logisticsGoodsList) {
        if (CollectionUtils.isEmpty(logisticsGoodsList)) {
            return;
        }
        List<String> allSourceIds = logisticsGoodsList.stream().map(MetaLogisticsGoods::getSourceEcpLogisticsGoodsId).distinct().collect(Collectors.toList());
        // 查询是否有需要更新的数据
        List<MetaLogisticsGoods> list = this.list(Wrappers.<MetaLogisticsGoods>lambdaQuery()
                .in(MetaLogisticsGoods::getSourceEcpLogisticsGoodsId, allSourceIds)
                .select(MetaLogisticsGoods::getSourceEcpLogisticsGoodsId, MetaLogisticsGoods::getId)
        );
        Map<String, Long> sourceIdsMap;
        if (!CollectionUtils.isEmpty(list)) {
            // 处理需要更新的数据
            sourceIdsMap = list.stream().collect(Collectors.toMap(
                    MetaLogisticsGoods::getSourceEcpLogisticsGoodsId,
                    MetaLogisticsGoods::getId
            ));
            // 更新数据
            List<MetaLogisticsGoods> updateDatas = logisticsGoodsList.stream().filter(o -> sourceIdsMap.containsKey(o.getSourceEcpLogisticsGoodsId())).collect(Collectors.toList());
            updateDatas.forEach(o -> {
                o.setId(sourceIdsMap.get(o.getSourceEcpLogisticsGoodsId()));
            });
            this.updateBatchById(updateDatas);
            logisticsGoodsList = logisticsGoodsList.stream().filter(o -> !sourceIdsMap.containsKey(o.getSourceEcpLogisticsGoodsId())).collect(Collectors.toList());
        }
        // 插入数据
        this.saveBatch(logisticsGoodsList);
    }

    @Override
    public List<MetaLogisticsGoods> getMetaLogisticsGoodsList( MetaLogisticsGoods  metaLogisticsGoods) {
        return  //查询物流商品信息
                baseMapper.selectList(Wrappers.<MetaLogisticsGoods>lambdaQuery()
                        .eq(MetaLogisticsGoods::getSourceEcpLogisticsNo,metaLogisticsGoods.getSourceEcpLogisticsNo())
                        .eq(MetaLogisticsGoods::getLogisticsNumber, metaLogisticsGoods.getLogisticsNumber())
                        .eq(ObjectUtil.isNotEmpty(metaLogisticsGoods.getGoodsSku()),MetaLogisticsGoods::getGoodsSku,metaLogisticsGoods.getGoodsSku())
                );
    }
}
