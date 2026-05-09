package com.cnpc.shop.notify.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author yangmingquan
 * 用户通知
 */
@Data
@ApiModel(value = "用户通知")
public class MsgRespondBean {
	private static final long serialVersionUID = 1L;

	/**
	 * 消息类型：1、领用通知；2、退库通知；3、变更通知；4、借用通知；5、归还通知；6、维修通知；7、盘点通知；8、报废通知；9、系统通知
	 */
	@ApiModelProperty(value = "消息类型：1、领用通知；2、退库通知；3、变更通知；4、借用通知；5、归还通知；6、维修通知；7、盘点通知；8、报废通知；9、系统通知")
	private String msgType;

	/**
	 * 业务代码
	 */
	@ApiModelProperty(value = "业务代码")
	private String businessCode;

	/**
	 * 消息时间
	 */
	@ApiModelProperty(value = "消息时间")
	private String msgTime;

	/**
	 * 消息数量
	 */
	@ApiModelProperty(value = "消息数量")
	private Integer msgNumber;

	/**
	 * 创建时间用于排序
	 */
	@ApiModelProperty(value = "创建时间用于排序")
	private LocalDateTime createTime;

}
