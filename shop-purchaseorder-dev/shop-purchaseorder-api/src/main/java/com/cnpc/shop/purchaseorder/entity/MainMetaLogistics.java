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
 * 全平台物流信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
@Data
@TableName("tb_main_meta_logistics")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "全平台物流信息")
public class MainMetaLogistics extends Model<MainMetaLogistics> {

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
     * 物流公司
     */
    @ApiModelProperty(value="物流公司")
    private String logisticsCompanyName;

    /**
     * 物流单号
     */
    @ApiModelProperty(value="物流单号")
    private String logisticsNumber;

    /**
     * 类型：1.订单物流，2.发票物流
     */
    @ApiModelProperty(value="类型：1.订单物流，2.发票物流")
    private String type;

    /**
     * 订单号或发票编号+来源
     */
    @ApiModelProperty(value="订单号或发票编号+来源")
    private String associatedIdentifier;

    /**
     * 数据来源
     */
    @ApiModelProperty(value="数据来源")
    private String dataSource;

    /**
     * 物流来源表id+来源
     */
    @ApiModelProperty(value="物流来源表id+来源")
    private String sourceEcpLogisticsId;

    /**
     * 配送时间
     */
    @ApiModelProperty(value = "配送时间")
    private LocalDateTime deliveryTime;

    /**
     * 签收时间
     */
    @ApiModelProperty(value = "签收时间")
    private LocalDateTime signTime;

}
