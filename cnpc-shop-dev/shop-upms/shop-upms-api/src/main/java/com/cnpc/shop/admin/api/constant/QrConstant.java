package com.cnpc.shop.admin.api.constant;

/**
 * @author shichaochao
 * ClassName:QrConstant.java
 * date:2022-10-27 16:13
 * Description: 二维码相关常量
 */
public interface QrConstant {
    /**
     * 二维码绑定用户信息key
     */
    String QR_BINDING_USERNAME_KEY = "username";

    /**
     * 二维码redis存储前缀
     */
    String QR_CODE_ID_PREFIX = "QR_CODE_";

    /**
     * CREATED生成
     */
    String STATUS_CREATED = "CREATED";
    /**
     * 状态: SCANNED已扫码
     */
    String STATUS_SCANNED = "SCANNED";
    /**
     * 状态: SUCCESSFUL授权成功
     */
    String STATUS_SUCCESSFUL = "SUCCESSFUL";
    /**
     * 状态: CANCEL取消授权
     */
    String STATUS_CANCEL = "CANCEL";
    /**
     * 状态: EXPIRED已过期
     */
    String STATUS_EXPIRED = "EXPIRED";

    /**
     * 同意授权
     */
    String AUTHORIZATION_AGREE = "AGREE";

    /**
     * 拒绝授权
     */
    String AUTHORIZATION_REJECT = "REJECT";

    /**
     * 扫码
     */
    String AUTHORIZATION_SCANNED = "SCANNED";

}
