package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.MetaLogisticsGoods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单物流商品表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Mapper
public interface MetaLogisticsGoodsMapper extends ShopBaseMapper<MetaLogisticsGoods> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpLogisticsGoodsIds") List<String> sourceEcpLogisticsGoodsIds);
}
