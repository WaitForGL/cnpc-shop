package com.cnpc.shop.standardcommodity.vo;

import com.cnpc.shop.standardcommodity.dto.ReportDataDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @title: ImportReportDataVO
 * @Author: wangyangyang
 * @Data: 2025/8/19 15:49
 * @Version 1.0
 */
@Getter
@Setter
@ToString
public class ImportReportDataVO {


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
    private List<ReportDataDTO> successList;

    /**
     * 失败集合
     */
    @ApiModelProperty(value = "失败记录")
    private List<ReportDataDTO> errorList;

}
