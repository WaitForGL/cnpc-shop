package com.cnpc.shop.admin.service;

import com.cnpc.shop.admin.api.dto.QrAuthorizationDTO;
import com.cnpc.shop.admin.api.vo.QrCodeVO;
import com.cnpc.shop.common.core.util.R;

/**
 * @author shop
 * @date 2018/11/14
 */
public interface MobileService {

    /**
     * 发送手机验证码
     *
     * @param mobile mobile
     * @return code
     */
    R<Boolean> sendSmsCode(String mobile);

    /**
     * 发送手机验证码
     *
     * @param mobile mobile
     * @return code
     */
    R<Boolean> sendSms(String mobile);

    /**
     * 生成二维码信息
     *
     * @return 视图信息
     */
    QrCodeVO generateQrCode();

    /**
     * 查询二维码信息
     *
     * @param qrId 二维码id
     * @return 视图信息
     */
    QrCodeVO queryQrCode(String qrId);

    /**
     * 授权
     *
     * @param dto {@link QrAuthorizationDTO}
     */
    void authorization(QrAuthorizationDTO dto);
}
