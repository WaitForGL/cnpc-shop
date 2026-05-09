package com.cnpc.shop.mdgcode.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.constant.MdgConstant;
import com.cnpc.shop.mdgcode.dto.AttributiveValueDTO;
import com.cnpc.shop.mdgcode.dto.importparam.AttributiveValueImport;
import com.cnpc.shop.mdgcode.entity.Attributive;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import com.cnpc.shop.mdgcode.listener.AsyncBatchListener;
import com.cnpc.shop.mdgcode.mapper.AttributiveMapper;
import com.cnpc.shop.mdgcode.mapper.AttributiveValueMapper;
import com.cnpc.shop.mdgcode.service.AttributiveValueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 属性特征
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AttributiveValueServiceImpl extends ServiceImpl<AttributiveValueMapper, AttributiveValue> implements AttributiveValueService {

    private final CacheManager cacheManager;
    private final AttributiveValueMapper attributiveValueMapper;
    private final AttributiveMapper attributiveMapper;

    @Override
    public void importAttributiveValue(InputStream inputStream) {
        //开始读取
        log.info("开始执行导入A码特征属性值的文件");
        try{
            EasyExcelFactory.read(inputStream, AttributiveValueImport.class
                            ,new AsyncBatchListener())
                    .autoCloseStream(true)    // 自动关闭流
                    .ignoreEmptyRow(true)     // 跳过空行
                    .useScientificFormat(false)// 禁用科学计数法
                    .headRowNumber(1)         // 标题行位置
                    .sheet(0)         // 读取第一个sheet
                    .doRead();
        } catch (Exception e){
            log.error("读取Excel文件出现异常", e);
            throw new ValidateCodeException("读取Excel文件出现异常: " + e.getMessage());
        }
    }

    @Override
    public void saveImportData(List<AttributiveValueImport> importList) {
        //查询需要更新的数据
        List<String> attrValues = importList.stream().map(AttributiveValueImport::getAttrValue).collect(Collectors.toList());
        //删除需要更新的特征值
        attributiveValueMapper.delete(Wrappers.<AttributiveValue>lambdaQuery()
                .in(AttributiveValue::getAttrValue, attrValues));
        List<AttributiveValue> orderSaveList = new ArrayList<>();
        importList.forEach(i -> {
            //符号位置
            String attrValue = i.getAttrValue();
            int firstIndex = attrValue.indexOf("-");
            int lastIndex = attrValue.lastIndexOf("-");
            if(lastIndex != -1&&firstIndex != -1){
                AttributiveValue attributiveValue = new AttributiveValue();
                attributiveValue.setAttrValue(attrValue);
                attributiveValue.setAttrCode(attrValue.substring(0, lastIndex));
                attributiveValue.setCatCode(attrValue.substring(0, firstIndex));
                attributiveValue.setAttrValueDescriptionZh(i.getAttrValueDescriptionZh());
                attributiveValue.setAttrValueExplain(i.getAttrValueExplain());
                //启用标识
                attributiveValue.setEnable("1");
                if(CharSequenceUtil.isNotBlank(i.getEnable())&&!"启用".equals(i.getEnable())){
                    attributiveValue.setEnable("0");
                }
                orderSaveList.add(attributiveValue);
            }
        });

        if(CollUtil.isNotEmpty(orderSaveList)){
            //查询有无关联特征编码
            List<Attributive> attributives = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                    .in(Attributive::getAttrCode, orderSaveList.stream().map(AttributiveValue::getAttrCode).collect(Collectors.toList()))
            );
            if(CollUtil.isEmpty(attributives)){
                return ;
            }
            //已存在的特征编码
            List<String> attrCodesExist = attributives.stream().map(Attributive::getAttrCode).collect(Collectors.toList());
            List<AttributiveValue> orderSaveListFinal = orderSaveList.stream().filter(i -> attrCodesExist.contains(i.getAttrCode())).collect(Collectors.toList());
            log.info("此次保存/更新{}条特征值。", orderSaveListFinal.size());
            //保存特征值
            if(CollUtil.isNotEmpty(orderSaveListFinal)){
                this.saveBatch(orderSaveListFinal);
                //导入后清除所有品类缓存
                try{
                    Objects.requireNonNull(cacheManager.getCache(CategoryConstant.MDG_CODE_DETAILS)).clear();
                }catch (Exception e){
                    log.info("当前没有品类缓存");
                }
            }
        }
    }

    @Override
    public Map<String, List<AttributiveValue>> getAttrValueMap(List<String> attrCodes) {
        if(CollUtil.isEmpty(attrCodes)){
            return Collections.emptyMap();
        }
        //查询特征值
        List<AttributiveValue> valueList = attributiveValueMapper.selectList(Wrappers.<AttributiveValue>lambdaQuery()
                .eq(AttributiveValue::getEnable, MdgConstant.ATTR_VALUE_ENABLE_YES)
                .in(AttributiveValue::getAttrCode, attrCodes)
        );
        //鉴空
        if(CollUtil.isEmpty(valueList)){
            return Collections.emptyMap();
        }
        return valueList.stream().collect(Collectors.groupingBy(AttributiveValue::getAttrCode));
    }

    @Override
    public Page<AttributiveValue> getPage(Page<AttributiveValue> page, AttributiveValueDTO dto) {
        LambdaQueryWrapper<AttributiveValue> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttributiveValue::getEnable, "1");
        wrapper.eq(!ObjectUtils.isEmpty(dto.getId()), AttributiveValue::getId, dto.getId());
        wrapper.eq(StringUtils.hasText(dto.getAttrCode()), AttributiveValue::getAttrCode, dto.getAttrCode());
        wrapper.eq(StringUtils.hasText(dto.getCatCode()), AttributiveValue::getCatCode, dto.getCatCode());
        wrapper.like(StringUtils.hasText(dto.getAttrValueDescriptionZh()), AttributiveValue::getAttrValueDescriptionZh, dto.getAttrValueDescriptionZh());
        wrapper.like(StringUtils.hasText(dto.getAttrValueDescriptionEn()), AttributiveValue::getAttrValueDescriptionEn, dto.getAttrValueDescriptionEn());
        wrapper.like(StringUtils.hasText(dto.getAttrValue()), AttributiveValue::getAttrValue, dto.getAttrValue());
        return this.page(page, wrapper);
    }
}
