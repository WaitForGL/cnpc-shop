package com.cnpc.shop.thirdparty.api.dto.jd;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 京东获取推送消息返回对象6:商品池内商品添加、删除消息
 *
 * @author zjw
 * @date 2024-11-05 08:35:38
 */
@Data
@Accessors(chain = true)
public class SixMessageDTO  implements MessageDTO{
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
    private SixResult result;

    @Data
    @Accessors(chain = true)
    public static class SixResult {
        /**
         * 商品编号
         */
        private Long skuId;
        /**
         * state: 1添加，2删除
         */
        private Integer state;
        /**
         * 商品池编号
         */
        private Long pageNum;
    }
}
