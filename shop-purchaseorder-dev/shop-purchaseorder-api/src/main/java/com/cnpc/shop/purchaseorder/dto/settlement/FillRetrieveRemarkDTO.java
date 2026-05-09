package com.cnpc.shop.purchaseorder.dto.settlement;

import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 回款备注入参
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "回款备注入参")
public class FillRetrieveRemarkDTO {

    /**
     * 结算单Id
     */
    @ApiModelProperty(value = "结算单Id")
    @NotNull(message = "结算单Id不能为空")
    private Long settlementId;

    /**
     * 回款备注
     */
    @ApiModelProperty(value = "回款备注")
    @NotNull(message = "回款备注不能为空")
    private String retrieveRemark;

    /**
     * 回款附件列表
     */
    @ApiModelProperty(value = "回款附件列表")
    private List<SupportingDocument> retrieveFileList;
}
