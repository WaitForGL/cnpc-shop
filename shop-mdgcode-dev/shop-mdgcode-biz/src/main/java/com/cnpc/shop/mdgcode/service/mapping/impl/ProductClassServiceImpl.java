package com.cnpc.shop.mdgcode.service.mapping.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.api.feign.RemoteCategoryService;
import com.cnpc.shop.mdgcode.api.feign.RemoteMdmCategoryService;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.dto.mapping.ProductClassMapParams;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.entity.MdmCategory;
import com.cnpc.shop.mdgcode.entity.mapping.MdmMdgMap;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyCategory;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyMdgMap;
import com.cnpc.shop.mdgcode.query.CategoryRemoteQuery;
import com.cnpc.shop.mdgcode.service.CategoryService;
import com.cnpc.shop.mdgcode.service.MdmCategoryService;
import com.cnpc.shop.mdgcode.service.mapping.MdmMdgMapService;
import com.cnpc.shop.mdgcode.service.mapping.ProductClassService;
import com.cnpc.shop.mdgcode.service.mapping.ThirdPartyMdgMapService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商品分类
 *
 * @author yangmingquan
 * @date 2024-11-14 09:56:41
 */
@Service
@RequiredArgsConstructor
public class ProductClassServiceImpl implements ProductClassService {

//    /**
//     * 京东分类与A码分类映射
//     */
//    private final JdMdgMapService jdMdgMapService;
    /**
     * 第三方分类与A码分类映射
     */
    private final ThirdPartyMdgMapService thirdPartyMdgMapService;
    /**
     * A码分类与8位码分类映射
     */
    private final MdmMdgMapService mdmMdgMapService;
    private final MdmCategoryService mdmCategoryService;
    private final CategoryService mdgCategoryService;
    /**
     * 远程接口MDG码信息
     */
    private final RemoteCategoryService remoteCategoryService;
    /**
     * 远程接口MDM码信息
     */
    private final RemoteMdmCategoryService remoteMdmCategoryService;


    @Override
    public Page<Category> getMdgCodePage(Page<ThirdPartyCategory> page, ProductClassMapParams productClassMapParams) {
        // 如果无第三方商品分类，则直接返回所有MDG编码
        if (!StringUtils.hasText(productClassMapParams.getThirdPartyCategory())) {
            // 返回所有mdg编码
            CategoryRemoteQuery query = new CategoryRemoteQuery();
            query.setCurrent((int) page.getCurrent());
            query.setSize((int) page.getSize());
            query.setCatCode(productClassMapParams.getQueryCode());
            query.setCatName(productClassMapParams.getQueryName());
            return remoteCategoryService.getCategoryPageRemote(query, SecurityConstants.FROM_IN).getData();
        }
        List<String> resultMdgCode;
        switch (productClassMapParams.getThirdPartySource()) {
            case "jd":  // 商品数据为京东数据源
                // 查询京东商品分类对应的MDG编码
                List<ThirdPartyMdgMap> mdgMaps = thirdPartyMdgMapService.list(Wrappers.<ThirdPartyMdgMap>lambdaQuery()
                        .eq(ThirdPartyMdgMap::getThirdPartyCategory, productClassMapParams.getThirdPartyCategory())
                        .eq(ThirdPartyMdgMap::getSource, "jd")
                        .select(ThirdPartyMdgMap::getMdgCode)
                );
                if (CollectionUtils.isEmpty(mdgMaps)) {
                    // todo 业务暂时不处理这个情况
                    throw new ValidateCodeException("该商品无对应的分类！");
                }
                resultMdgCode = mdgMaps.stream().map(ThirdPartyMdgMap::getMdgCode).distinct().collect(Collectors.toList());
                // 如果mdg编码有值，则再次过滤能匹配上mdm编码的数据
                if (StringUtils.hasText(productClassMapParams.getMdmCode())) {
                    List<MdmMdgMap> mdmMdgMaps = mdmMdgMapService.list(Wrappers.<MdmMdgMap>lambdaQuery()
                            .eq(MdmMdgMap::getMdmCode, productClassMapParams.getMdmCode())
                            .select(MdmMdgMap::getMdgCode)
                    );
                    if (CollectionUtils.isEmpty(mdmMdgMaps)) {
                        throw new ValidateCodeException("所选的MDM编码无对应的MDG编码分类！");
                    }
                    List<String> mdgCodes1 = mdmMdgMaps.stream().map(MdmMdgMap::getMdgCode).distinct().collect(Collectors.toList());
                    // 获取 resultMdmCode 与 mdgCodes1 的交集,此处数据量应该不大，如果缩短时间可使用set集合操作
                    resultMdgCode = resultMdgCode.stream().filter(mdgCodes1::contains).collect(Collectors.toList());
                    if (CollectionUtils.isEmpty(resultMdgCode)) {
                        throw new ValidateCodeException("所选的商品分类和MDM编码无对应的MDG编码分类！");
                    }
                }
                break;
            default:
                throw new ValidateCodeException("商品数据来源参数有误！");
        }
        // 查询resultMdgCode中的编码信息，返回
        CategoryRemoteQuery query = new CategoryRemoteQuery();
        query.setCurrent((int) page.getCurrent());
        query.setSize((int) page.getSize());
        query.setCatCodes(resultMdgCode);
        query.setCatCode(productClassMapParams.getQueryCode());
        query.setCatName(productClassMapParams.getQueryName());
        return remoteCategoryService.getCategoryPageRemote(query, SecurityConstants.FROM_IN).getData();
    }

