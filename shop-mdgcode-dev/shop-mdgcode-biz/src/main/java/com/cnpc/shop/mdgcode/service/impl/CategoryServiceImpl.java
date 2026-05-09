package com.cnpc.shop.mdgcode.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.constant.MqConstant;
import com.cnpc.shop.mdgcode.dto.CategoryDTO;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.dto.importparam.CategoryImport;
import com.cnpc.shop.mdgcode.dto.importparam.MaterialClassificationImport;
import com.cnpc.shop.mdgcode.entity.Attributive;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.entity.MdmCategory;
import com.cnpc.shop.mdgcode.entity.mapping.MdmMdgMap;
import com.cnpc.shop.mdgcode.mapper.AttributiveMapper;
import com.cnpc.shop.mdgcode.mapper.AttributiveValueMapper;
import com.cnpc.shop.mdgcode.mapper.CategoryMapper;
import com.cnpc.shop.mdgcode.mapper.MdmCategoryMapper;
import com.cnpc.shop.mdgcode.mapper.mapping.MdmMdgMapMapper;
import com.cnpc.shop.mdgcode.query.CategoryRemoteQuery;
import com.cnpc.shop.mdgcode.query.MdgCategoryInnerQuery;
import com.cnpc.shop.mdgcode.service.CategoryService;
import com.cnpc.shop.mdgcode.vo.CategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.CategoryVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 品类表
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Value("${secretKey}")
    private String secretKey;
    private final CategoryMapper categoryMapper;
    private final MdmCategoryMapper mdmCategoryMapper;
    private final AttributiveMapper attributiveMapper;
    private final AttributiveValueMapper attributiveValueMapper;
    private final CacheManager cacheManager;
    private final RabbitTemplate rabbitTemplate;
    private final MdmMdgMapMapper mdmMdgMapMapper;
    private final RemoteDictService remoteDictService;

    @Override
    public List<CategoryTreeVO> getCategoryTreeTree(String catCode) {
        List<CategoryTreeVO> dataList;
        //查询树所需的所有数据
        List<CategoryTreeVO> materialCostTreeData = geCategoryTreeData(new Integer[]{1,2,3});
        String topCode = "0";
        if (!topCode.equals(catCode)) {
            //获取所有的物料分类
            List<Category> categoryList = selectParentCode(catCode);
            //获取到顶层父类
            String code = categoryList.get(categoryList.size() - 1).getCatCode();
            //查询所有的树
            List<CategoryTreeVO> materialCostTree = getMaterialClassificationTreeDtos(materialCostTreeData);
            //找到顶层父节点id 返回当前树
            dataList = materialCostTree.stream().filter(item -> item.getCatCode().equals(code)).collect(Collectors.toList());
        } else {
            dataList = getMaterialClassificationTreeDtos(materialCostTreeData);
        }
        //排序
        if (ObjectUtil.isNotEmpty(dataList)) {
            dataList = dataList.stream().sorted(Comparator.comparing(CategoryTreeVO::getCatCode)).collect(Collectors.toList());
        }
        return dataList;
    }

    @Override
    public List<CategoryTreeVO> getMdgAllCategoryTree() {
        //查询树所需的所有数据
        List<CategoryTreeVO> materialCostTreeData = geCategoryTreeData(new Integer[]{1,2,3,4});
        //处理数结构
        List<CategoryTreeVO>dataList = getMaterialClassificationTreeDtos(materialCostTreeData);
        //排序
        if (ObjectUtil.isNotEmpty(dataList)) {
            dataList = dataList.stream().sorted(Comparator.comparing(CategoryTreeVO::getCatCode)).collect(Collectors.toList());
        }
        return dataList;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveCategory(CategoryDTO categoryDTO) {
        List<Category> list = categoryMapper.selectList(Wrappers.<Category>lambdaQuery().eq(Category::getCatCode, categoryDTO.getCatCode()));
        if (CollectionUtils.isNotEmpty(list)) {
            throw new ValidateCodeException("分类编号重复，请修改");
        }
        Category category = new Category();
        BeanUtil.copyProperties(categoryDTO, category);
        if (null == category.getParentCode()) {
            category.setParentCode("0");
        }
        //初始化
        List<AttributiveValue> attributiveValueList = new ArrayList<>();
        //遍历赋值
        if (ObjectUtil.isNotEmpty(categoryDTO.getAttributiveList())) {
            for (Attributive attributive : categoryDTO.getAttributiveList()) {
                attributive.setDelFlag(0);
                attributive.setRevision(0);
                attributive.setCatCode(categoryDTO.getCatCode());
                if (ObjectUtil.isNotEmpty(attributive.getAttributiveValueList())) {
                    attributive.getAttributiveValueList().forEach(a -> {
                        //属性赋值
                        a.setCatCode(categoryDTO.getCatCode());
                        a.setAttrCode(attributive.getAttrCode());
                        a.setDelFlag(0);
                        a.setRevision(0);
                        attributiveValueList.add(a);
                    });
                }
            }
            attributiveMapper.insertBatchSomeColumn(categoryDTO.getAttributiveList());
            //对特征值列表鉴空
            if (ObjectUtil.isNotEmpty(attributiveValueList)) {
                attributiveValueMapper.insertBatchSomeColumn(attributiveValueList);
            }
        }
        this.save(category);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean editCategory(CategoryDTO categoryDTO) {
        List<Category> list = categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .eq(Category::getCatCode, categoryDTO.getCatCode())
                .ne(Category::getId, categoryDTO.getId())
        );
        if (CollectionUtils.isNotEmpty(list)) {
            throw new ValidateCodeException("分类编号已存在");
        }
        //初始化
        Category category = new Category();
        BeanUtil.copyProperties(categoryDTO, category);
        if (null == categoryDTO.getParentCode()) {
            category.setParentCode("0");
        }
        //删除关联属性
        List<Attributive> attributives = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery().eq(Attributive::getCatCode, categoryDTO.getCatCode()));
        //原特性值
        List<AttributiveValue> valueoriginList = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(attributives)) {
            List<String> attrCodes = attributives.stream().map(Attributive::getAttrCode).collect(Collectors.toList());
            valueoriginList = attributiveValueMapper.selectList(Wrappers.<AttributiveValue>lambdaQuery().in(AttributiveValue::getAttrCode, attrCodes));
            attributiveValueMapper.delete(Wrappers.<AttributiveValue>lambdaQuery().in(AttributiveValue::getAttrCode, attrCodes));
        }
        attributiveMapper.delete(Wrappers.<Attributive>lambdaQuery().eq(Attributive::getCatCode, categoryDTO.getCatCode()));

        //初始化
        List<AttributiveValue> attributiveValueList = new ArrayList<>();
        //遍历赋值
        if (ObjectUtil.isNotEmpty(categoryDTO.getAttributiveList())) {
            for (Attributive attributive : categoryDTO.getAttributiveList()) {
                attributive.setId(null);
                attributive.setDelFlag(0);
                attributive.setRevision(0);
                attributive.setCatCode(category.getCatCode());
                if (ObjectUtil.isNotEmpty(attributive.getAttributiveValueList())) {
                    attributive.getAttributiveValueList().forEach(a -> {
                        //属性赋值
                        a.setCatCode(categoryDTO.getCatCode());
                        a.setAttrCode(attributive.getAttrCode());
                        a.setId(null);
                        a.setDelFlag(0);
                        a.setRevision(0);
                        attributiveValueList.add(a);
                    });
                }
            }
            attributiveMapper.insertBatchSomeColumn(categoryDTO.getAttributiveList());
            //对特征值列表鉴空并处理
            dealValues(attributiveValueList, valueoriginList);
        }
        return this.updateById(category);
    }

    /**
     * 编辑时处理停用特性值
     * @param attributiveValueList 当前特性
     * @param valueoriginList 旧特性
     */
    private void dealValues(List<AttributiveValue> attributiveValueList, List<AttributiveValue> valueoriginList) {
        if (ObjectUtil.isNotEmpty(attributiveValueList)) {
            attributiveValueMapper.insertBatchSomeColumn(attributiveValueList);
            //筛选停用特征值
            List<AttributiveValue> deprecatedList = attributiveValueList.stream().filter(u -> "0".equals(u.getEnable())).collect(Collectors.toList());
            //筛选删除的特性值
            List<String> presentValues = attributiveValueList.stream().map(AttributiveValue::getAttrValue).collect(Collectors.toList());
            List<AttributiveValue> deleteValues = valueoriginList.stream().filter(u -> !presentValues.contains(u.getAttrValue())).collect(Collectors.toList());
            if(CollUtil.isNotEmpty(deleteValues)) {
                deprecatedList.addAll(deleteValues);
            }
            if(CollUtil.isNotEmpty(deprecatedList)){
                //将停用特性值发送至消息
                rabbitTemplate.convertAndSend(MqConstant.MDG_EXCHANGE,MqConstant.STOP_ROUTING_KEY, JSON.toJSONString(deprecatedList));
            }
        }else {
            if(CollUtil.isNotEmpty(valueoriginList)) {
                //将停用特性值发送至消息
                rabbitTemplate.convertAndSend(MqConstant.MDG_EXCHANGE,MqConstant.STOP_ROUTING_KEY, JSON.toJSONString(valueoriginList));
            }
        }
    }

    @Override
    public CategoryVO getDetailAll(Long id) {
        Category category = categoryMapper.selectById(id);
        if (ObjectUtil.isNull(category)) {
            throw new ValidateCodeException("当前分类已被删除");
        }
        CategoryVO categoryVo = new CategoryVO();
        BeanUtil.copyProperties(category, categoryVo);
        //查询关联属性
        List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                .eq(Attributive::getCatCode, category.getCatCode())
                .orderByAsc(Attributive::getAttrLevel)
        );
        //查询关联属性特征值
        List<AttributiveValue> attributiveValues = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(attributiveList)) {
            attributiveValues = attributiveValueMapper.selectList(Wrappers.<AttributiveValue>lambdaQuery().in(AttributiveValue::getAttrCode, attributiveList.stream().map(Attributive::getAttrCode).collect(Collectors.toList())));
        }
        Map<String, List<AttributiveValue>> valueMap = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(attributiveValues)) {
            valueMap = attributiveValues.stream().collect(Collectors.groupingBy(AttributiveValue::getAttrCode));
        }
        //遍历赋值
        if (ObjectUtil.isNotEmpty(attributiveList)) {
            for (Attributive attributive : attributiveList) {
                attributive.setAttributiveValueList(valueMap.get(attributive.getAttrCode()));
            }
        }
        //设置属性信息
        categoryVo.setAttributiveList(attributiveList);
        //最后一级需要组装规则名称
        int leafLevel = 4;
        if (leafLevel == category.getCatLevel() && CharSequenceUtil.isNotBlank(category.getCategoryAttributeRules())) {
            //设置规则对象列表等
            buildRuleObjectList(category, attributiveList);
        }
        //设置规则属性
        categoryVo.setCategoryAttributeRuleList(category.getCategoryAttributeRuleList());
        categoryVo.setCategoryAttributeRuleNames(categoryVo.getCategoryAttributeRuleNames());
        //遍历组装
        return categoryVo;
    }

    @Override
    public CategoryVO getDetail(Long id) {
        Category category = categoryMapper.selectById(id);
        if (ObjectUtil.isNull(category)) {
            throw new ValidateCodeException("当前分类已被删除");
        }
        CategoryVO categoryVo = new CategoryVO();
        BeanUtil.copyProperties(category, categoryVo);
        //查询关联属性
        List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                .eq(Attributive::getCatCode, category.getCatCode())
                .orderByAsc(Attributive::getAttrLevel)
        );
        //查询关联属性特征值
        List<AttributiveValue> attributiveValues = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(attributiveList)) {
            attributiveValues = attributiveValueMapper.selectList(Wrappers.<AttributiveValue>lambdaQuery()
                    //只展示启用的
                    .eq(AttributiveValue::getEnable, "1")
                    .in(AttributiveValue::getAttrCode, attributiveList.stream().map(Attributive::getAttrCode).collect(Collectors.toList())));
        }
        Map<String, List<AttributiveValue>> valueMap = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(attributiveValues)) {
            valueMap = attributiveValues.stream().collect(Collectors.groupingBy(AttributiveValue::getAttrCode));
        }
        //遍历赋值
