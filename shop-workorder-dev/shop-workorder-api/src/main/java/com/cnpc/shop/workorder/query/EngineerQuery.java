package com.cnpc.shop.workorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: EngineerQuery
 * @Author: wangyangyang
 * @Data: 2025/4/21 19:24
 * @Version 1.0
 */
@Data
public class EngineerQuery {

    /**
     * 姓名
     */
    @ApiModelProperty(value="姓名")
    private String fullname;
}
