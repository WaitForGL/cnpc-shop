package com.cnpc.shop.standardcommodity.dto.adjustevaluationreview;

import com.cnpc.shop.admin.api.vo.UserVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author zjw
 * @description 创建调价评审DTO
 * @date Created in 2025/02/18 16:16
 */
@Data
public class CreateAdjustEvaluationDTO {
    /**
     * 调价批次号
     */
    @NotBlank(message = "调价批次号不能为空")
    @ApiModelProperty(value = "调价批次号")
    private String adjustBatchCode;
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
     * 调价业务商品ids
     */
    @NotEmpty(message = "请选择商品数据！")
    @ApiModelProperty("调价业务商品ids")
    private List<Long> adjustNeedsRequestIds;
    /**
     * 评审人员列表
     */
    @NotEmpty(message = "请选择评审人员！")
    @ApiModelProperty("评审人员列表")
    private List<UserVO> evaluationUsers;
    /**
     * 评审时间
     */
    @NotNull(message = "评审时间不能为空！")
    @ApiModelProperty("评审时间")
    private LocalDateTime evaluationTime;

}
