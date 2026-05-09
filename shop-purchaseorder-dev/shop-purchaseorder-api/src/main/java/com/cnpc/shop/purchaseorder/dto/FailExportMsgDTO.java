package com.cnpc.shop.purchaseorder.dto;

import com.cnpc.shop.purchaseorder.vo.SeReconciliationOrderImportVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Setter
@Getter
@ToString
public class FailExportMsgDTO {

    /**
     * 失败集合
     */
    @ApiModelProperty
    private List<SeReconciliationOrderImportVO> errorList;

}
