package com.cnpc.shop.purchaseorder.vo.accountsddashboard;

import com.cnpc.shop.purchaseorder.vo.order.GoodsTypeAmountStaticVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author lxt
 * @date 2025/9/18 9:57
 * @description: 物资分类分析
 */
@Getter
@Setter
@ToString
public class OrderAmountGoodsTypeVO {

    @ApiModelProperty(value = "汇总描述")
    private String summaryDesc;

    @ApiModelProperty(value = "结果列表")
    private List<GoodsTypeAmountStaticVO> goodsTypeAmountList;

}
