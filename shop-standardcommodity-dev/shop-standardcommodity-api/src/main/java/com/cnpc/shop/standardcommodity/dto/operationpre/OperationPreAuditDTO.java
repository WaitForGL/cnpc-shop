package com.cnpc.shop.standardcommodity.dto.operationpre;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 运营前置审核入参
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Data
@ApiModel(value = "运营前置审核入参")
public class OperationPreAuditDTO {

    /**
     * id
     */
    @ApiModelProperty(value = "需求提报id集合")
    @NotNull(message = "需求id不能为空!")
    @Size(min = 1, message = "最少选中一条")
    private List<Long> needsRequestIds;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String auditRemark;
}
