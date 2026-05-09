package com.cnpc.shop.standardcommodity.dto.needsrequest;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 需求填报-企业电商管理员审核表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Data
@ApiModel(value = "需求填报-企业电商管理员审核表")
public class NeedsRequestUpdateDataDTO {

    private Long id;

    /**
     * 审核状态
     */
    @ApiModelProperty(value="审核状态")
    private String submitState;

    /**
     * 审核状态
     */
    @ApiModelProperty(value="审核状态")
    private String submitStateNow;

    /**
     * 更新者
     */
    private String updateBy;

}
