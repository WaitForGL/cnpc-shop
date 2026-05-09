package com.cnpc.shop.xiyu.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 西域获取推送消息返回对象12:商品信息变更
 * 包含：
 * 商品名称，介绍，规格参数和商品图变更
 *
 * @author zjw
 * @date 2024-11-05 08:35:38
 */
@Data
@Accessors(chain = true)
public class SixteenMessageDTO implements MessageDTO{
    private String id;
    private LocalDateTime time;
    private String type;
    private SixteenResult result;

    @Data
    @Accessors(chain = true)
    public static class SixteenResult {
        /**
         * 商品编号
         */
        private String skuId;
    }
}
