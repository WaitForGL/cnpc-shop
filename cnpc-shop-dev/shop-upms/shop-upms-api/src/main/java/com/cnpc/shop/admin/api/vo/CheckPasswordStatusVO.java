package com.cnpc.shop.admin.api.vo;

import lombok.Data;

/**
 * @title: CheckPasswordStatusVO
 * @Author: wangyangyang
 * @Data: 2025/7/3 9:09
 * @Version 1.0
 */
@Data
public class CheckPasswordStatusVO {

    /**
     * 是否强制修改
     */
    private Boolean requireChange;

    /**
     * 修改原因
     */
    private String reason;

}
