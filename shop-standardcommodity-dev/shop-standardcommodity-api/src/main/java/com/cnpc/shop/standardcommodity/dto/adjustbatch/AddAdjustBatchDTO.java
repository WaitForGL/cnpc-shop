package com.cnpc.shop.standardcommodity.dto.adjustbatch;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 新增调价批次dto
 * @author zjw
 * @description 创建评审DTO
 * @date Created in 2025/02/18 16:16
 */
@Data
public class AddAdjustBatchDTO {
    /**
     * 调价批次编号
     */
    @NotBlank(message = "调价批次编号不能为空")
    @ApiModelProperty(value = "调价批次编号")
    private String batchCode;

    /**
     * 调价批次名称
     */
    @NotBlank(message = "调价批次名称不能为空")
    @ApiModelProperty(value = "调价批次名称")
    private String batchName;

    /**
     * 发布批次列表
     */
    @ApiModelProperty(value = "发布批次列表")
    private List<String> publishCodes;

    /**
     * 导入发布批次列表
     */
    @ApiModelProperty(value = "导入发布批次列表")
    private List<String> importPublishCodes;
}
