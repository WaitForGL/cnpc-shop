package com.cnpc.shop.standardcommodity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author Created by liu2Yuan
 * @description  特征值成员
 * @date Created in 2024/12/5 15:15
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class AttributiveValueMember implements Serializable {

    /**
     * 属性特征编码
     */
    @ApiModelProperty(value="属性特征编码")
    private String attrCode;

    /**
     * 属性特征名称
     */
    @ApiModelProperty(value="属性特征名称")
    private String attrName;

    /**
     * 属性值
     */
    @ApiModelProperty(value="属性值")
    private String attrValue;

    /**
     * 属性特征级数
     */
    @ApiModelProperty(value="属性特征级数")
    private Integer attrLevel;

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
     * 运营人员mdg其他备注
     */
    @ApiModelProperty(value="运营人员mdg其他备注")
    private String mdgOperationRemark;
}
