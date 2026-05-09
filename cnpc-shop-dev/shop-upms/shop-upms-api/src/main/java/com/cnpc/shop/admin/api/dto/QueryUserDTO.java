package com.cnpc.shop.admin.api.dto;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
* @ClassName QueryUserDTO.java
* @author zhangshuai
* @date 2023/9/19
* @Description TODO
*/
@Setter
@Getter
@ToString
public class QueryUserDTO {

    /**
     * 真实名称
     */
    @ApiModelProperty("真实名称")
    private String fullName;

    /**
     * 每页显示条数，默认 10
     */
    protected long size = 10;

    /**
     * 当前页
     */
    protected long current = 1;
}
