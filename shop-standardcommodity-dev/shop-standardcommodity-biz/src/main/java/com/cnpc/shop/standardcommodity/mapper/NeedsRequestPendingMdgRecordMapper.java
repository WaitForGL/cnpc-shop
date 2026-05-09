package com.cnpc.shop.standardcommodity.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestPendingMdgRecord;
import com.cnpc.shop.standardcommodity.query.pendingmdgrecord.NeedsRequestPendingMdgRecordListQuery;
import com.cnpc.shop.standardcommodity.vo.pendingmdgrecord.NeedsRequestPendingMdgRecordListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品mdg特性值待申请记录表
 *
 * @author yangmingquan
 * @date 2025-06-30 15:45:42
 */
@Mapper
public interface NeedsRequestPendingMdgRecordMapper extends ShopBaseMapper<NeedsRequestPendingMdgRecord> {

    Page<NeedsRequestPendingMdgRecordListVO> getPage(Page<NeedsRequestPendingMdgRecordListVO> page, @Param("query") NeedsRequestPendingMdgRecordListQuery query);

    List<NeedsRequestPendingMdgRecordListVO> export(@Param("query") NeedsRequestPendingMdgRecordListQuery query);

    /**
     * 物理删除历史数据
     * @param needRequestIds 需求提报id
     */
    void physicalDelete(@Param("needRequestIds") List<Long> needRequestIds);
}
