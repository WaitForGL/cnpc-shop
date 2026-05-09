package com.cnpc.shop.mdgcode.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.dto.MdgCategoryWeightDTO;
import com.cnpc.shop.mdgcode.dto.MdmCategoryWeightDTO;
import com.cnpc.shop.mdgcode.entity.MdgCategoryWeight;
import com.cnpc.shop.mdgcode.entity.MdmCategoryWeight;
import com.cnpc.shop.mdgcode.entity.MdmDiscount;
import com.cnpc.shop.mdgcode.mapper.MdgCategoryWeightMapper;
import com.cnpc.shop.mdgcode.mapper.MdmCategoryWeightMapper;
import com.cnpc.shop.mdgcode.mapper.MdmDiscountMapper;
import com.cnpc.shop.mdgcode.service.MdgCategoryWeightService;
import com.cnpc.shop.mdgcode.vo.MdgCategoryWeightVO;
import com.cnpc.shop.mdgcode.vo.MdmCategoryWeightVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * mdg品类关联计算模型权重
 *
 * @author yangmingquan
 * @date 2024-12-13 13:39:56
 */
@Service
@RequiredArgsConstructor
public class MdgCategoryWeightServiceImpl extends ServiceImpl<MdgCategoryWeightMapper, MdgCategoryWeight> implements MdgCategoryWeightService {

    private final MdgCategoryWeightMapper mdgCategoryWeightMapper;
    private final MdmCategoryWeightMapper mdmCategoryWeightMapper;
    private final MdmDiscountMapper mdmDiscountMapper;

    @Override
    public Map<String, List<MdgCategoryWeight>> getMdgWeightMap(List<String> catCodes) {
        //鉴别
        if(ObjectUtil.isEmpty(catCodes)){
            return new HashMap<>();
        }
        //批量查询
        List<MdgCategoryWeight> mdgCategoryWeights = mdgCategoryWeightMapper.selectList(Wrappers.<MdgCategoryWeight>lambdaQuery()
                .in(MdgCategoryWeight::getCatCode, catCodes)
        );
        if(ObjectUtil.isEmpty(mdgCategoryWeights)){
            return new HashMap<>();
        }
        return mdgCategoryWeights.stream().collect(Collectors.groupingBy(MdgCategoryWeight::getCatCode));
    }

