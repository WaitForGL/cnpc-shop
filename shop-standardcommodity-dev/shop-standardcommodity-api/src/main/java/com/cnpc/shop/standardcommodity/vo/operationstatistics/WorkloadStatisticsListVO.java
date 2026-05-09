package com.cnpc.shop.standardcommodity.vo.operationstatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 运营人员工作量统计
 * @author LXT
 */
@Data
public class WorkloadStatisticsListVO {

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String auditor;

    /**
     * 用户姓名
     */
    @ApiModelProperty("用户姓名")
    private String auditorFullName;

    /**
     * 运营机构初审通过的数量
     */
    @ApiModelProperty(value = "运营机构初审通过的数量")
    private Integer onlineRetailersPassNum;

    /**
     * 运营机构初审驳回的数量
     */
    @ApiModelProperty(value="运营机构初审驳回的数量")
    private Integer onlineRetailersReturnNum;

    /**
     * 运营机构复核通过的数量
     */
    @ApiModelProperty(value="运营机构复核通过的数量")
    private Integer onlineRetailersReviewPassNum;

    /**
     * 运营机构复核驳回的数量
     */
    @ApiModelProperty(value="运营机构复核驳回的数量")
    private Integer onlineRetailersReviewReturnNum;
}
