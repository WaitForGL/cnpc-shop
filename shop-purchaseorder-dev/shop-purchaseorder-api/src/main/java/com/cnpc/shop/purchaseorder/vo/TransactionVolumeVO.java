package com.cnpc.shop.purchaseorder.vo;

import com.cnpc.shop.purchaseorder.vo.order.GoodsTypeAmountVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 品类码交易额返回对象
 * @author liu2Yuan
 * @date 2025/8/5 10:17
 * @description:
 */
@Data
public class TransactionVolumeVO {
    /**
     * 每日各类型订单计数VO
     */
    @ApiModelProperty(value="每日各类型订单计数VO")
    private List<GoodsTypeAmountVO> amountList;
    /**
     * 总交易额
     */
    @ApiModelProperty(value="总交易额")
    private BigDecimal total;
}
