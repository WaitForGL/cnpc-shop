package com.cnpc.shop.purchaseorder.vo.order;

import com.alibaba.excel.annotation.ExcelProperty;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品交易额统计
 *
 * @author liu2Yuan
 * @date 2025/7/23 16:16
 * @description: 商品交易额统计
 */
@Data
@Accessors(chain = true)
public class CnpcTransactionVolumeVO {

    @ApiModelProperty(value = "累计商品交易额")
    private BigDecimal merchandiseVolumeSum;

    @ApiModelProperty(value = "商品交易额")
    private BigDecimal merchandiseVolumeCurrentSum;

    @ApiModelProperty(value = "数据")
    private List<TransactionVolume> transactionVolumes = new ArrayList<>();

    @ApiModelProperty(value = "未匹配订单数据（年累计）")
    private List<EsPurchaseOrder> noYearMatchOrders = new ArrayList<>();

    @ApiModelProperty(value = "未匹配订单数据（查询时间内）")
    private List<EsPurchaseOrder> noMatchOrders = new ArrayList<>();

    @Data
    @Accessors(chain = true)
    public static class TransactionVolume {
        @ApiModelProperty(value = "CNPC码")
        @ExcelProperty(value = "CNPC码", index = 0)
        private String cnpcCode;

        @ApiModelProperty(value = "物料描述")
        @ExcelProperty(value = "物料描述", index = 1)
        private String materialDescription;

        @ApiModelProperty(value = "交易额")
        @ExcelProperty(value = "交易额(万)", index = 2)
        private BigDecimal amount;

        @ApiModelProperty(value = "累计交易额")
        @ExcelProperty(value = "累计交易额(万)", index = 3)
        private BigDecimal cumulativeAmount;
    }
}