    @Override
    public Map<String, List<MdmCategoryWeight>> getMdmWeightMap(List<String> catCodes) {
        //鉴别
        if(ObjectUtil.isEmpty(catCodes)){
            return new HashMap<>();
        }
        //批量查询
        List<MdmCategoryWeight> mdmCategoryWeights = mdmCategoryWeightMapper.selectList(Wrappers.<MdmCategoryWeight>lambdaQuery()
                .in(MdmCategoryWeight::getCatCode, catCodes)
        );
        if(ObjectUtil.isEmpty(mdmCategoryWeights)){
            return new HashMap<>();
        }
        //查询关联折扣率信息
        List<MdmDiscount> mdmDiscountList = mdmDiscountMapper.selectList(Wrappers.<MdmDiscount>lambdaQuery().in(MdmDiscount::getCatCode, catCodes));
        //遍历组装折扣率
        mdmCategoryWeights.forEach(mw -> {
            //默认折扣率为0
            mw.setDiscountRate(BigDecimal.ZERO);
            Optional<MdmDiscount> op = mdmDiscountList.stream().filter(d -> "2".equals(mw.getType())&&mw.getCatCode().equals(d.getCatCode())
                    &&mw.getThirdPartySource().equals(d.getThirdPartySource())).findFirst();
            op.ifPresent(r -> mw.setDiscountRate(r.getDiscountRate()));
        });
        return mdmCategoryWeights.stream().collect(Collectors.groupingBy(MdmCategoryWeight::getCatCode));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean editMdgCategoryWeight(MdgCategoryWeightDTO mdgCategoryWeightDto) {
        //删除关联数据
        if(ObjectUtil.isEmpty(mdgCategoryWeightDto.getHistoryWeight())||CharSequenceUtil.isBlank(mdgCategoryWeightDto.getHistoryWeight().getCatCode())){
            throw new ValidateCodeException("参数缺少品类编码");
        }
        //校验
        MdgCategoryWeight historyWeight = mdgCategoryWeightDto.getHistoryWeight();
        if(ObjectUtil.isNotNull(historyWeight.getHistoryWeight())&& (BigDecimal.ZERO.compareTo(historyWeight.getHistoryWeight())>0
                ||BigDecimal.ONE.compareTo(historyWeight.getHistoryWeight())<0)){
            throw new ValidateCodeException("历史价格权重占比在0~1之间 ");
        }
        mdgCategoryWeightMapper.delete(Wrappers.<MdgCategoryWeight>lambdaQuery().eq(MdgCategoryWeight::getCatCode, mdgCategoryWeightDto.getHistoryWeight().getCatCode()));
        //初始化列表
        List<MdgCategoryWeight> mdgCategoryWeightList = new ArrayList<>();
        //历史权重
        historyWeight.setId(null);
        historyWeight.setType("1");
        historyWeight.setDelFlag(0);
        historyWeight.setRevision(0);
        //校验
        if(ObjectUtil.isNotNull(historyWeight.getHistoryWeight())&& (BigDecimal.ZERO.compareTo(historyWeight.getHistoryWeight())>0
                ||BigDecimal.ONE.compareTo(historyWeight.getHistoryWeight())<0)){
            throw new ValidateCodeException("历史价格权重占比在0~1之间。");
        }
        mdgCategoryWeightList.add(historyWeight);
        //权重明细
        List<MdgCategoryWeight> detailList = mdgCategoryWeightDto.getWeightList();
        if(ObjectUtil.isNotEmpty(detailList)){
            detailList.forEach(d -> {
                d.setId(null);
                d.setType("2");
                d.setDelFlag(0);
                d.setRevision(0);
                d.setCatCode(mdgCategoryWeightDto.getHistoryWeight().getCatCode());
            });
            mdgCategoryWeightList.addAll(detailList);
        }
        mdgCategoryWeightMapper.insertBatchSomeColumn(mdgCategoryWeightList);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean editMdmCategoryWeight(MdmCategoryWeightDTO mdmCategoryWeightDto) {
        //删除关联数据
        if(ObjectUtil.isEmpty(mdmCategoryWeightDto.getHistoryWeight())||CharSequenceUtil.isBlank(mdmCategoryWeightDto.getHistoryWeight().getCatCode())){
            throw new ValidateCodeException("参数中缺少品类编码");
        }
        //校验
        MdmCategoryWeight historyWeight = mdmCategoryWeightDto.getHistoryWeight();
        if(ObjectUtil.isNotNull(historyWeight.getHistoryWeight())&& (BigDecimal.ZERO.compareTo(historyWeight.getHistoryWeight())>0
                ||BigDecimal.ONE.compareTo(historyWeight.getHistoryWeight())<0)){
            throw new ValidateCodeException("历史价格权重占比在0~1之间。 ");
        }
        mdmCategoryWeightMapper.delete(Wrappers.<MdmCategoryWeight>lambdaQuery().eq(MdmCategoryWeight::getCatCode, mdmCategoryWeightDto.getHistoryWeight().getCatCode()));
        //初始化列表
        List<MdmCategoryWeight> mdmCategoryWeightList = new ArrayList<>();
        //历史权重
        historyWeight.setId(null);
        historyWeight.setType("1");
        historyWeight.setDelFlag(0);
        historyWeight.setRevision(0);
        mdmCategoryWeightList.add(historyWeight);
        //权重明细
        List<MdmCategoryWeight> detailList = mdmCategoryWeightDto.getWeightList();
        if(ObjectUtil.isNotEmpty(detailList)){
            detailList.forEach(d -> {
                d.setId(null);
                d.setType("2");
                d.setDelFlag(0);
                d.setRevision(0);
                d.setCatCode(mdmCategoryWeightDto.getHistoryWeight().getCatCode());
            });
            mdmCategoryWeightList.addAll(detailList);
        }
        mdmCategoryWeightMapper.insertBatchSomeColumn(mdmCategoryWeightList);
        return true;
    }

    @Override
    public MdgCategoryWeightVO getMdgCategoryWeightVO(String catCode) {
        //初始化
        MdgCategoryWeightVO mdgCategoryWeightVo = new MdgCategoryWeightVO();
        //查询权重列表
        List<MdgCategoryWeight> mdgCategoryWeights = mdgCategoryWeightMapper.selectList(Wrappers.<MdgCategoryWeight>lambdaQuery().eq(MdgCategoryWeight::getCatCode, catCode));
        if(ObjectUtil.isEmpty(mdgCategoryWeights)){
            return mdgCategoryWeightVo;
        }
        Optional<MdgCategoryWeight> op = mdgCategoryWeights.stream().filter(m -> "1".equals(m.getType())).findFirst();
        op.ifPresent(mdgCategoryWeightVo::setHistoryWeight);
        mdgCategoryWeightVo.setWeightList(mdgCategoryWeights.stream().filter(m -> "2".equals(m.getType())).collect(Collectors.toList()));
        return mdgCategoryWeightVo;
    }

    @Override
    public MdmCategoryWeightVO getMdmCategoryWeightVO(String catCode) {
        //初始化
        MdmCategoryWeightVO mdmCategoryWeightVo = new MdmCategoryWeightVO();
        //查询权重列表
        List<MdmCategoryWeight> mdmCategoryWeights = mdmCategoryWeightMapper.selectList(Wrappers.<MdmCategoryWeight>lambdaQuery().eq(MdmCategoryWeight::getCatCode, catCode));
        if(ObjectUtil.isEmpty(mdmCategoryWeights)){
            return mdmCategoryWeightVo;
        }
        Optional<MdmCategoryWeight> op = mdmCategoryWeights.stream().filter(m -> "1".equals(m.getType())).findFirst();
        op.ifPresent(mdmCategoryWeightVo::setHistoryWeight);
        mdmCategoryWeightVo.setWeightList(mdmCategoryWeights.stream().filter(m -> "2".equals(m.getType())).collect(Collectors.toList()));
        return mdmCategoryWeightVo;
    }
}
