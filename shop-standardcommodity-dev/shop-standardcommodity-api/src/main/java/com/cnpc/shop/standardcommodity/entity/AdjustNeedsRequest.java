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
 * 调价-采购申请表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Data
@TableName("tb_adjust_needs_request")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "调价-采购申请表")
public class AdjustNeedsRequest extends Model<AdjustNeedsRequest> {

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
     * 第三方商品表id
     */
    @ApiModelProperty(value="第三方商品表id")
    private String thirdPartyProductId;

    /**
     * 第三方数据来源
     */
    @ApiModelProperty(value="第三方数据来源")
    private String thirdPartyProductSource;

    /**
     * 第三方商品品牌
     */
    @ApiModelProperty(value="第三方商品品牌")
    private String thirdPartyProductBrand;

    /**
     * 需求提报第三方商品信息id
     */
    @ApiModelProperty(value="需求提报第三方商品信息id")
    private Long needsRequestThirdProductId;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * A码
     */
    @ApiModelProperty(value="A码")
    private String alphaCode;

    /**
     * 是否存在A码
     */
    @ApiModelProperty(value="是否存在A码")
    private String alphaCodeHave;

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
     * mdg类型名称全路径
     */
    @ApiModelProperty(value="mdg类型名称全路径")
    private String mdgInfo;

    /**
     * mdg短描述
     */
    @ApiModelProperty(value="mdg短描述")
    private String mdgShortDescription;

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
     * mdm类型名称全路径
     */
    @ApiModelProperty(value="mdm类型名称全路径")
    private String mdmInfo;

    /**
     * 提报类型 1有商品填报 2第三方商品池无商品填报
     */
    @ApiModelProperty(value="提报类型 1有商品填报 2第三方商品池无商品填报")
    private String submissionType;

