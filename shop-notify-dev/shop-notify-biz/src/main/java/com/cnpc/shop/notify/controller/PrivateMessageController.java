package com.cnpc.shop.notify.controller;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.log.annotation.SysLog;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.notify.constant.SendStatus;
import com.cnpc.shop.notify.dto.MarkMessageReadDTO;
import com.cnpc.shop.notify.entity.PrivateMessage;
import com.cnpc.shop.notify.service.PrivateMessageService;
import com.cnpc.shop.notify.vo.NotificationVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;


/**
 * 审核消息
 *
 * @author yangmingquan
 * @date 2021-08-16 15:44:30
 */
@RestController
@AllArgsConstructor
@Slf4j
@RequestMapping("/privatemessage" )
@Api(value = "privatemessage", tags = "审核消息管理")
public class PrivateMessageController {

    private final PrivateMessageService privateMessageService;

    private final RemoteUserService remoteUserService;


	/**
	 * 分页查询
	 * @param page 分页对象
	 * @param privateMessage 审核消息
	 * @return
	 */
	@ApiOperation(value = "电商我的消息分页查询", notes = "分页查询")
	@GetMapping("/page" )
	public R<IPage<PrivateMessage>> getPrivateMessagePage(Page page, PrivateMessage privateMessage) {
		return R.ok(privateMessageService.allPage(page,privateMessage));
	}


    /**
     * 电商我的消息分页查询
     * @param page 分页对象
     * @param privateMessage 审核消息
     * @return
     */
    @ApiOperation(value = "电商我的消息分页查询", notes = "电商我的消息分页查询")
    @GetMapping("/getMyMessage" )
    public R<IPage<PrivateMessage>> getMyMessage(Page page, PrivateMessage privateMessage) {
        return R.ok(privateMessageService.getMyMessage(page, privateMessage));
    }



	/**
	 * 站内消息分页查询
	 * @param page 分页对象
	 * @param privateMessage 审核消息
	 * @return
	 */
	@ApiOperation(value = "站内消息分页查询", notes = "站内消息分页查询")
	@GetMapping("/getMyMessageWorkOrder" )
	public R<IPage<PrivateMessage>> getMyMessageWorkOrder(Page page, PrivateMessage privateMessage) {
		return R.ok(privateMessageService.getMyMessageWorkOrder(page, privateMessage));
	}



    /**
     * 通过id查询审核消息
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    public R getById(@PathVariable("id" ) Long id) { return R.ok(privateMessageService.getMessageById(id));
    }

    /**
     * 新增审核消息
     * @param privateMessage 审核消息
     * @return R
     */
    @ApiOperation(value = "新增审核消息", notes = "新增审核消息")
    @SysLog("新增审核消息" )
    @PostMapping
    public R save(@RequestBody PrivateMessage privateMessage) {
        return R.ok(privateMessageService.save(privateMessage));
    }

    /**
     * 修改审核消息
     * @param privateMessage 审核消息
     * @return R
     */
    @ApiOperation(value = "修改审核消息", notes = "修改审核消息")
    @SysLog("修改审核消息" )
    @PutMapping
    public R updateById(@RequestBody PrivateMessage privateMessage) {
        return R.ok(privateMessageService.updateById(privateMessage));
    }



    /**
     * 通过id删除审核消息
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除审核消息", notes = "通过id删除审核消息")
    @SysLog("通过id删除审核消息" )
    @DeleteMapping("/{id}" )
    public R removeById(@PathVariable Long id) {
        return R.ok(privateMessageService.removeById(id));
    }

    /**
     * 消息标记已读
     * @param dto dto
     * @return R
     */
	@ApiOperation(value = "标记消息已读",notes = "标记消息已读")
	@SysLog("修改消息信息")
	@PostMapping("/markMessageRead")
	public R<Boolean> markMessageRead(@RequestBody MarkMessageReadDTO dto){
		//标记消息已读
		return R.ok(privateMessageService.markMessageRead(dto));
	}

	/**
	 * 通过orderCode删除审核消息
	 * @param orderCode
	 * @return R
	 */
	@Inner(value = false)
	@ApiOperation(value = "通过orderCode删除审核消息", notes = "通过orderCode删除审核消息")
	@SysLog("通过orderCode删除审核消息" )
	@GetMapping("/delete/{orderCode}" )
	public R removeByOrderCode(@PathVariable("orderCode") String orderCode) {
		return R.ok(privateMessageService.remove(Wrappers.<PrivateMessage>lambdaQuery()
				.eq(PrivateMessage::getOrderCode,orderCode)));
	}

	/**
	 * 通过id查询审核消息
	 * @return R
	 */
	@ApiOperation(value = "通过登录人查询", notes = "通过登录人查询")
	@GetMapping("/getEntity" )
	public R<PrivateMessage> getEntity() {return R.ok(privateMessageService.getEntity());
	}

	/**
	 * 消息中心-我的消息 全部标记已读
	 *
	 * @return {@link R}
	 */
	@ApiOperation(value = "消息中心-我的消息 全部标记已读", notes = "消息中心-我的消息 全部标记已读")
	@SysLog("消息中心-我的消息 全部标记已读" )
	@GetMapping("/markAllRead")
	public R markAllRead(@RequestParam("messageType") String messageType){
		List<String> typeList = null;
		if(ObjectUtils.isNotEmpty(messageType)){
			typeList = Arrays.asList(messageType.split(","));
		}
		String username = SecurityUtils.getUser().getUsername();
		boolean update = privateMessageService.update(Wrappers.<PrivateMessage>lambdaUpdate()
				.set(PrivateMessage::getReadStatus, SendStatus.READ_STATUS_ONE.getValue())
				.eq(PrivateMessage::getSendSys,SendStatus.SEND_SYS_ONE.getValue())
						.in(ObjectUtils.isNotEmpty(messageType),PrivateMessage::getMessageType,typeList)
				.eq(PrivateMessage::getAcceptUserName, username));
		return R.ok(update,"全部已读");
	}


