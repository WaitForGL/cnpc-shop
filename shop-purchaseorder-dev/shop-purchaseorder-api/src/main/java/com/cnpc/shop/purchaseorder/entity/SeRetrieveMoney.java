package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.purchaseorder.vo.retrievemoney.SettlementRetrieveMapVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@TableName("tb_se_retrieve_money")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "回款单")
public class SeRetrieveMoney extends Model<SeRetrieveMoney> {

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
     * 回款单编码
     */
    @ApiModelProperty(value="回款单编码")
    private String retrieveMoneyCode;

    /**
     * 回款单名称
     */
    @ApiModelProperty(value="回款单名称")
    private String retrieveMoneyName;

    /**
     * 供应商code
     */
    @ApiModelProperty(value="供应商code")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 供应商联系人
     */
    @ApiModelProperty(value="供应商联系人")
    private String supplierContact;

    /**
     * 供应商联系人手机号
     */
    @ApiModelProperty(value="供应商联系人手机号")
    private String supplierContactPhone;

    /**
     * 到账日期
     */
    @ApiModelProperty(value="到账日期")
    private LocalDate retrieveTime;

    /**
     * 收款金额
     */
    @ApiModelProperty(value="收款金额")
    private BigDecimal receivedAmount;

    /**
     * 已使用收款金额
     */
    @ApiModelProperty(value="已使用收款金额")
    private BigDecimal usedReceivedAmount;

    /**
     * 未使用收款金额
     */
    @ApiModelProperty(value="未使用收款金额")
    private BigDecimal notUsedReceivedAmount;

    /**
     * 收款单号
     */
    @ApiModelProperty(value="收款单号")
    private String receivedRecord;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 更新人姓名
     */
    @ApiModelProperty(value="更新人姓名")
    private String updatedByFullName;

    @ApiModelProperty(value="回款单流水")
    @TableField(exist = false)
    private List<SettlementRetrieveMapVO> retrieveMapList;
}
