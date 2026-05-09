package com.cnpc.shop.admin.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysVersionManage;
import com.cnpc.shop.admin.api.query.DateQuery;
import com.cnpc.shop.admin.util.SendMqUtil;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.admin.service.SysVersionManageService;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.common.sequence.sequence.Sequence;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


/**
 * 版本管理
 *
 * @author wuzhenyong
 * @date 2022-09-28 11:11:45
 */
@RestController
@AllArgsConstructor
@RequestMapping("/sysversionmanage" )
@Api(value = "sysversionmanage", tags = "版本管理管理")
public class SysVersionManageController {

    private final SysVersionManageService sysVersionManageService;
    private final Sequence sequence;

    /**
     * 分页查询
     * @param page 分页对象
     * @param query 版本管理
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R getSysVersionManagePage(Page page, SysVersionManage query, DateQuery dateQuery) {
        Page resultPage = sysVersionManageService.page(page, Wrappers.<SysVersionManage>lambdaQuery()
                .like(CharSequenceUtil.isNotBlank(query.getVersionNumber()), SysVersionManage::getVersionNumber, query.getVersionNumber())
                .eq(CharSequenceUtil.isNotBlank(query.getPublishingSystem()), SysVersionManage::getPublishingSystem, query.getPublishingSystem())
                .between(null != dateQuery.getStartTime() && null != dateQuery.getEndTime(), SysVersionManage::getPublishingTime, dateQuery.getStartTime(), dateQuery.getEndTime())
                .orderByDesc(SysVersionManage::getPublishingTime));
        return R.ok(resultPage);
    }

    /**
     * 分页查询
     * @param page 分页对象
     * @param query 版本管理
     * @return
     */
    @ApiOperation(value = "APP分页查询", notes = "APP分页查询")
    @GetMapping("/appPage" )
    public R getSysVersionManageAppPage(Page page, SysVersionManage query, DateQuery dateQuery) {
        Page resultPage = sysVersionManageService.page(page, Wrappers.<SysVersionManage>lambdaQuery()
                .like(CharSequenceUtil.isNotBlank(query.getVersionNumber()), SysVersionManage::getVersionNumber, query.getVersionNumber())
                .eq(CharSequenceUtil.isNotBlank(query.getPublishingSystem()), SysVersionManage::getPublishingSystem, query.getPublishingSystem())
                .between(null != dateQuery.getStartTime() && null != dateQuery.getEndTime(), SysVersionManage::getPublishingTime, dateQuery.getStartTime(), dateQuery.getEndTime())
                .isNotNull(SysVersionManage::getPublishingTime)
                .orderByDesc(SysVersionManage::getPublishingTime));
        return R.ok(resultPage);
    }


    /**
     * 通过id查询版本管理
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(sysVersionManageService.getById(id));
    }

    /**
     * 新增版本管理
     * @param sysVersionManage 版本管理
     * @return R
     */
    @ApiOperation(value = "新增版本管理", notes = "新增版本管理")
    @SysLog("新增版本管理" )
    @PostMapping
    public R save(@RequestBody SysVersionManage sysVersionManage) {
        ShopUser user = SecurityUtils.getUser();
        sysVersionManage.setCreatedBy(user.getUsername());
        sysVersionManage.setUpdatedBy(user.getUsername());
        sysVersionManage.setVersionSerialNumber(sequence.nextNo());
        return R.ok(sysVersionManageService.save(sysVersionManage));
    }

    /**
     * 修改版本管理
     * @param sysVersionManage 版本管理
     * @return R
     */
    @ApiOperation(value = "修改版本管理", notes = "修改版本管理")
    @SysLog("修改版本管理" )
    @PutMapping
    public R updateById(@RequestBody SysVersionManage sysVersionManage) {
        ShopUser user = SecurityUtils.getUser();
        sysVersionManage.setUpdatedBy(user.getUsername());
        return R.ok(sysVersionManageService.updateById(sysVersionManage));
    }

    /**
     * 通过id删除版本管理
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除版本管理", notes = "通过id删除版本管理")
    @SysLog("通过id删除版本管理" )
    @DeleteMapping("/{id}" )
    public R removeById(@PathVariable String id) {
        return R.ok(sysVersionManageService.removeById(id));
    }

    /**
     * 发布版本
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "发布版本", notes = "发布版本")
    @SysLog("发布版本" )
    @PostMapping("/publishingVersion/{id}")
    public R publishingVersion(@PathVariable("id") String id) {
        SysVersionManage entity = sysVersionManageService.getById(id);
        entity.setUpdatedTime(LocalDateTime.now());
        entity.setPublishingTime(LocalDateTime.now());
        sysVersionManageService.updateById(entity);
        // 发送实时更新版本消息
        SendMqUtil.sendVersionMessage("3", "全体人员", "版本更新", JSON.toJSONString(entity), entity.getId(), SecurityUtils.getUser().getUsername());
        return R.ok();
    }

    /**
     * 检查版本是否更新
     *
     * @param version 当前版本
     * @return R
     */
    @ApiOperation(value = "检查版本是否更新", notes = "检查版本是否更新")
    @PostMapping("/checkVersion/{version}")
    @Inner(false)
    public R<SysVersionManage> checkVersion(@PathVariable("version") String version) {
        // 获取当前版本信息
        SysVersionManage nowVersionEntity = sysVersionManageService.getOne(Wrappers.<SysVersionManage>lambdaQuery()
                .eq(SysVersionManage::getVersionNumber, version));
        // 检查是否出现新版本
        SysVersionManage newVersionEntity = sysVersionManageService.getOne(Wrappers.<SysVersionManage>lambdaQuery()
                .gt(SysVersionManage::getId, nowVersionEntity.getId())
                .isNotNull(SysVersionManage::getPublishingTime)
                .orderByDesc(SysVersionManage::getId)
                .last("limit 1"));
        return R.ok(newVersionEntity);
    }

    /**
     * 获得新版本
     *
     * @return {@link R}
     */
    @ApiOperation(value = "获取最新版本", notes = "获取最新版本")
    @GetMapping("/getNewVersion" )
    public R getNewVersion() {
        SysVersionManage newVersionEntity = sysVersionManageService.getOne(Wrappers.<SysVersionManage>lambdaQuery()
                .orderByDesc(SysVersionManage::getPublishingTime)
                .last("limit 1"));
        return R.ok(newVersionEntity);
    }

}
