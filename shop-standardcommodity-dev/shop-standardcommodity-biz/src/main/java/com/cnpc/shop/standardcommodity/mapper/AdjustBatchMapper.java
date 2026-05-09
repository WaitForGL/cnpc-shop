package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.AdjustBatch;
import com.cnpc.shop.standardcommodity.query.adjustbatch.AdjustBatchQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 调价-调价批次表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Mapper
public interface AdjustBatchMapper extends ShopBaseMapper<AdjustBatch> {

    Page<AdjustBatch> getBatchPage(Page<AdjustBatch> page,@Param("query") AdjustBatchQuery query);

    Integer selectMaxCodeNum(@Param("pre") String pre);

    Page<AdjustBatch> getBatchPageOnEvaluationNum(Page<AdjustBatch> page, @Param("query") AdjustBatchQuery query);

    Page<AdjustBatch> getBatchPageOnEvaluationNumByEquipment(Page<AdjustBatch> page, @Param("query") AdjustBatchQuery query);
}
