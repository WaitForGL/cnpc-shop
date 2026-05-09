package com.cnpc.shop.standardcommodity.vo;

import com.cnpc.shop.standardcommodity.entity.EvaluationReviewRecord;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 报审批次详情
 *
 * @author：wq
 * @date：2025/2/20/周四 9:49
 */
@Data
public class OperationBatchDetailVO {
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
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "MDG分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value = "MDG分类名称")
    private String mdgCatName;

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
     * MDG信息
     */
    @ApiModelProperty(value = "MDG信息")
    private String mdgInfo;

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
    private String operationRemark;

    /**
     * 审核状态:审核状态:-2.已取消 ，0,未提交，1.已提交，
     * 11.电商管理员已提交 ,12.电商管理员已拒绝  -1,电商采购管理员驳回 21.运营专员通过，22.运营专员拒绝，23.运营专员驳回，24.运营专员待确认(特性值包含【其他】) 25.运营专员报审已确认 41.组长单位初审已通过，42组长单位初审拒绝，43.组长单位初审已驳回，44.组长单位已提报总部, 45.组长单位会审驳回 51.总部评审未通过，52.总部公示中，53.总部公示未通过，54总部公示已通过
     */
    @ApiModelProperty(value="审核状态:-2.已取消 ，0,未提交，1.已提交，\n" +
            "11.电商管理员已提交 ,12.电商管理员已拒绝  -1,电商采购管理员驳回 21.运营专员通过，22.运营专员拒绝，23.运营专员驳回，24.运营专员待确认(特性值包含【其他】) 25.运营专员报审已确认 41.组长单位初审已通过，42组长单位初审拒绝，43.组长单位初审已驳回，44.组长单位已提报总部, 45.组长单位会审驳回 51.总部评审未通过，52.总部公示中，53.总部公示未通过，54总部公示已通过")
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
     * 评审批次号
     */
    @ApiModelProperty(value = "评审批次号")
    private String evaluationBatchCode;


    @ApiModelProperty(value="评审状态:0.待处理，1.通过，2.存疑")
    private String evaluationState;

    @ApiModelProperty(value="评审意见")
    private String evaluationRemark;

    @ApiModelProperty(value="评审成员")
    private String evaluationUserName;

    @ApiModelProperty(value="评审成员")
    private String evaluationUserFullName;

    @ApiModelProperty(value="评审批次内编号")
    private String evaluationInBatchNo;

    @ApiModelProperty(value="基准价格")
    private String basePrice;

    @ApiModelProperty(value="评审时间")
    private LocalDateTime evaluationTime;

    /**
     * 是否查合并信息
     */
    @ApiModelProperty(value = "是否查合并信息：0否 1是")
    private String queryMerge;

    @ApiModelProperty(value = "存疑原因列表")
    private List<EvaluationReviewRecord> doubtfulReviewRecordList;

    @ApiModelProperty(value = "评审意见", hidden = true)
    private String reviewRemark;

    @ApiModelProperty(value = "评审批次名称")
    private String evaluationBatchName;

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
