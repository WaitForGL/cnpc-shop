package com.cnpc.shop.standardcommodity.vo.datastatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  电商采购专员-需求提报数据统计vo
 * @date Created in 2025/1/13 16:12
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class DemandReporterStatisticsVO {

    @ApiModelProperty(value = "提报总数（个）")
    private Integer submitSumCount;
    @ApiModelProperty(value = "暂存（个）")
    private Integer temporaryCount;
    @ApiModelProperty(value = "已提交")
    private Integer submitCount;
    @ApiModelProperty(value = "已通过")
    private Integer passCount;
    @ApiModelProperty(value = "未通过")
    private Integer failCount;
    @ApiModelProperty(value = "已取消")
    private Integer cancelCount;

}
