package com.cnpc.shop.standardcommodity.dto.needsrequest;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @title: InitialReviewTurnDownDTO
 * @Author: wangyangyang
 * @Data: 2025/2/21 10:26
 * @Version 1.0
 */
@Data
public class InitialReviewTurnDownDTO {

    /**
     * 拒绝原因
     */
    @NotBlank(message = "拒绝原因不能为空")
    @ApiModelProperty(value="拒绝原因")
    private String refusalCause;

    /**
     * 提报商品id集
     */
    @NotEmpty(message = "未勾选提报商品")
    @ApiModelProperty(value="提报商品id集")
    private List<Long> mainNeedRequestIds;
}
