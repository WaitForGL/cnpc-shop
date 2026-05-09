package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.MainMetaVerification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单核销主表
 *
 * @author yangmingquan
 * @date 2025-06-20 10:04:06
 */
@Mapper
public interface MainMetaVerificationMapper extends ShopBaseMapper<MainMetaVerification> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpVerificationIds") List<String> sourceEcpVerificationIds);
}
