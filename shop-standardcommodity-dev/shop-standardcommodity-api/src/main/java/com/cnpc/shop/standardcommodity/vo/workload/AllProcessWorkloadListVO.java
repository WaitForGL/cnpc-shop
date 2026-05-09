package com.cnpc.shop.standardcommodity.vo.workload;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 运营人员工作量统计
 * @author LXT
 */
@Data
public class AllProcessWorkloadListVO {

    /**
     * 阶段名称
     */
    @ApiModelProperty("阶段名称")
    private String phaseTypeName;

    /**
     * 总数量
     */
    @ApiModelProperty(value = "总数量")
    private Integer totalNum;

    /**
     * 通过的数量
     */
    @ApiModelProperty(value = "通过的数量")
    private Integer passNum;

    /**
     * 驳回的数量
     */
    @ApiModelProperty(value="驳回的数量")
    private Integer returnNum;
}
