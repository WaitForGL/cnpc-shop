package com.cnpc.shop.mdgcode.service.impl;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.read.listener.PageReadListener;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.entity.MdmDiscount;
import com.cnpc.shop.mdgcode.mapper.MdmDiscountMapper;
import com.cnpc.shop.mdgcode.query.MdmDiscountPageQuery;
import com.cnpc.shop.mdgcode.service.MdmDiscountService;
import com.cnpc.shop.mdgcode.vo.mdmdiscount.DiscountImport;
import com.cnpc.shop.mdgcode.vo.mdmdiscount.MdmDiscountExcelVO;
import com.cnpc.shop.mdgcode.vo.mdmdiscount.MdmDiscountImportExcelVO;
import com.cnpc.shop.mdgcode.vo.mdmdiscount.MdmDiscountImportResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * @author Created by liu2Yuan
 * @description  折扣率业务实现
 * @date Created in 2024/12/20 10:00
 * @modified by ***
 */
@Service
@RequiredArgsConstructor
public class MdmDiscountServiceImpl extends ServiceImpl<MdmDiscountMapper, MdmDiscount> implements MdmDiscountService {

    private final MdmDiscountMapper mdmDiscountMapper;
    private final RemoteDictService remoteDictService;

    @Override
    public Page<MdmDiscount> getMdmDiscountPage(Page page, MdmDiscountPageQuery query) {
        Page<MdmDiscount> discountPage = mdmDiscountMapper.selectPage(page, Wrappers.<MdmDiscount>lambdaQuery()
                .like(CharSequenceUtil.isNotBlank(query.getLargeCategoryName()), MdmDiscount::getLargeCategoryName, query.getLargeCategoryName())
                .like(CharSequenceUtil.isNotBlank(query.getGoodsCategoryName()), MdmDiscount::getGoodsCategoryName, query.getGoodsCategoryName())
                .like(CharSequenceUtil.isNotBlank(query.getMiddleCategoryName()), MdmDiscount::getMiddleCategoryName, query.getMiddleCategoryName())
                .like(CharSequenceUtil.isNotBlank(query.getSubclassCategoryName()), MdmDiscount::getSubclassCategoryName, query.getSubclassCategoryName())
                .like(CharSequenceUtil.isNotBlank(query.getPackageName()), MdmDiscount::getPackageName, query.getPackageName())
                .like(CharSequenceUtil.isNotBlank(query.getBatchCode()), MdmDiscount::getBatchCode, query.getBatchCode())
                .like(CharSequenceUtil.isNotBlank(query.getCatCode()), MdmDiscount::getCatCode, query.getCatCode())
                .eq(CharSequenceUtil.isNotBlank(query.getThirdPartySource()), MdmDiscount::getThirdPartySource, query.getThirdPartySource())
                .orderByDesc(MdmDiscount::getCreatedTime)
        );
        if(ObjectUtil.isEmpty(discountPage.getRecords())){
            return discountPage;
        }
        //字典
        List<SysDictItem> sysDictItems = remoteDictService.getDictByType(CategoryConstant.DICT_SHOP_SUPPLIER).getData();
        Map<String, String> dictMap = new HashMap<>(16);
        if(ObjectUtil.isNotEmpty(sysDictItems)){
            dictMap = sysDictItems.stream().collect(Collectors.toMap(SysDictItem::getValue, SysDictItem::getLabel));
        }
        Map<String, String> finalDictMap = dictMap;
        discountPage.getRecords().forEach( d -> {
            String thirdPartySourceName = finalDictMap.get(d.getThirdPartySource());
            if(CharSequenceUtil.isNotBlank(thirdPartySourceName)){
                d.setThirdPartySource(thirdPartySourceName);
            }
        });
        return discountPage;
    }

