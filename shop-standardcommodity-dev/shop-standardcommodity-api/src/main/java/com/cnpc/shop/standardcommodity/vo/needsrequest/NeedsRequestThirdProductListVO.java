package com.cnpc.shop.standardcommodity.vo.needsrequest;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 第三方商品关联信息
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Data
@ApiModel(value = "第三方商品关联信息")
public class NeedsRequestThirdProductListVO  {

    /**
     * 第三方商品表id
     */
    @ApiModelProperty(value="第三方商品表id")
    private String thirdPartyProductId;

    /**
     * 商品id
     */
    @ApiModelProperty(value="商品id")
    private String wareId;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    private String wareName;

    /**
     * 规格型号
     */
    @ApiModelProperty(value = "规格型号")
    private String param;

    /**
     * 规格型号json
     */
    @ApiModelProperty(value = "规格型号json")
    private String paramJson;

    /**
     * 商品分类编码(652;829;854)
     */
    @ApiModelProperty(value = "商品分类编码(652;829;854)")
    private String category;

    /**
     * 商品分类名称(计算机及电子信息产品;计算机附属设备;输入设备;卡片阅读机)
     */
    @ApiModelProperty(value = "商品分类名称(计算机及电子信息产品;计算机附属设备;输入设备;卡片阅读机)")
    private String categoryName;

    /**
     * 商品主图
     */
    @ApiModelProperty(value = "商品主图")
    private String imagePath;

    /**
     * 品牌名称
     */
    @ApiModelProperty(value = "品牌名称")
    private String brandName;

    /**
     * 计量单位
     */
    @ApiModelProperty(value = "计量单位")
    private String saleUnit;

    /**
     * 包装清单
     */
    @ApiModelProperty(value = "包装清单")
    private String wareQd;

    /**
     * 数据来源
     */
    @ApiModelProperty(value = "数据来源")
    private String source;

    /**
     * 价格
     */
    @ApiModelProperty(value = "价格")
    private BigDecimal price;

}
