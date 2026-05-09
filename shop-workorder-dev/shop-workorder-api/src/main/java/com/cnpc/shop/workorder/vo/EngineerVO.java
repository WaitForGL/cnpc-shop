package com.cnpc.shop.workorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @title: EngineerVO
 * @Author: wangyangyang
 * @Data: 2025/4/21 19:27
 * @Version 1.0
 */
@Data
public class EngineerVO {


    /**
     * 主键
     */
    private Long id;

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    private String username;

    /**
     * 用户员工编号
     */
    @ApiModelProperty(value = "用户员工编号")
    private String usernumber;

    /**
     * 用户姓名
     */
    @ApiModelProperty(value = "用户姓名")
    private String fullname;

    /**
     * 客服名称
     */
    @ApiModelProperty(value = "客服名称")
    private String customerServiceName;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号")
    private String phone;

    /**
     * 关联用户id
     */
    @ApiModelProperty(value="关联用户id")
    private Integer userId;

    /**
     * 关联工单类别id多个id以逗号分隔
     */
    @ApiModelProperty(value="关联工单类别id多个id以逗号分隔")
    private String workOrderCategoryId;

    /**
     * 总工单数
     */
    @ApiModelProperty(value="总工单数")
    private Integer totalWorkOrderCount;


    /**
     * 完成工单数
     */
    @ApiModelProperty(value="完成工单数")
    private Integer completedWorkOrderCount;

    /**
     * 工单类型
     */
    @ApiModelProperty(value="工单类型")
    private List<WorkOrderTypeVO> responsibleTypes;

}
