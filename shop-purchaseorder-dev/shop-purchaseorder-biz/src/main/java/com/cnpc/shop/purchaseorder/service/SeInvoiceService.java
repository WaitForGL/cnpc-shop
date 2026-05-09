package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.invoice.AllocationInvoiceDTO;
import com.cnpc.shop.purchaseorder.dto.invoice.InvoiceQuery;
import com.cnpc.shop.purchaseorder.dto.invoice.IssueInvoiceDTO;
import com.cnpc.shop.purchaseorder.entity.SeInvoice;
import com.cnpc.shop.purchaseorder.vo.invoice.InvoiceListVO;

/**
 * 开票
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
public interface SeInvoiceService extends IService<SeInvoice> {

    /**
     * 分页查询
     * @param page
     * @param query
     * @return
     */
    IPage<InvoiceListVO> getSeInvoicePage(Page<SeInvoice> page, InvoiceQuery query);

    /**
     * 获取发票详情
     * @param id
     * @return
     */
    SeInvoice getInvoiceById(Long id);

    /**
     * 删除发票
     * @param id
     * @return
     */
    Boolean deleteById(Long id);

    /**
     * 分配发票
     * @param dto
     * @return
     */
    Boolean allocationInvoice(AllocationInvoiceDTO dto);

}
