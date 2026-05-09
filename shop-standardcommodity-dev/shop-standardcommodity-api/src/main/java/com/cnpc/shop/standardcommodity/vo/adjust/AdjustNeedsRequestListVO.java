package com.cnpc.shop.standardcommodity.vo.adjust;

import com.cnpc.shop.standardcommodity.entity.AdjustBatch;
import com.cnpc.shop.standardcommodity.entity.AdjustEvaluationReviewRecord;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
public class AdjustNeedsRequestListVO {

    /**
     * 主键
     */
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 发布批次
     */
    @ApiModelProperty(value="发布批次")
    private String publishBatchCode;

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
     * 提报类型 1有商品填报 2第三方商品池无商品填报
     */
    @ApiModelProperty(value = "提报类型 1有商品填报 2第三方商品池无商品填报")
    private String submissionType;

    /**
     * 第三方商品表id
     */
    @ApiModelProperty(value="第三方商品表id")
    private String thirdPartyProductId;

    /**
     * 第三方商品信息
     */
    @ApiModelProperty(value = "第三方商品信息")
    private NeedsRequestThirdProductListVO needsRequestThirdProductListVO;

    /**
     * 评审记录
     */
    @ApiModelProperty(value = "评审记录")
    private List<AdjustEvaluationReviewRecord> evaluationReviewRecords;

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
     * 参考商品链接
     */
    @ApiModelProperty(value = "参考商品链接")
    private String referenceGoodsLink;

    /**
     * 价格
     */
    @ApiModelProperty(value = "价格")
    private String referenceGoodsPrice;

    /**
     * 平台
     */
    @ApiModelProperty(value = "平台")
    private String referenceGoodsPlatform;

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    private String prodInfoGoodsType;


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
     * MDM信息
     */
    @ApiModelProperty(value = "MDM信息")
    private String mdmInfo;

    /**
     * MDG信息
     */
    @ApiModelProperty(value = "MDG信息")
    private String mdgInfo;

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
     * mdg短描述
     */
    @ApiModelProperty(value="mdg短描述")
    private String mdgShortDescription;

    /**
     * 审核人全名
     */
    @ApiModelProperty(value = "审核人全名")
    private String undertakerFullName;

    /**
     * 审核日期
     */
    @ApiModelProperty(value = "审核日期")
    private LocalDateTime undertakerTime;

    /**
     * 运营人员审核备注
     */
    @ApiModelProperty(value="运营人员审核备注")
    private String operationAuditRemark;

    /**
     * 运营人员备注
     */
    @ApiModelProperty(value="运营人员备注")
    private String operationRemark;

    /**
     * 审核状态:-2.已取消  -1.电商管理员已拒绝，0,未提交，1.已提交，11.电商管理员已提交 ,21.运营专员通过，22.运营专员拒绝，23.运营专员驳回
     */
    @ApiModelProperty(value="审核状态:-2.已取消  -1.电商管理员已拒绝，0,未提交，1.已提交，11.电商管理员已提交 ,21.运营专员通过，22.运营专员拒绝，23.运营专员驳回")
    private String submitState;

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
     * 电商管理员审核备注
     */
    @ApiModelProperty(value="电商管理员审核备注")
    private String enterpriseAuditRemark;

    /**
     * 是否合并
     */
    @ApiModelProperty(value = "是否合并：0否、大于1是")
    private String mergeNumber;

    /**
     * 基准价格
     */
    @ApiModelProperty(value="基准价格")
    private BigDecimal basePrice;

    /**
     * 评审批次名称
     */
    @ApiModelProperty(value = "评审批次名称")
    private String evaluationBatchName;

    /**
     * 评审批次code
     */
    @ApiModelProperty(value = "评审批次code")
    private String evaluationBatchCode;

    /**
     * 评审批次内编号
     */
    @ApiModelProperty(value = "评审批次内编号")
    private Integer evaluationInBatchNo;

    /**
     * 评审状态:0.处理中，1.通过，2.存疑，3.驳回后再次提交待处理
     */
    @ApiModelProperty(value = "评审状态:0.处理中，1.通过，2.存疑，3.驳回后再次提交待处理")
    private String evaluationState;

    /**
     * 评审意见
     */
    @ApiModelProperty(value = "评审意见")
    private String evaluationRemark;

    /**
     * 评审成员id
     */
    @ApiModelProperty(value = "评审成员id")
    private String evaluationUserId;

    /**
     * 评审成员
     */
    @ApiModelProperty(value = "评审成员")
    private String evaluationUserName;

    /**
     * 评审成员
     */
    @ApiModelProperty(value = "评审成员")
    private String evaluationUserFullName;

    /**
     * 组长单位审核通过意见
     */
    @ApiModelProperty(value = "组长单位审核通过意见")
    private String teamLeaderUnitAuditRemark;

    /**
     * 采购清单第一次进入（0否1是）
     */
    @ApiModelProperty(value = "采购清单第一次进入（0否 1是）")
    private String procurementListFirstIn;

    /**
     * 是否被合并
     */
    @ApiModelProperty(value = "是否被合并")
    private Integer isMerged;

    /**
     * 链接
     */
    @ApiModelProperty(value = "链接")
    private String link;

    /**
     * 运营机构第一次合并的单位名称(只存储局级单位名称)
     */
    @ApiModelProperty(value = "运营机构第一次合并的单位名称(只存储局级单位名称)")
    private String operationFirstMergedUnitName;

    /**
     * 运营机构第二次合并的单位名称(只存储局级单位名称)
     */
    @ApiModelProperty(value = "运营机构第二次合并的单位名称(只存储局级单位名称)")
    private String operationSecondMergedUnitName;

    /**
     * 是否是委托审核【0.否  1.是】
     */
    @ApiModelProperty(value = "是否是委托审核【0.否  1.是】")
    private String whetherTrustee;

    /**
     * 运营设置 0下架 1上架
     */
    @ApiModelProperty(value="运营设置 0下架 1上架")
    private String operationShelfState;

    /**
     * 下架原因
     */
    @ApiModelProperty(value="下架原因")
    private String removeRemark;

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
     * cnpc商品编码
     */
    @ApiModelProperty(name = "cnpc商品编码")
    private String cnpcProductCode;

    /**
     * 调价批次号
     */
    @ApiModelProperty(value="调价批次号")
    private String adjustBatchCode;

    /**
     * 调价批次相关信息
     */
    @ApiModelProperty(value = "调价批次相关信息")
    private AdjustBatch adjustBatch;

    /**
     * mdm标准库esId
     */
    @ApiModelProperty(value = "mdm标准库esId")
    private String mdmEsId;

    /**
     * 下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他
     */
    @ApiModelProperty(value = "下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    private String delistingRemark;

    /**
     * 调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他
     */
    @ApiModelProperty(value="调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    private String evaluationDelistingRemark;

    /**
     * 暂不上架标记 0正常 1暂不上架
     */
    @ApiModelProperty(value="暂不上架标记 0正常 1暂不上架")
    private String temporarilyNotShelf;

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
