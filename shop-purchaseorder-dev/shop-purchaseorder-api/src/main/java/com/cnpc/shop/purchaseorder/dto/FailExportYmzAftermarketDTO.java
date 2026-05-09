package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class FailExportYmzAftermarketDTO {

    /**
     * 失败集合
     */
    @ApiModelProperty
    private List<SeYmzAftermarketExportDTO> errorList;

}