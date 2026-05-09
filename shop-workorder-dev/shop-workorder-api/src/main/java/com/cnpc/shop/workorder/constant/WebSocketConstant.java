package com.cnpc.shop.workorder.constant;

/**
 * @author wuzhenyong
 * ClassName:WebSocketConstant.java
 * date:2023-07-07 14:54
 * Description: WebSocket常量类
 */
public class WebSocketConstant {
    private WebSocketConstant() {
        throw new IllegalStateException("Utility class");
    }
    /**
     * websocket令牌密钥键
     */
    public static final String WEBSOCKET_TOKEN_KEY = "sec-websocket-protocol";
}
