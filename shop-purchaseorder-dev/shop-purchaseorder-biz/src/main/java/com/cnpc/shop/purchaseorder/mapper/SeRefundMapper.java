package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeRefund;
import com.cnpc.shop.purchaseorder.query.refund.RefundQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 退款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Mapper
public interface SeRefundMapper extends ShopBaseMapper<SeRefund> {

    /**
     * 退款单分页查询
     * @param page 页面参数
     * @param query 查询参数
     * @return page
     */
    Page<SeRefund> getSeRefundPage(Page<SeRefund> page, @Param("query") RefundQuery query);

    /**
     * 查询今日退款单数量
     * @return int 计数
     */
    int currentDateCount();
}
