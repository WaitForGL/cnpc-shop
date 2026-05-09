package com.cnpc.shop.thirdparty.api.dto.jd;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品评价
 *
 * @author zjw
 * @date 2024-11-05 08:35:38
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("商品评价")
public class ProductEvaluateDTO {
    /**
     * SkuId
     */
    @ApiModelProperty("SkuId")
    private Long skuId;
    /**
     * 平均分（总星数）
     */
    @ApiModelProperty("平均分（总星数）")
    private Integer averageScore;
    /**
     * 好评率
     */
    @ApiModelProperty("好评率")
    private Double goodRate;
    /**
     * 中评率
     */
    @ApiModelProperty("中评率")
    private Double generalRate;
    /**
     * 差评率
     */
    @ApiModelProperty("差评率")
    private Double poorRate;
}
