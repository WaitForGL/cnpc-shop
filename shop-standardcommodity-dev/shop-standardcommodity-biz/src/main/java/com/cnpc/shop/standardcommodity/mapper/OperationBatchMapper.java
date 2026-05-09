package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.OperationBatch;
import com.cnpc.shop.standardcommodity.query.OperationBatchDetailQuery;
import com.cnpc.shop.standardcommodity.query.OperationBatchQuery;
import com.cnpc.shop.standardcommodity.query.StartPublicityExportQuery;
import com.cnpc.shop.standardcommodity.query.UnSecondBatchQuery;
import com.cnpc.shop.standardcommodity.vo.OperationBatchDetailVO;
import com.cnpc.shop.standardcommodity.vo.TotalCountOperationBatchVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 操作批次
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:35
 */
@Mapper
public interface OperationBatchMapper extends ShopBaseMapper<OperationBatch> {

    /**
     * 报审批次详情查询
     * @param page
     * @param query
     * @return
     */
    IPage<OperationBatchDetailVO> operationBatchDetail(Page<OperationBatchDetailVO> page, @Param("query") OperationBatchDetailQuery query);

    IPage<OperationBatch> batchPageOnBusinessStateAndMdmCode(Page<OperationBatch> page,@Param("query") UnSecondBatchQuery unSecondBatchQuery,
                                                             @Param(Constants.WRAPPER) Wrapper<OperationBatch> queryWrapper);

    IPage<OperationBatch> batchPageOnBusinessState(Page<OperationBatch> page, @Param("businessState") String businessState, @Param(Constants.WRAPPER) Wrapper<OperationBatch> queryWrapper);

    /**
     * 统计商品总数
     * @param operationBatches
     * @return
     */
    List<TotalCountOperationBatchVO> totalCountRequest(@Param("batchs") List<OperationBatch> operationBatches);

    /**
     * 统计商品状态数量
     * @param operationBatches
     * @return
     */
    List<TotalCountOperationBatchVO> totalCountRequestState(@Param("batchs") List<OperationBatch> operationBatches);

    /**
     * 统计疑义数量
     * @param operationBatches
     * @return
     */
    List<TotalCountOperationBatchVO> totalCountBatchEvaluationState(@Param("batchs") List<OperationBatch> operationBatches);

    IPage<OperationBatch> queryLeaderUnitPendingPage(Page<OperationBatch> page, @Param(Constants.WRAPPER) Wrapper<OperationBatch> wrapper);

    IPage<OperationBatch> queryManagementGroupPage(Page<OperationBatch> page, @Param("username") String username, @Param("query") OperationBatchQuery operationBatchQuery);

    IPage<OperationBatchDetailVO> selectStartPublicityData(Page<OperationBatchDetailVO> page, @Param("query") StartPublicityExportQuery startPublicityExportQuery);

    List<NeedsRequest> selectImportDate(@Param("batchCode") String batchCode);;
}
