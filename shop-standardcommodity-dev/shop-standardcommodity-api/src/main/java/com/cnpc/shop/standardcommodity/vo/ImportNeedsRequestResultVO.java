package com.cnpc.shop.standardcommodity.vo;

import com.cnpc.shop.standardcommodity.dto.NeedsRequestBatchInExportDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustExcelDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Setter
@Getter
@ToString
public class ImportNeedsRequestResultVO {


    /**
     * 成功记录数
     */
    @ApiModelProperty(value = "成功记录数")
    private Integer successSize;

    /**
     * 失败记录数
     */
    @ApiModelProperty(value = "失败记录数")
    private Integer failSize;

    /**
     * 重复记录数
     */
    @ApiModelProperty(value = "重复记录数")
    private Integer repetitionSize;

    /**
     * 失败信息
     */
    private String errorMsg;

    /**
     * 成功集合
     */
    @ApiModelProperty(value = "成功记录")
    private List<NeedsRequestBatchInExportDTO> successList;

    /**
     * 失败集合
     */
    @ApiModelProperty(value = "失败记录")
    private List<NeedsRequestBatchInExportDTO> errorList;
}
