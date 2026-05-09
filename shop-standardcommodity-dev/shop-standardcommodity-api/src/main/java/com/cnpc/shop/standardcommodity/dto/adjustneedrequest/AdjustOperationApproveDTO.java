package com.cnpc.shop.standardcommodity.dto.adjustneedrequest;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  运营机构业务员审核DTO-调价
 * @date Created in 2024/12/28 12:01
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class AdjustOperationApproveDTO {

    @ApiModelProperty(value = "需求提报id列表")
    @NotNull(message = "请选择审核商品")
    @Size(min = 1,message = "请选择审核商品")
    private List<Long> needsRequestIds;

    @ApiModelProperty(value = "审核意见")
    private String auditRemark;

    @ApiModelProperty(value = "运营专员编辑dto")
    private AdjustNeedsRequestAddDTO adjustNeedsRequestAddDto;
}
