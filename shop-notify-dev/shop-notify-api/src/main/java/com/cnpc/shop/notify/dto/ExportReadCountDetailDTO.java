package com.cnpc.shop.notify.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* @ClassName ExportReadCountDetailDTO.java
* @author zhangshuai
* @date 2022/9/27
* @Description 阅读统计DTO
*/

@Getter
@Setter
@ToString
@ApiModel(value = "阅读统计DTO")
public class ExportReadCountDetailDTO {


    /**
     * 关联单号
     */
    @ApiModelProperty(value = "关联单号")
    private String orderCode;

    /**
     * 公告标题
     */
    @ApiModelProperty(value = "公告标题")
    private String noticeTitle;

    /**
     * 发布时间
     */
    @ApiModelProperty(value = "发布时间")
    private String sendTime;

}
