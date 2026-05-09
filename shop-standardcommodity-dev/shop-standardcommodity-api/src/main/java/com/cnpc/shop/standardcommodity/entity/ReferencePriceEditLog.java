package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.standardcommodity.anno.NotCompareField;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditInfoVO;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditListVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品审核参考价格-修改记录
 *
 * @author yangmingquan
 * @date 2024-12-03 16:44:28
 */
@Data
@TableName("tb_reference_price_edit_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商品审核参考价格-修改记录")
public class ReferencePriceEditLog extends Model<ReferencePriceEditLog> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    @NotCompareField
    private Long id;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    @NotCompareField
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新人")
    @NotCompareField
    private String updatedBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    @NotCompareField
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    @NotCompareField
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value = "delFlag")
    @NotCompareField
    private Integer delFlag;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "部门id")
    @NotCompareField
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "租户id", hidden = true)
    @NotCompareField
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @ApiModelProperty(value = "乐观锁")
    @Version
    @NotCompareField
    private Integer revision;

    /**
     * 定价链接id
     */
    @ApiModelProperty(value="定价链接id")
    @NotCompareField
    private Long referencePriceId;

    /**
     * 产品价格
     */
    @ApiModelProperty(value="产品价格")
    private BigDecimal productPrice;

    /**
     * 来源 1三方商品池价格 2商品定价价格
     */
    @ApiModelProperty(value="来源 1三方商品池价格 2商品定价价格")
    private String source;

    /**
     * 商品名称
     */
    @ApiModelProperty(value="商品名称")
    private String productName;

    /**
     * 商品计量单位
     */
    @ApiModelProperty(value="商品计量单位")
    private String productUnit;

    /**
     * 定价链接
     */
    @ApiModelProperty(value="定价链接")
    private String pricingUrl;

    /**
     * 第三方商品主表id
     */
    @ApiModelProperty(value="第三方商品主表id")
    @NotCompareField
    private String thirdPartyProductId;

    /**
     * 需求提报id
     */
    @ApiModelProperty(value="需求提报id")
    @NotCompareField
    private Long needRequestId;

    /**
     * 第三方来源 jd tb
     */
    @ApiModelProperty(value = "第三方来源 jd tb")
    private String thirdPartySource;

    /**
     * 序号
     */
    @ApiModelProperty(value = "序号")
    private Integer sort;

    /**
     * 文件地址
     */
    @ApiModelProperty(value = "文件地址")
    private String fileUrl;

    /**
     * 基准价商品是否选中【0否 1是】
     */
    @ApiModelProperty(value = "基准价商品是否选中【0否 1是】")
    private String teamLeaderSelected;

    /**
     * 无商品商品价格
     */
    @ApiModelProperty(value="无商品商品价格")
    @TableField(exist = false)
    @NotCompareField
    private BigDecimal referenceGoodsPrice;

    /**
     * 需求提报修改记录id
     */
    @ApiModelProperty(value = "需求提报修改记录id")
    @NotCompareField
    private Long requestEditLogId;

    @TableField(exist = false)
    @ApiModelProperty(value = "价格链接修改记录")
    @NotCompareField
    private List<RequestEditListVO> priceEditInfoList;
}
