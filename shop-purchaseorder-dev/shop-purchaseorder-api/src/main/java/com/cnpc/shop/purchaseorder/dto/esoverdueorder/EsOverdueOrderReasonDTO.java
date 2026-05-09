package com.cnpc.shop.purchaseorder.dto.esoverdueorder;

import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/**
 * @author gongzhenhuan
 */
@Data
public class EsOverdueOrderReasonDTO {
    /**
     * 主键Id
     */
    @ApiModelProperty(value="主键Id")
    @Size(min=1,message = "主键id不能为空！")
    private List<String> esOrderIds;

    /**
     * 超时原因
     */
    @ApiModelProperty(value="超时原因")
    @NotBlank(message = "超时原因不能为空！")
    private String timeoutReason;

    /**
     * 超时原因备注
     */
    @ApiModelProperty(value="超时原因备注")
    private String reasonRemark;

    /**
     * 预计发货时间
     */
    @ApiModelProperty(value="预计发货时间")
    private LocalDate expectDeliveryTime;

    /**
     * 证明材料等
     */
    @ApiModelProperty(value="证明材料对象")
    private List<SupportingDocument> supportingDocumentList;

}
