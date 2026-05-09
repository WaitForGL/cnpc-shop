package com.cnpc.shop.purchaseorder.vo.accountsddashboard;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2026/1/7 9:07
 * @description: 商品交易额统计VO
 */
@Getter
@Setter
@ToString
@ColumnWidth(30)
public class GrossMerchandiseVolumeExcelVO {

    @ExcelProperty(value = "物资编码")
    private String materialCode;

    @ExcelProperty(value = "物料描述")
    private String materialDescription;

    @ExcelProperty(value = "上月交易额（元）")
    private BigDecimal currentVolume;

    @ExcelProperty(value = "累计交易额（元）")
    private BigDecimal sumVolume;

    @ExcelProperty(value = "说明")
    private String description;
}
