package com.cnpc.shop.workorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @title: WorkOrderTypeDTO
 * @Author: wangyangyang
 * @Data: 2025/4/21 17:30
 * @Version 1.0
 */
@Data
public class WorkOrderTypeDTO {

    /**
     * 主键
     */
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 工单类别名称
     */
    @NotBlank(message = "工单类别名称不能为空")
    @ApiModelProperty(value="工单类别名称")
    private String typeName;

    /**
     * logo文件地址
     */
    @ApiModelProperty(value="logo文件地址")
    private String logoImageUrl;

    /**
     * logo文件名称
     */
    @ApiModelProperty(value="logo文件名称")
    private String logoImageName;

    /**
     * 描述
     */
    @ApiModelProperty(value="描述")
    private String remark;

    /**
     * 层级
     */
    @ApiModelProperty(value="层级")
    private String level;

    /**
     * 父级id
     */
    @ApiModelProperty(value="父级id")
    private Long parentId;

    /**
     * 状态1:启用 2:禁用
     */
    @ApiModelProperty(value="状态1:启用 2:禁用")
    private String status;

    /**
     * 是否可转投诉1：可转投诉 2：不可转投诉
     */
    @ApiModelProperty(value="是否可转投诉1：可转投诉 2：不可转投诉")
    private String isTransferableComplaint;
}
