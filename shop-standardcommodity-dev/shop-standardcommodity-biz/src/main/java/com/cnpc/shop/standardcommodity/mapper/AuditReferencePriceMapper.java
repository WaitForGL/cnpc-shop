package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.AuditReferencePrice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品审核参考价格
 *
 * @author yangmingquan
 * @date 2024-12-03 16:44:28
 */
@Mapper
public interface AuditReferencePriceMapper extends ShopBaseMapper<AuditReferencePrice> {

    int countLeaderSelect(@Param("needsRequestIds") List<Long> needsRequestIds);
}
