package com.cnpc.shop.workorder.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.workorder.dto.WorkOrderFlowLogDTO;
import com.cnpc.shop.workorder.service.WorkOrderFlowLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 工单流转记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@RestController
@AllArgsConstructor
@RequestMapping("/workOrderFlowLog" )
@Api(value = "workOrderFlowLog", tags = "工单流转记录表管理")
public class WorkOrderFlowLogController {

    private final  WorkOrderFlowLogService workOrderFlowLogService;


    /**
     * 新增工单流转记录表
     * @param workOrderFlowLogDTO 工单流转记录表
     * @return R
     */
    @ApiOperation(value = "新增工单流转记录表", notes = "新增工单流转记录表")
    @SysLog("新增工单流转记录表" )
    @PostMapping("saveWorkOrderFlowLog")
    public R<Boolean> save(@RequestBody WorkOrderFlowLogDTO workOrderFlowLogDTO) {
        return R.ok(workOrderFlowLogService.saveWorkOrderFlowLog(workOrderFlowLogDTO));
    }
}
