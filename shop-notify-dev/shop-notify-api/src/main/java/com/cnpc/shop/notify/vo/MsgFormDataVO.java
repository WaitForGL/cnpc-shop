package com.cnpc.shop.notify.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shichaochao
 * ClassName: MsgFormDataVO.java
 * date: 2023/5/11 10:54
 * Description: MsgFormDataVO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MsgFormDataVO {

    /**
     * 值
     */
    @ApiModelProperty("值")
    private Object value;

    /**
     * 类型
     */
    @ApiModelProperty("类型")
    private String type;
}
