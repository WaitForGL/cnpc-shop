package com.cnpc.shop.standardcommodity.dto.needsrequest;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import java.util.List;

/**
 * 需求填报-企业电商管理员审核表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Data
@ApiModel(value = "需求填报-企业电商管理员审核表")
public class NeedsRequestMergeQueryDTO {

    /**
     * id
     */
    @ApiModelProperty(value = "需求提报主数据id")
    @NotNull(message = "需求提报主数据id不能为空!")
    private Long needsRequestId;

    /**
     * 合并级别
     */
    @ApiModelProperty(value = "合并级别：1采购管理员合并 2运营专员初次合并 3运营专员报审合并")
    @NotNull(message = "合并级别未传值")
    private Integer mergeLevel;

    /**
     * 合并级别
     */
    @ApiModelProperty(value = "合并级别：1采购管理员合并 2运营专员初次合并 3运营专员报审合并")
    @Null(message = "该值为空！")
    private List<Integer> mergeLevelList;
}
