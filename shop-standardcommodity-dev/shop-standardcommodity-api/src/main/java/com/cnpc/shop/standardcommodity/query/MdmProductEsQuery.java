package com.cnpc.shop.standardcommodity.query;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.rely.FieldType;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  mdm商品查询条件
 * @date Created in 2024/12/15 13:12
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class MdmProductEsQuery {

    /**
     * 导入批次号
     */
    @ApiModelProperty(value = "导入批次号")
    private String importBatchCode;

    /**
     * 标包名
     */
    @ApiModelProperty(value = "标包名")
    private String packageName;

    /**
     * 物资分类
     */
    @ApiModelProperty(value = "物资分类")
    private String materialClass;

    /**
     * 分类编码
     */
    @ApiModelProperty(value = "分类编码")
    private String mdmCatCode;

    /**
     * 分类名称
     */
    @ApiModelProperty(value = "分类名称")
    private String mdmCatName;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    private String prodInfoName;

    /**
     * 所属品牌
     */
    @ApiModelProperty(value = "所属品牌")
    private String prodInfoBrand;

    /**
     * 型号
     */
    @ApiModelProperty(value = "型号")
    private String prodInfoModel;

    /**
     * 产品规格
     */
    @ApiModelProperty(value = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 计量单位
     */
    @ApiModelProperty(value = "计量单位")
    private String prodInfoUnit;

    /**
     * 包装规格
     */
    @ApiModelProperty(value = "包装规格")
    private String prodInfoPackingSize;

    /**
     * 颜色
     */
    @ApiModelProperty(value = "颜色")
    private String prodInfoColor;

    /**
     * 重量（g）
     */
    @ApiModelProperty(value = "重量（g）")
    private String prodInfoWeight;

    /**
     * 材质
     */
    @ApiModelProperty(value = "材质")
    private String prodInfoMaterial;

    /**
     * 功率（W）
     */
    @ApiModelProperty(value = "功率（W）")
    private String prodInfoPower;

    /**
     * 电压（V）
     */
    @ApiModelProperty(value = "电压（V）")
    private String prodInfoVoltage;

    /**
     * 容量（L）
     */
    @ApiModelProperty(value = "容量（L）")
    private String prodInfoCapacity;

    /**
     * 其它要求
     */
    @ApiModelProperty(value = "其它要求")
    private String prodInfoOtherRequirements;

    /**
     * 短描述(申码用)
     */
    @ApiModelProperty(value = "短描述(申码用)")
    private String prodInfoDescription;

    /**
     * 物料编码 唯一标识
     */
    @ApiModelProperty(value = "物料编码")
    private String mdmCode;

    /**
     * 批次
     */
    @ApiModelProperty(value = "批次")
    private String batchCode;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String prodRemark;

    @ApiModelProperty(value = "基准价格")
    private String standardPrice;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="是否下一页: 当前页 0 下一页 1")
    private String nxtPage;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="下一页索引")
    private List<Object> nextSearchAfter;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="当前页数量")
    private int size;

    /**
     * 导出id列表
     */
    @ApiModelProperty(value = "导出id列表")
    private List<String> ids;

    /**
     * 评审批次号
     */
    @ExcelProperty(value="评审批次号")
    private String evaluationBatchCode;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * A码
     */
    @ApiModelProperty(value="A码")
    private String mdgSku;

    /**
     * 状态 1上架 0下架
     */
    @ApiModelProperty(value="状态")
    private String state;

    /**
     * A码是否冻结：0.否，1.是
     */
    @ApiModelProperty(value = "A码是否冻结：0.否，1.是")
    private String alphaWhetherFreeze;

    /**
     * cnpc编码
     */
    @ApiModelProperty(value="cnpc编码")
    private String cnpcProductCode;

    /**
     * 发布批次号
     */
    @ApiModelProperty(value="发布批次号")
    private String publishBatchCode;

    /**
     * 发布批次名称
     */
    @ApiModelProperty(value="发布批次名称")
    private String publishBatchName;
}