    @Override
    public Page<Category> getMdmCodePage(Page<ThirdPartyCategory> page, ProductClassMapParams productClassMapParams) {
        // 如果无第三方商品分类，则直接返回所有MDG编码
        if (!StringUtils.hasText(productClassMapParams.getThirdPartyCategory())) {
            // 返回所有mdm编码
            CategoryRemoteQuery query = new CategoryRemoteQuery();
            query.setCurrent((int) page.getCurrent());
            query.setSize((int) page.getSize());
            query.setCatCode(productClassMapParams.getQueryCode());
            query.setCatName(productClassMapParams.getQueryName());
            return remoteMdmCategoryService.getCategoryPageRemote(query, SecurityConstants.FROM_IN).getData();
        }
        List<String> resultMdmCode;
        switch (productClassMapParams.getThirdPartySource()) {
            case "jd":  // 商品数据为京东数据源
                // 查询京东商品分类对应的MDG编码
                List<ThirdPartyMdgMap> mdgMaps = thirdPartyMdgMapService.list(Wrappers.<ThirdPartyMdgMap>lambdaQuery()
                        .eq(ThirdPartyMdgMap::getThirdPartyCategory, productClassMapParams.getThirdPartyCategory())
                        .eq(StringUtils.hasText(productClassMapParams.getMdgCode()), ThirdPartyMdgMap::getMdgCode, productClassMapParams.getMdgCode())
                        .eq(ThirdPartyMdgMap::getSource, "jd")
                        .select(ThirdPartyMdgMap::getMdgCode)
                );
                if (CollectionUtils.isEmpty(mdgMaps)) {
                    throw new ValidateCodeException("该商品无对应的MDG编码！");
                }
                List<String> mdgCodes = mdgMaps.stream().map(ThirdPartyMdgMap::getMdgCode).distinct().collect(Collectors.toList());
                // 查询对应的mdm编码
                List<MdmMdgMap> mdmMdgMaps = mdmMdgMapService.list(Wrappers.<MdmMdgMap>lambdaQuery()
                        .in(MdmMdgMap::getMdgCode, mdgCodes)
                        .select(MdmMdgMap::getMdmCode)
                );
                if (CollectionUtils.isEmpty(mdmMdgMaps)) {
                    throw new ValidateCodeException("所选的MDG编码无对应的MDM编码分类！");
                }
                resultMdmCode = mdmMdgMaps.stream().map(MdmMdgMap::getMdmCode).distinct().collect(Collectors.toList());
                break;
            default:
                throw new ValidateCodeException("商品数据来源参数有误！");
        }
        // 查询resultMdmCode中的编码信息，返回
        CategoryRemoteQuery query = new CategoryRemoteQuery();
        query.setCurrent((int) page.getCurrent());
        query.setSize((int) page.getSize());
        query.setCatCodes(resultMdmCode);
        query.setCatCode(productClassMapParams.getQueryCode());
        query.setCatName(productClassMapParams.getQueryName());
        return remoteMdmCategoryService.getCategoryPageRemote(query, SecurityConstants.FROM_IN).getData();
    }

