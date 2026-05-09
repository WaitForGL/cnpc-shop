package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 云梦泽售后订单表
 *
 * @author yangmingquan
 * @date 2025-08-20 13:42:21
 */
@Data
@TableName("tb_se_ymz_aftermarket")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "云梦泽售后订单表")
public class SeYmzAftermarket extends Model<SeYmzAftermarket> {

    private static final long serialVersionUID = 1L;

    /**
     * 删除标识
     */
    @TableLogic
    @ApiModelProperty(value="删除标识")
    private Integer delFlag;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value="乐观锁")
    private Integer revision;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE, update = "now()")
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * 主键Id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键Id")
    private Long id;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="租户id",hidden=true)
    private Integer tenantId;


    /**
     * 售后订单
     */
    @ApiModelProperty(value="售后订单")
    private String orderNo;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 退回原因
     */
    @ApiModelProperty(value="退回原因")
    private String returnReason;

    /**
     * 退回发起人
     */
    @ApiModelProperty(value="退回发起人")
    private String returnInitiator;

    /**
     * 联系方式
     */
    @ApiModelProperty(value="联系方式")
    private String contactInfo;

    /**
     * 退回地址
     */
    @ApiModelProperty(value="退回地址")
    private String returnAddress;

    /**
     * 商品编码
     */
    @ApiModelProperty(value="商品编码")
    private String productCode;

    /**
     * 商品名称
     */
    @ApiModelProperty(value="商品名称")
    private String productName;

    /**
     * 退回数量
     */
    @ApiModelProperty(value="退回数量")
    private BigDecimal returnQuantity;

    /**
     * 发起时间
     */
    @ApiModelProperty(value="发起时间")
    private LocalDateTime initiationTime;

    /**
     * 行项目号
     */
    @ApiModelProperty(value="行项目号")
    private String lineItemNo;

    /**
     * 采购订单主表ID
     */
    @ApiModelProperty(value="采购订单主表ID")
    private String orderEsId;

    /**
     * 采购订单主表Code
     */
    @ApiModelProperty(value="采购订单主表Code")
    private String purchaseOrderNo;

    /**
     * 售后订单状态:0.未匹配，1.已售后
     */
    @ApiModelProperty(value="售后订单状态:0.未匹配，1.已售后")
    private String status;

    /**
     * 物料编码
     */
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 唯一签名(订单号+物料编码+发起时间)
     */
    @ApiModelProperty(value="唯一签名(订单号+物料编码+发起时间)")
    private String uniqueSign;

    /**
     * 人工修改行项目:1.是，0.否
     */
    @ApiModelProperty(value="人工修改行项目:1.是，0.否")
    private Integer modifiedLineItemNo;

    /**
     * 修改人
     */
    @ApiModelProperty(value="修改人")
    private String modifiedUserName;

    /**
     * 修改人中文
     */
    @ApiModelProperty(value="修改人中文")
    private String modifiedFullName;

    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime modifiedTime;

    /**
     * 导入时间
     */
    @ApiModelProperty(value="导入时间")
    private LocalDateTime importTime;

    /**
     * 交易额
     */
    @ApiModelProperty(value="交易额")
    @TableField(exist = false)
    private BigDecimal lineItemTotalPrice;

    /**
     * 交易额
     */
    @ApiModelProperty(value = "涉及交易费")
    @TableField(exist = false)
    private BigDecimal transactionFee;

    /**
     * 开始时间
     */
    @TableField(exist = false)
    @ApiModelProperty(value="开始时间")
    private String startTime;

    /**
     * 结束时间
     */
    @TableField(exist = false)
    @ApiModelProperty(value="结束时间")
    private String endTime;




}
