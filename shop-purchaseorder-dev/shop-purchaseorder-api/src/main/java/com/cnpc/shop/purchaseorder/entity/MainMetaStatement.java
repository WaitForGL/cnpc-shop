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
 * 全平台结算单信息表
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Data
@TableName("tb_main_meta_statement")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "全平台结算单信息表")
public class MainMetaStatement extends Model<MainMetaStatement> {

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
     * 结算单号
     */
    @ApiModelProperty(value="结算单号")
    private String billNo;

    /**
     * 结算单总税价
     */
    @ApiModelProperty(value="结算单总税价")
    private BigDecimal settleTaxPrice;

    /**
     * 结算单不含税总金额（裸价）
     */
    @ApiModelProperty(value="结算单不含税总金额（裸价）")
    private BigDecimal settleNakedPrice;

    /**
     * 结算单含税总金额
     */
    @ApiModelProperty(value="结算单含税总金额")
    private BigDecimal settlePrice;

    /**
     * 发票类型1：增票 2：普票 3：电子发票 4：全电专票 5：全电普票
     */
    @ApiModelProperty(value="发票类型1：增票 2：普票 3：电子发票 4：全电专票 5：全电普票")
    private String invoiceType;

    /**
     * 发票抬头
     */
    @ApiModelProperty(value="发票抬头")
    private String invoiceTitle;

    /**
     * 发票地址
     */
    @ApiModelProperty(value="发票地址")
    private String invoiceAddress;

    /**
     * 发票电话
     */
    @ApiModelProperty(value="发票电话")
    private String invoicePhone;

    /**
     * 税号
     */
    @ApiModelProperty(value="税号")
    private String invoiceTaxNum;

    /**
     * 发票开户行
     */
    @ApiModelProperty(value="发票开户行")
    private String invoiceBank;

    /**
     * 银行账号
     */
    @ApiModelProperty(value="银行账号")
    private String invoiceBankAccount;

    /**
     * 收票单位
     */
    @ApiModelProperty(value="收票单位")
    private String invoiceCompanyName;

    /**
     * 收票人
     */
    @ApiModelProperty(value="收票人")
    private String billToer;

    /**
     * 收票人联系方式
     */
    @ApiModelProperty(value="收票人联系方式")
    private String billToContact;

    /**
     * 收票人全量地址
     */
    @ApiModelProperty(value="收票人全量地址")
    private String billToAddress;

    /**
     * 第三方申请发票唯一标识(关联发票使用)
     */
    @ApiModelProperty(value="第三方申请发票唯一标识(关联发票使用)")
    private String markId;

    /**
     * 数据来源
     */
    @ApiModelProperty(value="数据来源")
    private String dataSource;

    /**
     * 结算单来源的表id+来源
     */
    @ApiModelProperty(value="结算单来源的表id+来源")
    private String sourceEcpStatementId;

    /**
     * 【订单编号+来源】列表
     */
    @ApiModelProperty(value="【订单编号+来源】列表")
    private String sourceEcpOrderNos;

    /**
     * 结算单编号+来源
     */
    @ApiModelProperty(value="结算单编号+来源")
    private String sourceEcpStatementNo;

}
