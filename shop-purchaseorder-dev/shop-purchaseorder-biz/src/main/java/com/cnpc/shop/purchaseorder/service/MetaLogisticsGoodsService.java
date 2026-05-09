package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MetaLogisticsGoods;

import java.util.List;

/**
 * 订单物流商品表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
public interface MetaLogisticsGoodsService extends IService<MetaLogisticsGoods> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpLogisticsGoodsIds);

    void saveOrUpdateBatchBySourceIds(List<MetaLogisticsGoods> logisticsGoodsList);

    List<MetaLogisticsGoods> getMetaLogisticsGoodsList( MetaLogisticsGoods  metaLogisticsGoods);
}
