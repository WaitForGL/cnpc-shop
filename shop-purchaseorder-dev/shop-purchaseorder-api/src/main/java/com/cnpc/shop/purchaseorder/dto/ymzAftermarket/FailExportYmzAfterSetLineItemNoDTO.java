package com.cnpc.shop.purchaseorder.dto.ymzAftermarket;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class FailExportYmzAfterSetLineItemNoDTO {

    /**
     * 失败集合
     */
    @ApiModelProperty
    private List<YmzAfterSetLineItemNoExportDTO> errorList;

}