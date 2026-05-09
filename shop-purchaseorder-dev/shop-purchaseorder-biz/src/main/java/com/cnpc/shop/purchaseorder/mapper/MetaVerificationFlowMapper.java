package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.MetaVerificationFlow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单核销流水表
 *
 * @author yangmingquan
 * @date 2025-06-20 10:04:06
 */
@Mapper
public interface MetaVerificationFlowMapper extends ShopBaseMapper<MetaVerificationFlow> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpVerificationFlowIds") List<String> sourceEcpVerificationFlowIds);
}
