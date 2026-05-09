package com.cnpc.shop.notify.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @ClassName: NotificationVO
 * @author: wuhaokang
 * @date: 2022/11/10
 * @Description:
 */
@Setter
@Getter
@ToString
public class NotificationVO {

    /**
     * 通知数量
     */
    @JsonProperty("NotificationCount")
    @ApiModelProperty("通知数量")
    private String NotificationCount;

    /**
     * 通知Id
     */
    @JsonProperty("NotificationId")
    @ApiModelProperty("通知Id")
    private String NotificationId;

    /**
     * 标题
     */
    @JsonProperty("NotificationTitle")
    @ApiModelProperty("标题")
    private String NotificationTitle;

    /**
     * 副标题
     */
    @JsonProperty("NotificationSubTitle")
    @ApiModelProperty("副标题")
    private String NotificationSubTitle;

    /**
     * 系统通知时间
     */
    @JsonProperty("NotificationTime")
    @ApiModelProperty("系统通知时间")
    private String NotificationTime;

    /**
     * 通知Url
     */
    @JsonProperty("OpenUrl")
    @ApiModelProperty("通知Url")
    private String OpenUrl;

    /**
     * 请求参数
     */
    @JsonProperty("RequestParams")
    @ApiModelProperty("请求参数")
    private String RequestParams;


}
