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
 * 调价-评审意见表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Data
@TableName("tb_adjust_evaluation_review_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "调价-评审意见表")
public class AdjustEvaluationReviewRecord extends Model<AdjustEvaluationReviewRecord> {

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
     * 操作:0.下架，1.上架
     */
    @ApiModelProperty(value="操作:0.下架，1.上架")
    private String auditState;

    /**
     * 调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他
     */
    @ApiModelProperty(value="调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    private String evaluationDelistingRemark;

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
     * 评审成员表id(如果为空，则是组长单位评审)
     */
    @ApiModelProperty(value="评审成员表id(如果为空，则是组长单位评审)")
    private Long memberId;

    /**
     * 人员类型：0.组长单位，1.管理小组(专家)
     */
    @ApiModelProperty(value="人员类型：0.组长单位，1.管理小组(专家), 2.物装部")
    private String memberType;

    /**
     * 操作时间
     */
    @ApiModelProperty(value="操作时间")
    private LocalDateTime operationTime;

}
