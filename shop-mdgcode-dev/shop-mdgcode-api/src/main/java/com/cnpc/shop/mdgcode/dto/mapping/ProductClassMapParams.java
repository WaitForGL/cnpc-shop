package com.cnpc.shop.mdgcode.dto.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zjw
 * @description 商品分类映射
 * @date Created in 2024/11/14 14:03
 */
@Data
public class ProductClassMapParams {
    /**
     * 第三方数据来源
     */
    @ApiModelProperty(value = "第三方数据来源")
    private String thirdPartySource;
    /**
     * 第三方商品分类
     */
    @ApiModelProperty(value = "第三方商品分类")
    private String thirdPartyCategory;
    /**
     * MDG分类编码
     */
    @ApiModelProperty(value = "MDG分类编码")
    private String mdgCode;
    /**
     * MDM分类编码
     */
    @ApiModelProperty(value = "MDM分类编码")
    private String mdmCode;

    /**
     * 查询编码参数
     */
    @ApiModelProperty(value = "MDM分类编码")
    private String queryCode;
    /**
     * 查询名称参数
     */
    @ApiModelProperty(value = "MDM分类编码")
    private String queryName;
}
