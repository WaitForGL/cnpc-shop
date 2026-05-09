package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author shichaochao
 * ClassName:PositionInfoVO.java
 * date:2022-12-05 18:42
 * Description: 职位信息视图
 */
@Setter
@Getter
@ToString
public class PositionInfoVO {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 岗位编码
     */
    @ApiModelProperty(value = "岗位编码")
    private String postCode;

    /**
     * 岗位名称
     */
    @ApiModelProperty(value = "岗位名称")
    private String postName;

    /**
     * 职级
     */
    @ApiModelProperty("职级")
    private String level;

    /**
     * 岗位描述
     */
    @ApiModelProperty(value = "岗位描述")
    private String postDetails;

    /**
     * 租户Id
     */
    @ApiModelProperty(value = "租户Id")
    private Integer tenantId;

    /**
     * 岗位标识
     */
    @ApiModelProperty(value = "岗位标识（0：地区公司负责人 1：地区公司经办人 2：地区公司会计核算岗 3：地区公司领导 4：总公司负责人 5：总公司经办人 6.总公司会计核算岗 7：总公司领导 ）")
    private String postIdentification;
}
