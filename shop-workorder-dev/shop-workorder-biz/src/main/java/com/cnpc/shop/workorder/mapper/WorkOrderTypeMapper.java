package com.cnpc.shop.workorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.workorder.entity.WorkOrderType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 工单类别表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Mapper
public interface WorkOrderTypeMapper extends ShopBaseMapper<WorkOrderType> {

    /**
     * 查询工单类型名称并拼接上级
     * @param workOrderTypeId   工单类型id
     * @return                  拼接后的工单类型名称
     */
    String getTwoLevelWorkOrderTypeNameById(@Param("workOrderTypeId") Long workOrderTypeId);
}
