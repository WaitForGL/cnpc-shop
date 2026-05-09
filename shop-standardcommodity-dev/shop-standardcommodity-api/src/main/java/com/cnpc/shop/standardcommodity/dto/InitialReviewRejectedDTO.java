package com.cnpc.shop.standardcommodity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @title: InitialReviewRejectedDTO
 * @Author: wangyangyang
 * @Data: 2025/2/20 9:23
 * @Version 1.0
 */
@Data
public class InitialReviewRejectedDTO {

    /**
     * 驳回意见
     */
    @NotBlank(message = "驳回意见不能为空")
    @ApiModelProperty(value="驳回意见")
    private String finalRejection;

    /**
     * 提报商品id集
     */
    @NotEmpty(message = "未勾选提报商品")
    @ApiModelProperty(value="提报商品id集")
    private List<Long> mainNeedRequestIds;


}
