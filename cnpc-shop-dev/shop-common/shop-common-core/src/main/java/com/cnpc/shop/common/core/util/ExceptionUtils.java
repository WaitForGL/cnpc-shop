package com.cnpc.shop.common.core.util;

import lombok.experimental.UtilityClass;

/**
 * @author wuzhenyong
 * ClassName:ExceptionUtils.java
 * date:2022-05-31 14:02
 * Description:
 */
@UtilityClass
public class ExceptionUtils {
    public void throwError(R r) {
        if (r.getCode() == 1) {
            throw new RuntimeException(r.getMsg());
        }
    }

}
