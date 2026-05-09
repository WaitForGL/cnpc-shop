package com.cnpc.shop.standardcommodity.vo;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EvaluationReviewRecordVO {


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
     * 创建人名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "创建人名称")
    private String createdByName;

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
     * 评审批次code
     */
    @ApiModelProperty(value="评审批次code")
    private String evaluationBatchCode;

    /**
     * 业务表id
     */
    @ApiModelProperty(value="业务表id")
    private Long needRequestId;

    /**
     * 审核操作:1.通过，2.存疑，-1会审驳回
     */
    @ApiModelProperty(value="审核操作:1.通过，2.存疑，-1会审驳回")
    private String auditState;

    /**
     * 操作时间
     */
    @ApiModelProperty(value="操作时间")
    private LocalDateTime operationTime;

    /**
     * 评审意见
     */
    @ApiModelProperty(value="评审意见")
    private String evaluationRemark;

    /**
     * 用户id
     */
    @ApiModelProperty(value="用户id")
    private Integer userId;

    /**
     * 用户名
     */
    @ApiModelProperty(value="用户名")
    private String userName;

    /**
     * 用户中文名
     */
    @ApiModelProperty(value="用户中文名")
    private String userFullName;

    /**
     * 员工编号
     */
    @ApiModelProperty(value="员工编号")
    private String memberUserNumber;

    /**
     * 评审成员表id(如果为空，则是工装部评审)
     */
    @ApiModelProperty(value="评审成员表id(如果为空，则是工装部评审)")
    private Long memberId;

    /**
     * 人员类型：0.工装部会审，1.管理小组(专家) 2工程与物装管理部
     */
    @ApiModelProperty(value="人员类型：0.工装部会审，1.管理小组(专家) 2工程与物装管理部")
    private String memberType;

    /**
     * 采购申请表id
     */
    @ApiModelProperty(value="采购申请表id")
    private Long needsRequestId;

    /**
     * 采购申请表id
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;



}
