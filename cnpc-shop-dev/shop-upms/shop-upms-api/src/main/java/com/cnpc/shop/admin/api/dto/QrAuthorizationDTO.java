package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;

/**
 * @author shichaochao
 * ClassName:QrAuthorizationDTO.java
 * date:2022-10-27 16:49
 * Description: 二维码授权DTO
 */
@Setter
@Getter
@ToString
public class QrAuthorizationDTO {
    /**
     * 唯一码
     */
    @NotBlank(message = "id不能为空")
    @ApiModelProperty(value = "主键")
    private String id;

    /**
     * 意图 AGREE同意 REJECT拒绝
     */
    @NotBlank(message = "意图不能为空")
    @ApiModelProperty(value = "意图 AGREE同意 REJECT拒绝 SCANNED扫码")
    private String intention;
}
