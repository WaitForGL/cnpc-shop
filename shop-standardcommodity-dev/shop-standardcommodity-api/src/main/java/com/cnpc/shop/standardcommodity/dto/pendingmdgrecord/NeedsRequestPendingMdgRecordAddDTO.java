package com.cnpc.shop.standardcommodity.dto.pendingmdgrecord;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 商品mdg特性值待申请记录表
 *
 * @author yangmingquan
 * @date 2025-06-30 15:45:42
 */
@Data
@ApiModel(value = "商品mdg特性值待申请记录表")
public class NeedsRequestPendingMdgRecordAddDTO {

    /**
     * recordId
     */
    @ApiModelProperty(value = "recordId")
    @NotNull(message = "记录Id不能为空!")
    private Long recordId;

    /**
     * 状态：0待申请、1申请中、2已通过、3已拒绝
     */
    @ApiModelProperty(value="状态：0待申请、1申请中、2已通过、3已拒绝")
    @NotBlank(message = "状态不能为空!")
    private String applyStatus;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;
}
