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
 * mdm关联折扣率
 *
 * @author yangmingquan
 * @date 2024-12-19 11:06:00
 */
@Data
@TableName("tb_mdm_discount")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "mdm关联折扣率")
public class MdmDiscount extends Model<MdmDiscount> {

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
     * 品类编码
     */
    @ApiModelProperty(value="品类编码")
    private String catCode;

    /**
     * 品名
     */
    @ApiModelProperty(value="品名")
    private String catName;

    /**
     * 折扣率 百分率
     */
    @ApiModelProperty(value="折扣率（百分率保留两位小数）")
    private BigDecimal discountRate;

    /**
     * 第三方数据来源
     */
    @ApiModelProperty(value="供应商")
    private String thirdPartySource;

    /**
     * 批次编号
     */
    @ApiModelProperty(value="批次编号")
    private String batchCode;

    /**
     * 包名
     */
    @ApiModelProperty(value="包名")
    private String packageName;

    /**
     * 物资分类
     */
    @ApiModelProperty(value="物资分类")
    private String goodsCategoryName;

    /**
     * 大类
     */
    @ApiModelProperty(value="大类")
    private String largeCategoryName;

    /**
     * 中类
     */
    @ApiModelProperty(value="中类")
    private String middleCategoryName;

    /**
     * 小类
     */
    @ApiModelProperty(value="小类")
    private String subclassCategoryName;
}
