package com.cnpc.shop.notify.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @Author Created By JingWen.Zhang
 * @Description 公告列表VO
 * @Date Created in 2022/9/27 17:06
 * @Modified By
 */

@Getter
@Setter
@ToString
public class AppNoticeListVO {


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
    private Long id;

    /**
     * 读取状态
     */
    @ApiModelProperty("读取状态 1未读 2已读")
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
     * 撤回状态 1撤回
     */
    @ApiModelProperty(value = "撤回状态 1撤回 ")
    private String withdrawStatus;


    /**
     * 发送人姓名
     */
    @ApiModelProperty(value = "发送人姓名 ")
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
