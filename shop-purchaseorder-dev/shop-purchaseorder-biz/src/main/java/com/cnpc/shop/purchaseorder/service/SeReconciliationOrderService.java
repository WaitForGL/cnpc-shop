package com.cnpc.shop.purchaseorder.service;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.FailExportMsgDTO;
import com.cnpc.shop.purchaseorder.dto.FailExportMsgOnDisputedDTO;
import com.cnpc.shop.purchaseorder.dto.FailExportMsgOnDisputedSetAuditStatusDTO;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationOrder;
import com.cnpc.shop.purchaseorder.entity.SeYmzAftermarket;
import com.cnpc.shop.purchaseorder.query.ReconciliationOrderQuery;
import com.cnpc.shop.purchaseorder.query.SeReconciliationOrderQuery;
import com.cnpc.shop.purchaseorder.vo.SeReconciliationOrderExportVO;
import com.cnpc.shop.purchaseorder.vo.SeReconciliationOrderImportVO;
import com.cnpc.shop.purchaseorder.vo.SereconciliationOrderResult;
import com.cnpc.shop.purchaseorder.vo.reconciliationorderexport.*;
import com.cnpc.shop.purchaseorder.vo.statistic.ImportOrderStatusNumberVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 对账批次订单表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
public interface SeReconciliationOrderService extends IService<SeReconciliationOrder> {

    /**
     * 争议订单重新匹配售后
     * @param batchCode
     * @return
     */
    Boolean reMatchAfterSales(String batchCode);

    void physicalDeletionByIds(List<Long> reconciliationOrderIds);

    List<SeReconciliationOrderExportVO> exportSeReconciliationOrder(SeReconciliationOrderQuery seReconciliationOrderQuery);

    SereconciliationOrderResult importSeReconciliationOrderExport(String reconciliationBatchCode, ExcelImportResult<SeReconciliationOrderImportVO> result);

    SereconciliationOrderResult newImportSeReconciliationOrderExport(String reconciliationBatchCode, MultipartFile upload);

    /**
     * 导入提示
     * @param reconciliationBatchCode 批次编号
     * @param result r
     * @return r
     */
    SereconciliationOrderResult importSeReconciliationOrderPrompt(String reconciliationBatchCode, ExcelImportResult<SeReconciliationOrderImportVO> result);

    SereconciliationOrderResult newImportSeReconciliationOrderPrompt(String reconciliationBatchCode, MultipartFile upload);

    List<SeReconciliationOrderImportVO> failExportErrorList(FailExportMsgDTO dto);

    void physicalDelByBatchCode(String reconciliationBatchCode);

    IPage<SeReconciliationOrder> orderPage(Page<SeReconciliationOrder> page, ReconciliationOrderQuery query);

    IPage<SeReconciliationOrder> orderSecondPage(Page<SeReconciliationOrder> page, ReconciliationOrderQuery query);

    void export(HttpServletRequest req, HttpServletResponse resp, ReconciliationOrderQuery query) throws IOException;

    /**
     * 对账批次订单导出(争议订单)
     * @param query 查询条件
     * @return 返回值
     */
    List<ImportDisputedOrderExportVO> exportDisputedOrder(ReconciliationOrderQuery query);

    DisputedOrderResult importDisputedOrderExport(String reconciliationBatchCode, ExcelImportResult<DisputedOrderImportVO> result);

    List<DisputedOrderImportVO> failExportErrorListByDisputedOrder(FailExportMsgOnDisputedDTO dto);

    DisputedOrderSetAuditStatusResult importDisputedOrderExportSetAuditStatus(String reconciliationBatchCode, ExcelImportResult<DisputedOrderImportSetAuditStatusVO> result);

    DisputedOrderSetAuditStatusResult newImportDisputedOrderExportSetAuditStatus(String reconciliationBatchCode, MultipartFile upload);

    List<DisputedOrderImportSetAuditStatusVO> failExportErrorListByDisputedOrderSetAuditStatus(FailExportMsgOnDisputedSetAuditStatusDTO dto);

    ImportOrderStatusNumberVO disputedOrderExportSetAuditStatusNumbers(String reconciliationBatchCode, ExcelImportResult<DisputedOrderImportSetAuditStatusVO> result);

    ImportOrderStatusNumberVO newDisputedOrderExportSetAuditStatusNumbers(String reconciliationBatchCode, MultipartFile upload);

    IPage<SeReconciliationOrder> queryOrderPageOnMatchYmzAfter(Page<SeYmzAftermarket> page, String batchCode);

    void exportAfterSaleOrder(HttpServletRequest req, HttpServletResponse response, ReconciliationOrderQuery query) throws IOException;
}
