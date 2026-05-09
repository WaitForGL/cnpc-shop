package com.cnpc.shop.purchaseorder.dto;

import com.cnpc.shop.purchaseorder.vo.reconciliationorderexport.DisputedOrderImportSetAuditStatusVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class FailExportMsgOnDisputedSetAuditStatusDTO {

    /**
     * 失败集合
     */
    @ApiModelProperty
    private List<DisputedOrderImportSetAuditStatusVO> errorList;

}
