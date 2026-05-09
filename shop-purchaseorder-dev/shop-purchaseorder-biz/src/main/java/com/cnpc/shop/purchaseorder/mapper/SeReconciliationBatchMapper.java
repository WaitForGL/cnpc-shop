package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationBatch;
import com.cnpc.shop.purchaseorder.query.reconciliationbatch.ReconciliationBatchListQuery;
import com.cnpc.shop.purchaseorder.vo.OrderCountVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 对账批次表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Mapper
public interface SeReconciliationBatchMapper extends ShopBaseMapper<SeReconciliationBatch> {

    IPage<SeReconciliationBatch> batchPage(Page<SeReconciliationBatch> page, @Param("query") ReconciliationBatchListQuery query);

    IPage<SeReconciliationBatch> batchPageOnFirstAudit(Page<SeReconciliationBatch> page, @Param("query") ReconciliationBatchListQuery query);

    IPage<SeReconciliationBatch> batchPageOnSecondAudit(Page<SeReconciliationBatch> page, @Param("query") ReconciliationBatchListQuery query);

    List<SeReconciliationBatch> querySupplierBatchNumber(@Param("supplierCodes") List<String> supplierCodes);

    List<OrderCountVO> selectReconciliationOrderCount(@Param("auditStatus") List<String> auditStatus,@Param("reconciliationBatchCodes") List<String> reconciliationBatchCodes);

    void physicalDelById(@Param("id") Long id);
}
