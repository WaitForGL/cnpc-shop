package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustManagementGroupBatchPageQueryDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustEvaluationBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 调价-评审批次表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Mapper
public interface AdjustEvaluationBatchMapper extends ShopBaseMapper<AdjustEvaluationBatch> {

    List<AdjustEvaluationBatch> getListOnAdjustBatchs(@Param("adjustBatchCodes") List<String> adjustBatchCodes);

    IPage<AdjustEvaluationBatch> getManagementGroupBatchPage(Page<AdjustEvaluationBatch> page, @Param("query") AdjustManagementGroupBatchPageQueryDTO queryDTO, @Param("username") String userName);
}
