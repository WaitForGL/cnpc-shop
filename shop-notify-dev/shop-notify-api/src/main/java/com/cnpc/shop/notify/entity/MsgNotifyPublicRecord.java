package com.cnpc.shop.notify.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 公有消息通知信息记录表
 *
 * @author yangmingquan
 * @date 2021-06-21 17:46:37
 */
@Data
@TableName("msg_notify_public_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "公有消息通知信息记录表")
public class MsgNotifyPublicRecord extends Model<MsgNotifyPublicRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键")
    private String id;

    /**
     * 文本的显示位置
     */
    @ApiModelProperty(value="文本的显示位置")
    private Integer msgLocation;

    /**
     * 文本的序号
     */
    @ApiModelProperty(value="文本的序号")
    private Integer index;

    /**
     * 语言 zh/en
     */
    @ApiModelProperty(value="语言 zh/en")
    private String language;

    /**
     * 发送者id  0表示系统发送
     */
    @ApiModelProperty(value="发送者id  0表示系统发送")
    private Long sendId;

    /**
     * 显示的平台。1- web端， 2-移动端
     */
    @ApiModelProperty(value="显示的平台。1- web端， 2-移动端")
    private Integer displayPlatform;

    /**
     * 信息类型:1-文本、2-图片、3-语音
     */
    @ApiModelProperty(value="信息类型:1-文本、2-图片、3-语音")
    private Integer msgType;

    /**
     * 文本的标题
     */
    @ApiModelProperty(value="文本的标题")
    private String textTitle;

    /**
     * 文本的内容
     */
    @ApiModelProperty(value="文本的内容")
    private String textContent;

    /**
     * 图片描述
     */
    @ApiModelProperty(value="图片描述")
    private String imgDesc;

    /**
     * 图片存储地址
     */
    @ApiModelProperty(value="图片存储地址")
    private String imgUrl;

    /**
     * 跳转链接
     */
    @ApiModelProperty(value="跳转链接")
    private String hyperlink;

    /**
     * 重试次数
     */
    @ApiModelProperty(value="重试次数")
    private Integer tryNum;

    /**
     * 队列名称
     */
    @ApiModelProperty(value="队列名称")
    private String queueName;

    /**
     * 状态：1.消息发送中 2.消息发送成功 3.消息发送失败 4.消费成功 5.消费失败
     */
    @ApiModelProperty(value="状态：1.消息发送中 2.消息发送成功 3.消息发送失败 4.消费成功 5.消费失败")
    private String status;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
	@TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE,update = "now()")
    private LocalDateTime updatedTime;

    /**
     * 成功时间
     */
    @ApiModelProperty(value="成功时间")
    private LocalDateTime succTime;

    /**
     * 1-有效、0-删除
     */
    @ApiModelProperty(value="1-有效、0-删除")
    private String validStatus;

}
