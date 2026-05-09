package com.cnpc.shop.notify.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @Author Created By JingWen.Zhang
 * @Description 公告DTO
 * @Date Created in 2022/9/27 17:42
 * @Modified By
 */

@Getter
@Setter
@ToString
public class NoticeDTO {

    /**
     * 主键Id
     */
    @ApiModelProperty("主键Id")
    private Long id;

    /**
     * 读取状态 1未读 2已读
     */
    @ApiModelProperty("读取状态 1未读 2已读")
    private String readStatus;
}
