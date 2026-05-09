package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestMdgAttr;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采购申请关联mdg特性表
 *
 * @author yangmingquan
 * @date 2025-06-25 09:21:55
 */
@Mapper
public interface NeedsRequestMdgAttrMapper extends ShopBaseMapper<NeedsRequestMdgAttr> {

    List<NeedsRequestMdgAttr> selectNeedsRequestIds();

    Integer getMaxAttrNum(@Param("requestIds") List<Long> ids);
}
