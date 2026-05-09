package com.cnpc.shop.standardcommodity.dto.adjustneedrequest;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/8/13 18:01
 * @description: 批量操作上下架DTO
 */
@Setter
@Getter
@ToString
public class AdjustBatchShelfDTO {

    @ApiModelProperty(value = "id列表")
    private List<String> idList;

    @ApiModelProperty(value = "下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    private String removeRemark;

    @ApiModelProperty(value = "下架备注")
    private String delistingRemark;
}