    /**
     * 无商品填报：参考商品链接
     */
    @ApiModelProperty(value="无商品填报：参考商品链接")
    private String referenceGoodsLink;

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value="无商品填报：商品来源")
    private String referenceGoodsPlatform;

    /**
     * 价格
     */
    @ApiModelProperty(value="价格")
    private BigDecimal referenceGoodsPrice;

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value="商品属性：物资分类")
    private String prodInfoGoodsType;

    /**
     * 商品属性：物资分类字典值
     */
    @ApiModelProperty(value="商品属性：物资分类字典值")
    private String prodInfoGoodsTypeDict;

    /**
     * 商品属性：分类编码
     */
    @ApiModelProperty(value="商品属性：分类编码")
    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @ApiModelProperty(value="商品属性：分类名称")
    private String prodInfoGoodsTypeName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value="商品属性：条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value="商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：所属品牌
     */
    @ApiModelProperty(value="商品属性：所属品牌")
    private String prodInfoBrand;

    /**
     * 商品属性：型号
     */
    @ApiModelProperty(value="商品属性：型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ApiModelProperty(value="商品属性：产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ApiModelProperty(value="商品属性：计量单位")
    private String prodInfoUnit;

    /**
     * 商品属性：包装规格
     */
    @ApiModelProperty(value="商品属性：包装规格")
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @ApiModelProperty(value="商品属性：颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量（g）
     */
    @ApiModelProperty(value="商品属性：重量（g）")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ApiModelProperty(value="商品属性：材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率（W）
     */
    @ApiModelProperty(value="商品属性：功率（W）")
    private String prodInfoPower;

    /**
     * 商品属性：电压（V）
     */
    @ApiModelProperty(value="商品属性：电压（V）")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量（L）
     */
    @ApiModelProperty(value="商品属性：容量（L）")
    private String prodInfoCapacity;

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
     * 填报人
     */
    @ApiModelProperty(value="填报人")
    private String createUserFullName;

    /**
     * 填报人部门
     */
    @ApiModelProperty(value="填报人部门")
    private String createUserDeptName;

    /**
     * 提报人联系方式
     */
    @ApiModelProperty(value="提报人联系方式")
    private String createUserPhone;

    /**
     * 电商采购管理员审核备注
     */
    @ApiModelProperty(value="电商采购管理员审核备注")
    private String enterpriseAuditRemark;

    /**
     * 审核状态: 0.未提交 1.已提交  27运营复审驳回 41.组长单位已通过 43组长单位初审已驳回 44.组长单位已提报总部  54.总部公示已通过 60.发布确认
     */
    @ApiModelProperty(value="审核状态: 0未提交 1.已提交  27运营复审驳回 41.组长单位已通过 43组长单位初审已驳回 44.组长单位已提报总部 54.总部公示已通过 60.发布确认 ")
    private String submitState;

    /**
     * 业务员提交(审核)日期
     */
    @ApiModelProperty(value="业务员提交(审核)日期")
    private LocalDateTime reporterSubmitDate;

    /**
     * 电商采购管理员简称
     */
    @ApiModelProperty(value="电商采购管理员简称")
    private String enterpriseSubmitUser;

    /**
     * 电商采购管理员全称
     */
    @ApiModelProperty(value="电商采购管理员全称")
    private String enterpriseSubmitUserFullName;

    /**
     * 电商采购管理员提交(审核)日期
     */
    @ApiModelProperty(value="电商采购管理员提交(审核)日期")
    private LocalDateTime enterpriseSubmitDate;

    /**
     * 定价模型基准价格
     */
    @ApiModelProperty(value="定价模型基准价格")
    private BigDecimal modelBasePrice;

    /**
     * 基准价格
     */
    @ApiModelProperty(value="基准价格")
    private BigDecimal basePrice;

    /**
     * 调价批次号
     */
    @ApiModelProperty(value="调价批次号")
    private String adjustBatchCode;

    /**
     * 运营设置 0下架 1上架
     */
    @ApiModelProperty(value="运营设置 0下架 1上架")
    private String operationShelfState;

    /**
     * 运营人员备注
     */
    @ApiModelProperty(value="运营人员备注")
    private String operationRemark;

    /**
     * 下架备注
     */
    @ApiModelProperty(value="下架备注")
    private String removeRemark;

    /**
     * 当前商品在标准库中的Id
     */
    @ApiModelProperty(value="当前商品在标准库中的Id")
    private String mdmEsId;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核时间")
    private LocalDateTime auditTime;

    /**
     * 是否需要申请26码 0 否 1是
     */
    @ApiModelProperty(value = "是否需要申请26码 0 否 1是")
    private String mdmCodeHave;

    /**
     * 26码
     */
    @ApiModelProperty(value = "26码")
    private String mdmCode;

    /**
     * 调价评审批次名称
     */
    @ApiModelProperty(value="调价评审批次名称")
    private String evaluationBatchName;

    /**
     * 调价评审批次code
     */
    @ApiModelProperty(value="调价评审批次code")
    private String evaluationBatchCode;

    /**
     * 调价评审批次内编号
     */
    @ApiModelProperty(value="调价评审批次内编号")
    private Integer evaluationInBatchNo;

    /**
     * 调价评审最终状态:0.下架，1.上架
     */
    @ApiModelProperty(value="调价评审最终状态:0.下架，1.上架")
    private String evaluationState;

    /**
     * 调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他
     */
    @ApiModelProperty(value="调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    private String evaluationDelistingRemark;

    /**
     * 调价评审意见
     */
    @ApiModelProperty(value="调价评审意见")
    private String evaluationRemark;

    /**
     * 调价评审成员id
     */
    @ApiModelProperty(value="调价评审成员id")
    private Integer evaluationUserId;

    /**
     * 调价评审成员username
     */
    @ApiModelProperty(value="调价评审成员username")
    private String evaluationUserName;

    /**
     * 调价评审时间
     */
    @ApiModelProperty(value="调价评审时间")
    private LocalDateTime evaluationTime;

    /**
     * 调价评审成员fullname
     */
    @ApiModelProperty(value="调价评审成员fullname")
    private String evaluationUserFullName;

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
     * 调整标识： 0、无需调整 1、26码待补充
     */
    @ApiModelProperty(value = "调整标识： 0、无需调整 1、26码待补充")
    private String mdmAdjustFlag;

    /**
     * 调整标识： 0、无需调整 1、a码待补充
     */
    @ApiModelProperty(value = "调整标识： 0、无需调整 1、a码待补充")
    private String alphaAdjustFlag;

    /**
     * 下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他
     */
    @ApiModelProperty(value = "下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    private String delistingRemark;
}
