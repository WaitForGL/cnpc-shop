package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.invoice.ApplyInvoiceBatchDTO;
import com.cnpc.shop.purchaseorder.dto.invoice.IssueInvoiceDTO;
import com.cnpc.shop.purchaseorder.entity.SeInvoiceApply;
import com.cnpc.shop.purchaseorder.query.invoice.InvoiceApplyListQuery;

/**
 * 开票
 *
 * @author lxt
 * @date 2025-10-30 09:32:28
 */
public interface SeInvoiceApplyService extends IService<SeInvoiceApply> {

    IPage<SeInvoiceApply> getSeInvoiceApplyPage(Page<SeInvoiceApply> page, InvoiceApplyListQuery query);

    /**
     * 申请开票
     * @param dto
     * @return
     */
    Boolean applyInvoice(ApplyInvoiceBatchDTO dto);

    /**
     * 补充发票
     * @param dto
     * @return
     */
    Boolean issueInvoice(IssueInvoiceDTO dto);

    /**
     * 删除申请
     * @param applyId
     * @return
     */
    Boolean deleteById(Long applyId);
}
