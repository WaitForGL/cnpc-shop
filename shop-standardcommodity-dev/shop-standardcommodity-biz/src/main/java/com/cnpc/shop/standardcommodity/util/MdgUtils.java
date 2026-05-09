package com.cnpc.shop.standardcommodity.util;

import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author lxt
 */
public class MdgUtils {


    public static String getFirstCode(String mdgStr) {
        String code = "";
        if (StringUtils.isBlank(mdgStr)) {
            return code;
        }

        Pattern pattern = Pattern.compile(StandardCommodityConstant.MDG_SPLIT_PATTERN_TOP_CODE);
        Matcher matcher = pattern.matcher(mdgStr);
        if (matcher.find()) {
            code = matcher.group();
        }
        return code;
    }
}
