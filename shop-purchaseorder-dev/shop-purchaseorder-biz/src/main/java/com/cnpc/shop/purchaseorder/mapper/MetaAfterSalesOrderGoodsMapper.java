package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.MetaAfterSalesOrderGoods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单的售后单-商品信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Mapper
public interface MetaAfterSalesOrderGoodsMapper extends ShopBaseMapper<MetaAfterSalesOrderGoods> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpSalesGoodsIds") List<String> sourceEcpSalesGoodsIds);
}
