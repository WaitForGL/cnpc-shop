package com.cnpc.shop.standardcommodity.query.workload;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Null;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author lxt
 */
@Data
public class WorkloadListQuery {

    /**
     * 需求单位id列表
     */
    @ApiModelProperty(value="需求单位id列表")
    private List<Integer> deptIdList;

    /**
     * mdg大类集合
     */
    @ApiModelProperty(value = "mdg大类集合")
    private List<String> mdgTopCatCodes;

    /**
     * 审核时间开始
     */
    @ApiModelProperty(value="审核时间开始")
    private LocalDateTime auditTimeStart;

    /**
     * 审核时间结束
     */
    @ApiModelProperty(value="审核时间结束")
    private LocalDateTime auditTimeEnd;

    /**
     * 查询的商品审核状态
     */
    @ApiModelProperty(value = "查询的商品审核状态",hidden = true)
    @Null(message = "商品审核状态不能传值！")
    private List<String> eqStatuses;

    /**
     * 通过的商品审核状态
     */
    @ApiModelProperty(value = "通过的商品审核状态",hidden = true)
    @Null(message = "通过的商品审核状态不能传值！")
    private List<String> passStatuses;

    /**
     * 驳回的商品审核状态
     */
    @ApiModelProperty(value = "驳回的商品审核状态",hidden = true)
    @Null(message = "驳回的商品审核状态不能传值！")
    private List<String> returnStatuses;
}
