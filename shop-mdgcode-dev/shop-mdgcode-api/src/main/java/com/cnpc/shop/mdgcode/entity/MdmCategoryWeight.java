package com.cnpc.shop.mdgcode.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * mdm品类关联计算模型权重
 *
 * @author yangmingquan
 * @date 2024-12-13 13:39:56
 */
@Data
@TableName("tb_mdm_category_weight")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "mdm品类关联计算模型权重")
public class MdmCategoryWeight extends Model<MdmCategoryWeight> {

    private static final long serialVersionUID = 1L;

    /**
     * 删除标识
     */
    @TableLogic
    @ApiModelProperty(value="删除标识")
    private Integer delFlag;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value="乐观锁")
    private Integer revision;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE, update = "now()")
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * 联系人主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="联系人主键")
    private String id;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="租户id",hidden=true)
    private Integer tenantId;

    /**
     * 分类编码
     */
    @ApiModelProperty(value="分类编码")
    private String catCode;

    /**
     * 第三方数据来源
     */
    @ApiModelProperty(value="第三方数据来源")
    private String thirdPartySource;

    /**
     * 历史权重，合计为1
     */
    @ApiModelProperty(value="历史权重，合计为1")
    private BigDecimal thirdPartyHistoryWeight;

    /**
     * 权重，合计为1
     */
    @ApiModelProperty(value="权重，合计为1")
    private BigDecimal thirdPartyWeight;

    /**
     * 类型1 历史品名权重 2品名关联第三方权重
     */
    @ApiModelProperty(value="类型1 历史品名权重 2品名关联第三方权重")
    private String type;

    /**
     * 历史权重 0<=a<=1
     */
    @ApiModelProperty(value="历史权重 0<=a<=1")
    private BigDecimal historyWeight;

    /**
     * 折扣率 百分率
     */
    @ApiModelProperty(value = "折扣率 百分率")
    private BigDecimal discountRate;
}
