package com.cnpc.shop.notify.api.feign;

import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.notify.dto.AppPushDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @author wuzhenyong
 * ClassName:RemoteAppPushService.java
 * date:2022-10-14 09:13
 * Description:
 */
@FeignClient(contextId = "RemoteAppPushService", value = "shop-notify-biz")
public interface RemoteAppPushService {
    @GetMapping("/appPush/badgePush")
    R<Boolean> sendMessage(@SpringQueryMap AppPushDTO dto, @RequestHeader(SecurityConstants.FROM) String from);
}
