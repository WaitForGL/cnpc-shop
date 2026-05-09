package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.OverdueStatisticLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 超时订单历史统计
 *
 * @author yangmingquan
 * @date 2025-07-15 16:24:33
 */
@Mapper
public interface OverdueStatisticLogMapper extends ShopBaseMapper<OverdueStatisticLog> {

}
