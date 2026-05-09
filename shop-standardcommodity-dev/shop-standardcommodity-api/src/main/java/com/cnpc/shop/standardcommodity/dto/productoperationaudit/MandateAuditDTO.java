package com.cnpc.shop.standardcommodity.dto.productoperationaudit;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * @author LXT
 */
@Data
public class MandateAuditDTO {
    @ApiModelProperty(value = "需求提报id列表")
    @NotNull(message = "请选择审核商品")
    @Size(min = 1,message = "请选择审核商品")
    private List<Long> needsRequestIds;

    @ApiModelProperty(value = "被委托人userName")
    @NotNull(message = "请选择被委托人")
    private String trusteeUserName;

    @ApiModelProperty(value = "被委托人userId")
    @NotNull(message = "请选择被委托人")
    private Integer trusteeUserId;

    @ApiModelProperty(value = "被委托人中文名")
    @NotNull(message = "被委托人姓名不能为空!")
    private String trusteeFullName;
}
