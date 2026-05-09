package com.cnpc.shop.standardcommodity.dto.productoperationaudit;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;

/**
 * @author Created by liu2Yuan
 * @description  运营机构业务员审核DTO
 * @date Created in 2024/12/28 12:01
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class OperationReviewDTO {

    @ApiModelProperty(value = "需求提报id")
    @NotNull(message = "请选择审核商品")
    private Long needsRequestId;

    @ApiModelProperty(value = "审核意见")
    private String auditRemark;
}
