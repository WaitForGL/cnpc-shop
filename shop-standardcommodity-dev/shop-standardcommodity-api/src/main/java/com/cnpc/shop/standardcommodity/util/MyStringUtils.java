package com.cnpc.shop.standardcommodity.util;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;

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