package com.cnpc.shop.standardcommodity.vo.pendingmdgrecord;

import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 商品mdg特性值待申请记录表
 *
 * @author yangmingquan
 * @date 2025-06-30 15:45:42
 */
@Data
@ApiModel(value = "商品mdg特性值待申请记录表")
public class NeedsRequestPendingMdgRecordExportVO {

    /**
     * 大类编码
     */
    @ApiModelProperty(value="提报单号")
    @Excel(name = "提报单号")
    private String purchaseRecord;

    /**
     * 大类编码
     */
    @ApiModelProperty(value="大类编码")
    @Excel(name = "大类编码")
    private String topCatCode;

    /**
     * 大类名称
     */
    @ApiModelProperty(value="大类名称")
    @Excel(name = "大类名称")
    private String topCatName;

    /**
     * 中类编码
     */
    @ApiModelProperty(value="中类编码")
    @Excel(name = "中类编码")
    private String middleCatCode;

    /**
     * 中类名称
     */
    @ApiModelProperty(value="中类名称")
    @Excel(name = "中类名称")
    private String middleCatName;

    /**
     * 小类编码
     */
    @ApiModelProperty(value="小类编码")
    @Excel(name = "小类编码")
    private String subclassCatCode;

    /**
     * 小类名称
     */
    @ApiModelProperty(value="小类名称")
    @Excel(name = "小类名称")
    private String subclassCatName;

    /**
     * 品类编码
     */
    @ApiModelProperty(value="品类编码")
    @Excel(name = "品类编码")
    private String catCode;

    /**
     * 品类名称
     */
    @ApiModelProperty(value="品类名称")
    @Excel(name = "品类名称")
    private String catName;

    /**
     * 属性特征编码
     */
    @ApiModelProperty(value="属性特征编码")
    @Excel(name = "特征")
    private String attrCode;

    /**
     * 特征名称
     */
    @ApiModelProperty(value="特征名称")
    @Excel(name = "特征名称")
    private String attrName;

    /**
     * 属性值描述zh
     */
    @ApiModelProperty(value="阈值描述zh")
    @Excel(name = "阈值")
    private String attrValueDescriptionZh;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    @Excel(name = "备注")
    private String remark;

    /**
     * 状态：0待申请、1申请中、2已通过、3已拒绝
     */
    @ApiModelProperty(value="状态：0待申请、1申请中、2已通过、3已拒绝")
    @Excel(name = "状态")
    private String applyStatus;
}
