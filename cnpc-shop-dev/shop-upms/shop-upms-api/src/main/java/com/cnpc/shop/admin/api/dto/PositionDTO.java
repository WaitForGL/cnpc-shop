package com.cnpc.shop.admin.api.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;

/**
 * @author shichaochao
 * ClassName:PositionDTO.java
 * date:2022-12-05 18:42
 * Description: 职位信息DTO
 */
@Setter
@Getter
@ToString
public class PositionDTO {
    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 职位名称
     */
    @NotBlank(message = "职位名称不能为空")
    @ApiModelProperty(value = "职位名称")
    private String postName;

    /**
     * 职级
     */
    @NotBlank(message = "职级不能为空")
    @ApiModelProperty("职级")
    private String level;

    /**
     * 描述
     */
    @ApiModelProperty(value = "描述")
    private String postDetails;

    /**
     * 岗位标识
     */
    @ApiModelProperty(value = "岗位标识（0：地区公司负责人 1：地区公司经办人 2：地区公司会计核算岗 3：地区公司领导 4：总公司负责人 5：总公司经办人 6.总公司会计核算岗 7：总公司领导 ）")
    private String postIdentification;
}
