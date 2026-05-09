package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeSettlement;
import com.cnpc.shop.purchaseorder.query.settlement.SettlementQuery;
import com.cnpc.shop.purchaseorder.vo.invoice.SettlementInvoiceMapVO;
import com.cnpc.shop.purchaseorder.vo.retrievemoney.SettlementRetrieveMapVO;
import com.cnpc.shop.purchaseorder.vo.settlement.SettlementAndInvoiceVO;
import com.cnpc.shop.purchaseorder.vo.settlement.SettlementVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 结算单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Mapper
public interface SeSettlementMapper extends ShopBaseMapper<SeSettlement> {

    Page<SettlementVO> getSeSettlementPage(Page<SeSettlement> page, @Param("query") SettlementQuery query,@Param(Constants.WRAPPER) Wrapper<SeSettlement> queryWrapper);

    List<SettlementAndInvoiceVO> getSettleAndInvoice(@Param("query") SettlementQuery query, @Param(Constants.WRAPPER) Wrapper<SeSettlement> queryWrapper);

    List<SettlementInvoiceMapVO> getInvoiceSettlementList(@Param("invoiceIds") List<Long> invoiceIds);

    List<SettlementRetrieveMapVO> getRetrieveSettlementList(@Param("retrieveMoneyIds") List<Long> retrieveMoneyIds);

    /**
     * 查询当天最大流水号
     * @param settlementCodePre
     * @return
     */
    Integer selectMaxSettlementCodeNum(@Param("settlementCodePre") String settlementCodePre);

//    BigDecimal getSettleTotalOrderAmount(@Param("settlementId") Long settlementId);
}
