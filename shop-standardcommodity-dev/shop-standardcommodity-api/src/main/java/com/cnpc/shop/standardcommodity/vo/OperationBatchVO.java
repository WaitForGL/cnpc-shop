package com.cnpc.shop.standardcommodity.vo;

import com.cnpc.shop.standardcommodity.entity.OperationBatchAuditRecord;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author gongzhenhuan
 * @date 2025-02-19
 */
@Data
public class OperationBatchVO {

    @ApiModelProperty(value="批次主键")
    private Long id;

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
     * 类型 10.报审，20.评审
     */
    @ApiModelProperty(value="类型 10.报审，20.评审")
    private String type;

    /**
     * 状态 :0.待提交，1.已提交
     */
    @ApiModelProperty(value="状态 :0.待提交，1.已提交")
    private String state;

    /**
     * 创建人名称
     */
    @ApiModelProperty(value = "创建人名称")
    private String createdByName;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 数据统计概览
     */
    @ApiModelProperty(value="数据统计概览")
    private String overview;

    /**
     * 评审时间
     */
    @ApiModelProperty(value="评审时间")
    private LocalDateTime evaluationTime;

    /**
     * 驳回记录列表
     */
    @ApiModelProperty(value = "驳回记录列表")
    private List<OperationBatchAuditRecord> rejectionRecordList;

    /**
     * 驳回原因
     */
    @ApiModelProperty(value = "驳回原因")
    private String rejectionReason;

    /**
     * 驳回时间
     */
    @ApiModelProperty(value = "驳回时间")
    private LocalDateTime rejectionTime;

    /**
     * 公示依据
     */
    @ApiModelProperty("公示依据")
    private List<PublicityProveVO>  publicityProveList;

    @ApiModelProperty("公示证明材料状态0-未上传，1-已上传")
    private String publicityProveState;
}
