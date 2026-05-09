package com.cnpc.shop.admin.controller;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.constant.EnumUtils;
import com.cnpc.shop.admin.api.entity.UserDevice;
import com.cnpc.shop.admin.service.UserDeviceService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;


/**
 * 用户设备表
 *
 * @author wuzhenyong
 * @date 2022-10-12 16:58:14
 */
@RestController
@AllArgsConstructor
@RequestMapping("/userdevice" )
@Api(value = "userdevice", tags = "用户设备表管理")
public class UserDeviceController {

    private final UserDeviceService userDeviceService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param userDevice 用户设备表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R getUserDevicePage(Page page, UserDevice userDevice) {
        return R.ok(userDeviceService.page(page, Wrappers.query(userDevice)));
    }


    /**
     * 通过id查询用户设备表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(userDeviceService.getById(id));
    }

    /**
     * 新增用户设备表
     * @param userDevice 用户设备表
     * @return R
     */
    @ApiOperation(value = "新增用户设备表", notes = "新增用户设备表")
    @SysLog("新增用户设备表" )
    @PostMapping
    public R save(@RequestBody UserDevice userDevice) {
        // 此cid设备修改已退出状态
        userDeviceService.update(null, Wrappers.<UserDevice>lambdaUpdate()
                .eq(UserDevice::getCid, userDevice.getCid())
                .set(UserDevice::getUpdatedTime, LocalDateTime.now())
                .set(UserDevice::getStatus, EnumUtils.USER_DEVICE_LOGOUT.getCode()));
        ShopUser user = SecurityUtils.getUser();
        // 检查是否存在
        UserDevice entity = userDeviceService.getOne(Wrappers.<UserDevice>lambdaQuery()
                .eq(UserDevice::getCid, userDevice.getCid())
                .eq(UserDevice::getUserName, user.getUsername()));
        if (ObjectUtil.isNotEmpty(entity)) {
            entity.setStatus(Integer.parseInt(EnumUtils.USER_DEVICE_NORMAL.getCode()));
            entity.setUpdatedTime(LocalDateTime.now());
            userDeviceService.updateById(entity);
            return R.ok(entity);
        }
        userDevice.setUserName(user.getUsername());
        return R.ok(userDeviceService.save(userDevice));
    }

    /**
     * 修改用户设备表
     * @param userDevice 用户设备表
     * @return R
     */
    @ApiOperation(value = "修改用户设备表", notes = "修改用户设备表")
    @SysLog("修改用户设备表" )
    @PutMapping
    public R updateById(@RequestBody UserDevice userDevice) {
        return R.ok(userDeviceService.updateById(userDevice));
    }

    /**
     * 通过id删除用户设备表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除用户设备表", notes = "通过id删除用户设备表")
    @SysLog("通过id删除用户设备表" )
    @DeleteMapping("/{id}" )
    public R removeById(@PathVariable String id) {
        return R.ok(userDeviceService.removeById(id));
    }

    /**
     * 通过用户名批量查询用户设备表
     *
     * @param userNames 用户名 逗号拼接
     * @return R
     */
    @ApiOperation(value = "通过用户名批量查询用户设备表", notes = "通过用户名批量查询用户设备表")
    @GetMapping("/getByUserName/{userNames}" )
    @Inner
    public R<List<UserDevice>> getByUserName(@PathVariable("userNames" ) String userNames) {
        List<UserDevice> list = userDeviceService.list(Wrappers.<UserDevice>lambdaQuery()
                .in(UserDevice::getUserName, userNames.split(","))
                .eq(UserDevice::getStatus, EnumUtils.USER_DEVICE_NORMAL.getCode()));
        return R.ok(list);
    }

    /**
     * 修改用户设备状态为已退出
     *
     * @param cid cid
     * @return {@link R}<{@link Boolean}>
     */
    @ApiOperation(value = "修改用户设备状态为已退出", notes = "修改用户设备状态为已退出")
    @PutMapping("/updateStatusByCid/{cid}" )
    @Inner(value = false)
    public R<Boolean> updateStatusByCid(@PathVariable("cid" ) String cid) {
        userDeviceService.update(null, Wrappers.<UserDevice>lambdaUpdate()
                .eq(UserDevice::getCid, cid)
                .set(UserDevice::getUpdatedTime, LocalDateTime.now())
                .set(UserDevice::getStatus, EnumUtils.USER_DEVICE_LOGOUT.getCode()));
        return R.ok();
    }

}

