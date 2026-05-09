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
 * 订单商品信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Data
@TableName("tb_meta_order_goods")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单商品信息")
public class MetaOrderGoods extends Model<MetaOrderGoods> {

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
     * 订单商品来源表id+来源
     */
    @ApiModelProperty(value="订单商品来源表id+来源")
    private String sourceEcpOrderGoodsId;

    /**
     * 订单号+来源
     */
    @ApiModelProperty(value="订单号+来源")
    private String sourceEcpOrderNo;

    /**
     * 商品名称
     */
    @ApiModelProperty(value="商品名称")
    private String goodsName;

    /**
     * 商品sku
     */
    @ApiModelProperty(value="商品sku")
    private String goodsSku;

    /**
     * 商品数量
     */
    @ApiModelProperty(value="商品数量")
    private Integer goodsNumber;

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
     * 计量单位
     */
    @TableField(exist = false)
    @ApiModelProperty(value="计量单位")
    private String measurementUnit;

    /**
     * 物料编码
     */
    @TableField(exist = false)
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 物料描述
     */
    @TableField(exist = false)
    @ApiModelProperty(value="物料描述")
    private String materialDescription;

    /**
     * 已发货数量
     */
    @TableField(exist = false)
    @ApiModelProperty(value="已发货数量")
    private Integer shippedQuantity;

    /**
     * 待发货数量
     */
    @TableField(exist = false)
    @ApiModelProperty(value="待发货数量")
    private Integer pendingShipmentQuantity;

    /**
     * 退货数量
     */
    @TableField(exist = false)
    @ApiModelProperty(value="退货数量")
    private Integer returnedQuantity;

}
