package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.settlement.FillRetrieveRemarkDTO;
import com.cnpc.shop.purchaseorder.dto.settlement.SettlementAddDTO;
import com.cnpc.shop.purchaseorder.dto.settlement.UpdateTailDifferenceDTO;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationOrder;
import com.cnpc.shop.purchaseorder.entity.SeSettlement;
import com.cnpc.shop.purchaseorder.query.settlement.SettlementOrderQuery;
import com.cnpc.shop.purchaseorder.query.settlement.SettlementQuery;
import com.cnpc.shop.purchaseorder.vo.SettlementOrderVO;
import com.cnpc.shop.purchaseorder.vo.settlement.SettlementVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 结算单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
public interface SeSettlementService extends IService<SeSettlement> {

    Boolean saveSettlement(SettlementAddDTO dto);

    SettlementVO getSettlementById(Long id);

//    Page<SeReconciliationOrder> getCanSettlementOrderPage(Page<SeReconciliationOrder> page, CanSettlementOrderQuery query);

    Page<SettlementOrderVO> getSettlementOrderPage(Page<SeReconciliationOrder> page, SettlementOrderQuery query);

    Page<SettlementOrderVO> getSettlementOrderList(Page<SeReconciliationOrder> page, SettlementOrderQuery query);

    IPage<SettlementVO> getSeSettlementPage(Page<SeSettlement> page, SettlementQuery query);

    List<SettlementVO> getSeSettlementList(SettlementQuery query);

    Boolean deleteById(Long id);

    Boolean updateTailDifference(UpdateTailDifferenceDTO dto);

    void exportSettleAndInvoice(HttpServletRequest req, HttpServletResponse resp, SettlementQuery query);

    Boolean fillRetrieveRemark(FillRetrieveRemarkDTO dto);

}
