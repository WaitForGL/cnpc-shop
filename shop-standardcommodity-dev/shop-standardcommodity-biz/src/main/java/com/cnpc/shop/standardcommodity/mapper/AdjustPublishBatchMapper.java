package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.AdjustPublishBatch;
import com.cnpc.shop.standardcommodity.query.adjustbatch.PublishBatchQuery;
import com.cnpc.shop.standardcommodity.vo.publishbatch.PublishBatchVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 调价-发布批次
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Mapper
public interface AdjustPublishBatchMapper extends ShopBaseMapper<AdjustPublishBatch> {

    Page<PublishBatchVO> selectBatchPage(Page page, @Param("query") PublishBatchQuery query);
}
