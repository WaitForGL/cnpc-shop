package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品定价公式模型
 *
 * @author yangmingquan
 * @date 2024-12-03 16:44:28
 */
@Data
@TableName("tb_pricing_formula_template")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商品定价公式模型")
public class PricingFormulaTemplate extends Model<PricingFormulaTemplate> {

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
     * 公式名字
     */
    @ApiModelProperty(value="公式名字")
    private String formulaName;

    /**
     * 计算公式值 AVG MIN SUM
     */
    @ApiModelProperty(value="计算公式值 AVG MIN SUM")
    private String formulaValue;

    /**
     * 关联审核通过商品id
     */
    @ApiModelProperty(value = "关联审核通过商品id")
    private Long auditPendingId;

    /**
     * 推荐价格
     */
    @ApiModelProperty(value = "推荐价格")
    private BigDecimal recommendedPrice;
}
