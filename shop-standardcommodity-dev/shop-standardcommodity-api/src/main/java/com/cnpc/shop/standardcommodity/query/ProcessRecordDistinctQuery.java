package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 流程审核记录表
 *
 * @author yangmingquan
 * @date 2024-12-10 10:59:36
 */
@Data
@ApiModel(value = "流程审核记录表去重查最近的")
public class ProcessRecordDistinctQuery {

    /**
     * 业务表id
     */
    @ApiModelProperty(value="业务表id")
    private Long businessId;

    /**
     * 业务表名
     */
    @ApiModelProperty(value="业务表名")
    private String businessTable;

    /**
     * 流程名称
     */
    @ApiModelProperty(value="流程名称")
    private String processName;

    /**
     * 审核人
     */
    @ApiModelProperty(value="审核人")
    private String auditor;

    /**
     * 审核状态
     */
    @ApiModelProperty(value="审核状态")
    private String auditStatus;

    /**
     * 审核状态
     */
    @ApiModelProperty(value="审核状态")
    private List<String> auditStatuses;
}
