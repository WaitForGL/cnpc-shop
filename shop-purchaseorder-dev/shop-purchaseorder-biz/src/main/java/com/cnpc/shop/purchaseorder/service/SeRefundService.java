package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.refund.RefundAddDTO;
import com.cnpc.shop.purchaseorder.entity.SeRefund;
import com.cnpc.shop.purchaseorder.entity.SeRefundDetails;
import com.cnpc.shop.purchaseorder.query.refund.RefundQuery;

import java.util.List;

/**
 * 退款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
public interface SeRefundService extends IService<SeRefund> {

    /**
     * 分页查询
     * @param page 页面参数
     * @param query 查询参数
     * @return page
     */
    Page<SeRefund> getSeRefundPage(Page<SeRefund> page, RefundQuery query);

    /**
     * 查询退款单详情
     * @param refundId 退款id
     * @return list
     */
    List<SeRefundDetails> getRefundDetails(Long refundId);

    /**
     * 新增退款单
     * @param dto dto
     * @return boolean
     */
    Boolean saveRefund(RefundAddDTO dto);

    /**
     * 新增退款单
     * @param dto dto
     * @return boolean
     */
    Boolean editRefund(RefundAddDTO dto);
}