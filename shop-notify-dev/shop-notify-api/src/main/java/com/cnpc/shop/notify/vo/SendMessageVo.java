package com.cnpc.shop.notify.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 消息发送Vo
 *
 * @author zhaosida
 * @date 2021年07月29日18:42:53$
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
@ApiModel(value = "消息发送Vo")
public class SendMessageVo {

	/**
	 * 通道key
	 */
	@ApiModelProperty(value = "通道key")
	private String key;

	/**
	 * 接收人
	 */
	@ApiModelProperty(value = "接收人")
	private String recName;

	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;

	/**
	 * 内容
	 */
	@ApiModelProperty(value = "内容")
	private String conten;

	/**
	 * 消息类型
	 */
	@ApiModelProperty(value = "消息类型")
	private String msgType;
}