    @Override
    public List<MdmDiscountExcelVO> exportExcelList(MdmDiscountPageQuery query) {
        List<MdmDiscount> discountList = mdmDiscountMapper.selectList(Wrappers.<MdmDiscount>lambdaQuery()
                .like(CharSequenceUtil.isNotBlank(query.getLargeCategoryName()), MdmDiscount::getLargeCategoryName, query.getLargeCategoryName())
                .like(CharSequenceUtil.isNotBlank(query.getGoodsCategoryName()), MdmDiscount::getGoodsCategoryName, query.getGoodsCategoryName())
                .like(CharSequenceUtil.isNotBlank(query.getMiddleCategoryName()), MdmDiscount::getMiddleCategoryName, query.getMiddleCategoryName())
                .like(CharSequenceUtil.isNotBlank(query.getSubclassCategoryName()), MdmDiscount::getSubclassCategoryName, query.getSubclassCategoryName())
                .like(CharSequenceUtil.isNotBlank(query.getPackageName()), MdmDiscount::getPackageName, query.getPackageName())
                .like(CharSequenceUtil.isNotBlank(query.getBatchCode()), MdmDiscount::getBatchCode, query.getBatchCode())
                .like(CharSequenceUtil.isNotBlank(query.getCatCode()), MdmDiscount::getCatCode, query.getCatCode())
                .eq(CharSequenceUtil.isNotBlank(query.getThirdPartySource()), MdmDiscount::getThirdPartySource, query.getThirdPartySource())
                .in(ObjectUtil.isNotEmpty(query.getIds()), MdmDiscount::getId, query.getIds())
        );
        if(ObjectUtil.isEmpty(discountList)){
            return new ArrayList<>();
        }
        //字典
        List<SysDictItem> sysDictItems = remoteDictService.getDictByType(CategoryConstant.DICT_SHOP_SUPPLIER).getData();
        Map<String, String> dictMap = new HashMap<>(16);
        if(ObjectUtil.isNotEmpty(sysDictItems)){
            dictMap = sysDictItems.stream().collect(Collectors.toMap(SysDictItem::getValue, SysDictItem::getLabel));
        }
        Map<String, String> finalDictMap = dictMap;
        List<MdmDiscountExcelVO> excelVos = new ArrayList<>();
        discountList.forEach(d -> {
            MdmDiscountExcelVO ev = new MdmDiscountExcelVO();
            BeanUtil.copyProperties(d, ev);
            String thirdPartySourceName = finalDictMap.get(d.getThirdPartySource());
            if(CharSequenceUtil.isNotBlank(thirdPartySourceName)){
                ev.setThirdPartySource(thirdPartySourceName);
            }
            excelVos.add(ev);
        });
        return excelVos;
    }

    @Override
    public MdmDiscountImportResult importMdmDiscount(ExcelImportResult<MdmDiscountImportExcelVO> result) {
        //导入结果
        MdmDiscountImportResult importResult = new MdmDiscountImportResult();
        //获取项目信息
        List<MdmDiscountImportExcelVO> list = result.getList();
        //校验失败记录
        if(ObjectUtil.isEmpty(list)){
            return importResult;
        }
        //字典
        List<SysDictItem> sysDictItems = remoteDictService.getDictByType(CategoryConstant.DICT_SHOP_SUPPLIER).getData();
        Map<String, String> dictMap = new HashMap<>(16);
        if(ObjectUtil.isNotEmpty(sysDictItems)){
            dictMap = sysDictItems.stream().collect(Collectors.toMap(SysDictItem::getLabel, SysDictItem::getValue));
        }
        Map<String, String> finalDictMap = dictMap;
        List<MdmDiscount> discountList = new ArrayList<>();
        list.forEach( l -> {
            MdmDiscount mdmDiscount = new MdmDiscount();
            BeanUtil.copyProperties(l, mdmDiscount);
            String thirdPartySourceName = finalDictMap.get(l.getThirdPartySource());
            if(CharSequenceUtil.isNotBlank(thirdPartySourceName)){
                mdmDiscount.setThirdPartySource(thirdPartySourceName);
            }
            mdmDiscount.setDelFlag(0);
            mdmDiscount.setRevision(0);
            discountList.add(mdmDiscount);
        });
        mdmDiscountMapper.insertBatchSomeColumn(discountList);
        importResult.setSuccessSize(list.size());
        return importResult;
    }

    @Override
    public void dealImport(InputStream inputStream) {
        //获取文件
        List<DiscountImport> reportImports = new CopyOnWriteArrayList<>();
        try {
            EasyExcelFactory.read(inputStream, DiscountImport.class,
                            new PageReadListener<DiscountImport>(reportImports::addAll))
                    .excelType(ExcelTypeEnum.XLSX)
                    .charset(StandardCharsets.UTF_8)
                    .ignoreEmptyRow(true)
                    //sheet从0开始
                    .sheet(0)
                    .headRowNumber(1)
                    .doRead();
        }catch (Exception e){
            e.printStackTrace();
        }
        if(ObjectUtil.isEmpty(reportImports)){
            return;
        }
        //字典
        List<SysDictItem> sysDictItems = remoteDictService.getDictByType(CategoryConstant.DICT_SHOP_SUPPLIER).getData();
        Map<String, String> dictMap = new HashMap<>(16);
        if(ObjectUtil.isNotEmpty(sysDictItems)){
            dictMap = sysDictItems.stream().collect(Collectors.toMap(SysDictItem::getLabel, SysDictItem::getValue));
        }
        Map<String, String> finalDictMap = dictMap;
        List<MdmDiscount> discountList = new ArrayList<>();
        reportImports.forEach( l -> {
            MdmDiscount mdmDiscount = new MdmDiscount();
            BeanUtil.copyProperties(l, mdmDiscount);
            String thirdPartySourceName = finalDictMap.get(l.getThirdPartySource());
            if(CharSequenceUtil.isNotBlank(thirdPartySourceName)){
                mdmDiscount.setThirdPartySource(thirdPartySourceName);
            }
            discountList.add(mdmDiscount);
        });
        saveBatch(discountList);
    }
}
