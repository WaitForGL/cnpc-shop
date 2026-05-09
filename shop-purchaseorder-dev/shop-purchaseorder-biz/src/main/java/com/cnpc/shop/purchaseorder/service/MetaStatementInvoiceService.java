package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.entity.MetaStatementInvoice;

import java.util.List;

/**
 * 结算单的发票信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
public interface MetaStatementInvoiceService extends IService<MetaStatementInvoice> {

    void physicalDelOnEcpIdAndSource(List<String> sourceEcpInvoiceIds);

    void saveOrUpdateBatchBySourceIds(List<MetaStatementInvoice> statementInvoiceList);
}
