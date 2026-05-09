package com.cnpc.shop.workorder.util;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;

/**
 * @title: ManualMessageRequest
 * @Author: liu2Yuan
 * @Data: 2023/5/25 16:55
 * @Version 1.0
 */
public class MyStringUtils {

    public static String characterEscapeReplace(String str) {
        if (StringUtils.isBlank(str)) {
            return str;
        }
        return str.replace("&gt;", ">")
                .replace("&lt;", "<")
                .replace("&amp;", "&")
                .replace("&apos;", "'")
                .replace("&quot;", "\"")
                .replace("&reg;", "®")
                .replace("&copy;", "©")
                .replace("&trade;", "™")
                .replace("&times;", "×")
                .replace("&divide;", "÷")
                .replace("&asymp;", "≈")
                .replace("&le;", "≤")
                .replace("&ge;", "≥");
    }
}