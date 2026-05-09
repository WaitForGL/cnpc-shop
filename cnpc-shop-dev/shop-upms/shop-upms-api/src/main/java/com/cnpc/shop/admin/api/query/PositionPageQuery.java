package com.cnpc.shop.admin.api.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author shichaochao
 * ClassName:PositionPageQuery.java
 * date:2022-12-05 18:44
 * Description: 职位信息分页查询过滤条件
 */
@Setter
@Getter
@ToString
public class PositionPageQuery {

    /**
     * 职位编码
     */
    @ApiModelProperty("职位编码")
    private String postCode;

    /**
     * 职位名称
     */
    @ApiModelProperty(value="职位名称")
    private String postName;

    /**
     * 职级
     */
    @ApiModelProperty("职级")
    private String level;
}
