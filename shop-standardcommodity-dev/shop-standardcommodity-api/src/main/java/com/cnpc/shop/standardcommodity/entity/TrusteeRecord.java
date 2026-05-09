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
 * 委托记录表(品类专员、运营专员使用)
 *
 * @author yangmingquan
 * @date 2025-06-10 16:27:50
 */
@Data
@TableName("tb_trustee_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "委托记录表(品类专员、运营专员使用)")
public class TrusteeRecord extends Model<TrusteeRecord> {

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
     * 业务id
     */
    @ApiModelProperty(value="业务id")
    private Long needsRequestId;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * 委托人username
     */
    @ApiModelProperty(value="委托人username")
    private String mandateUserName;

    /**
     * 委托人姓名
     */
    @ApiModelProperty(value="委托人姓名")
    private String mandateFullName;

    /**
     * 被委托人username
     */
    @ApiModelProperty(value="被委托人username")
    private String trusteeUserName;

    /**
     * 被委托人姓名
     */
    @ApiModelProperty(value="被委托人姓名")
    private String trusteeFullName;

    /**
     * 委托时间
     */
    @ApiModelProperty(value="委托时间")
    private LocalDateTime trusteeTime;

    /**
     * 是否最终委托人:0.否，1.是
     */
    @ApiModelProperty(value="是否最终委托人:0.否，1.是")
    private String whetherFinal;

}
