package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestAlphaCodeRecord;
import com.cnpc.shop.standardcommodity.query.alphacoderecord.AlphaCodeRecordQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * rpa系统A码查询记录表
 *
 * @author yangmingquan
 * @date 2025-06-25 16:51:15
 */
@Mapper
public interface NeedsRequestAlphaCodeRecordMapper extends ShopBaseMapper<NeedsRequestAlphaCodeRecord> {

    Page<NeedsRequestAlphaCodeRecord> getRecordPage(Page<NeedsRequestAlphaCodeRecord> page, @Param("query") AlphaCodeRecordQuery query);
}
