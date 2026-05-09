package com.cnpc.shop.standardcommodity.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.standardcommodity.entity.UserOperationLog;
import com.cnpc.shop.standardcommodity.service.UserOperationLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 用户操作记录表
 *
 * @author yangmingquan
 * @date 2025-08-12 10:59:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/useroperationlog" )
@Api(value = "useroperationlog", tags = "用户操作记录表管理")
public class UserOperationLogController {

    private final  UserOperationLogService userOperationLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param userOperationLog 用户操作记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    //@PreAuthorize("@pms.hasPermission('standardcommodity_useroperationlog_view')" )
    public R getUserOperationLogPage(Page page, UserOperationLog userOperationLog) {
        return R.ok(userOperationLogService.page(page, Wrappers.query(userOperationLog)));
    }


    /**
     * 通过id查询用户操作记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    //@PreAuthorize("@pms.hasPermission('standardcommodity_useroperationlog_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(userOperationLogService.getById(id));
    }

    /**
     * 新增用户操作记录表
     * @param userOperationLog 用户操作记录表
     * @return R
     */
    @ApiOperation(value = "新增用户操作记录表", notes = "新增用户操作记录表")
    @SysLog("新增用户操作记录表" )
    @PostMapping
    //@PreAuthorize("@pms.hasPermission('standardcommodity_useroperationlog_add')" )
    public R save(@RequestBody UserOperationLog userOperationLog) {
        return R.ok(userOperationLogService.save(userOperationLog));
    }

    /**
     * 修改用户操作记录表
     * @param userOperationLog 用户操作记录表
     * @return R
     */
    @ApiOperation(value = "修改用户操作记录表", notes = "修改用户操作记录表")
    @SysLog("修改用户操作记录表" )
    @PutMapping
    //@PreAuthorize("@pms.hasPermission('standardcommodity_useroperationlog_edit')" )
    public R updateById(@RequestBody UserOperationLog userOperationLog) {
        return R.ok(userOperationLogService.updateById(userOperationLog));
    }

    /**
     * 通过id删除用户操作记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除用户操作记录表", notes = "通过id删除用户操作记录表")
    @SysLog("通过id删除用户操作记录表" )
    @DeleteMapping("/{id}" )
    //@PreAuthorize("@pms.hasPermission('standardcommodity_useroperationlog_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(userOperationLogService.removeById(id));
    }

}
