package com.cnpc.shop.standardcommodity.dto.operationbatchpublish;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * @author gongzhenhuan
 * @date 2025-02-19
 */
@Data
public class ExportQuery {

    /**
     * 发布批次id集合
     */
    @ApiModelProperty(value="发布批次id集合")
    @NotNull(message = "发布批次Id不能为空")
    @Size(min=1,message = "发布批次Id不能为空")
    private List<Long> publishBatchIds;
}
