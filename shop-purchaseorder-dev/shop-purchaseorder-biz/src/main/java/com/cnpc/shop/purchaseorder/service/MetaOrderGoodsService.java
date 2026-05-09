package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MetaOrderGoods;

import java.util.List;

/**
 * 订单商品信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
public interface MetaOrderGoodsService extends IService<MetaOrderGoods> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpOrderGoodsIds);

    void saveOrUpdateBatchBySourceIds(List<MetaOrderGoods> metaOrderGoodsList);

    List<MetaOrderGoods> getGoodsList(String sourceEcpOrderNo);
}
