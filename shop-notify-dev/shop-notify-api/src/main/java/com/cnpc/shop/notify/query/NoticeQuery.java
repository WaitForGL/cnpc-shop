package com.cnpc.shop.notify.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @title: NoticeQuery
 * @Author: wangyangyang
 * @Data: 2023/4/27 15:44
 * @Version 1.0
 */
@Getter
@Setter
@ToString
public class NoticeQuery {

    /**
     * 公告来源
     */
    @ApiModelProperty(value = "业务代码")
    private String noticeSource;

    /**
     * 标题
     */
    @ApiModelProperty(value = "标题")
    private String title;

    /**
     * 是否已读
     */
    @ApiModelProperty(value = "是否已读")
    private String readStatus;


}
