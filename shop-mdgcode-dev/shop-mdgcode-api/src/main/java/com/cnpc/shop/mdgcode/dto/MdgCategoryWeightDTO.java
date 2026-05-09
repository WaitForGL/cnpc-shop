package com.cnpc.shop.mdgcode.dto;

import com.cnpc.shop.mdgcode.entity.MdgCategoryWeight;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  加权参数DTO
 * @date Created in 2024/12/14 12:06
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class MdgCategoryWeightDTO {

    @ApiModelProperty(value = "历史权重占比")
    private MdgCategoryWeight historyWeight;

    @ApiModelProperty(value = "权重明细列表")
    private List<MdgCategoryWeight> weightList;

}
