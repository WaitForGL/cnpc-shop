package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.purchaseorder.entity.MainMetaOrder;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 全平台订单
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
@Mapper
public interface MainMetaOrderMapper extends ShopBaseMapper<MainMetaOrder> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpOrderIds") List<String> sourceEcpOrderIds);
}
