package com.cnpc.shop.notify.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @Author Created By JingWen.Zhang
 * @Description
 * @Date Created in 2022/9/27 17:33
 * @Modified By
 */

@Getter
@Setter
@ToString
public class AppNoticeInfo {
    /**
     * 公告标题
     */
    @ApiModelProperty("公告标题")
    private String title;

    /**
     * 公告内容
     */
    @ApiModelProperty("公告内容")
    private String content;

    /**
     * 主键Id
     */
    @ApiModelProperty("主键Id")
    private String id;

    /**
     * 读取状态
     */
    @ApiModelProperty("读取状态 1已读 2未读")
    private String readStatus;

    /**
     * 发送时间
     */
    @ApiModelProperty("发送时间")
    private LocalDateTime sendTime;

    /**
     * 是否为用户待办
     */
    @ApiModelProperty("是否为用户待办 1是 2否")
    private String toDoStatus;

    /**
     * 发送者名称
     */
    @ApiModelProperty("发送者名称")
    private String sendUserName;

    /**
     * 文件地址
     */
    @ApiModelProperty(value = "文件地址")
    private String fileUrl;

    /**
     * 文件名称
     */
    @ApiModelProperty(value = "文件名称")
    private String fileName;
}
