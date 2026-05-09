package com.cnpc.shop.standardcommodity.vo.needsrequest;

import com.cnpc.shop.standardcommodity.entity.AuditReferencePrice;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestMdgAttr;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestThirdProduct;
import com.cnpc.shop.standardcommodity.entity.ProcessAuditRecord;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-14 16:13:22
 */
@Getter
@Setter
@ToString
public class NeedsRequestVO {


    /**
     * 主键
     */
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * 创建人全名
     */
    @ApiModelProperty(value = "创建人全名")
    private String createUserFullName;

    /**
     * 创建人部门
     */
    @ApiModelProperty(value = "创建人部门")
    private String createUserDeptName;

    /**
     * 提交日期
     */
    @ApiModelProperty(value = "提交日期")
    private LocalDateTime reporterSubmitDate;

    /**
     * 提报人联系方式
     */
    @ApiModelProperty(value = "提报人联系方式")
    private String createUserPhone;

    /**
     * mdg大类
     */
    @ApiModelProperty(value="mdg大类")
    private String mdgCatCodeTop;

    /**
     * mdg（A码）主表ID
     */
    @ApiModelProperty(value = "mdg（A码）主表ID")
    private Long mdgCategoryId;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value = "mdg（A码）分类名称")
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位代码
     */
    @ApiModelProperty(value = "mdg（A码）基本计量单位代码")
    private String mdgUnitCode;

    /**
     * mdg（A码）基本计量单位描述
     */
    @ApiModelProperty(value = "mdg（A码）基本计量单位描述")
    private String mdgUnit;

    /**
     * mdg（A码）产品特性 json
     */
    @ApiModelProperty(value = "mdg（A码）产品特性 json")
    private String mdgCategoryAttributiveJson;

    /**
     * mdg短描述
     */
    @ApiModelProperty(value = "mdg短描述")
    private String mdgShortDescription;

    /**
     * 第三方商品表id
     */
    @ApiModelProperty(value="第三方商品表id")
    private String thirdPartyProductId;

    /**
     * mdm（8位码）主表id
     */
    @ApiModelProperty(value = "mdm（8位码）主表id")
    private Long mdmId;

    /**
     * mdm（8位码）分类编码
     */
    @ApiModelProperty(value = "mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @ApiModelProperty(value = "mdm（8位码）分类名称")
    private String mdmCatName;

    /**
     * mdm（8位码）基本计量单位
     */
    @ApiModelProperty(value = "mdm（8位码）基本计量单位")
    private String mdmUnitCode;

    /**
     * 提交日期
     */
    @ApiModelProperty(value = "提交日期")
    private LocalDateTime submitDate;

    /**
     * 提报类型 1有商品填报 2第三方商品池无商品填报
     */
    @ApiModelProperty(value = "提报类型 1有商品填报 2第三方商品池无商品填报")
    private String submissionType;

    /**
     * 无商品填报：参考商品链接
     */
    @ApiModelProperty(value = "无商品填报：参考商品链接")
    private String referenceGoodsLink;

    /**
     * 价格
     */
    @ApiModelProperty(value = "价格")
    private BigDecimal referenceGoodsPrice;

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value = "无商品填报：商品来源")
    private String referenceGoodsPlatform;

    /**
     * 审核状态:-2.已取消  -1.电商管理员已拒绝，0,未提交，1.已提交，11.电商管理员已提交 ,21.运营专员通过，22.运营专员拒绝，23.运营专员驳回
     */
    @ApiModelProperty(value="审核状态:-2.已取消  -1.电商管理员已拒绝，0,未提交，1.已提交，11.电商管理员已提交 ,21.运营专员通过，22.运营专员拒绝，23.运营专员驳回")
    private String submitState;

    /**
     * 电商管理员审核备注
     */
    @ApiModelProperty(value = "电商管理员审核备注")
    private String enterpriseAuditRemark;

    /**
     * 电商管理员简称
     */
    @ApiModelProperty(value="电商管理员简称")
    private String enterpriseSubmitUser;

    /**
     * 电商管理员全称
     */
    @ApiModelProperty(value="电商管理员全称")
    private String enterpriseSubmitUserFullName;

    /**
     * 电商管理员提交(审核)日期
     */
    @ApiModelProperty(value="电商管理员提交(审核)日期")
    private LocalDateTime enterpriseSubmitDate;

    /**
     * 审核人全名
     */
    @ApiModelProperty(value = "运营人员审核人全名")
    private String undertakerFullName;

    /**
     * 审核日期
     */
    @ApiModelProperty(value = "运营人员审核日期")
    private LocalDateTime undertakerTime;

    /**
     * 运营人员审核备注
     */
    @ApiModelProperty(value = "运营人员审核备注")
    private String operationAuditRemark;

    /**
     * 提报的第三方商品
     */
    @ApiModelProperty(value = "提报的第三方商品")
    private NeedsRequestThirdProduct needsProduct;

