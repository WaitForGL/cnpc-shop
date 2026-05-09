package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.purchaseorder.entity.MainMetaLogistics;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 全平台物流信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
@Mapper
public interface MainMetaLogisticsMapper extends ShopBaseMapper<MainMetaLogistics> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpLogisticsIds") List<String> sourceEcpLogisticsIds);
}
