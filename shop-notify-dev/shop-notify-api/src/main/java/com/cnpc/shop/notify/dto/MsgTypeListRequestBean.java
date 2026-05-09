package com.cnpc.shop.notify.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author yangmingquan
 * 消息列表查询入参
 */
@Data
@ApiModel(value = "消息列表查询入参")
public class MsgTypeListRequestBean {
	private static final long serialVersionUID = 1L;

	/**
	 * 是否处理 1、未处理；2、已处理
	 */
	@ApiModelProperty(value = "是否处理 1、未处理；2、已处理")
	private String handleFlag;

	/**
	 * 消息类型：1、领用通知；2、退库通知；3、变更通知；4、借用通知；5、归还通知；6、维修通知；7、盘点通知；8、报废通知；9、系统通知
	 */
	@ApiModelProperty(value = "消息类型：1、领用通知；2、退库通知；3、变更通知；4、借用通知；5、归还通知；6、维修通知；7、盘点通知；8、报废通知；9、系统通知")
	private String msgType;

}
