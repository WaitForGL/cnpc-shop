package com.cnpc.shop.notify.utils;


import com.alibaba.fastjson.JSON;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.notify.constant.SendStatus;
import lombok.experimental.UtilityClass;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Map;

/**
 * @author wuzhenyong
 * ClassName:WebSocketUtil.java
 * date:2022-03-31 15:41
 * Description:
 */
@UtilityClass
public class WebSocketUtil {

    /**
     * 发送到websocket
     *
     * @param sendClient 发送端
     * @param recId      接收人ID
     * @param content    内容
     */
    public void sendToWebsocket(String sendClient, String recId, Map<String, String> content) {
        SimpMessagingTemplate simpMessagingTemplate = SpringContextHolder.getBean(SimpMessagingTemplate.class);
        String s = JSON.toJSONString(content);
        String target = "";
        if (sendClient.equals(SendStatus.WEBSOCKET_SEND_SYS_TWO.getValue())) {
            // 管理端
            target = String.format("/oa/%s/%s", recId, SendStatus.WEBSOCKET_SEND_SYS_TWO.getDescription());
        } else if (sendClient.equals(SendStatus.WEBSOCKET_SEND_SYS_THREE.getValue())) {
            // PDA
            target = String.format("/oa/%s/%s", recId, SendStatus.WEBSOCKET_SEND_SYS_THREE.getDescription());
        } else if (sendClient.equals(SendStatus.WEBSOCKET_SEND_SYS_ONE.getValue())) {
            // 全平台
            target = String.format("/oa/%s/%s", recId, SendStatus.WEBSOCKET_SEND_SYS_ONE.getDescription());
        }
        simpMessagingTemplate.convertAndSend(target, content);
    }

}
