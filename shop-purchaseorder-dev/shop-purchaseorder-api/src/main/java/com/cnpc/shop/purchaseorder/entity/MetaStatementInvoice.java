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
 * 结算单的发票信息
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Data
@TableName("tb_meta_statement_invoice")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "结算单的发票信息")
public class MetaStatementInvoice extends Model<MetaStatementInvoice> {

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
     * 发票来源表id+来源
     */
    @ApiModelProperty(value="发票来源表id+来源")
    private String sourceEcpInvoiceId;

    /**
     * 结算单编号+来源
     */
    @ApiModelProperty(value="结算单编号+来源")
    private String sourceEcpStatementNo;

    /**
     * 第三方申请发票唯一标识
     */
    @ApiModelProperty(value="第三方申请发票唯一标识")
    private String markId;

    /**
     * 发票代码
     */
    @ApiModelProperty(value="发票代码")
    private String invoiceCode;

    /**
     * 发票号码
     */
    @ApiModelProperty(value="发票号码")
    private String invoiceNum;

    /**
     * 发票日期
     */
    @ApiModelProperty(value="发票日期")
    private LocalDateTime invoiceDate;

    /**
     * 发票金额（裸价）
     */
    @ApiModelProperty(value="发票金额（裸价）")
    private BigDecimal invoiceNakedAmount;

    /**
     * 发票税率
     */
    @ApiModelProperty(value="发票税率")
    private BigDecimal invoiceTaxRate;

    /**
     * 发票税额
     */
    @ApiModelProperty(value="发票税额")
    private BigDecimal invoiceTaxAmount;

    /**
     * 价税合计
     */
    @ApiModelProperty(value="价税合计")
    private BigDecimal invoiceAmount;

    /**
     * 发票类型
     */
    @ApiModelProperty(value="发票类型")
    private Integer invoiceType;

    /**
     * 发票链接（多个链接值，使用某个字符拼接一下）
     */
    @ApiModelProperty(value="发票链接（多个链接值，使用某个字符拼接一下）")
    private String invoiceUrls;

}
