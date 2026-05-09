package com.cnpc.shop.standardcommodity.dto.needsrequest;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 需求填报-企业电商管理员审核表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Data
@ApiModel(value = "需求填报-企业电商管理员审核表")
public class NeedsRequestAdminMergeAuditDTO {

    /**
     * 提报id集合
     */
    @ApiModelProperty(value = "被合并需求提报id集合")
    @NotNull(message = "被合并需求提报id集合不能为空!")
    @Size(min = 1,message = "最少选中一条")
    private List<Long> needsRequestIds;

    /**
     * id
     */
    @ApiModelProperty(value = "mainNeedsRequestId")
    @NotNull(message = "主数据id不能为空!")
    private Long mainNeedsRequestId;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String auditRemark;
}
