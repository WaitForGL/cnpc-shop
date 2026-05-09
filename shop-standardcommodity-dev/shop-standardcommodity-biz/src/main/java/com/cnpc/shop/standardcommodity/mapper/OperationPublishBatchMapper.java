package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.OperationBatch;
import com.cnpc.shop.standardcommodity.entity.OperationPublishBatch;
import com.cnpc.shop.standardcommodity.query.operationbatchpublish.OperationBatchPublishQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 调价-发布批次
 *
 * @author yangmingquan
 * @date 2025-08-14 08:40:21
 */
@Mapper
public interface OperationPublishBatchMapper extends ShopBaseMapper<OperationPublishBatch> {

    Page<OperationPublishBatch> getBatchPage(Page page,@Param("query") OperationBatchPublishQuery query);
}
