package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.MetaLogisticsTracking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 物流轨迹
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Mapper
public interface MetaLogisticsTrackingMapper extends ShopBaseMapper<MetaLogisticsTracking> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpLogisticsTrackIds") List<String> sourceEcpLogisticsTrackIds);
}
