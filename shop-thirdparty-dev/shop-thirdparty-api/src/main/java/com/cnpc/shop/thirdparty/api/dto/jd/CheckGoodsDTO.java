package com.cnpc.shop.thirdparty.api.dto.jd;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @program: shop-thirdparty
 * @description: 下单前校验商品
 * @author: zhangchenb
 * @create: 2024-12-04 10:23
 **/
@Data
@Accessors(chain = true)
public class CheckGoodsDTO {
    /**
     *商品编码
     */
    private Long skuId;
    /**
     *可采状态（true可采，false不可采）
     */
    private Boolean canPurchase;
    /**
     *不可采的描述信息
     */
    private List<String> messageList;
}
