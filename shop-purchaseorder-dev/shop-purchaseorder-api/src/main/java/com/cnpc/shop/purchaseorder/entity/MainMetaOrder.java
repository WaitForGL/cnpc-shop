package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 全平台订单
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:57
 */
@Data
@TableName("tb_main_meta_order")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "全平台订单")
public class MainMetaOrder extends Model<MainMetaOrder> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Long id;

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
    @Version
    @ApiModelProperty(value = "乐观锁")
    private Integer revision;

    /**
     * es采购订单id
     */
    @ApiModelProperty(value="es采购订单id")
    private String esPurchaseOrderId;

    /**
     * 采购订单编号
     */
    @ApiModelProperty(value="采购订单编号")
    private String purchaseOrderNo;

    /**
     * 数据(订单)来源
     */
    @ApiModelProperty(value="数据(订单)来源")
    private String dataSource;

    /**
     * 订单来源表id
     */
    @ApiModelProperty(value="订单来源表id")
    private Long ecpOrderId;

    /**
     * 订单来源表id+来源
     */
    @ApiModelProperty(value="订单来源表id+来源")
    private String sourceEcpOrderId;

    /**
     * 订单编号
     */
    @ApiModelProperty(value="订单编号")
    private String orderNumber;

    /**
     * 订单状态：0已取消，1待发货，2待收货，3待结算，4交易完成，5订单售后
     */
    @ApiModelProperty(value="订单状态：0已取消，1待发货，2待收货，3待结算，4交易完成，5订单售后")
    private String orderStatus;

    /**
     * 地区公司id
     */
    @ApiModelProperty(value="地区公司id")
    private String regionalCorporationId;

    /**
     * 地区公司名称
     */
    @ApiModelProperty(value="地区公司名称")
    private String regionalCorporationName;

    /**
     * 下单人
     */
    @ApiModelProperty(value="下单人")
    private String orderPlacer;

    /**
     * 下单时间
     */
    @ApiModelProperty(value="下单时间")
    private LocalDateTime orderTime;

    /**
     * 下单时间字符串
     */
    @TableField(exist = false)
    @ApiModelProperty(value="下单时间字符串")
    private String orderTimeString;

    /**
     * 收货人
     */
    @ApiModelProperty(value="收货人")
    private String consignee;

    /**
     * 收货人手机号
     */
    @ApiModelProperty(value="收货人手机号")
    private String consigneeMobile;

    /**
     * 收货人电话
     */
    @ApiModelProperty(value="收货人电话")
    private String consigneeTel;

    /**
     * 收货人详细地址
     */
    @ApiModelProperty(value="收货人详细地址")
    private String consigneeFullAddress;

    /**
     * 订单对账状态：0.未对账，1.对账中，2.已对账，3.部分对账
     */
    @ApiModelProperty(value="订单对账状态：0.未对账，1.对账中，2.已对账，3.部分对账")
    private String billStatus;

    /**
     * 核销状态：0.未核销，1.已核销，2.核销驳回
     */
    @ApiModelProperty(value="核销状态：0.未核销，1.已核销，2.核销驳回")
    private String checkinStatus;

    /**
     * 订单号+来源
     */
    @ApiModelProperty(value="订单号+来源")
    private String sourceEcpOrderNo;

    /**
     * 确认下单时间
     */
    @ApiModelProperty(value = "确认下单时间")
    private LocalDateTime confirmOrderTime;

    /**
     * 发货时间
     */
    @ApiModelProperty(value = "发货时间")
    private LocalDateTime shipTime;

    /**
     * 收货时间
     */
    @ApiModelProperty(value = "收货时间")
    private LocalDateTime receiveTime;

    /**
     * 交易完成时间
     */
    @ApiModelProperty(value = "交易完成时间")
    private LocalDateTime finishTime;

    /**
     * 交易取消时间
     */
    @ApiModelProperty(value = "交易取消时间")
    private LocalDateTime cancelTime;

    /**
     * 交易关闭时间
     */
    @ApiModelProperty(value = "交易关闭时间")
    private LocalDateTime closeTime;

    /**
     * 申请开票时间
     */
    @ApiModelProperty(value = "申请开票时间")
    private LocalDateTime applyInvoiceTime;

    /**
     * 开票时间
     */
    @ApiModelProperty(value = "开票时间")
    private LocalDateTime invoiceTime;

    /**
     * 核销时间
     */
    @ApiModelProperty(value = "核销时间")
    private LocalDateTime verificationTime;

    /**
     * 付款时间
     */
    @ApiModelProperty(value = "付款时间")
    private LocalDateTime payTime;

    /**
     * 到账时间
     */
    @ApiModelProperty(value = "到账时间")
    private LocalDateTime accountTime;

    /**
     * 售后申请时间
     */
    @ApiModelProperty(value = "售后申请时间")
    private LocalDateTime afterSaleApplyTime;

    /**
     * 售后审核时间
     */
    @ApiModelProperty(value = "售后审核时间")
    private LocalDateTime afterSaleAuditTime;

    /**
     * 售后完成时间
     */
    @ApiModelProperty(value = "售后完成时间")
    private LocalDateTime afterSaleFinishTime;

    /**
     * 订单总金额
     */
    @ApiModelProperty(value = "订单总金额")
    private BigDecimal orderPrice;

    /**
     * 查询开始时间
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "查询开始时间")
    private String startTime;

    /**
     * 查询结束时间
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "查询结束时间")
    private String endTime;

    /**
     * 供应商编码
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    /**
     * 订单总金额
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "订单总金额")
    private BigDecimal totalMoney;

}
