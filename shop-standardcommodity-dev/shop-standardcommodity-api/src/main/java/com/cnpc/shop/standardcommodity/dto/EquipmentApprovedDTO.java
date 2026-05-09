package com.cnpc.shop.standardcommodity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author gongzhenhuan
 */
@Data
public class EquipmentApprovedDTO {

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private List<Long> needRequestIdList;
}
