package com.cnpc.shop.standardcommodity.vo.publishbatch;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布批次
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Data
@ApiModel(value = "发布批次")
public class PublishBatchVO {
    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @ApiModelProperty(value = "delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @ApiModelProperty(value = "租户id", hidden = true)
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @ApiModelProperty(value = "乐观锁")
    private Integer revision;

    /**
     * 批次序号
     */
    @ApiModelProperty(value="批次序号")
    private String batchCode;

    /**
     * 批次名称
     */
    @ApiModelProperty(value="批次名称")
    private String batchName;

    /**
     * 发布批次类型:1.需求发布批次 2.调价发布批次
     */
    @ApiModelProperty(value="发布批次类型:1.需求发布批次 2.调价发布批次")
    private String batchType;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value = "创建人姓名")
    private String createdByFullName;
}
