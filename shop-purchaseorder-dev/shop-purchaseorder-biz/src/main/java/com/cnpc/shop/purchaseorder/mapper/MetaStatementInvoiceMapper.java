package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.MetaStatementInvoice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 结算单的发票信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Mapper
public interface MetaStatementInvoiceMapper extends ShopBaseMapper<MetaStatementInvoice> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpInvoiceIds") List<String> sourceEcpInvoiceIds);
}
