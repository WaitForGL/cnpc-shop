package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.MainMetaStatement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 全平台结算单信息表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Mapper
public interface MainMetaStatementMapper extends ShopBaseMapper<MainMetaStatement> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpStatementIds") List<String> sourceEcpStatementIds);
}
