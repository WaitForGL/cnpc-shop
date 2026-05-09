package com.cnpc.shop.standardcommodity.dto.needsrequestall;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 需求填报-企业电商管理员审核表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Data
@ApiModel(value = "需求填报-企业电商管理员审核表")
public class NeedsRequestAllMergeQuery {

    /**
     * id
     */
    @ApiModelProperty(value = "需求提报主数据id")
    @NotNull(message = "需求提报主数据id不能为空!")
    private Long needsRequestId;
}