	/**
	 * 催办消息中心-我的消息 全部标记已读
	 *
	 * @return {@link R}
	 */
	@ApiOperation(value = "催办消息中心-我的消息 全部标记已读", notes = "催办消息中心-我的消息 全部标记已读")
	@SysLog("催办消息中心-我的消息 全部标记已读" )
	@PutMapping("/markAllReadSis")
	public R markAllReadSis(){
		String username = SecurityUtils.getUser().getUsername();
		boolean update = privateMessageService.update(Wrappers.<PrivateMessage>lambdaUpdate()
				.set(PrivateMessage::getReadStatus, SendStatus.READ_STATUS_ONE.getValue())
				.eq(PrivateMessage::getSendSys,SendStatus.SEND_SYS_ONE.getValue())
				//督察督办
				.eq(PrivateMessage::getMessageType, SendStatus.MSG_TYPE_TWELVE.getValue())
				.eq(PrivateMessage::getAcceptUserName, username));
		return R.ok(update,"全部已读");
	}

	/**
	 * 获取流程数量
	 *
	 * @return 各类流程数
	 */
	@Inner(value = false)
	@ApiOperation(value = "分组获取所有系统记录数(待办、已办、抄送、我发起)", notes = "分组人事测评记录数(待办、已办、抄送、我发起)")
	@GetMapping("/getGroupCount")
	public List<NotificationVO> getGroupCount(@RequestParam("mobilePhone") String mobilePhone,@RequestParam("sendSys") String sendSys) {
		return privateMessageService.getGroupApproveCount(mobilePhone,sendSys);
	}


	/**
	 * 日历助手/会议室助手 修改消息通知已读状态
	 * @param id 消息通知主键Id
	 * @return 执行结果
	 */
	@ApiOperation(value = "日历助手/会议室助手 修改消息通知已读状态", notes = "日历助手/会议室助手 修改消息通知已读状态")
	@PutMapping("/updateReadStatus/{id}")
	public R<Boolean> updateReadStatus(@PathVariable("id")String id) {
		//获取当前登录人信息
		String username = SecurityUtils.getUser().getUsername();
		return R.ok(privateMessageService.update(Wrappers.<PrivateMessage>lambdaUpdate()
				.set(PrivateMessage::getReadStatus,SendStatus.READ_STATUS_ONE.getValue())
				.eq(PrivateMessage::getId,id)
				.eq(PrivateMessage::getAcceptUserName,username)));
	}

	/**
	 * 日历助手/会议室助手 获取未读数量
	 * @param type 消息通知主键Id
	 * @return 未读数量
	 */
	@ApiOperation(value = "日历助手/会议室助手 获取未读数量", notes = "日历助手/会议室助手 获取未读数量")
	@GetMapping("/getUnreadCount/{type}")
	public R<Integer> getUnreadCount(@PathVariable("type")String type) {
		//获取当前登录人信息
		String username = SecurityUtils.getUser().getUsername();
		int size = privateMessageService.list(Wrappers.<PrivateMessage>lambdaQuery()
				.eq(PrivateMessage::getAcceptUserName, username)
				.eq(PrivateMessage::getReadStatus, SendStatus.READ_STATUS_TWO.getValue())
				.eq(PrivateMessage::getMessageType, type)
		).size();
		return R.ok(size);
	}



	/**
	 * 阿米巴：消息中心-我的消息
	 *
	 * @param page
	 * @param privateMessage
	 * @return {@link R}
	 */
	@ApiOperation(value = "阿米巴：消息中心-我的消息 列表", notes = "阿米巴：消息中心-我的消息 列表")
	@GetMapping("/ambMessagePage")
	public R<IPage<PrivateMessage>> ambMessagePage(Page page, PrivateMessage privateMessage) {
		IPage<PrivateMessage> privateMessageIPage = privateMessageService.selectAmbPage(page, privateMessage);
		return R.ok(privateMessageIPage);
	}


	/**
	 * 查看审批待办将消息已读
	 * @param privateMessage 消息
	 * @return boolean
	 */
	@ApiOperation(value = "查看审批待办将消息已读", notes = "查看审批待办将消息已读")
	@PostMapping("/readTaskTodo")
	public R<Boolean> readTaskTodo(@RequestBody PrivateMessage privateMessage){
		if(CharSequenceUtil.isBlank(privateMessage.getOrderCode())){
			return R.failed();
		}
		//查询最新一条
		PrivateMessage pm = privateMessageService.getOne(Wrappers.<PrivateMessage>lambdaQuery()
				//移动办公oa
				.eq(PrivateMessage::getSendSys, SendStatus.SEND_SYS_ONE.getValue())
				//登陆人
				.eq(PrivateMessage::getAcceptUserName, SecurityUtils.getUser().getUsername())
				//申请编号
				.eq(PrivateMessage::getOrderCode, privateMessage.getOrderCode())
				//未读
				.eq(PrivateMessage::getReadStatus, SendStatus.READ_STATUS_TWO.getValue())
				.last(" limit 1 ")
		);
		if(ObjectUtil.isEmpty(pm)){
			return R.ok(true);
		}
		pm.setReadStatus(SendStatus.READ_STATUS_ONE.getValue());
		return R.ok(privateMessageService.updateById(pm));
	}
}
