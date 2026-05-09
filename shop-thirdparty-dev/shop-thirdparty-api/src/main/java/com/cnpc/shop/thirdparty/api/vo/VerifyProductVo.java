package com.cnpc.shop.thirdparty.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @program: shop-thirdparty
 * @description: 下单前校验商品
 * @author: zhangchenb
 * @create: 2024-12-04 10:23
 **/
@Data
@Accessors(chain = true)
public class VerifyProductVo {
    /**
     *商品编码
     */
    @ApiModelProperty(value="商品编码")
    private Long skuId;

    /**
     *商品名称
     */
    @ApiModelProperty(value="商品名称")
    private String name;

    /**
     *是否可售
     */
    @ApiModelProperty(value="是否可售")
    private Integer saleState;

    /**
     *是否可开专票
     */
    @ApiModelProperty(value="是否可开专票")
    private Integer isCanVAT;

    /**
     *无理由退货类型
     * 0,1,2,3,4,5,6,7,8.
     * 0、3：不支持7天无理由退货；
     * 1、5、8或null：支持7天无理由退货；
     * 2：支持90天无理由退货；
     * 4、7：支持15天无理由退货；
     * 6：支持30天无理由退货；
     * （提示客户取到其他枚举值，无效）
     */
    @ApiModelProperty(value="无理由退货类型")
    private Integer noReasonToReturn;

    /**
     *无理由退货文案类型
     * null：文案空；
     * 0：文案空；
     * 1：支持7天无理由退货；
     * 2：支持7天无理由退货（拆封后不支持）；
     * 3：支持7天无理由退货（激活后不支持）
     * 4：支持7天无理由退货（使用后不支持）；
     * 5：支持7天无理由退货（安装后不支持）；
     * 12：支持15天无理由退货；
     * 13：支持15天无理由退货（拆封后不支持）；
     * 14：支持15天无理由退货（激活后不支持）；
     * 15：支持15天无理由退货（使用后不支持）；
     * 16：支持15天无理由退货（安装后不支持）；
     * 22：支持30天无理由退货；
     * 23：支持30天无理由退货（安装后不支持）；
     * 24：支持30天无理由退货（拆封后不支持）；
     * 25：支持30天无理由退货（使用后不支持）；
     * 26：支持30天无理由退货（激活后不支持）；
     * （提示客户取到其他枚举值，无效)
     */
    @ApiModelProperty(value="无理由退货文案类型")
    private Integer thwa;
}

