package com.cnpc.shop.notify.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author yangmingquan
 * rabbitMq配置表
 */
@Data
@TableName("bidding_queue_config")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "rabbitMq配置表")
public class BiddingQueueConfig extends Model<BiddingQueueConfig>  {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId(type = IdType.AUTO)
	@ApiModelProperty(value = "主键")
	private String id;

	/**
	 * 交换机名称
	 */
	@ApiModelProperty(value = "交换机名称")
	private String exchange;

	/**
	 * 队列名称
	 */
	@ApiModelProperty(value = "队列名称")
	private String queue;

	/**
	 * 状态：1、使用，2、废弃
	 */
	@ApiModelProperty(value = "状态：1、使用，2、废弃")
	private String status;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private Date createtime;


}
