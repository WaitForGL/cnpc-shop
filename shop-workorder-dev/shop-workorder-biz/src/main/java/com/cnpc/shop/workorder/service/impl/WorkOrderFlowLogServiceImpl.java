package com.cnpc.shop.workorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.workorder.dto.WorkOrderFlowLogDTO;
import com.cnpc.shop.workorder.entity.WorkOrderFlowLog;
import com.cnpc.shop.workorder.mapper.WorkOrderFlowLogMapper;
import com.cnpc.shop.workorder.service.WorkOrderFlowLogService;
import org.springframework.stereotype.Service;

/**
 * 工单流转记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Service
public class WorkOrderFlowLogServiceImpl extends ServiceImpl<WorkOrderFlowLogMapper, WorkOrderFlowLog> implements WorkOrderFlowLogService {

    /**
     * 新增工单流转记录表
     * @param workOrderFlowLogDTO 工单流转记录表
     * @return R
     */
    @Override
    public Boolean saveWorkOrderFlowLog(WorkOrderFlowLogDTO workOrderFlowLogDTO) {
        WorkOrderFlowLog workOrderFlowLog = new WorkOrderFlowLog();
        BeanUtil.copyProperties(workOrderFlowLogDTO,workOrderFlowLog);
        this.save(workOrderFlowLog);
        return Boolean.TRUE;
    }
}
