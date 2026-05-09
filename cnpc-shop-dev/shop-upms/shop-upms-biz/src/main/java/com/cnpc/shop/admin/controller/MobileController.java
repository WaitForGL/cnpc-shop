package com.cnpc.shop.admin.controller;

import com.cnpc.shop.admin.api.dto.QrAuthorizationDTO;
import com.cnpc.shop.admin.api.vo.QrCodeVO;
import com.cnpc.shop.admin.service.MobileService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.annotation.Inner;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author shop
 * @date 2018/11/14
 * <p>
 * 手机验证码
 */
@RestController
@AllArgsConstructor
@RequestMapping("/mobile")
@Api(value = "mobile", tags = "手机管理模块")
public class MobileController {

    private final MobileService mobileService;

    @Inner(value = false)
    @GetMapping("/{mobile}")
    public R sendSmsCode(@PathVariable String mobile) {
        return mobileService.sendSmsCode(mobile);
    }

    @Inner(value = false)
    @GetMapping("/sendSms/{mobile}")
    public R sendSms(@PathVariable String mobile) {
        return mobileService.sendSms(mobile);
    }

    /**
     * 生成二维码信息
     *
     * @return 二维码信息
     */
    @Inner(value = false)
    @ApiOperation(value = "生成二维码信息", notes = "生成二维码信息")
    @PostMapping("/generateQrCode")
    public R<QrCodeVO> generateQrCode() {
        return R.ok(mobileService.generateQrCode());
    }

    /**
     * 查询二维码信息
     *
     * @param qrId 二维码id
     * @return 二维码信息
     */
    @Inner(value = false)
    @ApiOperation(value = "查询二维码状态", notes = "查询二维码状态")
    @GetMapping("/queryQrCode/{qrId}")
    public R<QrCodeVO> queryQrCode(@PathVariable("qrId") String qrId) {
        return R.ok(mobileService.queryQrCode(qrId));
    }

    /**
     * 二维码登录授权
     *
     * @param dto {@link QrAuthorizationDTO}
     * @return {@link R}
     */
    @ApiOperation(value = "二维码授权", notes = "二维码授权")
    @PutMapping("/authorization")
    public R<Object> authorization(@RequestBody @Validated QrAuthorizationDTO dto) {
        //授权
        mobileService.authorization(dto);
        return R.ok();
    }

}
