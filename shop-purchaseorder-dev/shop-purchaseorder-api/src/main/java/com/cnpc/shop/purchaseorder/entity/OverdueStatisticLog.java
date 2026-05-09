package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 超时订单历史统计
 *
 * @author yangmingquan
 * @date 2025-07-15 16:24:33
 */
@Data
@TableName("tb_overdue_statistic_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "超时订单历史统计")
public class OverdueStatisticLog extends Model<OverdueStatisticLog> {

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
     * 收集日期
     */
    @ApiModelProperty(value="收集日期")
    private LocalDate collectionDate;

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
     * 地区公司名称
     */
    @ApiModelProperty(value="地区公司名称")
    private String regionCompanyName;

    /**
     * 计数
     */
    @ApiModelProperty(value="计数")
    private Integer count;

    /**
     * 超时新增计数
     */
    @ApiModelProperty(value="超时新增计数")
    private Integer addCount;

    /**
     * 超时减少计数
     */
    @ApiModelProperty(value="超时减少计数")
    private Integer reduceCount;

    /**
     * 统计类型 1供应商维度 2采购商维度
     */
    @ApiModelProperty(value="统计类型 1供应商维度 2采购商维度")
    private String type;

}
