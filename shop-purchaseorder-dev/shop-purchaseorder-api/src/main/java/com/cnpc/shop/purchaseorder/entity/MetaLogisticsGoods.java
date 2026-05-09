package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单物流商品表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Data
@TableName("tb_meta_logistics_goods")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单物流商品表")
public class MetaLogisticsGoods extends Model<MetaLogisticsGoods> {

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
     * 物流商品来源表id+来源
     */
    @ApiModelProperty(value="物流商品来源表id+来源")
    private String sourceEcpLogisticsGoodsId;

    /**
     * 订单号或发票编号+来源
     */
    @ApiModelProperty(value="订单号或发票编号+来源")
    private String sourceEcpLogisticsNo;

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
     * 物流单号
     */
    @ApiModelProperty(value="物流单号")
    private String logisticsNumber;
}
