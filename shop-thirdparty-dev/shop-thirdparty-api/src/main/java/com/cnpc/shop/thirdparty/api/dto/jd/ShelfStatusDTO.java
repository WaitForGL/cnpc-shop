package com.cnpc.shop.thirdparty.api.dto.jd;

import lombok.Data;
import lombok.experimental.Accessors;


@Data
@Accessors(chain = true)
public class ShelfStatusDTO {
    /**
     * skuId
     */
    private String sku;
    /**
     * 1：上架，0：下架
     */
    private int state;
}
