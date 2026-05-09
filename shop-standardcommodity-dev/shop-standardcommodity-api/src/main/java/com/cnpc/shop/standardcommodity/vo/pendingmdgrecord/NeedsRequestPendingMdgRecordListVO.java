package com.cnpc.shop.standardcommodity.vo.pendingmdgrecord;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 商品mdg特性值待申请记录表
 *
 * @author yangmingquan
 * @date 2025-06-30 15:45:42
 */
@Data
@ApiModel(value = "商品mdg特性值待申请记录表")
public class NeedsRequestPendingMdgRecordListVO{

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 大类编码
     */
    @ApiModelProperty(value="大类编码")
    private String topCatCode;

    /**
     * 大类名称
     */
    @ApiModelProperty(value="大类名称")
    private String topCatName;

    /**
     * 中类编码
     */
    @ApiModelProperty(value="中类编码")
    private String middleCatCode;

    /**
     * 中类名称
     */
    @ApiModelProperty(value="中类名称")
    private String middleCatName;

    /**
     * 小类编码
     */
    @ApiModelProperty(value="小类编码")
    private String subclassCatCode;

    /**
     * 小类名称
     */
    @ApiModelProperty(value="小类名称")
    private String subclassCatName;

    /**
     * 品类编码
     */
    @ApiModelProperty(value="品类编码")
    private String catCode;

    /**
     * 品类名称
     */
    @ApiModelProperty(value="品类名称")
    private String catName;

    /**
     * 属性特征编码
     */
    @ApiModelProperty(value="属性特征编码")
    private String attrCode;

    /**
     * 特征名称
     */
    @ApiModelProperty(value="特征名称")
    private String attrName;

    /**
     * 属性值
     */
    @ApiModelProperty(value="阈值编码")
    private String attrValue;

    /**
     * 属性值描述en
     */
    @ApiModelProperty(value="阈值描述en")
    private String attrValueDescriptionEn;

    /**
     * 属性值描述zh
     */
    @ApiModelProperty(value="阈值描述zh")
    private String attrValueDescriptionZh;

    /**
     * 属性特征级数
     */
    @ApiModelProperty(value="属性特征级数")
    private Integer attrLevel;

    /**
     * 状态：0待申请、1申请中、2已通过、3已拒绝
     */
    @ApiModelProperty(value="状态：0待申请、1申请中、2已通过、3已拒绝")
    private String applyStatus;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

    /**
     * 需求填报id
     */
    @ApiModelProperty(value="需求填报id")
    private Long needsRequestId;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;
}
