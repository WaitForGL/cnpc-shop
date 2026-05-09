package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.standardcommodity.vo.PublicityProveVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作批次
 *
 * @author yangmingquan
 * @date 2025-02-19 08:45:35
 */
@Data
@TableName("tb_operation_batch")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "操作批次")
public class OperationBatch extends Model<OperationBatch> {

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
     * 创建人名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "创建人名称")
    private String createdByName;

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
     * 只有评审结束状态才能进行提交，否则不能提交
     * 状态 :-2(排重中)，-1.未开始(等待组长单位发起评审)，0.评审进行中，1.评审批次已提交(不用了),2.已完成，3被驳回(不用了)，4.评审结束，会审中(只有评审结束状态才能进行提交，否则不能提交)
     */
    @ApiModelProperty(value="状态 :-2(排重中)，-1.未开始(等待组长单位发起评审)，0.评审进行中，1.评审批次已提交(不用了),2.已完成，3被驳回(不用了)，4.评审结束，会审中(只有评审结束状态才能进行提交，否则不能提交)，5.公示中，6.公示完成")
    private String state;

    /**
     * 评审时间
     */
    @ApiModelProperty(value="评审时间")
    private LocalDateTime evaluationTime;

    /**
     * 发布批次
     */
    @ApiModelProperty(value="发布批次")
    private String publishBatchCode;

    /**
     * 发布批次名称
     */
    @ApiModelProperty(value="发布批次名称")
    private String publishBatchName;

    /**
     * 数据统计概览
     */
    @TableField(exist = false)
    @ApiModelProperty(value="数据统计概览")
    private String overview;

    /**
     * 业务数量
     */
    @TableField(exist = false)
    @ApiModelProperty(value="业务数量")
    private Integer businessNum;

    /**
     * 未补充数量
     */
    @TableField(exist = false)
    @ApiModelProperty(value="未补充数量")
    private Integer noEncodingFlagNum;

    @ApiModelProperty(value="公示证明材料路径")
    private String publicityProveUrl;

    @ApiModelProperty(value="公示证明材料名称")
    private String publicityProveName;

    @ApiModelProperty(value="公示证明材料状态0-未上传，1-已上传")
    private String publicityProveState;

    @TableField(exist = false)
    @ApiModelProperty(value="公示依据集合")
    private List<PublicityProveVO> publicityProveList;
}
