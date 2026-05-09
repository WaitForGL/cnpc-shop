package com.cnpc.shop.standardcommodity.service;


import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.query.operationstatistics.OperationStatisticsQuery;
import com.cnpc.shop.standardcommodity.query.operationstatistics.WorkloadStatisticsQuery;
import com.cnpc.shop.standardcommodity.vo.operationstatistics.ProductOperationStatisticsListVO;
import com.cnpc.shop.standardcommodity.vo.operationstatistics.WorkloadStatisticsListVO;

import java.util.List;

/**
 * 企业电商管理员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
public interface ProductOperationStatisticsService {

    ProductOperationStatisticsListVO getStatistics(OperationStatisticsQuery query);

    List<WorkloadStatisticsListVO> getWorkloadStatistics(WorkloadStatisticsQuery query);
}
