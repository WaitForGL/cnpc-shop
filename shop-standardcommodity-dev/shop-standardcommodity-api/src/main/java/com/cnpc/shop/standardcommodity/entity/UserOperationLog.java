package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户操作记录表
 *
 * @author yangmingquan
 * @date 2025-08-12 10:59:18
 */
@Data
@TableName("tb_user_operation_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "用户操作记录表")
public class UserOperationLog extends Model<UserOperationLog> {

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
     * 操作用户ID
     */
    @ApiModelProperty(value="操作用户ID")
    private Integer userId;

    /**
     * 操作用户名
     */
    @ApiModelProperty(value="操作用户名")
    private String username;

    /**
     * 操作类型：新增/更新/删除/查询
     */
    @ApiModelProperty(value="操作类型：新增/更新/删除/查询")
    private String operationType;

    /**
     * 操作对象类型：用户表/订单表
     */
    @ApiModelProperty(value="操作对象类型：用户表/订单表")
    private String objectType;

    /**
     * 被操作对象ID
     */
    @ApiModelProperty(value="被操作对象ID")
    private String objectId;

    /**
     * 操作前数据
     */
    @ApiModelProperty(value="操作前数据")
    private String beforeData;

    /**
     * 操作后数据
     */
    @ApiModelProperty(value="操作后数据")
    private String afterData;

    /**
     * 操作时间
     */
    @ApiModelProperty(value="操作时间")
    private LocalDateTime operationTime;

    /**
     * 操作IP地址
     */
    @ApiModelProperty(value="操作IP地址")
    private String ipAddress;

    /**
     * 客户端信息
     */
    @ApiModelProperty(value="客户端信息")
    private String userAgent;

    /**
     * 操作状态：0-失败，1-成功
     */
    @ApiModelProperty(value="操作状态：0-失败，1-成功")
    private String status;

    /**
     * 错误信息
     */
    @ApiModelProperty(value="错误信息")
    private String errorMsg;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

}
