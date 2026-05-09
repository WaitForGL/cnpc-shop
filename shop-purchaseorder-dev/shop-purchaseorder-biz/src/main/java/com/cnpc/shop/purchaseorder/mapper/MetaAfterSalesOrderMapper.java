package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.purchaseorder.dto.AfterSalesOrderQueryDTO;
import com.cnpc.shop.purchaseorder.entity.MetaAfterSalesOrder;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.vo.AfterSalesOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单的售后单
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
@Mapper
public interface MetaAfterSalesOrderMapper extends ShopBaseMapper<MetaAfterSalesOrder> {

    void physicalDelOnEcpIdAndSource(@Param("sourceEcpSalesOrderIds") List<String> sourceEcpSalesOrderIds);

    Page<AfterSalesOrderVO> afterSalesOrderPage(Page<MetaAfterSalesOrder> page, @Param("query") AfterSalesOrderQueryDTO query);
}
