package com.cnpc.shop.notify.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.notify.dto.MsgRespondBean;
import com.cnpc.shop.notify.dto.MsgTypeListRequestBean;
import com.cnpc.shop.notify.entity.PrivateMessage;
import com.cnpc.shop.notify.entity.MsgNotifyRecord;

import java.util.List;

/**
 * 私有消息通知信息记录表
 *
 * @author yangmingquan
 * @date 2021-06-21 17:46:37
 */
public interface MsgNotifyRecordService extends IService<MsgNotifyRecord> {

	/**
	 * 获取消息列表
	 * @return List<MsgRespondBean>
	 */
	List<MsgRespondBean> getMessageList();

	/**
	 * 获取私有消息信息
	 * @param msgTypeListRequestBean 查询入参
	 * @return List<MsgNotifyRecord>
	 */
	List<PrivateMessage> getMsgNotifyRecordByType(MsgTypeListRequestBean msgTypeListRequestBean);

	/**
	 * 通过业务Code修改处理状态
	 * @param approveStatus 状态
	 * @param businessCode 业务代码
	 */
	void updateHandleFlagByCode(String businessCode, String approveStatus);
}
