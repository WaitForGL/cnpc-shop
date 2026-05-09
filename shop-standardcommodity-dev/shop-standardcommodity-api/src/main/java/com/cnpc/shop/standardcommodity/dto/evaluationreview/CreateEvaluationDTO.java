package com.cnpc.shop.standardcommodity.dto.evaluationreview;

import com.cnpc.shop.standardcommodity.entity.EvaluationBatchMember;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author zjw
 * @description 创建评审DTO
 * @date Created in 2025/02/18 16:16
 */
@Data
public class CreateEvaluationDTO {
    /**
     * 评审批次名称
     */
    @NotBlank(message = "评审批次名称不能为空")
    @ApiModelProperty(value = "评审批次名称")
    private String evaluationName;
    /**
     * 评审批次编号
     */
    @NotBlank(message = "评审批次编号不能为空")
    @ApiModelProperty(value = "评审批次编号")
    private String evaluationBatchCode;
    /**
     * 评审业务ids
     */
    @NotEmpty(message = "请选择业务数据！")
    @ApiModelProperty("评审业务ids")
    private List<Long> needsRequestIds;
    /**
     * 评审人员列表
     */
    @ApiModelProperty("评审人员列表")
    private List<EvaluationBatchMember> evaluationUsers;
    /**
     * 评审时间
     */
    @NotNull(message = "评审时间不能为空！")
    @ApiModelProperty("评审时间")
    private LocalDateTime evaluationTime;

}
