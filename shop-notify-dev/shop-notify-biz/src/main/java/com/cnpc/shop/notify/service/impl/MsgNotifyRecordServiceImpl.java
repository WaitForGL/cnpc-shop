package com.cnpc.shop.notify.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.notify.constant.SendStatus;
import com.cnpc.shop.notify.dto.MsgRespondBean;
import com.cnpc.shop.notify.dto.MsgTypeListRequestBean;
import com.cnpc.shop.notify.entity.PrivateMessage;
import com.cnpc.shop.notify.entity.MsgNotifyRecord;
import com.cnpc.shop.notify.mapper.PrivateMessageMapper;
import com.cnpc.shop.notify.mapper.MsgNotifyRecordMapper;
import com.cnpc.shop.notify.service.MsgNotifyRecordService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 私有消息通知信息记录表
 *
 * @author yangmingquan
 * @date 2021-06-21 17:46:37
 */
@Service
@AllArgsConstructor
@Slf4j
public class MsgNotifyRecordServiceImpl extends ServiceImpl<MsgNotifyRecordMapper, MsgNotifyRecord> implements MsgNotifyRecordService {
	private final MsgNotifyRecordMapper msgNotifyRecordMapper;

	private final PrivateMessageMapper privateMessageMapper;

	private final RemoteUserService remoteUserService;
	/**
	 * 获取消息列表
	 * @return List<MsgRespondBean>
	 */
	@Override
	public List<MsgRespondBean> getMessageList() {
		List<MsgRespondBean> msgRespondBeans = new LinkedList<>();

		List<MsgRespondBean> msgRespondBeansNoNumber = new ArrayList<>();

		MsgRespondBean msgRespondBean;
		// 查询 领用通知
		for (int i = 1; i <= 18; i++) {
			if (i == 9) {
				// 通知消息
				List<PrivateMessage> privateMessages = getMsgNotifyRecord(String.valueOf(i), null);
				if (CollectionUtil.isNotEmpty(privateMessages)) {
					msgRespondBean = new MsgRespondBean();
					msgRespondBean.setMsgType(String.valueOf(i));
					msgRespondBean.setMsgNumber(privateMessages.size());
					msgRespondBean.setBusinessCode(privateMessages.get(0).getBusinessCode());
					msgRespondBean.setMsgTime(getMsgTime(privateMessages.get(0)));
					msgRespondBean.setCreateTime(privateMessages.get(0).getCreatedTime());
					msgRespondBeans.add(msgRespondBean);
				}
				continue;
			}
			List<PrivateMessage> privateMessages = getMsgNotifyRecord(String.valueOf(i), SendStatus.HANDLE_FLAG_ONE.getValue());
			if (CollectionUtil.isNotEmpty(privateMessages)) {
				msgRespondBean = new MsgRespondBean();
				msgRespondBean.setMsgType(String.valueOf(i));
				msgRespondBean.setMsgNumber(privateMessages.size());
				msgRespondBean.setBusinessCode(privateMessages.get(0).getBusinessCode());
				msgRespondBean.setMsgTime(getMsgTime(privateMessages.get(0)));
				msgRespondBean.setCreateTime(privateMessages.get(0).getCreatedTime());
				msgRespondBeans.add(msgRespondBean);
			} else {
				privateMessages = getMsgNotifyRecord(String.valueOf(i), SendStatus.HANDLE_FLAG_TWO.getValue());
				if (CollectionUtil.isNotEmpty(privateMessages)) {
					msgRespondBean = new MsgRespondBean();
					msgRespondBean.setMsgType(String.valueOf(i));
					msgRespondBean.setMsgNumber(0);
					msgRespondBean.setBusinessCode(privateMessages.get(0).getBusinessCode());
					msgRespondBean.setMsgTime(getMsgTime(privateMessages.get(0)));
					msgRespondBean.setCreateTime(privateMessages.get(0).getCreatedTime());
					msgRespondBeansNoNumber.add(msgRespondBean);
				}
			}

		}

		msgRespondBeans.sort((MsgRespondBean m1, MsgRespondBean m2) -> m2.getCreateTime().compareTo(m1.getCreateTime()));
		msgRespondBeansNoNumber.sort((MsgRespondBean m1, MsgRespondBean m2) -> m2.getCreateTime().compareTo(m1.getCreateTime()));

		msgRespondBeans.addAll(msgRespondBeansNoNumber);

		return msgRespondBeans;
	}

	/**
	 * 获取私有消息信息
	 * @param msgTypeListRequestBean 查询入参
	 * @return List<MsgNotifyRecord>
	 */
	@Override
	public List<PrivateMessage> getMsgNotifyRecordByType(MsgTypeListRequestBean msgTypeListRequestBean) {
		return getMsgNotifyRecord(msgTypeListRequestBean.getMsgType(), msgTypeListRequestBean.getHandleFlag());
	}

	/**
	 * 通过业务Code修改处理状态
	 * @param businessCode 业务代码
	 */
	@Override
	public void updateHandleFlagByCode(String businessCode, String approveStatus) {
		this.privateMessageMapper.updateHandleFlagByCode(businessCode, approveStatus);
	}

	/**
	 * 通过消息类型获取消息列表
	 * @param msgType  消息类型
	 * @param handleFlag 是否已处理
	 * @return List<MsgNotifyRecord>
	 */
	List<PrivateMessage> getMsgNotifyRecord(String msgType, String handleFlag) {
		// 获取当前登录人
		String username = SecurityUtils.getUser().getUsername();

		PrivateMessage privateMessage = new PrivateMessage();
		privateMessage.setAcceptUserName(username);
		privateMessage.setMessageType(msgType);
		privateMessage.setApproveStatus(handleFlag);

		List<PrivateMessage> privateMessages = this.privateMessageMapper.getList(privateMessage);

		privateMessages.forEach(obj -> {
			String[] businessCode = StrUtil.isNotBlank(obj.getBusinessCode()) ? obj.getBusinessCode().split(":") : null;
			obj.setBusinessCode(ArrayUtil.isNotEmpty(businessCode) ? businessCode[0] : "");
			obj.setCurrentNode(ArrayUtil.isNotEmpty(businessCode) ? businessCode[businessCode.length-1] : "");
			obj.setAcceptUserName(this.remoteUserService.info(obj.getAcceptUserName(), SecurityConstants.FROM_IN).getData().getSysUser().getFullname());
		});

		return privateMessages;
	}

	/**
	 * 获取消息日期
	 * @param privateMessage 私有消息
	 * @return String
	 */
	String getMsgTime(PrivateMessage privateMessage) {

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss");

		int d = LocalDateTime.now().getDayOfYear();
		int m = LocalDateTime.now().getMonthValue();
		int y = LocalDateTime.now().getYear();

		// 创建日期为今天时
		if (d == privateMessage.getCreatedTime().getDayOfYear()
				&& m == privateMessage.getCreatedTime().getMonthValue()
				&& y == privateMessage.getCreatedTime().getYear()) {
			return privateMessage.getCreatedTime().getHour() + ":" + privateMessage.getCreatedTime().getMinute() + ":" + privateMessage.getCreatedTime().getSecond();
		}

		// 创建日期是今年时
		if (y == privateMessage.getCreatedTime().getYear()) {
			return privateMessage.getCreatedTime().getMonthValue() + "-" + privateMessage.getCreatedTime().getDayOfMonth();
		} else {
			return privateMessage.getCreatedTime().getYear() + "-"
					+ privateMessage.getCreatedTime().getMonthValue() + "-" + privateMessage.getCreatedTime().getDayOfMonth();
		}
	}
}
