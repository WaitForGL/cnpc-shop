package com.cnpc.shop.standardcommodity.vo.datastatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  电商采购管理员-需求提报审核数据统计vo
 * @date Created in 2025/1/13 16:14
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class EnterpriseEcAdminStatisticsVO {

    @ApiModelProperty(value = "未提交")
    private Integer unSubmittedCount;

    @ApiModelProperty(value = "已提交")
    private Integer submittedCount;

    @ApiModelProperty(value = "已取消")
    private Integer cancelCount;

}
