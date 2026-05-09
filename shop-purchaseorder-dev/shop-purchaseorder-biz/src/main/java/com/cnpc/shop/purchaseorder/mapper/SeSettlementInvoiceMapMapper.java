package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeSettlementInvoiceMap;
import com.cnpc.shop.purchaseorder.vo.invoice.SettlementInvoiceMapVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 结算单关联开票
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Mapper
public interface SeSettlementInvoiceMapMapper extends ShopBaseMapper<SeSettlementInvoiceMap> {

    /**
     * 结算单使用了多少发票
     * @param ids
     * @return
     */
    List<SettlementInvoiceMapVO> selectMapList(@Param("settlementIds") List<Long> ids);

    /**
     * 结算单申请的发票使用了多少
     * @param ids
     * @return
     */
    List<SettlementInvoiceMapVO> selectSettleApplyUsedList(@Param("settlementIds") List<Long> ids);
}
