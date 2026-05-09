package com.cnpc.shop.standardcommodity.query.operationstatistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作量统计
 *
 * @author yangmingquan
 * @date 2024-12-10 10:59:36
 */
@Data
@ApiModel(value = "工作量统计")
public class WorkloadStatisticsQuery {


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
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String auditor;

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    @Null
    private List<String> auditors;

    /**
     * 用户姓名
     */
    @ApiModelProperty("用户姓名")
    private String auditorFullName;

    /**
     * 【运营机构初审通过】状态
     */
    @ApiModelProperty(value = "【运营机构初审通过】状态")
    @Null(message = "【运营机构初审通过】状态 不能传值！")
    private String onlineRetailersPassStatus;

    /**
     * 【运营机构初审驳回】状态
     */
    @ApiModelProperty(value="【运营机构初审驳回】状态")
    @Null(message = "【运营机构初审驳回】状态 不能传值！")
    private String onlineRetailersReturnStatus;

    /**
     * 【运营机构复核通过】状态
     */
    @ApiModelProperty(value="【运营机构复核通过】状态")
    @Null(message = "【运营机构复核通过】状态 不能传值！")
    private String onlineRetailersReviewPassStatus;

    /**
     * 【运营机构复核驳回】状态
     */
    @ApiModelProperty(value="【运营机构复核驳回】状态")
    @Null(message = "【运营机构复核驳回】状态 不能传值！")
    private String onlineRetailersReviewReturnStatus;
}
