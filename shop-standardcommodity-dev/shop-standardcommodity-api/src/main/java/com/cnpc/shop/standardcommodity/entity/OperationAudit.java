package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 业务审核扩展信息表
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:34
 */
@Data
@TableName("tb_operation_audit")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务审核扩展信息表")
public class OperationAudit extends Model<OperationAudit> {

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
     * 电商运营专员id
     */
    @ApiModelProperty(value="电商运营专员id")
    private Integer undertakerPreId;

    /**
     * 电商运营专员简称
     */
    @ApiModelProperty(value="电商运营专员简称")
    private String undertakerPreName;

    /**
     * 电商运营专员全名
     */
    @ApiModelProperty(value="电商运营专员全名")
    private String undertakerPreFullName;

    /**
     * 电商运营专员审核时间
     */
    @ApiModelProperty(value="电商运营专员审核时间")
    private LocalDateTime undertakerPreTime;

    /**
     * 品类组审核意见
     */
    @ApiModelProperty(value="品类组审核意见")
    private String undertakerPreAuditRemark;

    /**
     * 运营人员备注
     */
    @ApiModelProperty(value="运营人员备注")
    private String operationRemark;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核时间")
    private LocalDateTime auditTime;

    /**
     * 电商运营专员审核备注
     */
    @ApiModelProperty(value="电商运营专员审核备注")
    private String auditRemark;

    /**
     * 电商运营专员id
     */
    @ApiModelProperty(value="电商运营专员id")
    private Integer undertakerId;

    /**
     * 电商运营专员简称
     */
    @ApiModelProperty(value="电商运营专员简称")
    private String undertakerName;

    /**
     * 电商运营专员全名
     */
    @ApiModelProperty(value="电商运营专员全名")
    private String undertakerFullName;

    /**
     * 电商运营专员审核时间
     */
    @ApiModelProperty(value="电商运营专员审核时间")
    private LocalDateTime undertakerTime;

    /**
     * 导出批次时间
     */
    @ApiModelProperty(value="导出批次时间")
    private LocalDateTime exportBatchTime;

    /**
     * 申请表id
     */
    @ApiModelProperty(value="申请表id")
    private Long needsRequestId;

    /**
     * 驳回意见
     */
    @ApiModelProperty(value="驳回意见")
    private String finalRejection;

    /**
     * 组长单位初审驳回人
     */
    @ApiModelProperty(value="组长单位初审驳回人")
    private String firstInstanceRejection;

    /**
     * 评审批次code
     */
    @ApiModelProperty(value="评审批次code")
    private String evaluationBatchCode;

    /**
     * 评审批次名称
     */
    @ApiModelProperty(value="评审批次名称")
    private String evaluationBatchName;

    /**
     * 最终评审状态:0.处理中，1.通过，2.存疑，3.驳回后再次提交待处理
     */
    @ApiModelProperty(value="最终评审状态:0.处理中，1.通过，2.存疑，3.驳回后再次提交待处理")
    private String evaluationState;

    /**
     * 评审批次内编号
     */
    @ApiModelProperty(value="评审批次内编号")
    private Integer evaluationInBatchNo;

    /**
     * 复审人员username
     */
    @ApiModelProperty(value="复审人员username")
    private String reviewUserName;

    /**
     * 复审人员全名
     */
    @ApiModelProperty(value="复审人员全名")
    private String reviewUserFullName;

    /**
     * 复审时间
     */
    @ApiModelProperty(value="复审时间")
    private LocalDateTime reviewTime;

    /**
     * 排重是否完成【0否 1是】
     */
    @ApiModelProperty(value="排重是否完成【0否 1是】")
    private String deduplicationCompleted;

    /**
     * 是否需要局级单位多级审核【0否 1是】
     */
    @ApiModelProperty(value="是否需要局级单位多级审核【0否 1是】")
    private String whetherRegulationsReview;

    /**
     * 局级单位多级审核时间
     */
    @ApiModelProperty(value="局级单位多级审核时间")
    private LocalDateTime regulationsReviewTime;

    /**
     * 局级单位多级审核username
     */
    @ApiModelProperty(value="局级单位多级审核username")
    private String regulationsReviewUserName;

    /**
     * 局级单位多级审核fullname
     */
    @ApiModelProperty(value="局级单位多级审核fullname")
    private String regulationsReviewFullName;

    /**
     * 局级单位多级审核状态
     */
    @ApiModelProperty(value="局级单位多级审核状态")
    private String regulationsReviewState;

    /**
     * 局级单位多级审核层级
     */
    @ApiModelProperty(value="局级单位多级审核层级")
    private Integer regulationsReviewLevel;

//    /**
//     * 最终被委托人username
//     */
//    @ApiModelProperty(value="最终被委托人username")
//    private String finalTrusteeUserName;
//
//    /**
//     * 最终被委托人姓名
//     */
//    @ApiModelProperty(value="最终被委托人姓名")
//    private String finalTrusteeFullName;
//
//    /**
//     * 委托时间
//     */
//    @ApiModelProperty(value="委托时间")
//    private LocalDateTime trusteeTime;

    /**
     * 品类组多级审核时间
     */
    @ApiModelProperty(value="品类组多级审核时间")
    private LocalDateTime undertakerPreReviewTime;

    /**
     * 品类组多级审核username
     */
    @ApiModelProperty(value="品类组多级审核username")
    private String undertakerPreReviewUserName;

    /**
     * 品类组多级审核fullname
     */
    @ApiModelProperty(value="品类组多级审核fullname")
    private String undertakerPreReviewFullName;

    /**
     * 品类组多级审核层级
     */
    @ApiModelProperty(value="品类组多级审核层级")
    private Integer undertakerPreReviewLevel;

    /**
     * 品类组多级审核状态
     */
    @ApiModelProperty(value="品类组多级审核状态")
    private String undertakerPreReviewState;

    /**
     * 运营人员前置是否需要多级审核【0否 1是】
     */
    @ApiModelProperty(value="运营人员前置是否需要多级审核【0否 1是】")
    private String whetherUndertakerPreReview;

    /**
     * 品类组多级审核最终是否有异议：0否 1是
     */
    @ApiModelProperty(value="品类组多级审核最终是否有异议：0否 1是")
    private String undertakerPreReviewDoubt;

//
//    /**
//     * 评审意见
//     */
//    @ApiModelProperty(value="评审意见")
//    private String evaluationRemark;
//
//    /**
//     * 评审成员id
//     */
//    @ApiModelProperty(value="评审成员id")
//    private Integer evaluationUserId;
//
//    /**
//     * 评审成员
//     */
//    @ApiModelProperty(value="评审成员")
//    private String evaluationUserName;
//
//    /**
//     * 评审成员
//     */
//    @ApiModelProperty(value="评审成员")
//    private String evaluationUserFullName;
//
//    /**
//     * 评审时间
//     */
//    @ApiModelProperty(value="评审时间")
//    private LocalDateTime evaluationTime;

    /**
     * 物装部通过(0否1是2已拒绝)
     */
    @ApiModelProperty(value="物装部通过(0否1是2已拒绝)")
    private String equipmentApproved;

    /**
     * 物装部通过操作人
     */
    @ApiModelProperty(value="物装部通过操作人")
    private String equipmentApprovedUserName;

    /**
     * 物装部通过操作人全名
     */
    @ApiModelProperty(value="物装部通过操作人全名")
    private String equipmentApprovedFullName;

    /**
     * 物装部通过操作时间
     */
    @ApiModelProperty(value="物装部通过操作时间")
    private LocalDateTime equipmentApprovedTime;
}
