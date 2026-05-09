package com.cnpc.shop.thirdparty.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 
 *
 * @author yangmingquan
 * @date 2024-11-14 15:45:47
 */
@Data
@TableName("tb_mq_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "")
public class MqRecord extends Model<MqRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 版本号
     */
    @Version
    @ApiModelProperty(value="版本号")
    private Integer revision;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 创建日期
     */
    @ApiModelProperty(value="创建日期")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value="更新人")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    /**
     * 更新日期
     */
    @ApiModelProperty(value="更新日期")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 部门id
     */
    @ApiModelProperty(value="部门id")
    @TableField(fill = FieldFill.INSERT)
    private Integer deptId;

    /**
     * 租户id
     */
    @ApiModelProperty(value="租户id",hidden=true)
    @TableField(fill = FieldFill.INSERT)
    private Integer tenantId;

    /**
     * 删除标识
     */
    @ApiModelProperty(value="删除标识")
    @TableLogic
    private Integer delFlag;

    /**
     * md5唯一标识
     */
    @ApiModelProperty(value="md5唯一标识")
    private String md5;

    /**
     * 交换机
     */
    @ApiModelProperty(value="交换机")
    private String exchange;

    /**
     * 队列名称
     */
    @ApiModelProperty(value="队列名称")
    private String queue;

    /**
     * routing key
     */
    @ApiModelProperty(value="routing key")
    private String routingKey;

    /**
     * 消息体
     */
    @ApiModelProperty(value="消息体")
    private String message;

    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String state;

    /**
     * 消费次数
     */
    @ApiModelProperty(value="消费次数")
    private Integer purchasesNumber;

    /**
     * 异常消息
     */
    @ApiModelProperty(value="异常消息")
    private String exceptionMessage;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;
}