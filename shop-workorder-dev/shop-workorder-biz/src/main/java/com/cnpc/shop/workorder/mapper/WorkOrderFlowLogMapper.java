package com.cnpc.shop.workorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.workorder.entity.WorkOrderFlowLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工单流转记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Mapper
public interface WorkOrderFlowLogMapper extends ShopBaseMapper<WorkOrderFlowLog> {

}
