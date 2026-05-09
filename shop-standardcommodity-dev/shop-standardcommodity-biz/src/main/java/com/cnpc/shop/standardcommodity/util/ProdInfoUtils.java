package com.cnpc.shop.standardcommodity.util;

import cn.hutool.core.text.CharSequenceUtil;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import org.apache.commons.lang3.StringUtils;

import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxt
 */
public class ProdInfoUtils {
    /**
     * 描述: 品牌+商品名称+型号+产品规格+计量单位+包装规格+颜色+重量+材质+功率+电压+容量
     */
    public static String getProdInfoDescription(NeedsRequest needsRequest) {
        return Stream.of(
                needsRequest.getProdInfoBrand(),
                needsRequest.getProdInfoName(),
                needsRequest.getProdInfoModel(),
                needsRequest.getProdInfoSpecifications(),
                needsRequest.getProdInfoColor(),
                needsRequest.getProdInfoWeight(),
                needsRequest.getProdInfoMaterial(),
                needsRequest.getProdInfoPower(),
                needsRequest.getProdInfoVoltage(),
                needsRequest.getProdInfoCapacity(),
                needsRequest.getProdInfoPackingSize(),
                needsRequest.getProdInfoUnit()
        )
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining(CharSequenceUtil.SPACE));
    }

}
