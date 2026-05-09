package com.cnpc.shop.notify.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.notify.entity.MsgNotifyPublicRecord;
import com.cnpc.shop.notify.service.MsgNotifyPublicRecordService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 公有消息通知信息记录表
 *
 * @author yangmingquan
 * @date 2021-06-21 17:46:37
 */
@RestController
@AllArgsConstructor
@RequestMapping("/msgnotifypublicrecord" )
@Api(value = "msgnotifypublicrecord", tags = "公有消息通知信息记录表管理")
public class MsgNotifyPublicRecordController {

    private final  MsgNotifyPublicRecordService msgNotifyPublicRecordService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param msgNotifyPublicRecord 公有消息通知信息记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('notify_msgnotifypublicrecord_view')" )
    public R getMsgNotifyPublicRecordPage(Page page, MsgNotifyPublicRecord msgNotifyPublicRecord) {
        return R.ok(msgNotifyPublicRecordService.page(page, Wrappers.query(msgNotifyPublicRecord)));
    }


    /**
     * 通过id查询公有消息通知信息记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('notify_msgnotifypublicrecord_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(msgNotifyPublicRecordService.getById(id));
    }

    /**
     * 新增公有消息通知信息记录表
     * @param msgNotifyPublicRecord 公有消息通知信息记录表
     * @return R
     */
    @ApiOperation(value = "新增公有消息通知信息记录表", notes = "新增公有消息通知信息记录表")
    @SysLog("新增公有消息通知信息记录表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('notify_msgnotifypublicrecord_add')" )
    public R save(@RequestBody MsgNotifyPublicRecord msgNotifyPublicRecord) {
        return R.ok(msgNotifyPublicRecordService.save(msgNotifyPublicRecord));
    }

    /**
     * 修改公有消息通知信息记录表
     * @param msgNotifyPublicRecord 公有消息通知信息记录表
     * @return R
     */
    @ApiOperation(value = "修改公有消息通知信息记录表", notes = "修改公有消息通知信息记录表")
    @SysLog("修改公有消息通知信息记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('notify_msgnotifypublicrecord_edit')" )
    public R updateById(@RequestBody MsgNotifyPublicRecord msgNotifyPublicRecord) {
        return R.ok(msgNotifyPublicRecordService.updateById(msgNotifyPublicRecord));
    }

    /**
     * 通过id删除公有消息通知信息记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除公有消息通知信息记录表", notes = "通过id删除公有消息通知信息记录表")
    @SysLog("通过id删除公有消息通知信息记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('notify_msgnotifypublicrecord_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(msgNotifyPublicRecordService.removeById(id));
    }

}