    @Override
    public List<String> queryThirdPartyCategoryMapping(StandardCategoryDTO standardCategoryDTO) {
        List<String> thirdPartyCategorList = new ArrayList<>();
        String catCode = standardCategoryDTO.getCatCode();
        List<String> lowestCatCodes;
        switch (standardCategoryDTO.getCatType()) {
            case "mdm":  // 查询mdm对应的京东品类
                // 1. 查询当前mdm的所有最底层的下级mdm品类
                lowestCatCodes = getLowestCatCodes(catCode, standardCategoryDTO.getCatType());
                if (CollectionUtils.isEmpty(lowestCatCodes)) {
                    return thirdPartyCategorList;
                }
                List<String> mdgCodeList = new ArrayList<>();
                // 2. 查询1的结果集对应的所有mdg的品类
                if (lowestCatCodes.size() < 1000) {
                    List<MdmMdgMap> list = mdmMdgMapService.list(Wrappers.<MdmMdgMap>lambdaQuery().in(MdmMdgMap::getMdmCode, lowestCatCodes).select(MdmMdgMap::getMdgCode));
                    if (!CollectionUtils.isEmpty(list)) {
                        mdgCodeList = list.stream().map(MdmMdgMap::getMdgCode).distinct().collect(Collectors.toList());
                    }
                } else {
                    for (int i = 0; i < lowestCatCodes.size() / 1000; i++) {
                        // 起始索引
                        int startIndex = 1000 * i;
                        // 结束索引
                        int endIndex = (1000 * i) + 1000;
                        // 切分子列表
                        List<String> subList = lowestCatCodes.subList(startIndex, endIndex);
                        if (!CollectionUtils.isEmpty(subList)) {
                            List<MdmMdgMap> list = mdmMdgMapService.list(Wrappers.<MdmMdgMap>lambdaQuery().in(MdmMdgMap::getMdgCode, subList).select(MdmMdgMap::getMdgCode));
                            if (!CollectionUtils.isEmpty(list)) {
                                mdgCodeList.addAll(list.stream().map(MdmMdgMap::getMdgCode).collect(Collectors.toList()));
                            }
                        }
                    }
                    mdgCodeList = mdgCodeList.stream().distinct().collect(Collectors.toList());
                }
                if (CollectionUtils.isEmpty(mdgCodeList)) {
                    return thirdPartyCategorList;
                }
                // 3. 查询3的结果集对应的所有京东品类编码
                if (mdgCodeList.size() < 1000) {
                    List<ThirdPartyMdgMap> list = thirdPartyMdgMapService.list(Wrappers.<ThirdPartyMdgMap>lambdaQuery().in(ThirdPartyMdgMap::getMdgCode, mdgCodeList).select(ThirdPartyMdgMap::getThirdPartyCategory));
                    if (!CollectionUtils.isEmpty(list)) {
                        thirdPartyCategorList = list.stream().map(ThirdPartyMdgMap::getThirdPartyCategory).distinct().collect(Collectors.toList());
                    }
                } else {
                    for (int i = 0; i < mdgCodeList.size() / 1000; i++) {
                        // 起始索引
                        int startIndex = 1000 * i;
                        // 结束索引
                        int endIndex = (1000 * i) + 1000;
                        // 切分子列表
                        List<String> subList = mdgCodeList.subList(startIndex, endIndex);
                        if (!CollectionUtils.isEmpty(subList)) {
                            List<ThirdPartyMdgMap> list = thirdPartyMdgMapService.list(Wrappers.<ThirdPartyMdgMap>lambdaQuery().in(ThirdPartyMdgMap::getMdgCode, subList).select(ThirdPartyMdgMap::getThirdPartyCategory));
                            if (!CollectionUtils.isEmpty(list)) {
                                thirdPartyCategorList.addAll(list.stream().map(ThirdPartyMdgMap::getThirdPartyCategory).collect(Collectors.toList()));
                            }
                        }
                    }
                    thirdPartyCategorList = thirdPartyCategorList.stream().distinct().collect(Collectors.toList());
                }
                return thirdPartyCategorList;
            case "mdg":  // 查询mdg对应的京东品类
                // 1. 查询当前mdg的所有最底层的下级mdg品类
                lowestCatCodes = getLowestCatCodes(catCode, standardCategoryDTO.getCatType());
                // 2. 查询1的结果集对应的所有京东品类编码
                if (lowestCatCodes.size() < 1000) {
                    List<ThirdPartyMdgMap> list = thirdPartyMdgMapService.list(Wrappers.<ThirdPartyMdgMap>lambdaQuery().in(ThirdPartyMdgMap::getMdgCode, lowestCatCodes).select(ThirdPartyMdgMap::getThirdPartyCategory));
                    if (!CollectionUtils.isEmpty(list)) {
                        thirdPartyCategorList = list.stream().map(ThirdPartyMdgMap::getThirdPartyCategory).distinct().collect(Collectors.toList());
                    }
                } else {
                    for (int i = 0; i < lowestCatCodes.size() / 1000; i++) {
                        // 起始索引
                        int startIndex = 1000 * i;
                        // 结束索引
                        int endIndex = (1000 * i) + 1000;
                        // 切分子列表
                        List<String> subList = lowestCatCodes.subList(startIndex, endIndex);
                        if (!CollectionUtils.isEmpty(subList)) {
                            List<ThirdPartyMdgMap> list = thirdPartyMdgMapService.list(Wrappers.<ThirdPartyMdgMap>lambdaQuery().in(ThirdPartyMdgMap::getMdgCode, subList).select(ThirdPartyMdgMap::getThirdPartyCategory));
                            if (!CollectionUtils.isEmpty(list)) {
                                thirdPartyCategorList.addAll(list.stream().map(ThirdPartyMdgMap::getThirdPartyCategory).collect(Collectors.toList()));
                            }
                        }
                    }
                    thirdPartyCategorList = thirdPartyCategorList.stream().distinct().collect(Collectors.toList());
                }
                return thirdPartyCategorList;
            default:
                throw new ValidateCodeException("分类类型参数有误！");
        }
    }

