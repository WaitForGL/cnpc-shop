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
 * 物流签收信息表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Data
@TableName("tb_meta_logistics_sign")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "物流签收信息表")
public class MetaLogisticsSign extends Model<MetaLogisticsSign> {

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
     * 签收来源表id+来源
     */
    @ApiModelProperty(value="签收来源表id+来源")
    private String sourceEcpLogisticsSignId;

    /**
     * 订单号或发票编号+来源
     */
    @ApiModelProperty(value="订单号或发票编号+来源")
    private String sourceEcpLogisticsNo;

    /**
     * 快递公司
     */
    @ApiModelProperty(value="快递公司")
    private String expressName;

    /**
     * 快递时间
     */
    @ApiModelProperty(value="快递时间")
    private LocalDateTime expressTime;

    /**
     * 快递单号
     */
    @ApiModelProperty(value="快递单号")
    private String expressNo;

    /**
     * 配送时间
     */
    @ApiModelProperty(value="配送时间")
    private LocalDateTime deliverTime;

    /**
     * 签收时间
     */
    @ApiModelProperty(value="签收时间")
    private LocalDateTime receiveTime;

    /**
     * 签收信息
     */
    @ApiModelProperty(value="签收信息")
    private String receiveDesc;

    /**
     * 快递员
     */
    @ApiModelProperty(value="快递员")
    private String deliver;

    /**
     * 物流单号
     */
    @ApiModelProperty(value="物流单号")
    private String logisticsNumber;
}