//    /**
//     * 特征属性成员列表
//     */
//    @ApiModelProperty(value = "mdg-特征属性成员列表")
//    private List<AttributiveValueMember> mdgAttributiveValueMemberList;

    /**
     * 特征属性成员列表
     */
    @ApiModelProperty(value = "mdg-特征属性成员列表")
    private List<NeedsRequestMdgAttr> mdgAttributiveValueMemberList;

    /**
     * A码值
     */
    @ApiModelProperty(value = "A码值")
    private String alphaCode;

    /**
     * A码是否冻结：0.否，1.是
     */
    @ApiModelProperty(value = "A码是否冻结：0.否，1.是")
    private String alphaWhetherFreeze;

    /**
     * 是否存在A码
     */
    @ApiModelProperty(value = "是否存在A码")
    private String alphaCodeHave;

    /**
     * 提交单位
     */
    @ApiModelProperty(value = "提交单位")
    private String submittingDeptName;

    /**
     * 提交人
     */
    @ApiModelProperty(value = "提交人")
    private String submittingUserFullName;

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    private String prodInfoGoodsType;

    /**
     * 商品属性：物资分类字典值
     */
    @ApiModelProperty(value="商品属性：物资分类字典值")
    private String prodInfoGoodsTypeDict;

    /**
     * 商品属性：分类编码
     */
    @ApiModelProperty(value = "商品属性：分类编码")
    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @ApiModelProperty(value = "商品属性：分类名称")
    private String prodInfoGoodsTypeName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value="商品属性：条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value = "商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：品牌
     */
    @ApiModelProperty(value = "商品属性：品牌")
    private String prodInfoBrand;

    /**
     * 商品属性：型号
     */
    @ApiModelProperty(value = "型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ApiModelProperty(value = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ApiModelProperty(value = "计量单位")
    private String prodInfoUnit;

    /**
     * 商品属性：包装规格
     */
    @ApiModelProperty(value = "商品属性：包装规格")
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @ApiModelProperty(value = "商品属性：颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量
     */
    @ApiModelProperty(value = "商品属性：重量")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ApiModelProperty(value = "商品属性：材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率
     */
    @ApiModelProperty(value = "商品属性：功率")
    private String prodInfoPower;

    /**
     * 商品属性：电压
     */
    @ApiModelProperty(value = "商品属性：电压")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量
     */
    @ApiModelProperty(value = "商品属性：容量")
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value = "商品属性：其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 运营人员备注
     */
    @ApiModelProperty(value = "运营人员备注")
    private String operationRemark;

    /**
     * 审核记录
     */
    @ApiModelProperty(value = "审核记录")
    List<ProcessAuditRecord> processAuditRecords;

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
     * mdm物料编码 唯一标识
     */
    @ApiModelProperty(value = "mdm物料编码")
    private String mdmCode;

    /**
     * cnpc商品编码
     */
    @ApiModelProperty(value = "cnpc商品编码")
    private String cnpcProductCode;

    /**
     * 编码信息补充标识 0未完成 1已完成
     */
    @ApiModelProperty(value = "编码信息补充标识 0未完成 1已完成")
    private String encodingFlag;

    /**
     * 暂不上架标记：正常、暂不上架
     */
    @ApiModelProperty(value = "暂不上架标记：0正常、1暂不上架")
    private String temporarilyNotShelf;

    /**
     * 参考价格列表
     */
    @ApiModelProperty(value = "参考价格列表")
    private List<AuditReferencePrice> auditReferencePrices;

    /**
     * 是否具备市场通用性【0否 1是】
     */
    @ApiModelProperty(value="是否具备市场通用性【0否 1是】")
    private String whetherMarketGenerality;

    /**
     * 是否存在以品牌指定等方式违反招标六项禁令【0否 1是】
     */
    @ApiModelProperty(value="是否存在以品牌指定等方式违反招标六项禁令【0否 1是】")
    private String whetherViolateTenderBan;
}
