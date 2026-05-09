package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.AfterSalesOrderQueryDTO;
import com.cnpc.shop.purchaseorder.entity.MetaAfterSalesOrder;
import com.cnpc.shop.purchaseorder.vo.AfterSalesOrderVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 订单的售后单
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
public interface MetaAfterSalesOrderService extends IService<MetaAfterSalesOrder> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpSalesOrderIds);

    void saveOrUpdateBatchBySourceIds(List<MetaAfterSalesOrder> metaAfterSalesOrderList);

    Page<AfterSalesOrderVO> afterSalesOrderPage(Page<MetaAfterSalesOrder> page, AfterSalesOrderQueryDTO queryDTO);

    void export(HttpServletRequest req, HttpServletResponse resp, AfterSalesOrderQueryDTO query);
}
