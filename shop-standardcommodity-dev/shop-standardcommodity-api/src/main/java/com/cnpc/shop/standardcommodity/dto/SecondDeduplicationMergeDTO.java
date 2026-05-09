package com.cnpc.shop.standardcommodity.dto;

import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "二次排重合并提交对象")
public class SecondDeduplicationMergeDTO {

    /**
     * 查询条件
     */
    private OperationProductQuery operationProductQuery;

    /**
     * id
     */
    @ApiModelProperty(value = "mainNeedsRequestId")
    @NotNull(message = "主数据id不能为空!")
    private Long mainNeedsRequestId;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String auditRemark;
}
