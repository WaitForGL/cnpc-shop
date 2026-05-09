package com.cnpc.shop.standardcommodity.dto.operationbatchpublish;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * @author gongzhenhuan
 * @date 2025-02-19
 */
@Data
public class OperationBatchPublishAddDTO {

    /**
     * 发布批次code
     */
    @ApiModelProperty(value="发布批次code")
    @NotBlank(message = "发布批次code不能为空！")
    private String batchCode;

    /**
     * 发布批次名称
     */
    @ApiModelProperty(value="发布批次名称")
    @NotBlank(message = "发布批次名称不能为空！")
    private String batchName;

    /**
     * 需求评审批次列表
     */
    @ApiModelProperty(value="需求评审批次列表")
    private List<String> evaluationBatchCodes;

    /**
     * 调价批次列表
     */
    @ApiModelProperty(value="调价批次列表")
    private List<String> adjustBatchCodes;
}
