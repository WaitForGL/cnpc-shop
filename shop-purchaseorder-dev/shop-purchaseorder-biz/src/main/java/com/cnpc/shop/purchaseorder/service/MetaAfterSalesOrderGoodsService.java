package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MetaAfterSalesOrderGoods;

import java.util.List;

/**
 * 订单的售后单-商品信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
public interface MetaAfterSalesOrderGoodsService extends IService<MetaAfterSalesOrderGoods> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpSalesGoodsIds);

    void saveOrUpdateBatchBySourceIds(List<MetaAfterSalesOrderGoods> metaAfterSalesOrderGoodsList);
}
