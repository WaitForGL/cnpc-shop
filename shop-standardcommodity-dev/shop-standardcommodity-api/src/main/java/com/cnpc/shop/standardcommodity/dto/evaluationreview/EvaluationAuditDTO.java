package com.cnpc.shop.standardcommodity.dto.evaluationreview;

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
public class EvaluationAuditDTO {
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
    @ApiModelProperty("审核状态：1.通过，2.存疑，-1会审驳回，-2评审前驳回")
    private String auditStatus;
    /**
     * 审核意见
     */
    @ApiModelProperty("审核意见")
    private String auditRemark;
}
