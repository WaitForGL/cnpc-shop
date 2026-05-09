package com.cnpc.shop.admin.api.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author wuzhenyong
 * ClassName:DateQuery.java
 * date:2022-09-28 11:24
 * Description:
 */
@Data
@ApiModel(value = "日期区间查询")
public class DateQuery {
    @ApiModelProperty("起始时间")
    private LocalDateTime startTime;
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;
}
