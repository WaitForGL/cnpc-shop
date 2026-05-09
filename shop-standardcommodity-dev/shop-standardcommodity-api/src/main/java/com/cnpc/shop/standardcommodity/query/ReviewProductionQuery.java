package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author gongzhenhuan
 */
@Data
public class ReviewProductionQuery {

    /**
     * 品类组id列表
     */
    @ApiModelProperty(value = "品类组id列表")
    private List<Long> categoryReviewTeamIdList;
}
