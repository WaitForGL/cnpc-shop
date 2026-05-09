package com.cnpc.shop.mdgcode.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 属性特征
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
@Data
@ApiModel(value = "属性特征值")
public class AttributiveValueDTO {

    /**
     * 联系人主键
     */
    @ApiModelProperty(value="联系人主键")
    private String id;

    /**
     * 属性特征编码
     */
    @ApiModelProperty(value="属性特征编码")
    private String attrCode;

    /**
     * 属性值
     */
    @ApiModelProperty(value="属性值")
    private String attrValue;

    /**
     * 属性值描述zh
     */
    @ApiModelProperty(value="属性值描述zh")
    private String attrValueDescriptionZh;

    /**
     * 属性值描述
     */
    @ApiModelProperty(value="属性值描述en")
    private String attrValueDescriptionEn;

    /**
     * 属性值说明
     */
    @ApiModelProperty(value="属性值说明")
    private String attrValueExplain;

    /**
     * 品类编码
     */
    @ApiModelProperty(value="品类编码")
    private String catCode;

}
