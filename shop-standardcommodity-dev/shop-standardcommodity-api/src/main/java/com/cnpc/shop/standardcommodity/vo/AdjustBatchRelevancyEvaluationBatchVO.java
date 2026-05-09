package com.cnpc.shop.standardcommodity.vo;

import com.cnpc.shop.standardcommodity.entity.AdjustEvaluationBatch;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 调价-调价批次表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Data
@ApiModel(value = "调价-调价批次关联评审VO")
public class AdjustBatchRelevancyEvaluationBatchVO {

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
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 调价批次序号
     */
    @ApiModelProperty(value="调价批次序号")
    private String batchCode;

    /**
     * 调价批次名称
     */
    @ApiModelProperty(value="调价批次名称")
    private String batchName;

    /**
     * 状态 0创建中 1调价中 2评审中 3会审中 4待发布 5待确认 6调价完成
     */
    @ApiModelProperty(value="状态 0创建中 1调价中 2评审中 3会审中 4待发布 5待确认 6调价完成")
    private String state;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 发布批次
     */
    @ApiModelProperty(value="发布批次")
    private String publishBatchCode;

    /**
     * 关联的评审批次
     */
    @ApiModelProperty(value="关联的评审批次")
    private List<AdjustEvaluationBatch> evaluationsBatch;
}
