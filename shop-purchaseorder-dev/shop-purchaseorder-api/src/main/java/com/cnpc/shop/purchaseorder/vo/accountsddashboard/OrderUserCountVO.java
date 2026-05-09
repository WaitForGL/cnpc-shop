package com.cnpc.shop.purchaseorder.vo.accountsddashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2025/9/18 9:57
 * @description: 已确认订单金额统计
 */
@Getter
@Setter
@ToString
public class OrderUserCountVO {

    @ApiModelProperty(value = "关联部门id")
    private String relatedDeptId;

    @ApiModelProperty(value = "地区公司")
    private String regionCompany;

    @ApiModelProperty(value = "地区公司名称")
    private String regionCompanyName;

    @ApiModelProperty(value = "用户数量")
    private Integer userCount;

    @ApiModelProperty(value = "订单数量")
    private Integer orderCount;

    @ApiModelProperty(value = "订单金额")
    private BigDecimal orderAmount;

}
