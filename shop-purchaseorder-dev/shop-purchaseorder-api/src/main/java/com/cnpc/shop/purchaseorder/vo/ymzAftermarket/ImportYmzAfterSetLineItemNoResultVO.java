package com.cnpc.shop.purchaseorder.vo.ymzAftermarket;

import com.cnpc.shop.purchaseorder.dto.SeYmzAftermarketExportDTO;
import com.cnpc.shop.purchaseorder.dto.ymzAftermarket.YmzAfterSetLineItemNoExportDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author Created by liu2yuan
 * @description  指标导入结果
 * @date Created in 2023/8/1 9:51
 * @modified by ***
 */
@Data
public class ImportYmzAfterSetLineItemNoResultVO {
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
    private List<YmzAfterSetLineItemNoExportDTO> successList;

    /**
     * 失败集合
     */
    @ApiModelProperty(value = "失败记录")
    private List<YmzAfterSetLineItemNoExportDTO> errorList;

}
