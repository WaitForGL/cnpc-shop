package com.cnpc.shop.standardcommodity.dto;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 调价-采购申请表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Data
public class AdjustNeedsRequestUpdateDTO {



    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @ApiModelProperty(value = "delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 租户id
     */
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
     * 审核状态:
     * 0未提交 1.已提交 2.组长单位已通过 3.组长单位已提报总部  4.总部公示 5.发布确认
     */
    @ApiModelProperty(value="审核状态: 0未提交 1.已提交 2.组长单位已通过 3.组长单位已提报总部  4.总部公示 5.发布确认")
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
     * 0下架 1上架
     */
    @ApiModelProperty(value="0下架 1上架")
    private String shelfState;

    /**
     * 下架原因
     */
    @ApiModelProperty(value="下架原因")
    private String removeRemark;

    @ApiModelProperty(value="批量下架IDS")
    private List<String> ids;

}
