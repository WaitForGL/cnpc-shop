package com.cnpc.shop.notify.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.notify.dto.MsgRespondBean;
import com.cnpc.shop.notify.dto.MsgTypeListRequestBean;
import com.cnpc.shop.notify.entity.PrivateMessage;
import com.cnpc.shop.notify.entity.MsgNotifyRecord;
import com.cnpc.shop.notify.service.MsgNotifyRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


/**
 * 私有消息通知信息记录表
 *
 * @author yangmingquan
 * @date 2021-06-21 17:46:37
 */
@RestController
@AllArgsConstructor
@RequestMapping("/msgnotifyrecord" )
@Api(value = "msgnotifyrecord", tags = "私有消息通知信息记录表管理")
public class MsgNotifyRecordController {

    private final  MsgNotifyRecordService msgNotifyRecordService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param msgNotifyRecord 私有消息通知信息记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    public R getMsgNotifyRecordPage(Page page, MsgNotifyRecord msgNotifyRecord) {
        return R.ok(msgNotifyRecordService.page(page, Wrappers.query(msgNotifyRecord)));
    }


    /**
     * 通过id查询私有消息通知信息记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(msgNotifyRecordService.getById(id));
    }

    /**
     * 新增私有消息通知信息记录表
     * @param msgNotifyRecord 私有消息通知信息记录表
     * @return R
     */
    @ApiOperation(value = "新增私有消息通知信息记录表", notes = "新增私有消息通知信息记录表")
    @SysLog("新增私有消息通知信息记录表" )
    @PostMapping
    public R save(@RequestBody MsgNotifyRecord msgNotifyRecord) {
        return R.ok(msgNotifyRecordService.save(msgNotifyRecord));
    }

    /**
     * 修改私有消息通知信息记录表
     * @param msgNotifyRecord 私有消息通知信息记录表
     * @return R
     */
    @ApiOperation(value = "修改私有消息通知信息记录表", notes = "修改私有消息通知信息记录表")
    @SysLog("修改私有消息通知信息记录表" )
    @PutMapping
    public R updateById(@RequestBody MsgNotifyRecord msgNotifyRecord) {
        return R.ok(msgNotifyRecordService.updateById(msgNotifyRecord));
    }

    /**
     * 通过id删除私有消息通知信息记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除私有消息通知信息记录表", notes = "通过id删除私有消息通知信息记录表")
    @SysLog("通过id删除私有消息通知信息记录表" )
    @DeleteMapping("/{id}" )
    public R removeById(@PathVariable Long id) {
        return R.ok(msgNotifyRecordService.removeById(id));
    }

	/**
	 * 获取当前登录人消息列表
	 * @return R<List<MsgRespondBean>>
	 */
	@ApiOperation(value = "获取当前登录人消息列表")
	@GetMapping("/getMessageList")
	public R<List<MsgRespondBean>> getMessageList() {
		return R.ok(this.msgNotifyRecordService.getMessageList());
	}

	/**
	 * 获取私有消息信息
	 * @return R<List<MsgNotifyRecord>>
	 */
	@GetMapping("/getMsgNotifyRecordByType")
	public R<List<PrivateMessage>> getMsgNotifyRecordByType(MsgTypeListRequestBean msgTypeListRequestBean) {
		return R.ok(this.msgNotifyRecordService.getMsgNotifyRecordByType(msgTypeListRequestBean));
	}

	/**
	 * 通过业务Code修改处理状态
	 * @param map 业务代码
	 */
	@PostMapping("/updateHandleFlagByCode")
	public R updateHandleFlagByCode(@RequestBody Map<String, Object> map) {
		String businessCode = map.get("businessCode").toString();
		String approveStatus = map.get("approveStatus") == null ? "2" : map.get("approveStatus").toString();
		this.msgNotifyRecordService.updateHandleFlagByCode(businessCode, approveStatus);
		return R.ok();
	}

}
