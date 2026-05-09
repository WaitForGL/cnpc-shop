package com.cnpc.shop.workorder.vo;

import com.cnpc.shop.workorder.entity.WorkOrderChatRecord;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @title: WorkOrderVO
 * @Author: wangyangyang
 * @Data: 2025/4/21 20:29
 * @Version 1.0
 */
@Data
public class CharRecordVO {
    /**
     * 工单状态1:待审核2：已驳回3:待处理4:正在处理5:已撤销6:待客户确认7:已完成
     */
    @ApiModelProperty(value="工单状态1:待审核2：已驳回3:待处理4:正在处理5:已撤销6:待客户确认7:已完成 -1:已关单")
    private String workOrderStatus;
    /**
     * 聊天记录
     */
    private List<WorkOrderChatRecord> workOrderChatRecord;
}