    /**
     * 获取当前品类的所有下级品类code
     * @param currentCatCode 当前品类code
     * @return 品类code列表
     */
    private List<String> getLowestCatCodes(String currentCatCode, String type) {
        Set<String> codeSet = new HashSet<String>(){{add(currentCatCode);}};
        switch (type) {
            case "mdm":
                // 查询所有mdm分类
                List<MdmCategory> mdmCategories = mdmCategoryService.list(Wrappers.<MdmCategory>lambdaQuery()
                        .eq(MdmCategory::getState, "1")
                        .orderByAsc(MdmCategory::getCatLevel)
                        .select(MdmCategory::getCatCode, MdmCategory::getParentCode));
                for (MdmCategory mdmCategory : mdmCategories) {
                    String parentCode = mdmCategory.getParentCode();
                    if (!StringUtils.hasText(parentCode)) {
                        continue;
                    }
                    if (codeSet.contains(parentCode)) { // 当前分类是下级分类
                        codeSet.add(mdmCategory.getCatCode());
                    }
                }
                break;
            case "mdg":
                // 查询所有mdg分类
                List<Category> mdgCategories = mdgCategoryService.list(Wrappers.<Category>lambdaQuery()
                        .eq(Category::getState, "1")
                        .orderByAsc(Category::getCatLevel)
                        .select(Category::getCatCode, Category::getParentCode));
                for (Category mdgCategory : mdgCategories) {
                    String parentCode = mdgCategory.getParentCode();
                    if (!StringUtils.hasText(parentCode)) {
                        continue;
                    }
                    if (codeSet.contains(parentCode)) { // 当前分类是下级分类
                        codeSet.add(mdgCategory.getCatCode());
                    }
                }
                break;
            default:
                return new ArrayList<>();
        }
        return new ArrayList<>(codeSet);
    }
}
