package com.cnpc.shop.mdgcode.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  折扣率分页查询条件
 * @date Created in 2024/12/20 10:02
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class MdmDiscountPageQuery {

    /**
     * 物资分类
     */
    @ApiModelProperty(value="物资分类")
    private String goodsCategoryName;

    /**
     * 大类
     */
    @ApiModelProperty(value="大类")
    private String largeCategoryName;

    /**
     * 中类
     */
    @ApiModelProperty(value="中类")
    private String middleCategoryName;

    /**
     * 小类
     */
    @ApiModelProperty(value="小类")
    private String subclassCategoryName;

    /**
     * 分类编码
     */
    @ApiModelProperty(value="分类编码")
    private String catCode;

    /**
     * 第三方数据来源
     */
    @ApiModelProperty(value="第三方数据来源")
    private String thirdPartySource;

    /**
     * 批次编号
     */
    @ApiModelProperty(value="批次编号")
    private String batchCode;

    /**
     * 包名
     */
    @ApiModelProperty(value="包名")
    private String packageName;

    /**
     * id列表
     */
    @ApiModelProperty(value = "id列表")
    private List<String> ids;
}
