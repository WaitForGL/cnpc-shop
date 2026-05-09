package com.cnpc.shop.purchaseorder.vo.statistic;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liu2Yuan
 * @date 2025/7/23 16:29
 * @description: 导入的商品数量
 */
@Data
public class ImportOrderStatusNumberVO {

    @ApiModelProperty(value = "待处理数量")
    private Integer pendingNumber;

    @ApiModelProperty(value = "待提交数量")
    private Integer submittedNumber;
}
