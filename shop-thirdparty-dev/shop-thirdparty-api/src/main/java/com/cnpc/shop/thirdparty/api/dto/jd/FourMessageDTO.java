package com.cnpc.shop.thirdparty.api.dto.jd;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 京东获取推送消息返回对象4:商品上下架变更消息
 *
 * @author zjw
 * @date 2024-11-05 08:35:38
 */
@Data
@Accessors(chain = true)
public class FourMessageDTO  implements MessageDTO{
    /**
     * 推送消息id
     */
    private Long id;
    /**
     * 推送时间
     */
    private LocalDateTime time;
    /**
     * 消息类型
     */
    private String type;
    private FourResult result;

    @Data
    @Accessors(chain = true)
    public static class FourResult {
        /**
         * 商品编号
         */
        private Long skuId;
        /**
         * state:1代表在主站（jd.com）上架；0代表下架
         */
        private Integer state;
    }
}
