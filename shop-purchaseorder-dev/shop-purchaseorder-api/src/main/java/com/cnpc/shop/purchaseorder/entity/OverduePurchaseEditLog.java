package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 超时订单超时原因修改记录
 *
 * @author yangmingquan
 * @date 2025-07-10 15:23:32
 */
@Data
@TableName("tb_overdue_purchase_edit_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "超时订单超时原因修改记录")
public class OverduePurchaseEditLog extends Model<OverduePurchaseEditLog> {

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
    private String id;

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
     * 经办人username
     */
    @ApiModelProperty(value="经办人username")
    private String handledBy;

    /**
     * 经办人姓名
     */
    @ApiModelProperty(value="经办人姓名")
    private String handledByFullName;

    /**
     * 经办时间
     */
    @ApiModelProperty(value="经办时间")
    private LocalDateTime handledTime;

    /**
     * 超时原因
     */
    @ApiModelProperty(value="超时原因")
    private String timeoutReason;

    /**
     * 预计发货时间
     */
    @ApiModelProperty(value="预计发货时间")
    private LocalDate expectDeliveryTime;

    /**
     * 证明材料等
     */
    @ApiModelProperty(value="证明材料等")
    private String supportingDocuments;

    /**
     * 证明材料等
     */
    @ApiModelProperty(value="证明材料对象")
    @TableField(exist = false)
    private List<SupportingDocument> supportingDocumentList;

    /**
     * 其他备注
     */
    @ApiModelProperty(value="其他备注")
    private String reasonRemark;

    @ApiModelProperty(value="是否最新：0否 1是")
    private String latest;

    @ApiModelProperty(value = "采购订单编号")
    private String purchaseOrderNo;

    @ApiModelProperty(value = "行项目号")
    private String lineItemNo;

    @ApiModelProperty(value = "订单在es中的主键")
    private String orderEsId;

}
