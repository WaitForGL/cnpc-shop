package com.cnpc.shop.notify.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @Author Created By JingWen.Zhang
 * @Description 公告推送数据
 * @Date Created in 2022/9/27 18:26
 * @Modified By
 */
@Getter
@Setter
@ToString
public class NoticePushDataVO {

    /**
     * 未读条数
     */
    @ApiModelProperty("未读条数")
    private Integer count;

    /**
     * 最新一条公告标题
     */
    @ApiModelProperty("最新一条公告标题")
    private String title;

    /**
     * 最新发送时间
     */
    @ApiModelProperty("最新发送时间")
    private LocalDateTime sendTime;


}
