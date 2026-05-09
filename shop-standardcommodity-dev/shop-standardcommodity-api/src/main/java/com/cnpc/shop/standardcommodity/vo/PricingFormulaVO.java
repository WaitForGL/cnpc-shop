package com.cnpc.shop.standardcommodity.vo;

import com.cnpc.shop.standardcommodity.entity.AuditReferencePrice;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  商品定价公式落表VO
 * @date Created in 2024/12/4 8:43
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class PricingFormulaVO {

    /**
     * 公式名字
     */
    @ApiModelProperty(value="公式名字")
    private String formulaName;

    /**
     * 计算公式值 AVG MIN SUM
     */
    @ApiModelProperty(value="计算公式值 AVG MIN SUM")
    private String formulaValue;

    /**
     * 关联审核通过商品id
     */
    @ApiModelProperty(value = "关联审核通过商品id")
    private Long auditFinishedId;

    /**
     * 推荐价格
     */
    @ApiModelProperty(value = "推荐价格")
    private BigDecimal recommendedPrice;

    /**
     * 公式解析列表
     */
    @ApiModelProperty(value = "公式解析列表")
    private List<Object> formulaObjectList;

    /**
     * 参考价格链接列表
     */
    @ApiModelProperty(value = "参考价格链接列表")
    private List<AuditReferencePrice> referencePriceList;
}
