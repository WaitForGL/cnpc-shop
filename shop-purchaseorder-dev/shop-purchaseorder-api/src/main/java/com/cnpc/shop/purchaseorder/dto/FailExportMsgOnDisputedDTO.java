package com.cnpc.shop.purchaseorder.dto;

import com.cnpc.shop.purchaseorder.vo.reconciliationorderexport.DisputedOrderImportVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class FailExportMsgOnDisputedDTO {

    /**
     * 失败集合
     */
    @ApiModelProperty
    private List<DisputedOrderImportVO> errorList;

}
