package com.cnpc.shop.workorder.mapper;

import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.workorder.entity.WorkOrder;
import com.cnpc.shop.workorder.query.WorkOrderQuery;
import com.cnpc.shop.workorder.vo.WorkOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工单表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Mapper
public interface WorkOrderMapper extends ShopBaseMapper<WorkOrder> {

    /**
     * 获取工单信息
     * @param username  用户名获取工单信息
     * @param query     查询条件
     * @return          工单信息
     */
    List<WorkOrderVO> queryChatWorkOrderListOnUserName(@Param("username") String username, @Param("query") WorkOrderQuery query);
}
