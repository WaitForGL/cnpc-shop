package com.cnpc.shop.purchaseorder.util;

import cn.hutool.core.text.CharSequenceUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxt
 */
public class ProdInfoUtils {
    private ProdInfoUtils(){}
    /**
     * 描述: 品牌+商品名称+型号+产品规格+计量单位+包装规格+颜色+重量+材质+功率+电压+容量
     */
    public static String getProdInfoDescription(Map<String, Object> sourceAsMap) {
        return Stream.of(
                        sourceAsMap.getOrDefault("prodInfoBrand", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoName", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoModel", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoSpecifications", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoColor", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoWeight", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoMaterial", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoPower", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoVoltage", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoCapacity", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoPackingSize", "").toString(),
                        sourceAsMap.getOrDefault("prodInfoUnit", "").toString()
                )
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining(CharSequenceUtil.SPACE));
    }

}
