package com.cnpc.shop.mdgcode.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.dto.importparam.AttributiveValueImport;
import com.cnpc.shop.mdgcode.dto.importparam.CategoryEcSignExportVO;
import com.cnpc.shop.mdgcode.entity.Attributive;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.listener.NonProductiveListener;
import com.cnpc.shop.mdgcode.mapper.AttributiveMapper;
import com.cnpc.shop.mdgcode.mapper.AttributiveValueMapper;
import com.cnpc.shop.mdgcode.mapper.CategoryMapper;
import com.cnpc.shop.mdgcode.query.CategoryExportQuery;
import com.cnpc.shop.mdgcode.service.CategoryManageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liu2Yuan
 * @date 2025/6/24 14:21
 * @description: 品类管理扩展业务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryManageServiceImpl implements CategoryManageService {

    private final CategoryMapper categoryMapper;
    private final AttributiveValueMapper attributiveValueMapper;
    private final AttributiveMapper attributiveMapper;

    @Override
    public List<CategoryEcSignExportVO> exportExcelList(CategoryExportQuery query) {
        if(CollUtil.isEmpty(query.getCatCodes())){
            return Collections.emptyList();
        }
        //查询品类列表
        List<Category> categoryList = categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .in(Category::getCatCode, query.getCatCodes())
        );
        if(CollUtil.isEmpty(query.getCatCodes())){
            return Collections.emptyList();
        }
        //根据层级分组
        Map<Integer, List<Category>> categoryMap = categoryList.stream().collect(Collectors.groupingBy(Category::getCatLevel));
        //查询全部数据
        List<Category> categoryListAll = categoryMapper.selectList(Wrappers.<Category>lambdaQuery());
        //初始化品类列表。分别为1234级
        List<Category> topCategoryList = new ArrayList<>();
        List<Category> middleCategoryList = new ArrayList<>();
        List<Category> subCategoryList = new ArrayList<>();
        List<Category> miniCategoryList = new ArrayList<>();
        //四级分别处理
        //1级
        if(CollUtil.isNotEmpty(categoryMap.get(1))){
            topCategoryList.addAll(categoryMap.get(1));
        }
        //2级
        if(CollUtil.isNotEmpty(categoryMap.get(2))){
            middleCategoryList.addAll(categoryMap.get(2));
        }
        if(CollUtil.isNotEmpty(topCategoryList)){
            middleCategoryList.addAll(categoryListAll.stream()
                    .filter(c -> 2==c.getCatLevel()
                            &&topCategoryList.stream().map(Category::getCatCode).collect(Collectors.toList()).contains(c.getParentCode()))
                    .collect(Collectors.toList()));
        }
        //3级
        if(CollUtil.isNotEmpty(categoryMap.get(3))){
            subCategoryList.addAll(categoryMap.get(3));
        }
        if(CollUtil.isNotEmpty(middleCategoryList)){
            subCategoryList.addAll(categoryListAll.stream().filter(c -> 3==c.getCatLevel()
                    &&middleCategoryList.stream().map(Category::getCatCode).collect(Collectors.toList()).contains(c.getParentCode())).collect(Collectors.toList()));
        }
        //4级
        if(CollUtil.isNotEmpty(categoryMap.get(4))){
            miniCategoryList.addAll(categoryMap.get(4));
        }
        if(CollUtil.isNotEmpty(subCategoryList)){
            miniCategoryList.addAll(categoryListAll.stream().filter(c -> 4==c.getCatLevel()
                    &&subCategoryList.stream().map(Category::getCatCode).collect(Collectors.toList()).contains(c.getParentCode())).collect(Collectors.toList()));
        }
        //没有查到最小一级品类
        if(CollUtil.isEmpty(miniCategoryList)){
            return Collections.emptyList();
        }
        //去重并排序
        miniCategoryList = miniCategoryList.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(Category::getCatCode))), ArrayList::new));
        //查询上级信息
        //第3级
        List<Category> finalMiniCategoryList = miniCategoryList;
        List<Category> subCategoryListALl = categoryListAll.stream().filter(c -> 3==c.getCatLevel()
                && finalMiniCategoryList.stream().map(Category::getParentCode).collect(Collectors.toList()).contains(c.getCatCode())).collect(Collectors.toList());
        //第2级
        List<Category> middleCategoryListALl = categoryListAll.stream().filter(c -> 2==c.getCatLevel()
                &&subCategoryListALl.stream().map(Category::getParentCode).collect(Collectors.toList()).contains(c.getCatCode())).collect(Collectors.toList());
        //第1级
        List<Category> topCategoryListALl = categoryListAll.stream().filter(c->1==c.getCatLevel()
                &&middleCategoryListALl.stream().map(Category::getParentCode).collect(Collectors.toList()).contains(c.getCatCode())).collect(Collectors.toList());
        //合并转map
        subCategoryListALl.addAll(middleCategoryListALl);
        subCategoryListALl.addAll(topCategoryListALl);
        Map<String, Category> nameMap = subCategoryListALl.stream().collect(Collectors.toMap(Category::getCatCode, Function.identity()));
        //品类遍历组装
        List<CategoryEcSignExportVO> exportList = new ArrayList<>();
        for (Category category : miniCategoryList) {
            CategoryEcSignExportVO ecSignImport = new CategoryEcSignExportVO();
            ecSignImport.setCatCode(category.getCatCode());
            ecSignImport.setCatName(category.getCatName());
            ecSignImport.setMaterialClassification(category.getMaterialClassification());
            if("1".equals(category.getEcommerceFlag())){
                ecSignImport.setEcommerceFlag("是");
            }
            //补充上级信息
            Category subCat = nameMap.get(category.getParentCode());
            //小类
            if(ObjectUtil.isNotNull(subCat)){
                ecSignImport.setSubclassCatCode(subCat.getCatCode());
                ecSignImport.setSubclassCatName(subCat.getCatName());
                //中类
                Category midCat = nameMap.get(subCat.getParentCode());
                if(ObjectUtil.isNotNull(midCat)){
                    ecSignImport.setMiddleCatCode(midCat.getCatCode());
                    ecSignImport.setMiddleCatName(midCat.getCatName());
                    //大类
                    Category topCat = nameMap.get(midCat.getParentCode());
                    if(ObjectUtil.isNotNull(topCat)){
                        ecSignImport.setTopCatCode(topCat.getCatCode());
                        ecSignImport.setTopCatName(topCat.getCatName());
                    }
                }
            }
            exportList.add(ecSignImport);
        }
        return exportList;
    }

    @Override
    public Boolean editNonProductiveCategory(InputStream inputStream) {
        //开始读取
        log.info("开始执行导入维护电商目录标识的文件");
        try{
            EasyExcelFactory.read(inputStream, CategoryEcSignExportVO.class
                            ,new NonProductiveListener())
                    .autoCloseStream(true)    // 自动关闭流
                    .ignoreEmptyRow(true)     // 跳过空行
                    .useScientificFormat(false)// 禁用科学计数法
                    .headRowNumber(1)      // 标题行位置
                    .sheet(0)         // 读取第一个sheet
                    .doRead();
        } catch (Exception e){
            log.error("读取Excel文件出现异常", e);
            throw new ValidateCodeException("读取Excel文件出现异常: " + e.getMessage());
        }
        return true;
    }

    @Override
    public Boolean editNonProductiveList(List<CategoryEcSignExportVO> list) {
        if(CollUtil.isEmpty(list)){
            return false;
        }
        //筛选非生产性物资列表
        //生产性物资
        List<String> productiveCatCodes = list.stream().filter(l -> CharSequenceUtil.isBlank(l.getEcommerceFlag())
                ||!"是".equals(l.getEcommerceFlag())).map(CategoryEcSignExportVO::getCatCode).collect(Collectors.toList());
        //非生产性物资
        List<String> nonProductiveCatCodes = list.stream().filter(l -> "是".equals(l.getEcommerceFlag())).map(CategoryEcSignExportVO::getCatCode).collect(Collectors.toList());
        //批量更新
        if(CollUtil.isNotEmpty(productiveCatCodes)){
            log.info("更新{}条生产性物资。",productiveCatCodes.size());
            categoryMapper.update(null,Wrappers.<Category>lambdaUpdate()
                    .set(Category::getEcommerceFlag, "0")
                    .eq(Category::getCatLevel, 4)
                    .in(Category::getCatCode, productiveCatCodes)
            );
        }
        if(CollUtil.isNotEmpty(nonProductiveCatCodes)){
            log.info("更新{}条非生产性物资。",nonProductiveCatCodes.size());
            categoryMapper.update(null,Wrappers.<Category>lambdaUpdate()
                    .set(Category::getEcommerceFlag, "1")
                    .eq(Category::getCatLevel, 4)
                    .in(Category::getCatCode, nonProductiveCatCodes)
            );
        }
        return true;
    }

    @Override
    public List<AttributiveValueImport> getValueExcelList(String catCode) {
        //查询4级品类列表
        List<AttributiveValue> attributiveValueList = attributiveValueMapper.selectList(Wrappers.<AttributiveValue>lambdaQuery()
                .likeRight(AttributiveValue::getAttrCode, catCode)
                .orderByAsc(AttributiveValue::getAttrValue)
        );
        if(CollUtil.isEmpty(attributiveValueList)){
            return Collections.emptyList();
        }
        //查询特性信息获得特性名称
        List<String> attrCodeList = attributiveValueList.stream().map(AttributiveValue::getAttrCode).filter(CharSequenceUtil::isNotBlank).distinct().collect(Collectors.toList());
        List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                .in(Attributive::getAttrCode, attrCodeList)
        );
        Map<String, String> attrMap = new HashMap<>(128);
        if(CollUtil.isNotEmpty(attributiveList)){
            attrMap = attributiveList.stream().collect(Collectors.toMap(Attributive::getAttrCode, Attributive::getAttrName,(e,r)->r));
        }
        //遍历组装
        List<AttributiveValueImport> attributiveValueImportList = new ArrayList<>();
        for(AttributiveValue attributiveValue : attributiveValueList){
            AttributiveValueImport valueImport = new AttributiveValueImport();
            BeanUtil.copyProperties(attributiveValue, valueImport);
            if("1".equals(attributiveValue.getEnable())){
                valueImport.setEnable("启用");
            }else {
                valueImport.setEnable("停用");
            }
            //特性名称
            valueImport.setAttrName(attrMap.get(attributiveValue.getAttrCode()));
            attributiveValueImportList.add(valueImport);
        }
        return attributiveValueImportList;
    }
}
