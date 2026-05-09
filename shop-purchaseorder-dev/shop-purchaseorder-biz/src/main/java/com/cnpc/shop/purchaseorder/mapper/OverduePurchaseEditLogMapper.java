package com.cnpc.shop.purchaseorder.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.OverduePurchaseEditLog;
import com.cnpc.shop.purchaseorder.query.overdueeditlog.OverduePurchaseEditLogQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 超时订单超时原因修改记录
 *
 * @author yangmingquan
 * @date 2025-07-10 15:23:32
 */
@Mapper
public interface OverduePurchaseEditLogMapper extends ShopBaseMapper<OverduePurchaseEditLog> {

    Page<OverduePurchaseEditLog> getPage(Page<OverduePurchaseEditLog>page, @Param("query") OverduePurchaseEditLogQuery query);
}
