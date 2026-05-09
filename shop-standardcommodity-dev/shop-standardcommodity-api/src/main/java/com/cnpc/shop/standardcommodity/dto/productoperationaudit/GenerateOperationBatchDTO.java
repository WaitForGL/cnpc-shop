package com.cnpc.shop.standardcommodity.dto.productoperationaudit;

import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  运营机构业务员审核DTO
 * @date Created in 2024/12/28 12:01
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class GenerateOperationBatchDTO extends OperationProductQuery {

    @ApiModelProperty(value = "需求提报id列表")
    private List<String> needsRequestIds;
}
