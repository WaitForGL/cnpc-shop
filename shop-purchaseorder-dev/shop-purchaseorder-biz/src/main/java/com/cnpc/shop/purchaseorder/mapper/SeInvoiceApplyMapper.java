package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeInvoiceApply;
import com.cnpc.shop.purchaseorder.query.invoice.InvoiceApplyListQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 开票
 *
 * @author lxt
 * @date 2025-10-30 09:32:28
 */
@Mapper
public interface SeInvoiceApplyMapper extends ShopBaseMapper<SeInvoiceApply> {

    Page<SeInvoiceApply> getSeInvoiceApplyPage(Page<SeInvoiceApply> page, @Param("query") InvoiceApplyListQuery query);

    /**
     * 查询当天最大流水号
     * @param invoicingCodePre
     * @return
     */
    Integer selectMaxInvoiceCodeNum(@Param("invoicingCodePre") String invoicingCodePre);
}
