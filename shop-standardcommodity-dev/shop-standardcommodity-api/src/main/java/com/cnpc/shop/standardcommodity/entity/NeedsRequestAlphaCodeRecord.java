package com.cnpc.shop.standardcommodity.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * rpa系统A码查询记录表
 *
 * @author yangmingquan
 * @date 2025-06-25 16:51:15
 */
@Data
@TableName("tb_needs_request_alpha_code_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "rpa系统A码查询记录表")
public class NeedsRequestAlphaCodeRecord extends Model<NeedsRequestAlphaCodeRecord> {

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
     * 需求填报id
     */
    @ApiModelProperty(value="需求填报id")
    private Long needsRequestId;

    /**
     * 查询时间
     */
    @ApiModelProperty(value="查询时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 返回时间
     */
    @ApiModelProperty(value="返回时间")
    private LocalDateTime endTime;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * 短描述
     */
    @ApiModelProperty(value="短描述")
    private String prodInfoDescription;

    /**
     * A码值
     */
    @ApiModelProperty(value="A码值")
    private String alphaCode;

    /**
     * 标识:0抓取中 1抓取成功 2抓取为空 3抓取失败
     */
    @ApiModelProperty(value="标识:0抓取中 1抓取成功 2抓取为空 3抓取失败")
    private String status;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

    @TableField(exist = false)
    @ApiModelProperty(value="排队前边还有几位")
    private Integer queueNumber;
}
