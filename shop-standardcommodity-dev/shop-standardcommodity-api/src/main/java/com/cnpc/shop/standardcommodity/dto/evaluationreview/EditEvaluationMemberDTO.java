package com.cnpc.shop.standardcommodity.dto.evaluationreview;

import com.cnpc.shop.standardcommodity.entity.EvaluationBatchMember;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author lxt
 * @description 修改评审DTO
 */
@Data
public class EditEvaluationMemberDTO {
    /**
     * 评审批次编号
     */
    @NotBlank(message = "评审批次编号不能为空")
    @ApiModelProperty(value = "评审批次编号")
    private String evaluationBatchCode;

    /**
     * 评审人员列表
     */
    @ApiModelProperty("评审人员列表")
    @NotEmpty(message = "评审人员列表不能为空!")
    private List<EvaluationBatchMember> evaluationUsers;
}
