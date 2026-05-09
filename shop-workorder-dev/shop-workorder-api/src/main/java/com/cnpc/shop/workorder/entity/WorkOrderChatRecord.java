package com.cnpc.shop.workorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 工单聊天记录表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Data
@TableName("tb_work_order_chat_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "工单聊天记录表")
public class WorkOrderChatRecord extends Model<WorkOrderChatRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键")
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
     * 关联工单id
     */
    @ApiModelProperty(value="关联工单id")
    private Long workOrderId;

    /**
     * 发送人
     */
    @ApiModelProperty(value="发送人")
    private String sender;

    /**
     * 发送者类型 1:客户 2:工程师
     */
    @ApiModelProperty(value="发送者类型 1:客户 2:工程师")
    private String senderType;

    /**
     * 接收人
     */
    @ApiModelProperty(value="接收人")
    private String recipient;

    /**
     * 聊天消息内容
     */
    @ApiModelProperty(value="聊天消息内容")
    private String message;

    /**
     * 消息发送时间
     */
    @ApiModelProperty(value="消息发送时间")
    private LocalDateTime sendTime;

    /**
     * 是否已读1:已读 2:未读
     */
    @ApiModelProperty(value="是否已读1:已读 2:未读")
    private String isRead;

    /**
     * 消息类型（0.标识为已读消息，1.聊天消息，2.工单请求提交用户确认，3.工单用户确认已解决，4.工单用户确认未解决，5.投诉单专员确认诉求生效，6.投诉单专员关闭工单，确认不是投诉。7.投诉单客户确认已解决）
     */
    @ApiModelProperty(value="消息类型（0.标识为已读消息，1.聊天消息，2.工单请求提交用户确认，3.工单用户确认已解决，4.工单用户确认未解决，5.投诉单专员确认诉求生效，6.投诉单专员关闭工单，确认不是投诉。7.投诉单客户确认已解决）")
    private String messageType;

    /**
     * 是否系统消息1:是，0:不是
     */
    @ApiModelProperty(value="是否系统消息1:是，0:不是")
    private String isSystemMessage;

    /**
     * 发送人名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "发送人名称")
    private String senderName;

    /**
     * 接收人名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value="接收人名称")
    private String recipientName;

    /**
     * 投诉单诉求确认日期
     */
    @TableField(exist = false)
    @ApiModelProperty(value="投诉单诉求确认日期")
    private LocalDateTime confirmationClaimDate;

    /**
     * 投诉生效日期
     */
    @TableField(exist = false)
    @ApiModelProperty(value="投诉生效日期")
    private LocalDateTime complaintEffectiveDate;
}
