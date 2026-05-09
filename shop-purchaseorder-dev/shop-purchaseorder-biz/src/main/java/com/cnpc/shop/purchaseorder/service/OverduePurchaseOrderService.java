package com.cnpc.shop.purchaseorder.service;

import com.cnpc.shop.purchaseorder.biz.ShopSAPageInfo;
import com.cnpc.shop.purchaseorder.dto.ReconciliationPackageParamDTO;
import com.cnpc.shop.purchaseorder.dto.esoverdueorder.EsOverdueOrderReasonDTO;
import com.cnpc.shop.purchaseorder.dto.overdueorder.OverdueOrderImport;
import com.cnpc.shop.purchaseorder.dto.overdueorder.OverdueOrderImportResult;
import com.cnpc.shop.purchaseorder.entity.EsOverduePurchaseOrder;
import com.cnpc.shop.purchaseorder.query.overdueorder.NewOverdueOrderPageQuery;
import com.cnpc.shop.purchaseorder.query.overdueorder.OverdueOrderPageQuery;
import com.cnpc.shop.purchaseorder.vo.SupplierOrderQuantityResult;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 超时采购订单表
 *
 * @author yangmingquan
 * @date 2025-07-09 14:28:45
 */
public interface OverduePurchaseOrderService {

    ShopSAPageInfo<EsOverduePurchaseOrder> getEsOverdueOrderPage(OverdueOrderPageQuery query);

    /**
     * 超时订单管理-采购订单计数
     * @param query q
     * @return int
     */
    Integer getEsOverdueOrderCount(OverdueOrderPageQuery query);

    void export(HttpServletRequest req, HttpServletResponse resp, OverdueOrderPageQuery query) throws Exception;

    void errorExport(HttpServletRequest req, HttpServletResponse resp, List<OverdueOrderImport> errorList) throws Exception;

    Boolean handleReason(EsOverdueOrderReasonDTO dto) throws IOException;

    OverdueOrderImportResult importReason(MultipartFile file) throws Exception;

    ShopSAPageInfo<EsOverduePurchaseOrder> ordersWithoutReconciliationPage(NewOverdueOrderPageQuery query);

    /**
     * 查询未对账的订单数量
     * @param query 查询参数
     * @return 供应商订单数量
     */
    List<SupplierOrderQuantityResult> queryUnbalancedOrderNumber(ReconciliationPackageParamDTO query);
}
