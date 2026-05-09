package com.cnpc.shop.standardcommodity.dto.adjustevaluationreview;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author zjw
 * @description 创建评审DTO
 * @date Created in 2025/02/18 16:16
 */
@Data
public class AdjustEvaluationAuditDTO {
    /**
     * 评审批次编号
     */
    @NotBlank(message = "评审批次编号不能为空！")
    @ApiModelProperty(value = "评审批次编号")
    private String evaluationBatchCode;
    /**
     * 评审业务id
     */
    @NotEmpty(message = "请选择业务！")
    @ApiModelProperty("评审业务id")
    private List<Long> needsRequestIds;
    /**
     * 审核状态
     */
    @NotBlank(message = "审核状态不能为空！")
    @ApiModelProperty("审核状态：0.下架，1.上架")
    private String auditStatus;

    /**
     * 审核意见
     */
    @ApiModelProperty("审核意见")
    private String auditRemark;

    /**
     * 调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他
     */
    @ApiModelProperty(value="调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    private String evaluationDelistingRemark;
}