//        if (ObjectUtil.isNotEmpty(attributiveList)) {
//            for (Attributive attributive : attributiveList) {
//                if (CollectionUtils.isNotEmpty(valueMap.get(attributive.getAttrCode()))) {
//                    ArrayList<AttributiveValueVO> valueVOS = new ArrayList<>();
//                    for (AttributiveValue attributiveValue : valueMap.get(attributive.getAttrCode())) {
//                        AttributiveValueVO valueVO = new AttributiveValueVO();
//                        BeanUtil.copyProperties(attributiveValue, valueVO);
//                        valueVOS.add(valueVO);
//                    }
//                    attributive.setAttributiveValueVOList(valueVOS);
//                }
//            }
//        }
        //设置属性信息
        categoryVo.setAttributiveList(attributiveList);
        //最后一级需要组装规则名称
        int leafLevel = 4;
        if (leafLevel == category.getCatLevel() && CharSequenceUtil.isNotBlank(category.getCategoryAttributeRules())) {
            //设置规则对象列表等
            buildRuleObjectList(category, attributiveList);
        }
        //设置规则属性
        List<Object> ruleList = category.getCategoryAttributeRuleList();
        List<Object> newRuleList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(ruleList)) {
            for (Object obj : ruleList) {
                // 判断是否属于 Attributive 类型
                if (obj instanceof Attributive) {
                    // 强转
                    Attributive attr = (Attributive) obj;
                    Attributive attributive = new Attributive();
                    BeanUtil.copyProperties(attr, attributive);
                    attributive.setAttributiveValueList(null);
//                    attributive.setAttributiveValueVOList(null);
                    newRuleList.add(attributive);
                } else {
                    newRuleList.add(obj);
                }
            }
        }
        categoryVo.setCategoryAttributeRuleList(newRuleList);
        categoryVo.setCategoryAttributeRuleNames(categoryVo.getCategoryAttributeRuleNames());
        //遍历组装
        return categoryVo;
    }

    /**
     * 组装特征描述
     *
     * @param category        品类
     * @param attributiveList 特征列表
     */
    private void buildRuleObjectList(Category category, List<Attributive> attributiveList) {
        //初始化规则对象
        List<Object> ruleObjects = new ArrayList<>();
        //组装属性map
        Map<String, Attributive> attrGroupMap = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(attributiveList)) {
            attrGroupMap = attributiveList.stream().collect(Collectors.toMap(l -> l.getAttrLevel().toString(), Function.identity()));
        }
        //初始化品类名称键值
        Attributive attr = new Attributive();
        attr.setCatCode(category.getCatCode());
        attr.setAttrLevel(0);
        attr.setAttrName(category.getCatName());
        attr.setAttrCode(category.getCatCode());
        attrGroupMap.put("0", attr);
        //规则字符串
        String attrRule = category.getCategoryAttributeRules();
        //替换特殊字符0
        attrRule = attrRule.replace(" ", ", ,");
        attrRule = attrRule.replace("-", ",-,");
        attrRule = attrRule.replace("*", ",*,");
        attrRule = attrRule.replace("&", ",&,");
        attrRule = attrRule.replace("~", ",~,");
        attrRule = attrRule.replace("/", ",/,");
        //分割规则对象
        String[] ruleStrList = attrRule.split(StrUtil.COMMA);
        //初始化规则code 与规则名称
        StringBuilder ruleCode = new StringBuilder();
        StringBuilder ruleName = new StringBuilder();
        //遍历组装
        for (String s : ruleStrList) {
            Attributive ab = attrGroupMap.get(s);
            if (ObjectUtil.isNotNull(ab)) {
                ruleObjects.add(ab);
                //拼接编码与名称
                ruleCode.append(ab.getAttrCode());
                ruleName.append(ab.getAttrName());
            } else {
                ruleObjects.add(s);
                //拼接编码与名称
                ruleCode.append(s);
                ruleName.append(s);
            }
        }
        //设置特征规则相关字段
        category.setCategoryAttributeRuleList(ruleObjects);
        category.setCategoryAttributeRuleCodes(ruleCode.toString());
        category.setCategoryAttributeRuleNames(ruleName.toString());
    }

    @Override
    public Page<Category> getCategoryPage(Page<Category> page, Category category) {
        Page<Category> categoryPage = baseMapper.selectPage(page, Wrappers.<Category>lambdaQuery()
                .like(CharSequenceUtil.isNotBlank(category.getCatCode()), Category::getCatCode, category.getCatCode())
                .like(CharSequenceUtil.isNotBlank(category.getCatName()), Category::getCatName, category.getCatName())
                .eq(CharSequenceUtil.isNotBlank(category.getParentCode()), Category::getParentCode, category.getParentCode())
        );
        if (ObjectUtil.isEmpty(categoryPage.getRecords())) {
            return categoryPage;
        }
        List<Category> categoryRecords = categoryPage.getRecords();
        //判断是否为最后一级并处理规则表达式
        if (CharSequenceUtil.isNotBlank(category.getParentCode())) {
            dealAttrRule(category.getParentCode(), categoryRecords);
        }
        return categoryPage;
    }

    @Override
    public Map<String, Category> getCategoryMap(CategoryRemoteQuery query) {
        Map<String, Category> categoryMap = new HashMap<>(12);
        if (ObjectUtil.isEmpty(query.getCatCodes())) {
            return categoryMap;
        }
        //查询品类列表
        List<Category> categoryList = baseMapper.selectList(Wrappers.<Category>lambdaQuery().in(Category::getCatCode, query.getCatCodes()));
        if (ObjectUtil.isEmpty(categoryList)) {
            return categoryMap;
        }
        //查询关联特征属性
        List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                .in(Attributive::getCatCode, categoryList.stream().map(Category::getCatCode).collect(Collectors.toList()))
        );
        Map<String, List<Attributive>> attrMap = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(attributiveList)) {
            attrMap = attributiveList.stream().collect(Collectors.groupingBy(Attributive::getCatCode));
        }
        //遍历设置规则拼接描述
        for (Category category : categoryList) {
            List<Attributive> attrGroupList = attrMap.get(category.getCatCode());
            if (CharSequenceUtil.isBlank(category.getCategoryAttributeRules())) {
                continue;
            }
            //遍历设置规则拼接描述
            buildRuleObjectList(category, attrGroupList);
        }
        return categoryList.stream().collect(Collectors.toMap(Category::getCatCode, Function.identity()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeBatch(String ids) {
        if (CharSequenceUtil.isBlank(ids)) {
            return false;
        }
        //拆分id
        List<String> idList = Arrays.asList(ids.split(StrUtil.COMMA));
        //查询品类
        List<Category> categoryList = categoryMapper.selectList(Wrappers.<Category>lambdaQuery().in(Category::getId, idList));
        if (ObjectUtil.isEmpty(categoryList)) {
            throw new ValidateCodeException("所选品类已被删除");
        }
        List<String> catCodes = categoryList.stream().map(Category::getCatCode).collect(Collectors.toList());
        // 判断是否存在子级节点
        List<Category> assetCategory = categoryMapper.selectList(Wrappers.<Category>lambdaQuery().eq(Category::getParentCode, catCodes));
        if (ObjectUtil.isNotEmpty(assetCategory)) {
            throw new ValidateCodeException("当前数据存在子节点，不允许删除！");
        }
        //查询关联属性
        List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery().in(Attributive::getCatCode, catCodes));
        //删除属性特征值
        if (ObjectUtil.isNotEmpty(attributiveList)) {
            attributiveValueMapper.delete(Wrappers.<AttributiveValue>lambdaQuery().in(AttributiveValue::getAttrCode, attributiveList.stream().map(Attributive::getAttrCode).collect(Collectors.toList())));
        }
        //删除属性
        attributiveMapper.delete(Wrappers.<Attributive>lambdaQuery().in(Attributive::getCatCode, catCodes));
        //删除品类
        categoryMapper.delete(Wrappers.<Category>lambdaQuery().in(Category::getId, idList));
        //遍历删除缓存
        Cache cache = cacheManager.getCache(CategoryConstant.MDG_CODE_DETAILS);
        if (ObjectUtil.isNotNull(cache)) {
            for (String id : idList) {
                if (cache.get(id) != null) {
                    cache.evict(id);
                }
            }
        }
        return true;
    }

    @Override
    public Page<Category> getCategoryPageRemote(CategoryRemoteQuery query) {
        //配置参数
        Page<Category> pageQuery = new Page<>();
        pageQuery.setCurrent(query.getCurrent());
        pageQuery.setSize(query.getSize());
        //分页查询
        Page<Category> categoryPage = categoryMapper.selectPage(pageQuery, Wrappers.<Category>lambdaQuery()
                .eq(Category::getCatLevel, 4)
                .in(ObjectUtil.isNotEmpty(query.getCatCodes()), Category::getCatCode, query.getCatCodes())
                .like(CharSequenceUtil.isNotBlank(query.getCatCode()), Category::getCatCode, query.getCatCode())
                .like(CharSequenceUtil.isNotBlank(query.getCatName()), Category::getCatName, query.getCatName())
                .orderByDesc(Category::getCatCode)
        );
        if (ObjectUtil.isEmpty(categoryPage.getRecords())) {
            return categoryPage;
        }
        List<Category> categoryList = categoryPage.getRecords();
        //查询关联特征属性
        List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                .in(Attributive::getCatCode, categoryList.stream().map(Category::getCatCode).collect(Collectors.toList()))
        );
        //属性map
        Map<String, List<Attributive>> attrMap = new HashMap<>(12);
        //特性值map
        Map<String, List<AttributiveValue>> valueMap = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(attributiveList)) {
            attrMap = attributiveList.stream().collect(Collectors.groupingBy(Attributive::getCatCode));
            List<AttributiveValue> attributiveValues = attributiveValueMapper.selectList(Wrappers.<AttributiveValue>lambdaQuery()
                    .in(AttributiveValue::getAttrCode, attributiveList.stream().map(Attributive::getAttrCode).collect(Collectors.toList()))
            );
            if (ObjectUtil.isNotEmpty(attributiveValues)) {
                valueMap = attributiveValues.stream().collect(Collectors.groupingBy(AttributiveValue::getAttrCode));
            }
        }
        //遍历设置规则拼接描述
        for (Category category : categoryList) {
            //设置关联属性
            category.setAttributiveList(attrMap.get(category.getCatCode()));
            if (ObjectUtil.isNotEmpty(category.getAttributiveList())) {
                for (Attributive attributive : category.getAttributiveList()) {
                    attributive.setAttributiveValueList(valueMap.get(attributive.getAttrCode()));
                }
            }
            if (CharSequenceUtil.isBlank(category.getCategoryAttributeRules())) {
                continue;
            }
            //遍历设置规则拼接描述
            buildRuleObjectList(category, category.getAttributiveList());
        }
        return categoryPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean importCategory(List<CategoryImport> list) {
        //大类去重处理
        long countTop = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getTopCatCode())).count();
        if (countTop == 0) {
            return true;
        }
        List<CategoryImport> topCatList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getTopCatCode())).collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(
                Comparator.comparing(CategoryImport::getTopCatCode
                ))), ArrayList::new));
        //查询已存在的大类
        List<Category> topExist = categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .in(Category::getCatCode, topCatList.stream().map(CategoryImport::getTopCatCode).collect(Collectors.toList()))
                .eq(Category::getCatLevel, 1)
        );
        Map<String, String> mapTop = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(topExist)) {
            mapTop = topExist.stream().collect(Collectors.toMap(Category::getCatCode, Category::getId));
        }
        //遍历组装
        List<Category> categoryList = new ArrayList<>();
        Map<String, String> finalMapTop = mapTop;
        topCatList.forEach(t -> {
            Category category = new Category();
            category.setId(finalMapTop.get(t.getTopCatCode()));
            category.setCatCode(t.getTopCatCode());
            category.setParentCode("0");
            category.setCatName(t.getTopCatName());
            category.setCatLevel(1);
            category.setState("1");
            categoryList.add(category);
        });

        //中类去重处理
        long countMiddle = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getMiddleCatCode())).count();
        if (countMiddle == 0) {
            saveOrUpdateBatch(categoryList);
            return true;
        }
        List<CategoryImport> middleCatList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getMiddleCatCode())).collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(
                Comparator.comparing(CategoryImport::getMiddleCatCode
                ))), ArrayList::new));
        //查询已存在的中类
        List<Category> middleExist = categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .in(Category::getCatCode, middleCatList.stream().map(CategoryImport::getMiddleCatCode).collect(Collectors.toList()))
                .eq(Category::getCatLevel, 2)
        );
        Map<String, String> middleMap = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(middleExist)) {
            middleMap = middleExist.stream().collect(Collectors.toMap(Category::getCatCode, Category::getId));
        }
        //遍历组装
        Map<String, String> finalMiddleMap = middleMap;
        middleCatList.forEach(t -> {
            Category category = new Category();
            category.setId(finalMiddleMap.get(t.getMiddleCatCode()));
            category.setCatCode(t.getMiddleCatCode());
            category.setParentCode(t.getTopCatCode());
            category.setCatName(t.getMiddleCatName());
            category.setCatLevel(2);
            category.setState("1");
            categoryList.add(category);
        });

        //小类去重处理
        long countSubclass = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getSubclassCatCode())).count();
        if (countSubclass == 0) {
            saveOrUpdateBatch(categoryList);
            return true;
        }
        List<CategoryImport> subclassCatList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getSubclassCatCode())).collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(
                Comparator.comparing(CategoryImport::getSubclassCatCode
                ))), ArrayList::new));
        //查询已存在的小类
        List<Category> subclassExist = categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .in(Category::getCatCode, subclassCatList.stream().map(CategoryImport::getSubclassCatCode).collect(Collectors.toList()))
                .eq(Category::getCatLevel, 3)
        );
        Map<String, String> subclassMap = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(subclassExist)) {
            subclassMap = subclassExist.stream().collect(Collectors.toMap(Category::getCatCode, Category::getId));
        }
        //遍历组装
        Map<String, String> finalSubclassMap = subclassMap;
        subclassCatList.forEach(t -> {
            Category category = new Category();
            category.setId(finalSubclassMap.get(t.getSubclassCatCode()));
            category.setCatCode(t.getSubclassCatCode());
            category.setParentCode(t.getMiddleCatCode());
            category.setCatName(t.getSubclassCatName());
            category.setCatLevel(3);
            category.setState("1");
            categoryList.add(category);
        });

        //小类去重处理
        long countCat = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getCatCode())).count();
        if (countCat == 0) {
            saveOrUpdateBatch(categoryList);
            return true;
        }
        List<CategoryImport> catList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getCatCode())).collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(
                Comparator.comparing(CategoryImport::getCatCode
                ))), ArrayList::new));
        //查询已存在的小类
        List<Category> catExist = categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .in(Category::getCatCode, catList.stream().map(CategoryImport::getCatCode).collect(Collectors.toList()))
                .eq(Category::getCatLevel, 4)
        );
        Map<String, String> catMap = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(catExist)) {
            catMap = catExist.stream().collect(Collectors.toMap(Category::getCatCode, Category::getId));
        }
        //遍历组装
        Map<String, String> finalCatMap = catMap;
        catList.forEach(t -> {
            Category category = new Category();
            category.setId(finalCatMap.get(t.getCatCode()));
            category.setCatCode(t.getCatCode());
            category.setParentCode(t.getSubclassCatCode());
            category.setCatName(t.getCatName());
            category.setCatLevel(4);
            category.setState("1");
            category.setUnit(t.getUnit());
            category.setUnitCode(t.getUnitCode());
            category.setCategoryAttributeRules(t.getCategoryAttributeRules());
            category.setMaterialClassification(t.getMaterialClassification());

            categoryList.add(category);
        });

        saveOrUpdateBatch(categoryList);
        //处理特性
        //删除所有此次更新的特性
        if (ObjectUtil.isNotEmpty(catExist)) {
            attributiveMapper.delete(Wrappers.<Attributive>lambdaQuery().in(Attributive::getCatCode, catExist.stream().map(Category::getCatCode).collect(Collectors.toList())));
        }
        //组装特性列表
        dealAttrList(list);
        return true;
    }

    @Override
    public Map<String, Category> getAllCategoryMap() {
        //查询品类列表
        List<Category> categoryList = baseMapper.selectList(Wrappers.lambdaQuery());
        return categoryList.stream().collect(Collectors.toMap(Category::getCatCode, i -> i));
    }

    @Override
    public String getCompleteDescription(String catCode) {
        List<Category> allCategoryList = baseMapper.selectList(new QueryWrapper<>());
        Map<String, Category> codeCategryMap = allCategoryList.stream().collect(Collectors.toMap(Category::getCatCode, i -> i));
        //通过递归从底层开始拼接描述
        return buildCompleteDescription(catCode, 4, codeCategryMap);
    }

    @Override
    public Map<String, String> getManyCompleteDescription(Set<String> catCodes) {
        List<Category> allCategoryList = baseMapper.selectList(new QueryWrapper<>());
        Map<String, Category> codeCategryMap = allCategoryList.stream().collect(Collectors.toMap(Category::getCatCode, i -> i));
        //通过递归从底层开始拼接描述
        Map<String, String> result = new HashMap<>(12);
        for (String catCode : catCodes) {
            String fullPath = buildCompleteDescription(catCode, 4, codeCategryMap);
            result.put(catCode, fullPath);
        }
        return result;
    }

    @Override
    public List<MdgCategoryTreeVO> getLazyCategoryTree(String parentCode) {
        //如果catCode为空，那么返回第一层级的节点，否则返回以该节点为父节点的所有分类
        if (StringUtils.isBlank(parentCode)) {
            parentCode = CategoryConstant.TOP_LEVEL_KEY;
        }
        return categoryMapper.selectChildren(parentCode);
    }

    @Override
    public Map<String, CategoryVO> getDetailBatchRemote(List<String> mdgCodeList) {
        List<Category> categoryList = baseMapper.selectList(Wrappers.<Category>lambdaQuery().in(Category::getCatCode, mdgCodeList)
                .eq(Category::getState, "1"));

        if (ObjectUtil.isEmpty(categoryList)) {
            return new HashMap<>(12);
        }
        //查询特性列表
        List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                .in(Attributive::getCatCode, mdgCodeList));
        Map<String, List<Attributive>> catCodeAttrMap = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(attributiveList)) {
            //查询特性值列表
            List<AttributiveValue> attributiveValueList = attributiveValueMapper.selectList(Wrappers.<AttributiveValue>lambdaQuery().in(AttributiveValue::getAttrCode, attributiveList.stream().map(Attributive::getAttrCode).collect(Collectors.toList())));
            Map<String, List<AttributiveValue>> attrCodeValueMap = attributiveValueList.stream().collect(Collectors.groupingBy(AttributiveValue::getAttrCode));

            catCodeAttrMap = attributiveList.stream().peek(attributiveValue -> attributiveValue.setAttributiveValueList(attrCodeValueMap.get(attributiveValue.getAttrCode()))).collect(Collectors.groupingBy(Attributive::getCatCode));
        }

        Map<String, List<Attributive>> finalCatCodeAttrMap = catCodeAttrMap;
        return categoryList.stream().map(category -> {
            CategoryVO categoryVO = new CategoryVO();
            BeanUtil.copyProperties(category, categoryVO);
            categoryVO.setAttributiveList(finalCatCodeAttrMap.get(category.getCatCode()));
            return categoryVO;
        }).collect(Collectors.toMap(CategoryVO::getCatCode, i -> i));
    }

    @Override
    public CategoryVO getDetailRemote(String mdgCode) {
        Category category = baseMapper.selectOne(Wrappers.<Category>lambdaQuery().eq(Category::getCatCode, mdgCode)
                .eq(Category::getState, "1"));
        if (category == null) {
            return new CategoryVO();
        }
        //查询特性列表
        List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                .eq(Attributive::getCatCode, mdgCode));
        Map<String, List<Attributive>> catCodeAttrMap = new HashMap<>(12);
        if (ObjectUtil.isNotEmpty(attributiveList)) {
            //查询特性值列表
            List<AttributiveValue> attributiveValueList = attributiveValueMapper.selectList(Wrappers.<AttributiveValue>lambdaQuery().in(AttributiveValue::getAttrCode, attributiveList.stream().map(Attributive::getAttrCode).collect(Collectors.toList())));
            Map<String, List<AttributiveValue>> attrCodeValueMap = attributiveValueList.stream().collect(Collectors.groupingBy(AttributiveValue::getAttrCode));

            catCodeAttrMap = attributiveList.stream().peek(attributiveValue -> attributiveValue.setAttributiveValueList(attrCodeValueMap.get(attributiveValue.getAttrCode()))).collect(Collectors.groupingBy(Attributive::getCatCode));
        }
        CategoryVO categoryVO = new CategoryVO();
        BeanUtil.copyProperties(category, categoryVO);
        categoryVO.setAttributiveList(catCodeAttrMap.get(category.getCatCode()));
        return categoryVO;
    }

    @Override
    public List<String> getMiniCateCodes(String key) {
        if(!secretKey.equals(key)){
            throw new ValidateCodeException("无调用权限");
        }
        List<Category> categoryList = categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .select(Category::getCatCode)
                .eq(Category::getCatLevel,4)
                .eq(Category::getState, "1")
        );
        return categoryList.stream().map(Category::getCatCode).collect(Collectors.toList());
    }

    @Override
    public List<String> getSubClassCateCodes(String key) {
        if(!secretKey.equals(key)){
            throw new ValidateCodeException("无调用权限");
        }
        List<Category> categoryList = categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .select(Category::getCatCode)
                .eq(Category::getCatLevel,3)
                .eq(Category::getState, "1")
        );
        return categoryList.stream().map(Category::getCatCode).collect(Collectors.toList());
    }

    @Override
    public List<String> queryLastLevelByCodeList(List<String> codeList) {
        List<String> mdgCodes = baseMapper.queryLastLevelByCodeList(codeList);
        if (CollectionUtils.isEmpty(mdgCodes)) {
            return new ArrayList<>();
        }
        List<MdmMdgMap> mdmMdgMaps = mdmMdgMapMapper.selectList(Wrappers.<MdmMdgMap>lambdaQuery()
                .in(MdmMdgMap::getMdgCode, mdgCodes)
                .select(MdmMdgMap::getMdmCode)
        );
        if (CollectionUtils.isEmpty(mdmMdgMaps)) {
            return new ArrayList<>();
        }
        return mdmMdgMaps.stream().map(MdmMdgMap::getMdmCode).distinct().collect(Collectors.toList());
    }

    @Override
    public List<String> queryLastLevelByMdgCodeList(List<String> majorCategoryList) {
        return baseMapper.queryLastLevelByCodeList(majorCategoryList);
    }

    @Override
    public List<Map<String, String>> getProdInfoGoodsTypeList(String mdgCode) {
        Category category = categoryMapper.selectOne(Wrappers.<Category>lambdaQuery()
                .eq(Category::getCatCode, mdgCode));

        List<SysDictItem> dictItems = remoteDictService.getDictByTypeFromIn(StandardCommodityConstant.DICT_PROD_INFO_GOODS_TYPE, SecurityConstants.FROM_IN).getData();
        List<String> allLabels = dictItems.stream().map(SysDictItem::getLabel).collect(Collectors.toList());

        List<Map<String, String>> allLabelMap = allLabels.stream().map(label ->{
            Map<String, String> map = new HashMap<>(9);
            map.put("label", label);
            return map;
        }).collect(Collectors.toList());
        if (ObjectUtil.isEmpty(category)) {
            return allLabelMap;
        }

        if (ObjectUtil.isNotEmpty(category.getMaterialClassification())) {
            if (allLabels.contains(category.getMaterialClassification())) {
                Map<String, String> map = new HashMap<>(1);
                map.put("label", category.getMaterialClassification());
                return Collections.singletonList(map);
            } else {
                return Collections.emptyList();
            }
        }
        return allLabelMap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean importMaterialClassification(List<MaterialClassificationImport> list) {
        log.info("导入物资分类商品数{}", list.size());
        if (CollectionUtils.isEmpty(list)) {
            throw new ValidateCodeException("没有找到数据，请重新上传");
        }
        Map<String, String> materialClassificationMap = list.stream()
                .filter(materialClassificationImport ->
                        ObjectUtil.isNotEmpty(materialClassificationImport.getMaterialClassification()) &&
                                ObjectUtil.isNotEmpty(materialClassificationImport.getCatCode()))
                .collect(Collectors.toMap(
                        MaterialClassificationImport::getCatCode,
                        MaterialClassificationImport::getMaterialClassification,
                        (existing, replacement) -> replacement
                ));
        // 查找已有数据
        List<Category> categoryList = baseMapper.selectList(Wrappers.<Category>lambdaQuery()
                .in(Category::getCatCode, list.stream().map(MaterialClassificationImport::getCatCode).collect(Collectors.toList())));

        categoryList.forEach(category -> category.setMaterialClassification(materialClassificationMap.get(category.getCatCode())));

        // 批量更新
        this.updateBatchById(categoryList);
        return true;
    }

    @Override
    public List<CategoryTreeVO> getEcommerceCategoryTree() {
        // 获取所有数据
        List<CategoryTreeVO> materialCostTreeData = geCategoryTreeData(new Integer[]{1,2,3,4});
        materialCostTreeData = materialCostTreeData.stream().sorted(Comparator.comparing(CategoryTreeVO::getCatLevel).reversed()).collect(Collectors.toList());
        Map<String, CategoryTreeVO> categoryMap = materialCostTreeData.stream().collect(Collectors.toMap(CategoryTreeVO::getCatCode, categoryTreeVO -> categoryTreeVO));
        List<CategoryTreeVO> resultList = new ArrayList<>();
        for (CategoryTreeVO categoryTreeVO : materialCostTreeData) {
            // 最底层不加入树，只对目录内的商品将父节点的EcommerceFlag更新为1
            if (categoryTreeVO.getCatLevel() == 4) {
                boolean ecommerceFlag = "1".equals(categoryTreeVO.getEcommerceFlag());
                // 最底层如果满足条件更新父节点的状态
                if (ecommerceFlag) {
                    CategoryTreeVO parent =  categoryMap.get(categoryTreeVO.getParentCode());
                    parent.setEcommerceFlag("1");
                }
            } else {
                // 其他层级如果没有子级或标识为0那么
                boolean ecommerceFlag = "1".equals(categoryTreeVO.getEcommerceFlag()) && categoryTreeVO.getCatLevel() == 3;
                if (ObjectUtil.isNotEmpty(categoryTreeVO.getChildren()) || ecommerceFlag) {
                    if (categoryTreeVO.getCatLevel() == 1) {
                        resultList.add(categoryTreeVO);
                    } else {
                        CategoryTreeVO parentNode = categoryMap.get(categoryTreeVO.getParentCode());
                        if (ObjectUtil.isEmpty(parentNode.getChildren())) {
                            parentNode.setChildren(new ArrayList<>());
                            parentNode.getChildren().add(categoryTreeVO);
                        } else {
                            parentNode.getChildren().add(categoryTreeVO);
                        }
                    }
                }
            }
        }
        return resultList;
    }

    @Override
    public Page<Category> getEcommerceCategoryPage(Page<Category> page, Category category) {
        Page<Category> categoryPage = baseMapper.selectPage(page, Wrappers.<Category>lambdaQuery()
                .like(CharSequenceUtil.isNotBlank(category.getCatCode()), Category::getCatCode, category.getCatCode())
                .like(CharSequenceUtil.isNotBlank(category.getCatName()), Category::getCatName, category.getCatName())
                .eq(CharSequenceUtil.isNotBlank(category.getParentCode()), Category::getParentCode, category.getParentCode())
                .eq(Category::getEcommerceFlag, "1")
        );
        if (ObjectUtil.isEmpty(categoryPage.getRecords())) {
            return categoryPage;
        }
        List<Category> categoryRecords = categoryPage.getRecords();
        //判断是否为最后一级并处理规则表达式
        if (CharSequenceUtil.isNotBlank(category.getParentCode())) {
            dealAttrRule(category.getParentCode(), categoryRecords);
        }
        return categoryPage;
    }

    private String buildCompleteDescription(String catCode, int catlevel, Map<String, Category> codeCategryMap) {
        Category category = codeCategryMap.get(catCode);
        if (ObjectUtil.isEmpty(category)) {
            return "";
        }
        if (catlevel == 1) {
            return category.getCatCode() + category.getCatName();
        }
        return buildCompleteDescription(category.getParentCode(), catlevel - 1, codeCategryMap) + "-" + category.getCatCode() + category.getCatName();
    }

    @Override
    public List<StandardCategoryDTO> queryNextLevelCategory(StandardCategoryDTO standardCategoryDTO) {
        switch (standardCategoryDTO.getCatType()) {
            case "mdm":
                List<MdmCategory> mdmCategories;
                // 如果为空则获取mdm顶层分类列表
                if (StringUtils.isBlank(standardCategoryDTO.getCatCode())) {
                    mdmCategories = mdmCategoryMapper.selectList(Wrappers.<MdmCategory>lambdaQuery().eq(MdmCategory::getState, "1").eq(MdmCategory::getCatLevel, 1).select(MdmCategory::getCatCode, MdmCategory::getCatName));
                } else {
                    // 否则获取当前分类的下级分类
                    MdmCategory mdmCategory = mdmCategoryMapper.selectOne(Wrappers.<MdmCategory>lambdaQuery().eq(MdmCategory::getCatCode, standardCategoryDTO.getCatCode()).eq(MdmCategory::getState, "1").last("limit 1"));
                    mdmCategories = mdmCategoryMapper.selectList(Wrappers.<MdmCategory>lambdaQuery().eq(MdmCategory::getParentCode, mdmCategory.getCatCode()).eq(MdmCategory::getState, "1"));
                }
                if (CollectionUtils.isEmpty(mdmCategories)) {
                    return new ArrayList<>();
                }
                return mdmCategories.stream()
                        .map(mdmCategory -> {
                            StandardCategoryDTO dto = new StandardCategoryDTO();
                            // 假设MdmCategory有getId方法，StandardCategoryDTO有对应的setId方法，进行属性赋值，以下同理
                            dto.setCatName(mdmCategory.getCatName());
                            dto.setCatCode(mdmCategory.getCatCode());
                            dto.setCatType("mdm");
                            return dto;
                        })
                        .collect(Collectors.toList());
            case "mdg":
                List<Category> mdgCategories;
                // 如果为空则获取mdg顶层分类列表
                if (StringUtils.isBlank(standardCategoryDTO.getCatCode())) {
                    mdgCategories = categoryMapper.selectList(Wrappers.<Category>lambdaQuery().eq(Category::getState, "1").eq(Category::getCatLevel, 1).select(Category::getCatCode, Category::getCatName));
                } else {
                    // 否则获取当前分类的下级分类
                    Category mdgCategory = categoryMapper.selectOne(Wrappers.<Category>lambdaQuery().eq(Category::getCatCode, standardCategoryDTO.getCatCode()).eq(Category::getState, "1").last("limit 1"));
                    mdgCategories = categoryMapper.selectList(Wrappers.<Category>lambdaQuery().eq(Category::getParentCode, mdgCategory.getCatCode()).eq(Category::getState, "1"));
                }
                if (CollectionUtils.isEmpty(mdgCategories)) {
                    return new ArrayList<>();
                }
                return mdgCategories.stream()
                        .map(mdgCategory -> {
                            StandardCategoryDTO dto = new StandardCategoryDTO();
                            // 假设MdmCategory有getId方法，StandardCategoryDTO有对应的setId方法，进行属性赋值，以下同理
                            dto.setCatName(mdgCategory.getCatName());
                            dto.setCatCode(mdgCategory.getCatCode());
                            dto.setCatType("mdg");
                            return dto;
                        })
                        .collect(Collectors.toList());
            default:
                throw new ValidateCodeException("分类类型参数不能为空！");
        }
    }

    private void dealAttrList(List<CategoryImport> list) {
        //初始化特性列表
        List<Attributive> attributives = new ArrayList<>();
        //依次组装
        list.forEach(l -> {
            if (CharSequenceUtil.isNotBlank(l.getAttrCode1()) && CharSequenceUtil.isNotBlank(l.getAttrName1())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(1);
                attr.setAttrCode(l.getAttrCode1());
                attr.setAttrName(l.getAttrName1());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode2()) && CharSequenceUtil.isNotBlank(l.getAttrName2())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(2);
                attr.setAttrCode(l.getAttrCode2());
                attr.setAttrName(l.getAttrName2());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode3()) && CharSequenceUtil.isNotBlank(l.getAttrName3())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(3);
                attr.setAttrCode(l.getAttrCode3());
                attr.setAttrName(l.getAttrName3());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode4()) && CharSequenceUtil.isNotBlank(l.getAttrName4())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(4);
                attr.setAttrCode(l.getAttrCode4());
                attr.setAttrName(l.getAttrName4());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode5()) && CharSequenceUtil.isNotBlank(l.getAttrName5())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(5);
                attr.setAttrCode(l.getAttrCode5());
                attr.setAttrName(l.getAttrName5());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode6()) && CharSequenceUtil.isNotBlank(l.getAttrName6())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(6);
                attr.setAttrCode(l.getAttrCode6());
                attr.setAttrName(l.getAttrName6());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode7()) && CharSequenceUtil.isNotBlank(l.getAttrName7())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(7);
                attr.setAttrCode(l.getAttrCode7());
                attr.setAttrName(l.getAttrName7());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode8()) && CharSequenceUtil.isNotBlank(l.getAttrName8())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(8);
                attr.setAttrCode(l.getAttrCode8());
                attr.setAttrName(l.getAttrName8());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode9()) && CharSequenceUtil.isNotBlank(l.getAttrName9())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(9);
                attr.setAttrCode(l.getAttrCode9());
                attr.setAttrName(l.getAttrName9());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode10()) && CharSequenceUtil.isNotBlank(l.getAttrName10())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(10);
                attr.setAttrCode(l.getAttrCode10());
                attr.setAttrName(l.getAttrName10());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }

            if (CharSequenceUtil.isNotBlank(l.getAttrCode11()) && CharSequenceUtil.isNotBlank(l.getAttrName11())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(11);
                attr.setAttrCode(l.getAttrCode11());
                attr.setAttrName(l.getAttrName11());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode12()) && CharSequenceUtil.isNotBlank(l.getAttrName12())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(12);
                attr.setAttrCode(l.getAttrCode12());
                attr.setAttrName(l.getAttrName12());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode13()) && CharSequenceUtil.isNotBlank(l.getAttrName13())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(13);
                attr.setAttrCode(l.getAttrCode13());
                attr.setAttrName(l.getAttrName13());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode14()) && CharSequenceUtil.isNotBlank(l.getAttrName14())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(14);
                attr.setAttrCode(l.getAttrCode14());
                attr.setAttrName(l.getAttrName14());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode15()) && CharSequenceUtil.isNotBlank(l.getAttrName15())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(15);
                attr.setAttrCode(l.getAttrCode15());
                attr.setAttrName(l.getAttrName15());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode16()) && CharSequenceUtil.isNotBlank(l.getAttrName16())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(16);
                attr.setAttrCode(l.getAttrCode16());
                attr.setAttrName(l.getAttrName16());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode17()) && CharSequenceUtil.isNotBlank(l.getAttrName17())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(17);
                attr.setAttrCode(l.getAttrCode17());
                attr.setAttrName(l.getAttrName17());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode18()) && CharSequenceUtil.isNotBlank(l.getAttrName18())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(18);
                attr.setAttrCode(l.getAttrCode18());
                attr.setAttrName(l.getAttrName18());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode19()) && CharSequenceUtil.isNotBlank(l.getAttrName19())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(19);
                attr.setAttrCode(l.getAttrCode19());
                attr.setAttrName(l.getAttrName19());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if (CharSequenceUtil.isNotBlank(l.getAttrCode20()) && CharSequenceUtil.isNotBlank(l.getAttrName20())) {
                Attributive attr = new Attributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(20);
                attr.setAttrCode(l.getAttrCode20());
                attr.setAttrName(l.getAttrName20());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
        });
        if (ObjectUtil.isNotEmpty(attributives)) {
            attributiveMapper.insertBatchSomeColumn(attributives);
        }
    }

    /**
     * 遍历组装属性描述
     *
     * @param parentCode      父级code
     * @param categoryRecords 分页记录
     */
    private void dealAttrRule(String parentCode, List<Category> categoryRecords) {
        Category categoryParent = baseMapper.selectOne(Wrappers.<Category>lambdaQuery().eq(Category::getCatCode, parentCode));
        int thirdLevel = 3;
        if (ObjectUtil.isNotNull(categoryParent) && thirdLevel == categoryParent.getCatLevel()) {
            //查询关联特征属性
            List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                    .in(Attributive::getCatCode, categoryRecords.stream().map(Category::getCatCode).collect(Collectors.toList()))
            );
            Map<String, List<Attributive>> attrMap = new HashMap<>(12);
            if (ObjectUtil.isNotEmpty(attributiveList)) {
                attrMap = attributiveList.stream().collect(Collectors.groupingBy(Attributive::getCatCode));
            }
            for (Category categoryRecord : categoryRecords) {
                List<Attributive> attrGroupList = attrMap.get(categoryRecord.getCatCode());
                if (CharSequenceUtil.isBlank(categoryRecord.getCategoryAttributeRules())) {
                    continue;
                }
                //拼接规则描述
                buildRuleObjectList(categoryRecord, attrGroupList);
            }
        }
    }

    public List<CategoryTreeVO> geCategoryTreeData(Integer[] levels) {
        MdgCategoryInnerQuery query = new MdgCategoryInnerQuery();
        query.setCatLevels(Arrays.asList(levels));
        return categoryMapper.geCategoryTree(query);
    }

    private List<CategoryTreeVO> getMaterialClassificationTreeDtos(List<CategoryTreeVO> materialClassificationTrees) {
        // 需要查询子集 集合
        List<CategoryTreeVO> dataList = materialClassificationTrees.stream().filter(entity -> "0".equals(entity.getParentCode())).collect(Collectors.toList());
        // 除了子集集合
        List<CategoryTreeVO> allDataList = materialClassificationTrees.stream().filter(entity -> !"0".equals(entity.getParentCode())).collect(Collectors.toList());
        //遍历赋值
        allDataList.forEach(d -> d.setCatNameAndCode(d.getCatCode() + d.getCatName()));
        //转map
        Map<String, List<CategoryTreeVO>> allDataMap = allDataList.stream().collect(Collectors.groupingBy(CategoryTreeVO::getParentCode));
        // 递归查询树形结构， 第一层级的level为 0，level递增
        getAssetClassChildrenByMap(dataList, 1, allDataMap);
        return dataList;
    }

    /**
     * 递归查询子节点
     *
     * @param categoryTrees 需要遍历资源信息
     * @param level         层级
     * @param allDataMap    剩余需要遍历所有数据
     */
    void getAssetClassChildrenByMap(List<CategoryTreeVO> categoryTrees, Integer level, Map<String, List<CategoryTreeVO>> allDataMap) {

        for (CategoryTreeVO treeVO : categoryTrees) {
            treeVO.setCatNameAndCode(treeVO.getCatCode() + treeVO.getCatName());
            String code = treeVO.getCatCode();
            // 设置层级
            treeVO.setCatLevel(level);
            // 查询子节点
            List<CategoryTreeVO> children = allDataMap.get(code);
            // 判断子节点是否存在
            if (CollectionUtils.isNotEmpty(children)) {
                treeVO.setChildren(children);
                // 递归查询下级节点
                getAssetClassChildrenByMap(children, level + 1, allDataMap);
            }
        }
    }

    /**
     * 递归查询子节点
     *
     * @param categoryTrees 需要遍历资源信息
     * @param level         层级
     * @param allDataList   剩余需要遍历所有数据
     */
    void getAssetClassChildren(List<CategoryTreeVO> categoryTrees, Integer level, List<CategoryTreeVO> allDataList) {

        for (CategoryTreeVO treeVO : categoryTrees) {
            treeVO.setCatNameAndCode(treeVO.getCatCode() + treeVO.getCatName());
            String code = treeVO.getCatCode();
            // 设置层级
            treeVO.setCatLevel(level);
            // 查询子节点
            List<CategoryTreeVO> children = allDataList.stream()
                    .filter(entity -> entity.getParentCode().equals(code))
                    .collect(Collectors.toList());

            for (CategoryTreeVO list : children) {
                list.setCatNameAndCode(list.getCatCode() + list.getCatName());
            }
            allDataList = allDataList.stream()
                    .filter(entity -> !entity.getParentCode().equals(code))
                    .collect(Collectors.toList());
            for (CategoryTreeVO list : allDataList) {
                list.setCatNameAndCode(list.getCatCode() + list.getCatName());
            }
            // 判断子节点是否存在
            if (CollectionUtils.isNotEmpty(children)) {
                treeVO.setChildren(children);
                // 递归查询下级节点
                getAssetClassChildren(children, level + 1, allDataList);
            }
        }
    }

    public List<Category> selectParentCode(String catCode) {
        ArrayList<Category> strings = new ArrayList<>();
        //拿到所有的数据
        List<Category> categoryList = baseMapper.selectList(Wrappers.lambdaQuery());
        //根据classCode 找父code 指导父code是0
        return getParentCodes(catCode, strings, categoryList);
    }

    /**
     * 寻找所有的父类code
     *
     * @param catCode         分类code
     * @param strings         需要填充的集合
     * @param materialClasses 数据源
     */
    private List<Category> getParentCodes(String catCode, List<Category> strings, List<Category> materialClasses) {
        for (Category category : materialClasses) {
            //先在集合中找到需要的类 循环找不到 也直接返回
            if (catCode.equals(category.getCatCode())) {
                //判断父节点是不是最上级节点 如果是添加分类编码 退出递归  如果不是 添加分类编码 记录当前的父id 再次递归
                if ("0".equals(category.getParentCode())) {
                    strings.add(category);
                    return strings;
                } else {
                    strings.add(category);
                    catCode = category.getParentCode();
                    getParentCodes(catCode, strings, materialClasses);
                }
            }
        }
        return strings;
    }
}
