package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 商品mdg特性值待申请记录表
 *
 * @author yangmingquan
 * @date 2025-06-30 15:45:42
 */
@Data
@TableName("tb_needs_request_pending_mdg_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商品mdg特性值待申请记录表")
public class NeedsRequestPendingMdgRecord extends Model<NeedsRequestPendingMdgRecord>{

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
     * 大类编码
     */
    @ApiModelProperty(value="大类编码")
    private String topCatCode;

    /**
     * 大类名称
     */
    @ApiModelProperty(value="大类名称")
    private String topCatName;

    /**
     * 中类编码
     */
    @ApiModelProperty(value="中类编码")
    private String middleCatCode;

    /**
     * 中类名称
     */
    @ApiModelProperty(value="中类名称")
    private String middleCatName;

    /**
     * 小类编码
     */
    @ApiModelProperty(value="小类编码")
    private String subclassCatCode;

    /**
     * 小类名称
     */
    @ApiModelProperty(value="小类名称")
    private String subclassCatName;

    /**
     * 品类编码
     */
    @ApiModelProperty(value="品类编码")
    private String catCode;

    /**
     * 品类名称
     */
    @ApiModelProperty(value="品类名称")
    private String catName;

    /**
     * 属性特征编码
     */
    @ApiModelProperty(value="属性特征编码")
    private String attrCode;

    /**
     * 特征名称
     */
    @ApiModelProperty(value="特征名称")
    private String attrName;

    /**
     * 属性值
     */
    @ApiModelProperty(value="属性值")
    private String attrValue;

    /**
     * 属性值描述en
     */
    @ApiModelProperty(value="属性值描述en")
    private String attrValueDescriptionEn;

    /**
     * 属性值描述zh
     */
    @ApiModelProperty(value="属性值描述zh")
    private String attrValueDescriptionZh;

    /**
     * 属性特征级数
     */
    @ApiModelProperty(value="属性特征级数")
    private Integer attrLevel;

    /**
     * 状态：0待申请、1申请中、2已通过、3已拒绝
     */
    @ApiModelProperty(value="状态：0待申请、1申请中、2已通过、3已拒绝")
    private String applyStatus;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

    /**
     * 需求填报id
     */
    @ApiModelProperty(value="需求填报id")
    private Long needsRequestId;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

}
