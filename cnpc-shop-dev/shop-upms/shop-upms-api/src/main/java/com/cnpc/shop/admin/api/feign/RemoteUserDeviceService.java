package com.cnpc.shop.admin.api.feign;

import com.cnpc.shop.admin.api.entity.UserDevice;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.ServiceNameConstants;
import com.cnpc.shop.common.core.util.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * @author wuzhenyong
 * ClassName:RemoteUserDeviceService.java
 * date:2022-10-13 09:25
 * Description:
 */
@FeignClient(contextId = "remoteUserDeviceService", value = ServiceNameConstants.UPMS_SERVICE)
public interface RemoteUserDeviceService {

    /**
     * 通过用户名批量查询用户设备表
     *
     * @param userNames 用户名 逗号拼接
     * @param from      从
     * @return {@link R}<{@link List}<{@link UserDevice}>>
     */
    @ApiOperation(value = "通过用户名批量查询用户设备表", notes = "通过用户名批量查询用户设备表")
    @GetMapping("/userdevice/getByUserName/{userNames}")
    R<List<UserDevice>> getByUserName(@PathVariable("userNames") String userNames, @RequestHeader(SecurityConstants.FROM) String from);
}
