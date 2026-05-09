package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.MetaStatementOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 结算单订单关联表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Mapper
public interface MetaStatementOrderMapper extends ShopBaseMapper<MetaStatementOrder> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpStatementIds") List<String> sourceEcpStatementIds);
}
