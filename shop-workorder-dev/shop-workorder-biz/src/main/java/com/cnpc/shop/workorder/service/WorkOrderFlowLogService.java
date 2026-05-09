package com.cnpc.shop.workorder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.workorder.dto.WorkOrderFlowLogDTO;
import com.cnpc.shop.workorder.entity.WorkOrderFlowLog;

/**
 * 工单流转记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
public interface WorkOrderFlowLogService extends IService<WorkOrderFlowLog> {


    /**
     * 新增工单流转记录表
     * @param workOrderFlowLogDTO 工单流转记录表
     * @return R
     */
    Boolean saveWorkOrderFlowLog(WorkOrderFlowLogDTO workOrderFlowLogDTO);
}
