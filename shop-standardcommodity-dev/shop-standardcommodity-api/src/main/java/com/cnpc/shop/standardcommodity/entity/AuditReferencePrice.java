package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.standardcommodity.vo.needsrequestlog.RequestEditListVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品审核参考价格
 *
 * @author yangmingquan
 * @date 2024-12-03 16:44:28
 */
@Data
@TableName("tb_audit_reference_price")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商品审核参考价格")
public class AuditReferencePrice extends Model<AuditReferencePrice> {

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
    private String thirdPartyProductId;

    /**
     * 需求提报id
     */
    @ApiModelProperty(value="需求提报id")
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
    private BigDecimal referenceGoodsPrice;

    /**
     * 变更后字段值，记录对应字段在变更操作之后的具体值
     */
    @TableField(exist = false)
    @ApiModelProperty("变更后字段值")
    private List<RequestEditListVO> requestEditList;
}
