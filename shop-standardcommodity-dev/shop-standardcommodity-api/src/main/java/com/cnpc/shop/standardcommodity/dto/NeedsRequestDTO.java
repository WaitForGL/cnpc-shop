package com.cnpc.shop.standardcommodity.dto;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-14 16:13:22
 */
@Getter
@Setter
@ToString
@Builder
@Validated
@NoArgsConstructor
@AllArgsConstructor
public class NeedsRequestDTO {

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
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 创建人
     */
    @TableField(exist = false)
    @ApiModelProperty(value="创建人姓名")
    private String createdByName;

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
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value="delFlag")
    private Integer delFlag;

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
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value="乐观锁")
    private Integer revision;

    /**
     * 第三方商品主表id
     */
    @ApiModelProperty(value="第三方商品主表id")
    private Long productId;

    /**
     * mdg主表ID
     */
    @ApiModelProperty(value="mdg主表ID")
    private Long mdgId;

    /**
     * mdg分类编码
     */
    @ApiModelProperty(value="mdg分类编码")
    private String mdgCategoryCode;

    /**
     * mdg分类名称
     */
    @ApiModelProperty(value="mdg分类名称")
    private String mdgCategoryName;

    /**
     * mdg基本计量单位
     */
    @ApiModelProperty(value="mdg基本计量单位")
    private String mdgBasicUnitMeasure;

    /**
     * 产品特性
     */
    @ApiModelProperty(value="产品特性")
    private String productCharacteristics;

    /**
     * mdm主表id
     */
    @ApiModelProperty(value="mdm主表id")
    private Long mdmId;

    /**
     * mdm分类编码
     */
    @ApiModelProperty(value="mdm分类编码")
    private String mdmCategoryCode;

    /**
     * mdm分类名称
     */
    @ApiModelProperty(value="mdm分类名称")
    private String mdmCategoryName;

    /**
     * mdm基本计量单位
     */
    @ApiModelProperty(value="mdm基本计量单位")
    private String mdmBasicUnitMeasure;

    /**
     * 标包
     */
    @ApiModelProperty(value="标包")
    private String bidPackage;

    /**
     * 包装规格
     */
    @ApiModelProperty(value="包装规格")
    private String packagingSpecification;

    /**
     * 颜色
     */
    @ApiModelProperty(value="颜色")
    private String color;

    /**
     * 重量
     */
    @ApiModelProperty(value="重量")
    private BigDecimal weight;

    /**
     * 材质
     */
    @ApiModelProperty(value="材质")
    private String material;

    /**
     * 功率
     */
    @ApiModelProperty(value="功率")
    private String power;

    /**
     * 电压
     */
    @ApiModelProperty(value="电压")
    private String voltage;

    /**
     * 容量
     */
    @ApiModelProperty(value="容量")
    private String capacity;

    /**
     * 其他要求
     */
    @ApiModelProperty(value="其他要求")
    private String otherRequirements;

    /**
     * 短描述
     */
    @ApiModelProperty(value="短描述")
    private String shortDescription;

    /**
     * 填报审核状态 1未提交 2审批中 3审批通过
     */
    @ApiModelProperty(value="填报审核状态 1未提交 2审批中 3审批通过")
    private String submissionReviewStatus;

    /**
     * 提报类型 1有商品填报 2无商品填报
     */
    @ApiModelProperty(value="提报类型 1有商品填报 2无商品填报")
    private String submissionType;

    /**
     * 商品属性：型号
     */
    @ApiModelProperty(value = "商品属性：型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ApiModelProperty(value = "商品属性：产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ApiModelProperty(value = "商品属性：计量单位")
    private String prodInfoUnit;

    /**
     * mdm（8位码）产品特性code json
     */
    @ApiModelProperty(value = "mdm（8位码）产品特性code json")
    private String mdmCategoryAttributiveCode;

    /**
     * mdm（8位码）产品特性名称 json
     */
    @ApiModelProperty(value = "mdm（8位码）产品特性名称 json")
    private String mdmCategoryAttributiveName;

}
