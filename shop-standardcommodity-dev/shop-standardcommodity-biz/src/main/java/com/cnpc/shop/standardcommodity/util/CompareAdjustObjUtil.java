package com.cnpc.shop.standardcommodity.util;

import cn.hutool.core.text.CharSequenceUtil;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustNeedsRequestAddDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequest;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * @author liu2Yuan
 * @date 2025/8/14 19:57
 * @description: 调价对象比较工具
 */
@Slf4j
public class CompareAdjustObjUtil {

    /**
     * 比较A码相关属性
     * @param dto d
     * @param needsRequest n
     * @return str
     */
    public static String compareAlphaObj(AdjustNeedsRequestAddDTO dto, AdjustNeedsRequest needsRequest){
        String alphaAdjustFlag = "0";
        boolean isSame = Objects.equals(dto.getMdgCatName(), needsRequest.getMdgCatName())
                && Objects.equals(dto.getMdgCatCode(), needsRequest.getMdgCatCode())
                && Objects.equals(dto.getMdgUnit(), needsRequest.getMdgUnit())
//                && Objects.equals(dto.getMdgShortDescription(), needsRequest.getMdgShortDescription())
                && Objects.equals(dto.getMdgCategoryAttributiveJson(), needsRequest.getMdgCategoryAttributiveJson())
                ;
        if(!isSame|| CharSequenceUtil.isBlank(needsRequest.getAlphaCode())){
            alphaAdjustFlag = "1";
        }
        return alphaAdjustFlag;
    }

    /**
     * 比较mdm码相关属性
     * @param dto d
     * @param needsRequest n
     * @return str
     */
    public static String compareMdmObj(AdjustNeedsRequestAddDTO dto, AdjustNeedsRequest needsRequest){
        String mdmAdjustFlag = "0";
        boolean isSame = Objects.equals(dto.getProdInfoGoodsType(), needsRequest.getProdInfoGoodsType())
                && Objects.equals(dto.getProdInfoGoodsTypeCode(), needsRequest.getProdInfoGoodsTypeCode())
                && Objects.equals(dto.getProdInfoGoodsTypeName(), needsRequest.getProdInfoGoodsTypeName())
                && Objects.equals(dto.getProdInfoBarCode(), needsRequest.getProdInfoBarCode())
                && Objects.equals(dto.getProdInfoName(), needsRequest.getProdInfoName())
                && Objects.equals(dto.getProdInfoBrand(), needsRequest.getProdInfoBrand())
                && Objects.equals(dto.getProdInfoModel(), needsRequest.getProdInfoModel())
                && Objects.equals(dto.getProdInfoSpecifications(), needsRequest.getProdInfoSpecifications())
                && Objects.equals(dto.getProdInfoUnit(), needsRequest.getProdInfoUnit())
                && Objects.equals(dto.getProdInfoPackingSize(), needsRequest.getProdInfoPackingSize())
                && Objects.equals(dto.getProdInfoColor(), needsRequest.getProdInfoColor())
                && Objects.equals(dto.getProdInfoWeight(), needsRequest.getProdInfoWeight())
                && Objects.equals(dto.getProdInfoMaterial(), needsRequest.getProdInfoMaterial())
                && Objects.equals(dto.getProdInfoPower(), needsRequest.getProdInfoPower())
                && Objects.equals(dto.getProdInfoVoltage(), needsRequest.getProdInfoVoltage())
                && Objects.equals(dto.getProdInfoCapacity(), needsRequest.getProdInfoCapacity())
                && Objects.equals(dto.getProdInfoOtherRequirements(), needsRequest.getProdInfoOtherRequirements())
//                && Objects.equals(dto.getProdInfoDescription(), needsRequest.getProdInfoDescription())
                ;
        if(!isSame||CharSequenceUtil.isBlank(needsRequest.getMdmCode())){
            mdmAdjustFlag = "1";
        }
        return mdmAdjustFlag;
    }
}
