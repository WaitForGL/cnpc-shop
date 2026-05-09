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
 * 物流轨迹
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Data
@TableName("tb_meta_logistics_tracking")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "物流轨迹")
public class MetaLogisticsTracking extends Model<MetaLogisticsTracking> {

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
     * 物流轨迹来源表id+来源
     */
    @ApiModelProperty(value="物流轨迹来源表id+来源")
    private String sourceEcpLogisticsTrackId;

    /**
     * 订单号或发票编号+来源
     */
    @ApiModelProperty(value="订单号或发票编号+来源")
    private String sourceEcpLogisticsNo;

    /**
     * 物流节点轨迹(动态信息)
     */
    @ApiModelProperty(value="物流节点轨迹(动态信息)")
    private String content;

    /**
     * 物流更新时间
     */
    @ApiModelProperty(value="物流更新时间")
    private LocalDateTime operateTime;

    /**
     * 操作员
     */
    @ApiModelProperty(value="操作员")
    private String operator;

    /**
     * 物流单号
     */
    @ApiModelProperty(value="物流单号")
    private String logisticsNumber;
}
