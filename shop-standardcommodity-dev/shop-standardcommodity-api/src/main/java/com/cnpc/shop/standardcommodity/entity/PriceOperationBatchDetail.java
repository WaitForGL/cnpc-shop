package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 定价/调价批次商品详情表
 *
 * @author yangmingquan
 * @date 2024-12-14 16:46:03
 */
@Data
@TableName("tb_price_operation_batch_detail")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "定价/调价批次商品详情表")
public class PriceOperationBatchDetail extends Model<PriceOperationBatchDetail> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;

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
     * 第三方商品表id
     */
    @ApiModelProperty(value="第三方商品表id")
    private String thirdPartyProductId;

    /**
     * 第三方商品表名称
     */
    @ApiModelProperty(value="第三方商品表名称")
    private String thirdPartyProductName;

    /**
     * 第三方数据来源
     */
    @ApiModelProperty(value="第三方数据来源")
    private String thirdPartyProductSource;

    /**
     * 需求提报数量
     */
    @ApiModelProperty(value="需求提报数量")
    private Integer requestNumber;

    /**
     * 需求提报的类型 1有商品填报 2第三方商品池无商品填报
     */
    @ApiModelProperty(value="需求提报的类型 1有商品填报 2第三方商品池无商品填报")
    private String submissionType;

    /**
     * 初次提交时间
     */
    @ApiModelProperty(value="初次提交时间")
    private LocalDateTime initialSubmissionTime;

    /**
     * 审核优先级别(默认是需求提报数)
     */
    @ApiModelProperty(value="审核优先级别(默认是需求提报数)")
    private Integer priorityLevel;

    /**
     * 承办人id
     */
    @ApiModelProperty(value="承办人id")
    private Integer undertakerId;

    /**
     * 承办人姓名简称
     */
    @ApiModelProperty(value="承办人姓名简称")
    private String undertakerName;

    /**
     * 承办人全名
     */
    @ApiModelProperty(value="承办人全名")
    private String undertakerFullName;

    /**
     * 承办时间
     */
    @ApiModelProperty(value="承办时间")
    private LocalDateTime undertakerTime;

    /**
     * mdg（A码）主表ID
     */
    @ApiModelProperty(value="mdg（A码）主表ID")
    private Long mdgCategoryId;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value="mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value="mdg（A码）分类名称")
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位代码
     */
    @ApiModelProperty(value="mdg（A码）基本计量单位代码")
    private String mdgUnitCode;

    /**
     * mdg（A码）基本计量单位描述
     */
    @ApiModelProperty(value="mdg（A码）基本计量单位描述")
    private String mdgUnit;

    /**
     * mdg（A码）产品特性 json
     */
    @ApiModelProperty(value="mdg（A码）产品特性 json")
    private String mdgCategoryAttributiveJson;

    /**
     * mdm（8位码）主表id
     */
    @ApiModelProperty(value="mdm（8位码）主表id")
    private Long mdmId;

    /**
     * mdm（8位码）分类编码
     */
    @ApiModelProperty(value="mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @ApiModelProperty(value="mdm（8位码）分类名称")
    private String mdmCatName;

    /**
     * mdm（8位码）基本计量单位
     */
    @ApiModelProperty(value="mdm（8位码）基本计量单位")
    private String mdmUnitCode;

    /**
     * mdm（8位码）基本计量单位描述
     */
    @ApiModelProperty(value="mdm（8位码）基本计量单位描述")
    private String mdmUnit;

    /**
     * mdm（8位码）产品特性 json
     */
    @ApiModelProperty(value="mdm（8位码）产品特性 json")
    private String mdmCategoryAttributiveJson;

    /**
     * A码商品sku(物料编码)
     */
    @ApiModelProperty(value="A码商品sku(物料编码)")
    private String mdgSku;

    /**
     * 8位码商品sku(物料编码)
     */
    @ApiModelProperty(value="8位码商品sku(物料编码)")
    private String mdmSku;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value="商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value="商品属性：其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 商品属性：短描述
     */
    @ApiModelProperty(value="商品属性：短描述")
    private String prodInfoDescription;

    /**
     * 调价前商品库原价格
     */
    @ApiModelProperty(value="调价前商品库原价格")
    private BigDecimal pastGoodsPrice;

    /**
     * 价格
     */
    @ApiModelProperty(value="价格")
    private BigDecimal referenceGoodsPrice;

    /**
     * 平台
     */
    @ApiModelProperty(value="平台")
    private String referenceGoodsPlatform;

    /**
     * 11管理小组价格审核已提审 12管理小组价格审核已通过 13管理小组价格审核不通过
     */
    @ApiModelProperty(value="11管理小组价格审核已提审 12管理小组价格审核已通过 13管理小组价格审核不通过")
    private String auditStatus;

    /**
     * 定价批次code
     */
    @ApiModelProperty(value="定价批次code")
    private String priceBatchCode;

    /**
     * 0待提审的调价池 1. 新增定价 2.调价
     */
    @ApiModelProperty(value="0.待提审的调价池 1.新增定价 2.调价 3.待提审的新增定价")
    private String type;

    /**
     * 关联pending id
     */
    @ApiModelProperty(value = "关联pending id")
    private String relatedId;

    /**
     * 竞价库关联价格id列表 逗号拼接
     */
    @ApiModelProperty(value = "竞价库关联价格id列表 逗号拼接")
    private String cnpcProductSupplierBiddingIds;
    /**
     * 参考价格链接id列表
     */
    @ApiModelProperty(value = "参考价格链接id列表 逗号拼接")
    private String auditReferencePriceIds;

    /**
     * 特征属性成员列表
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "mdg-特征属性成员列表")
    private List<AttributiveValueMember> mdgAttributiveValueMemberList;

    /**
     * 特征属性成员列表
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "mdm-特征属性成员列表")
    private List<AttributiveValueMember> mdmAttributiveValueMemberList;

}
