package com.cnpc.shop.gateway.constant;

/**
 * @author shichaochao
 * ClassName:QrConstant.java
 * date:2022-10-27 18:50
 * Description: 二维码登录相关常量
 */
public interface QrConstant {

    /**
     * 二维码登录请求 参数
     */
    String QR_CODE_TOKEN_PARAMETER = "qrcode";

    /**
     * 二维码绑定用户 参数
     */
    String QR_CODE_BINDING_USER_PARAMETER = "username";

    /**
     * 状态key
     */
    String QR_CODE_REDIS_STATUS_KEY = "status";

    /**
     * 状态: 授权成功
     */
    String QR_CODE_STATUS_SUCCESS = "SUCCESSFUL";
}
