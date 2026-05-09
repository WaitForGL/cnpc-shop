package com.cnpc.shop.notify.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.cnpc.shop.admin.api.entity.UserDevice;
import com.cnpc.shop.admin.api.feign.RemoteUserDeviceService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.notify.dto.AppPushDTO;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author wuzhenyong
 * ClassName:AppPushController.java
 * date:2022-10-14 09:01
 * Description:
 */
@RestController
@AllArgsConstructor
@RequestMapping("/appPush" )
@Api(value = "appPush", tags = "APP推送控制层")
public class AppPushController {
    private final RemoteUserDeviceService remoteUserDeviceService;

    /**
     * 推送角标数量
     *
     * @param dto dto
     * @return {@link R}<{@link Boolean}>
     */
    @Inner
    @GetMapping("/badgePush")
    public R<Boolean> badgePush(@ModelAttribute AppPushDTO dto) {
        // List<UserDevice> userDeviceList = remoteUserDeviceService.getByUserName(dto.getUsername(), SecurityConstants.FROM_IN).getData();
        // Map<String, String> sendData = new HashMap<>(16);
        // // 已读类型
        // sendData.put("type", "read");
        // String badge = CharSequenceUtil.isNotBlank(dto.getBadgeNum()) ? dto.getBadgeNum() : "0";
        // sendData.put("badge", badge);
        // for (UserDevice userDevice : userDeviceList) {
        //     AppPushUtil.pushByCid(userDevice.getCid(), sendData);
        // }
        return R.ok();
    }
}
