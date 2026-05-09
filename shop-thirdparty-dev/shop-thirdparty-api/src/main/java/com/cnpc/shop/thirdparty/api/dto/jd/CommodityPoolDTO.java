package com.cnpc.shop.thirdparty.api.dto.jd;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 商品池信息
 *
 * @author zjw
 * @date 2024-11-05 08:35:38
 */
@Data
@Accessors(chain = true)
public class CommodityPoolDTO {
    /**
     * 商品池名称
     */
    private String name;
    /**
     * 商品池编号
     */
    private String pageNum;
}
