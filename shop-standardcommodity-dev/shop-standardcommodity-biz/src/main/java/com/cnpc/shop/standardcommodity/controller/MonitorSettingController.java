package com.cnpc.shop.standardcommodity.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.entity.MonitorSetting;
import com.cnpc.shop.standardcommodity.service.MonitorSettingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 调价监测设置
 *
 * @author yangmingquan
 * @date 2024-12-13 15:44:02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/monitorsetting" )
@Api(value = "monitorsetting", tags = "调价监测设置管理")
public class MonitorSettingController {

    private final MonitorSettingService monitorSettingService;
    private final RemoteUserService remoteUserService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param monitorSetting 调价监测设置
     * @return R
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R<Page<MonitorSetting>> getMonitorSettingPage(Page<MonitorSetting> page, MonitorSetting monitorSetting) {
        Page<MonitorSetting> monitorSettingPage = monitorSettingService.page(page, Wrappers.query(monitorSetting).lambda().orderByDesc(MonitorSetting::getCreatedTime));
        List<MonitorSetting> monitorSettingList = monitorSettingPage.getRecords();
        if(ObjectUtil.isNotEmpty(monitorSettingList)){
            String userNames = monitorSettingList.stream().map(MonitorSetting::getCreatedBy).collect(Collectors.joining(StrUtil.COMMA));
            Map<String, SysUser> userMap = remoteUserService.getUserByUsernames(userNames, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
            monitorSettingList.forEach(m -> {
                SysUser sysUser = userMap.get(m.getCreatedBy());
                if(ObjectUtil.isNotEmpty(sysUser)){
                    m.setCreatedByName(sysUser.getFullname());
                }
            });
        }
        return R.ok(monitorSettingPage);
    }


    /**
     * 通过id查询调价监测设置
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/getLatestOne" )
    public R<MonitorSetting> getLatestOne() {
        return R.ok(monitorSettingService.getOne(Wrappers.<MonitorSetting>lambdaQuery()
                .orderByDesc(MonitorSetting::getCreatedTime)
                .last(" limit 1 ")
        ));
    }

    /**
     * 新增调价监测设置
     * @param monitorSetting 调价监测设置
     * @return R
     */
    @ApiOperation(value = "新增调价监测设置", notes = "新增调价监测设置")
    @SysLog("新增调价监测设置" )
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody MonitorSetting monitorSetting) {
        MonitorSetting setting = new MonitorSetting();
        setting.setMonitorFrequency(monitorSetting.getMonitorFrequency());
        return R.ok(monitorSettingService.save(setting));
    }

    /**
     * 修改调价监测设置
     * @param monitorSetting 调价监测设置
     * @return R
     */
    @ApiOperation(value = "修改调价监测设置", notes = "修改调价监测设置")
    @SysLog("修改调价监测设置" )
    @PutMapping("/updateById")
    public R<Boolean> updateById(@RequestBody MonitorSetting monitorSetting) {
        return R.ok(monitorSettingService.updateById(monitorSetting));
    }

    /**
     * 通过id删除调价监测设置
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除调价监测设置", notes = "通过id删除调价监测设置")
    @SysLog("通过id删除调价监测设置" )
    @DeleteMapping("/removeById/{id}" )
    public R<Boolean> removeById(@PathVariable Long id) {
        return R.ok(monitorSettingService.removeById(id));
    }

}
