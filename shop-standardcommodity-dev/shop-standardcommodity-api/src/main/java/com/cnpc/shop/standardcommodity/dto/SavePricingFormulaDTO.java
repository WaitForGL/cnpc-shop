package com.cnpc.shop.standardcommodity.dto;

import com.cnpc.shop.standardcommodity.entity.AuditReferencePrice;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  商品定价公式落表dto
 * @date Created in 2024/12/4 8:43
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class SavePricingFormulaDTO {

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value="mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * mdm分类编码
     */
    @ApiModelProperty(value="mdm分类编码")
    private String mdmCatCode;

    /**
     * 参考价格链接列表
     */
    @ApiModelProperty(value = "参考价格链接列表")
    private List<AuditReferencePrice> referencePriceList;
}
