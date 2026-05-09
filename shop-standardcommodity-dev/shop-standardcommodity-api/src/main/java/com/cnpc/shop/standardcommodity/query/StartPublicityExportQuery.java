package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 *
 * @author wq
 * @date 2025-11-28
 */
@Data
public class StartPublicityExportQuery {

    @ApiModelProperty("批次编号集合")
    private List<String> batchCodes;

    @ApiModelProperty("商品审核状态")
    private String submitState;

    @ApiModelProperty("批次审核状态")
    private String evaluationState;
}
