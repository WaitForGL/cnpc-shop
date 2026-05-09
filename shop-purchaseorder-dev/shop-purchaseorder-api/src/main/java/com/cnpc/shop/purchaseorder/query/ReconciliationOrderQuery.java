package com.cnpc.shop.purchaseorder.query;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/7/23 15:49
 * @description: 订单查询参数
 */
@Data
public class ReconciliationOrderQuery {

    /**
     * 主键Id
     */
    @ApiModelProperty(value="主键Id")
    private Long id;

    /**
     * 主键Ids
     */
    @ApiModelProperty(value="主键Ids")
    private List<Long> ids;

    /**
     * 对账单批次编号
     */
    @ApiModelProperty(value="对账单批次编号")
    private String reconciliationBatchCode;

    /**
     * 对账单批次名称
     */
    @ApiModelProperty(value="对账单批次名称")
    private String reconciliationBatchName;

    /**
     * 订单确认日期开始
     */
    @ApiModelProperty(value="订单确认日期开始")
    private LocalDate orderConfirmationDateStart;

    /**
     * 订单确认日期截止
     */
    @ApiModelProperty(value="订单确认日期截止")
    private LocalDate orderConfirmationDateEnd;

    /**
     * 审核状态：-3.待处理，-2.待提交,-1.待审核,0.初审驳回,1.初审通过,2.复审驳回,3.复审通过,4.无需审核
     */
    @ApiModelProperty(value="审核状态：-3.待处理，-2.待提交,-1.待审核,0.初审驳回,1.初审通过,2.复审驳回,3.复审通过,4.无需审核")
    private List<String> auditStatus;

    /**
     * 类型 OrderReconciliationStatusEnum
     */
    @ApiModelProperty(value="类型")
    private String reconciliationStatus;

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
     * 采购订单编号
     */
    @ApiModelProperty(value="采购订单编号")
    private String purchaseOrderNo;

    /**
     * 物料编码
     */
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 物料描述
     */
    @ApiModelProperty(value="物料描述")
    private String materialDescription;

    /**
     * 地区公司名称
     */
    @ApiModelProperty(value="地区公司名称")
    private String regionCompanyName;

    /**
     * 内部组织名称
     */
    @ApiModelProperty(value="内部组织名称")
    private String internalOrganizationName;

    /**
     * 附件上传情况：1.已上传，0.未上传
     */
    @ApiModelProperty(value="附件上传情况：1.已上传，0.未上传")
    private String uploadStatus;
}
