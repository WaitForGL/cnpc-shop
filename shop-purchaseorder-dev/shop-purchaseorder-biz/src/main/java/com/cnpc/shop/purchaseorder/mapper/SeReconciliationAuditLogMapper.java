package com.cnpc.shop.purchaseorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.purchaseorder.entity.SeReconciliationAuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 对账审批记录表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Mapper
public interface SeReconciliationAuditLogMapper extends ShopBaseMapper<SeReconciliationAuditLog> {

    List<SeReconciliationAuditLog> queryCancelAuditQuantity(@Param("orderIds") List<Long> orderIds, @Param("auditStatus") String auditStatus);
}
