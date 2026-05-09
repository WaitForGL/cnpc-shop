package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品批次记录表
 *
 * @author yangmingquan
 * @date 2025-08-14 17:27:43
 */
@Data
@TableName("tb_product_batch_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商品批次记录表")
public class ProductBatchLog extends Model<ProductBatchLog> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    private String createdBy;
    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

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
    @ApiModelProperty(value = "乐观锁")
    @Version
    private Integer revision;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * mdm标准商品库Id
     */
    @ApiModelProperty(value="mdm标准商品库Id")
    private String mdmEsId;

    /**
     * 类型：1.需求   2.调价
     */
    @ApiModelProperty(value="类型：1.需求   2.调价")
    private String type;

    /**
     * 调价批次号
     */
    @ApiModelProperty(value="调价批次号")
    private String batchCode;

    /**
     * 评审批次code
     */
    @ApiModelProperty(value="评审批次code")
    private String evaluationBatchCode;

    /**
     * 发布批次code
     */
    @ApiModelProperty(value="发布批次code")
    private String publishBatchCode;

    /**
     * 调价前价格
     */
    @ApiModelProperty(value="调价前价格")
    private BigDecimal beforePrice;

    /**
     * 调价后价格
     */
    @ApiModelProperty(value="调价后价格")
    private BigDecimal afterPrice;

    /**
     *
     */
    @ApiModelProperty(value="调价比率")
    @TableField(exist = false)
    private String priceRate;

}
