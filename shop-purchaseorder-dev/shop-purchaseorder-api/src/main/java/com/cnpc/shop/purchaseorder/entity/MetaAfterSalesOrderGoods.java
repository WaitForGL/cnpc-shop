package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单的售后单-商品信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Data
@TableName("tb_meta_after_sales_order_goods")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单的售后单-商品信息")
public class MetaAfterSalesOrderGoods extends Model<MetaAfterSalesOrderGoods> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value = "delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "租户id", hidden = true)
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value = "乐观锁")
    private Integer revision;

    /**
     * 售后商品来源表id+来源
     */
    @ApiModelProperty(value="售后商品来源表id+来源")
    private String sourceEcpSalesGoodsId;

    /**
     * 售后单号+来源
     */
    @ApiModelProperty(value="售后单号+来源")
    private String sourceEcpSalesOrderNo;

    /**
     * 商品sku
     */
    @ApiModelProperty(value="商品sku")
    private String goodsSku;

    /**
     * 商品数量
     */
    @ApiModelProperty(value="商品数量")
    private Integer goodsNum;

    /**
     * 商品价格
     */
    @ApiModelProperty(value="商品价格")
    private BigDecimal goodsPrice;

    /**
     * 物料编码（26码）
     */
    @ApiModelProperty(value="物料编码（26码）")
    private String itemCode;

    /**
     * cnpc物料编码
     */
    @ApiModelProperty(value="cnpc物料编码")
    private String cnpcMaterialCode;

    /**
     * 商品名称
     */
    @ApiModelProperty(value="商品名称")
    private String goodsName;
}