package com.cnpc.shop.standardcommodity.util;

import lombok.Getter;
import lombok.Setter;

/**
 * @author LXT
 */
@Getter
@Setter
public class ImportBaseEntity {
    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 错误信息
     */
    private String errorMsg;
}
