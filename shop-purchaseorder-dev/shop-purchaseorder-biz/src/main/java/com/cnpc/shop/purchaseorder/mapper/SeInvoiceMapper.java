package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.dto.invoice.InvoiceQuery;
import com.cnpc.shop.purchaseorder.entity.SeInvoice;
import com.cnpc.shop.purchaseorder.vo.invoice.InvoiceListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 开票
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Mapper
public interface SeInvoiceMapper extends ShopBaseMapper<SeInvoice> {

    Page<InvoiceListVO> getSeInvoicePage(Page<SeInvoice> page, @Param("query") InvoiceQuery query);

    /**
     * 查询当天最大流水号
     * @param invoicingCodePre
     * @return
     */
    Integer selectMaxInvoiceCodeNum(@Param("invoicingCodePre") String invoicingCodePre);
}
