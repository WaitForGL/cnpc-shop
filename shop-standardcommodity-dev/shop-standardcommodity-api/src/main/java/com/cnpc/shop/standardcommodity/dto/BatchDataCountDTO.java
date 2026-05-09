package com.cnpc.shop.standardcommodity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BatchDataCountDTO {

    /**
     * 评审批次code
     */
    @ApiModelProperty(value="评审批次code")
    private String evaluationBatchCode;

    /**
     * 审核状态:-2.已取消  -1.电商管理员已拒绝，0,未提交，1.已提交，11.电商管理员已提交 ,21.运营专员通过，22.运营专员拒绝，23.运营专员驳回
     */
    @ApiModelProperty(value="审核状态:-2.已取消  -1.电商管理员已拒绝，0,未提交，1.已提交，11.电商管理员已提交 ,21.运营专员通过，22.运营专员拒绝，23.运营专员驳回")
    private String submitState;
}
