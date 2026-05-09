package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.standardcommodity.entity.OperationBatchAuditRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 批次审批记录表
 *
 * @author yangmingquan
 * @date 2025-03-04 16:17:07
 */
@Mapper
public interface OperationBatchAuditRecordMapper extends ShopBaseMapper<OperationBatchAuditRecord> {

}
