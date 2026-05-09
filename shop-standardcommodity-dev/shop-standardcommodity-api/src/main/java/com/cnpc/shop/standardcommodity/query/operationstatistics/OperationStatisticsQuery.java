package com.cnpc.shop.standardcommodity.query.operationstatistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import java.time.LocalDateTime;

/**
 * 运营人员统计审核数量
 *
 * @author yangmingquan
 * @date 2024-12-10 10:59:36
 */
@Data
@ApiModel(value = "运营人员统计审核数量")
public class OperationStatisticsQuery {


    /**
     * 开始时间
     */
    @ApiModelProperty("开始时间")
    @NotNull(message = "开始时间不能为空!")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    @NotNull(message = "结束时间不能为空!")
    private LocalDateTime endTime;

    /**
     * 【审核状态】
     */
    @ApiModelProperty(value = "审核状态 不能传值")
    @Null(message = "审核状态 不能传值！")
    private String auditStatus;
}
