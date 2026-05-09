package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  未二次排重的批次
 * @date Created in 2024/12/15 13:12
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class UnSecondBatchQuery {
    @ApiModelProperty("审核状态")
    private String submitState;

    @ApiModelProperty("当前计数")
    List<String> mdmCodes;

    @ApiModelProperty("排重是否完成【0否 1是】")
    private String deduplicationCompleted;
}
