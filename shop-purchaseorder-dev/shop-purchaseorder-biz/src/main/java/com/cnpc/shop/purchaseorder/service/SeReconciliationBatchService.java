package com.cnpc.shop.purchaseorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.purchaseorder.dto.*;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationBatch;
import com.cnpc.shop.purchaseorder.query.reconciliationbatch.ReconciliationBatchListQuery;
import com.cnpc.shop.purchaseorder.vo.ReconciliationBatchVO;
import com.cnpc.shop.purchaseorder.vo.reconciliationbatch.BatchCancelDetailVO;
import com.cnpc.shop.purchaseorder.vo.statistic.ReconciliationBatchStatisticsVO;

import java.util.List;

/**
 * 对账批次表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
public interface SeReconciliationBatchService extends IService<SeReconciliationBatch> {

//    /**
//     * 创建对账批次
//     * @param batchParamDTO 对账批次参数
//     * @return Boolean
//     */
//    Boolean createBatch(ReconciliationBatchParamDTO batchParamDTO);

    /**
     * 根据对账批次号获取对账批次信息
     * @param batchCode 对账批次号
     * @return 对账批次信息
     */
    ReconciliationBatchVO getInfoByBatchCode(String batchCode);

//    /**
//     * 修改对账批次
//     * @param batchParamDTO 对账批次参数
//     * @return Boolean
//     */
//    Boolean updateBatch(ReconciliationBatchParamDTO batchParamDTO);

    /**
     * 运营批量设置订单对账状态
     * @param orderStatusDTO
     * @return
     */
    Boolean batchSetOrderStatus(ReconciliationSetOrderStatusDTO orderStatusDTO);

    Boolean batchAuditOrder(ReconciliationBatchAuditOrderDTO auditOrderDTO);

    /**
     * 对账订单提交取消合计详情
     * @param orderIds 订单id列表
     * @return vo
     */
    BatchCancelDetailVO getBatchCancelDetail(List<Long> orderIds);

    /**
     * 运营提交审批
     * @param orderIds 对账批次
     * @return Boolean
     */
    Boolean batchSubmitApproval(List<Long> orderIds);

//    ReconciliationOrderImportResult importReason(MultipartFile file) throws Exception;

    /**
     * 对账批次分页
     * @param page
     * @param query
     * @return
     */
    IPage<SeReconciliationBatch> batchPage(Page<SeReconciliationBatch> page, ReconciliationBatchListQuery query);

//    void export(HttpServletRequest req, HttpServletResponse resp, SeReconciliationOrder query);
//
//    void errorExport(HttpServletRequest req, HttpServletResponse resp, List<ReconciliationOrderImport> errorList);

//    Boolean batchDeleteReconciliationOrder(ReconciliationOrderParamDTO reconciliationOrderParamDTO);

//    Boolean emptyReconciliationOrder(Long batchId);

//    Boolean batchAddReconciliationOrder(Long batchId, List<String> orderEsIds);

//    Boolean searchAddReconciliationOrder(Long batchId, NewOverdueOrderPageQuery overdueOrderQuery);

//    Boolean updateBatchSupplier(Long batchId, String supplierCode, String supplierName);

    /**
     * 创建对账包
     * @param packageParamDTO 入参
     * @return Boolean
     */
    Boolean createReconciliationPackage(ReconciliationPackageParamDTO packageParamDTO);

    /**
     * 修改对账批次名称
     * @param batchParamDTO 入参
     * @return Boolean
     */
    Boolean updateBatchName(ReconciliationBatchParamDTO batchParamDTO);

    /**
     * 对账批次统计
     * @param batchCode 对账批次号
     * @return 统计结果
     */
    List<ReconciliationBatchStatisticsVO> batchStatistics(String batchCode);

    /**
     * 删除对账批次
     * @param id 批次id
     * @return Boolean
     */
    Boolean removeBatch(Long id);

    Boolean firstBatchAuditOrder(ReconciliationBatchAuditOrderDTO auditOrderDTO);

    IPage<SeReconciliationBatch> batchPageAndRole(Page<SeReconciliationBatch> page, ReconciliationBatchListQuery query, String roleCode);

    /**
     * 设置争议订单证明材料
     * @param param 参数
     * @return
     */
    Boolean batchProcessingDisputeOrderAnnex(BatchProcessingDisputeOrderAnnexParam param);

    Boolean batchDeleteOrderStatus(SeReconciliationOrderBatchDTO seReconciliationOrderBatchDTO);
}
