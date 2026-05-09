package com.cnpc.shop.standardcommodity.vo;

import com.cnpc.shop.standardcommodity.dto.ProductSupplierBiddingExcel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Created by liu2yuan
 * @description  导入结果
 * @date Created in 2023/8/1 9:51
 * @modified by ***
 */
@Setter
@Getter
public class ImportProductSupplierResult {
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
     * 导入批次编码
     */
    @ApiModelProperty(value = "导入批次编码")
    private String importBatchCode;

    /**
     * 成功集合
     */
    @ApiModelProperty(value = "成功记录")
    private List<ProductSupplierBiddingExcel> successList;

    /**
     * 失败集合
     */
    @ApiModelProperty(value = "失败记录")
    private List<ProductSupplierBiddingExcel> errorList;

}
