package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.MetaLogisticsSign;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 物流签收信息表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Mapper
public interface MetaLogisticsSignMapper extends ShopBaseMapper<MetaLogisticsSign> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpLogisticsSignIds") List<String> sourceEcpLogisticsSignIds);
}
