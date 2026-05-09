package com.cnpc.shop.purchaseorder.dto;

import lombok.Data;

/**
 * [160] 根据发票号码查询发票信息（号码仅支持数电） infos对象
 * @author gongzhenhuan
 */
@Data
public class InvoiceIngoDTO {

    /**
     * 发票Id
     */
    private String invoiceId;

    /**
     * 发票号码(针对数电）
     */
    private String invoiceNumber;
}
