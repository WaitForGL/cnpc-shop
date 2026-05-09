package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.MetaOrderGoods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单商品信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Mapper
public interface MetaOrderGoodsMapper extends ShopBaseMapper<MetaOrderGoods> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpOrderGoodsIds") List<String> sourceEcpOrderGoodsIds);
}
