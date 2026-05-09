package com.cnpc.shop.mdgcode.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.dto.MdmCategoryChildDTO;
import com.cnpc.shop.mdgcode.dto.MdmCategoryDTO;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.mdgcode.dto.importparam.CategoryImport;
import com.cnpc.shop.mdgcode.entity.*;
import com.cnpc.shop.mdgcode.mapper.*;
import com.cnpc.shop.mdgcode.query.CategoryRemoteQuery;
import com.cnpc.shop.mdgcode.service.MdmCategoryService;
import com.cnpc.shop.mdgcode.vo.CategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.MdmCategoryVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class MdmCategoryServiceImpl extends ServiceImpl<MdmCategoryMapper, MdmCategory> implements MdmCategoryService {

    private final MdmCategoryMapper categoryMapper;
    private final MdmAttributiveMapper attributiveMapper;
    private final MdmAttributiveValueMapper attributiveValueMapper;
    private final CacheManager cacheManager;

    @Override
    public List<CategoryTreeVO> getCategoryTreeTree(String catCode) {
        List<CategoryTreeVO> dataList;
        if (!"0".equals(catCode)){
            //获取所有的物料分类
            List<MdmCategory> categoryList = selectParentCode(catCode);
            //获取到顶层父类
            String code = categoryList.get(categoryList.size() - 1).getCatCode();
            //查询所有的树
            List<CategoryTreeVO> materialCostTree = getMaterialClassificationTreeDtos();
            //找到顶层父节点id 返回当前树
            dataList = materialCostTree.stream().filter(item -> item.getCatCode().equals(code)).collect(Collectors.toList());
        } else {
            dataList = getMaterialClassificationTreeDtos();
        }
        if(ObjectUtil.isNotEmpty(dataList)){
            dataList = dataList.stream().sorted(Comparator.comparing(CategoryTreeVO::getCatCode)).collect(Collectors.toList());
        }
        return dataList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveCategory(MdmCategoryDTO categoryDTO) {
        List<MdmCategory> list = categoryMapper.selectList(Wrappers.<MdmCategory>lambdaQuery().eq(MdmCategory::getCatCode, categoryDTO.getCatCode()));
        if (CollectionUtils.isNotEmpty(list)) {
            throw new ValidateCodeException("分类编号重复，请修改");
        }
        MdmCategory category = new MdmCategory();
        BeanUtil.copyProperties(categoryDTO, category);
        if (null == category.getParentCode()) {
            category.setParentCode("0");
        }
        //初始化
        List<MdmAttributiveValue> attributiveValueList = new ArrayList<>();
        //遍历赋值
        if(ObjectUtil.isNotEmpty(categoryDTO.getAttributiveList())){
            for (MdmAttributive attributive : categoryDTO.getAttributiveList()) {
                attributive.setDelFlag(0);
                attributive.setRevision(0);
                attributive.setCatCode(categoryDTO.getCatCode());
                if(ObjectUtil.isNotEmpty(attributive.getAttributiveValueList())){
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
            if(ObjectUtil.isNotEmpty(attributiveValueList)){
                attributiveValueMapper.insertBatchSomeColumn(attributiveValueList);
            }
        }
        return this.save(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean editCategory(MdmCategoryDTO categoryDTO) {
        List<MdmCategory> list = categoryMapper.selectList(Wrappers.<MdmCategory>lambdaQuery()
                .eq(MdmCategory::getCatCode, categoryDTO.getCatCode())
                .ne(MdmCategory::getId, categoryDTO.getId())
        );
        if (CollectionUtils.isNotEmpty(list)) {
            throw new ValidateCodeException("分类编号已存在");
        }
        //初始化
        MdmCategory category = new MdmCategory();
        BeanUtil.copyProperties(categoryDTO, category);
        if (null == categoryDTO.getParentCode()) {
            category.setParentCode("0");
        }
        //删除关联属性
        List<MdmAttributive> attributives = attributiveMapper.selectList(Wrappers.<MdmAttributive>lambdaQuery().eq(MdmAttributive::getCatCode, categoryDTO.getCatCode()));
        if(ObjectUtil.isNotEmpty(attributives)){
            attributiveValueMapper.delete(Wrappers.<MdmAttributiveValue>lambdaQuery().in(MdmAttributiveValue::getAttrCode, attributives.stream().map(MdmAttributive::getAttrCode).collect(Collectors.toList())));
        }
        attributiveMapper.delete(Wrappers.<MdmAttributive>lambdaQuery().eq(MdmAttributive::getCatCode, categoryDTO.getCatCode()));

        //初始化
        List<MdmAttributiveValue> attributiveValueList = new ArrayList<>();
        //遍历赋值
        if(ObjectUtil.isNotEmpty(categoryDTO.getAttributiveList())){
            for (MdmAttributive attributive : categoryDTO.getAttributiveList()) {
                attributive.setId(null);
                attributive.setDelFlag(0);
                attributive.setRevision(0);
                attributive.setCatCode(category.getCatCode());
                if(ObjectUtil.isNotEmpty(attributive.getAttributiveValueList())){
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
            //对特征值列表鉴空
            if(ObjectUtil.isNotEmpty(attributiveValueList)){
                attributiveValueMapper.insertBatchSomeColumn(attributiveValueList);
            }
        }
        return this.updateById(category);
    }

    @Override
    public MdmCategoryVO getDetail(Long id) {
        MdmCategory category = categoryMapper.selectById(id);
        if(ObjectUtil.isNull(category)){
            throw new ValidateCodeException("当前分类已被删除");
        }
        MdmCategoryVO categoryVo = new MdmCategoryVO();
        BeanUtil.copyProperties(category, categoryVo);
        //查询关联属性
        List<MdmAttributive> attributiveList = attributiveMapper.selectList(Wrappers.<MdmAttributive>lambdaQuery()
                .eq(MdmAttributive::getCatCode, category.getCatCode())
                .orderByAsc(MdmAttributive::getAttrLevel)
        );
        //查询关联属性特征值
        List<MdmAttributiveValue> attributiveValues = null;
        if(ObjectUtil.isNotEmpty(attributiveList)){
            attributiveValues = attributiveValueMapper.selectList(Wrappers.<MdmAttributiveValue>lambdaQuery().in(MdmAttributiveValue::getAttrCode, attributiveList.stream().map(MdmAttributive::getAttrCode).collect(Collectors.toList())));
        }
        Map<String, List<MdmAttributiveValue>> valueMap = new HashMap<>();
        if(ObjectUtil.isNotEmpty(attributiveValues)){
            valueMap = attributiveValues.stream().collect(Collectors.groupingBy(MdmAttributiveValue::getAttrCode));
        }
        //遍历赋值
        if(ObjectUtil.isNotEmpty(attributiveList)){
            for (MdmAttributive attributive : attributiveList) {
                attributive.setAttributiveValueList(valueMap.get(attributive.getAttrCode()));
            }
        }
        //设置属性信息
        categoryVo.setAttributiveList(attributiveList);
        //最后一级需要组装规则名称
        if(4==category.getCatLevel()&&CharSequenceUtil.isNotBlank(category.getCategoryAttributeRules())){
            //设置规则对象列表等
            buildRuleObjectList(category, attributiveList);
        }
        //设置规则属性
        categoryVo.setCategoryAttributeRuleList(category.getCategoryAttributeRuleList());
        categoryVo.setCategoryAttributeRuleNames(categoryVo.getCategoryAttributeRuleNames());
        //遍历组装
        return categoryVo;
    }

    /**
     * 组装特征描述
     * @param category  品类
     * @param attributiveList  特征列表
     */
    private void buildRuleObjectList(MdmCategory category, List<MdmAttributive> attributiveList){
        //初始化规则对象
        List<Object> ruleObjects = new ArrayList<>();
        //组装属性map
        Map<String, MdmAttributive> attrGroupMap = new HashMap<>();
        if(ObjectUtil.isNotEmpty(attributiveList)){
            attrGroupMap = attributiveList.stream().collect(Collectors.toMap(l -> l.getAttrLevel().toString(), Function.identity()));
        }
        //初始化品类名称键值
        MdmAttributive attr = new MdmAttributive();
        attr.setCatCode(category.getCatCode());
        attr.setAttrLevel(0);
        attr.setAttrName(category.getCatName());
        attr.setAttrCode(category.getCatCode());
        attrGroupMap.put("0",attr);
        //规则字符串
        String attrRule = category.getCategoryAttributeRules();
        //替换特殊字符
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
            MdmAttributive ab = attrGroupMap.get(s);
            if(ObjectUtil.isNotNull(ab)){
                ruleObjects.add(ab);
                //拼接编码与名称
                ruleCode.append(ab.getAttrCode());
                ruleName.append(ab.getAttrName());
            }else {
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
    public Page<MdmCategory> getCategoryPage(Page<MdmCategory> page, MdmCategory category) {
        Page<MdmCategory> categoryPage = baseMapper.selectPage(page, Wrappers.<MdmCategory>lambdaQuery()
                .like(CharSequenceUtil.isNotBlank(category.getCatCode()), MdmCategory::getCatCode, category.getCatCode())
                .like(CharSequenceUtil.isNotBlank(category.getCatName()), MdmCategory::getCatName, category.getCatName())
                .eq(CharSequenceUtil.isNotBlank(category.getParentCode()), MdmCategory::getParentCode, category.getParentCode())
        );
        if(ObjectUtil.isEmpty(categoryPage.getRecords())){
            return categoryPage;
        }
        List<MdmCategory> categoryRecords = categoryPage.getRecords();
        //判断是否为最后一级并处理规则表达式
        if(CharSequenceUtil.isNotBlank(category.getParentCode())){
            dealAttrRule(category.getParentCode(), categoryRecords);
        }
        return categoryPage;
    }

    @Override
    public Map<String, MdmCategory> getCategoryMap(CategoryRemoteQuery query) {
        Map<String, MdmCategory> categoryMap = new HashMap<>();
        if(ObjectUtil.isEmpty(query.getCatCodes())){
            return categoryMap;
        }
        //查询品类列表
        List<MdmCategory> categoryList = baseMapper.selectList(Wrappers.<MdmCategory>lambdaQuery().in(MdmCategory::getCatCode, query.getCatCodes()));
        if(ObjectUtil.isEmpty(categoryList)){
            return categoryMap;
        }
        //查询关联特征属性
        List<MdmAttributive> attributiveList = attributiveMapper.selectList(Wrappers.<MdmAttributive>lambdaQuery()
                .in(MdmAttributive::getCatCode, categoryList.stream().map(MdmCategory::getCatCode).collect(Collectors.toList()))
        );
        Map<String, List<MdmAttributive>> attrMap = new HashMap<>();
        if(ObjectUtil.isNotEmpty(attributiveList)){
            attrMap = attributiveList.stream().collect(Collectors.groupingBy(MdmAttributive::getCatCode));
        }
        //遍历设置规则拼接描述
        for (MdmCategory category : categoryList) {
            List<MdmAttributive> attrGroupList = attrMap.get(category.getCatCode());
            if(CharSequenceUtil.isBlank(category.getCategoryAttributeRules())){
                continue;
            }
            //遍历设置规则拼接描述
            buildRuleObjectList(category, attrGroupList);
        }
        return categoryList.stream().collect(Collectors.toMap(MdmCategory::getCatCode, Function.identity()));
    }

    @Override
    public Map<String, MdmCategory> getOnlyCategoryMap(CategoryRemoteQuery query) {
        Map<String, MdmCategory> categoryMap = new HashMap<>();
        if(ObjectUtil.isEmpty(query.getCatCodes())){
            return categoryMap;
        }
        //查询品类列表
        List<MdmCategory> categoryList = baseMapper.selectList(Wrappers.<MdmCategory>lambdaQuery().in(MdmCategory::getCatCode, query.getCatCodes()));
        if(ObjectUtil.isEmpty(categoryList)){
            return categoryMap;
        }
        return categoryList.stream().collect(Collectors.toMap(MdmCategory::getCatCode, Function.identity()));
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeBatch(String ids) {
        if(CharSequenceUtil.isBlank(ids)){
            return false;
        }
        //拆分id
        List<String> idList = Arrays.asList(ids.split(StrUtil.COMMA));
        //查询品类
        List<MdmCategory> categoryList = categoryMapper.selectList(Wrappers.<MdmCategory>lambdaQuery().in(MdmCategory::getId, idList));
        if(ObjectUtil.isEmpty(categoryList)){
            throw new ValidateCodeException("所选品类已被删除");
        }
        List<String> catCodes = categoryList.stream().map(MdmCategory::getCatCode).collect(Collectors.toList());
        // 判断是否存在子级节点
        List<MdmCategory> assetCategory = categoryMapper.selectList(Wrappers.<MdmCategory>lambdaQuery().eq(MdmCategory::getParentCode, catCodes));
        if(ObjectUtil.isNotEmpty(assetCategory)){
            throw new ValidateCodeException("当前数据存在子节点，不允许删除！");
        }
        //查询关联属性
        List<MdmAttributive> attributiveList = attributiveMapper.selectList(Wrappers.<MdmAttributive>lambdaQuery().in(MdmAttributive::getCatCode, catCodes));
        //删除属性特征值
        if(ObjectUtil.isNotEmpty(attributiveList)){
            attributiveValueMapper.delete(Wrappers.<MdmAttributiveValue>lambdaQuery().in(MdmAttributiveValue::getAttrCode, attributiveList.stream().map(MdmAttributive::getAttrCode).collect(Collectors.toList())));
        }
        //删除属性
        attributiveMapper.delete(Wrappers.<MdmAttributive>lambdaQuery().in(MdmAttributive::getCatCode, catCodes));
        //删除品类
        categoryMapper.delete(Wrappers.<MdmCategory>lambdaQuery().in(MdmCategory::getId, idList));
        //遍历删除缓存
        Cache cache = cacheManager.getCache(CategoryConstant.MDG_CODE_DETAILS);
        if(ObjectUtil.isNotNull(cache)){
            for (String id : idList) {
                if (cache.get(id) != null) {
                    cache.evict(id);
                }
            }
        }
        return true;
    }

    @Override
    public Page<MdmCategory> getCategoryPageRemote(CategoryRemoteQuery query) {
        //配置参数
        Page<MdmCategory> pageQuery = new Page<>();
        pageQuery.setCurrent(query.getCurrent());
        pageQuery.setSize(query.getSize());
        //分页查询
        Page<MdmCategory> categoryPage = categoryMapper.selectPage(pageQuery, Wrappers.<MdmCategory>lambdaQuery()
                .eq(MdmCategory::getCatLevel, 4)
                .in(ObjectUtil.isNotEmpty(query.getCatCodes()), MdmCategory::getCatCode, query.getCatCodes())
                .like(CharSequenceUtil.isNotBlank(query.getCatCode()), MdmCategory::getCatCode, query.getCatCode())
                .like(CharSequenceUtil.isNotBlank(query.getCatName()), MdmCategory::getCatName, query.getCatName())
                .orderByDesc(MdmCategory::getCatCode)
        );
        if(ObjectUtil.isEmpty(categoryPage.getRecords())){
            return categoryPage;
        }
        List<MdmCategory> categoryList = categoryPage.getRecords();
        //查询关联特征属性
        List<MdmAttributive> attributiveList = attributiveMapper.selectList(Wrappers.<MdmAttributive>lambdaQuery()
                .in(MdmAttributive::getCatCode, categoryList.stream().map(MdmCategory::getCatCode).collect(Collectors.toList()))
        );
        //属性map
        Map<String, List<MdmAttributive>> attrMap = new HashMap<>();
        //特性值map
        Map<String, List<MdmAttributiveValue>> valueMap = new HashMap<>();
        if(ObjectUtil.isNotEmpty(attributiveList)){
            attrMap = attributiveList.stream().collect(Collectors.groupingBy(MdmAttributive::getCatCode));
            List<MdmAttributiveValue> attributiveValues = attributiveValueMapper.selectList(Wrappers.<MdmAttributiveValue>lambdaQuery()
                    .in(MdmAttributiveValue::getAttrCode, attributiveList.stream().map(MdmAttributive::getAttrCode).collect(Collectors.toList()))
            );
            if(ObjectUtil.isNotEmpty(attributiveValues)){
                valueMap = attributiveValues.stream().collect(Collectors.groupingBy(MdmAttributiveValue::getAttrCode));
            }
        }
        //遍历设置规则拼接描述
        for (MdmCategory category : categoryList) {
            //设置关联属性
            category.setAttributiveList(attrMap.get(category.getCatCode()));
            if(ObjectUtil.isNotEmpty(category.getAttributiveList())){
                for (MdmAttributive attributive : category.getAttributiveList()) {
                    attributive.setAttributiveValueList(valueMap.get(attributive.getAttrCode()));
                }
            }
            if(CharSequenceUtil.isBlank(category.getCategoryAttributeRules())){
                continue;
            }
            //遍历设置规则拼接描述
            buildRuleObjectList(category, category.getAttributiveList());
        }
        return categoryPage;
    }

    /**
     * 遍历组装属性描述
     * @param parentCode  父级code
     * @param categoryRecords  分页记录
     */
    private void dealAttrRule(String parentCode, List<MdmCategory> categoryRecords){
        MdmCategory categoryParent = baseMapper.selectOne(Wrappers.<MdmCategory>lambdaQuery().eq(MdmCategory::getCatCode, parentCode));
        if(ObjectUtil.isNotNull(categoryParent)&&3==categoryParent.getCatLevel()){
            //查询关联特征属性
            List<MdmAttributive> attributiveList = attributiveMapper.selectList(Wrappers.<MdmAttributive>lambdaQuery()
                    .in(MdmAttributive::getCatCode, categoryRecords.stream().map(MdmCategory::getCatCode).collect(Collectors.toList()))
            );
            Map<String, List<MdmAttributive>> attrMap = new HashMap<>();
            if(ObjectUtil.isNotEmpty(attributiveList)){
                attrMap = attributiveList.stream().collect(Collectors.groupingBy(MdmAttributive::getCatCode));
            }
            for (MdmCategory categoryRecord : categoryRecords) {
                List<MdmAttributive> attrGroupList = attrMap.get(categoryRecord.getCatCode());
                if(CharSequenceUtil.isBlank(categoryRecord.getCategoryAttributeRules())){
                    continue;
                }
                //拼接规则描述
                buildRuleObjectList(categoryRecord, attrGroupList);
            }
        }
    }

    private List<CategoryTreeVO> getMaterialClassificationTreeDtos() {
        List<CategoryTreeVO> materialClassificationTrees = categoryMapper.getCategoryTree(new MdmCategory());

        // 需要查询子集 集合
        List<CategoryTreeVO> dataList = materialClassificationTrees.stream().filter(entity -> "0".equals(entity.getParentCode())).collect(Collectors.toList());
        // 除了子集集合
        List<CategoryTreeVO> allDataList = materialClassificationTrees.stream().filter(entity -> !"0".equals(entity.getParentCode())).collect(Collectors.toList());
        //遍历赋值
        allDataList.forEach(d -> d.setCatNameAndCode(d.getCatCode()+d.getCatName()));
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
     * @param level                          层级
     * @param allDataMap                    剩余需要遍历所有数据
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

    public List<MdmCategory> selectParentCode(String catCode) {
        ArrayList<MdmCategory> strings = new ArrayList<>();
        //拿到所有的数据
        List<MdmCategory> categoryList = baseMapper.selectList(Wrappers.lambdaQuery());
        //根据classCode 找父code 指导父code是0
        return getParentCodes(catCode,strings,categoryList);
    }

    /**
     * 寻找所有的父类code
     * @param catCode 分类code
     * @param strings 需要填充的集合
     * @param materialClasses 数据源
     */
    private List<MdmCategory> getParentCodes(String catCode,List<MdmCategory> strings, List<MdmCategory> materialClasses) {
        for (MdmCategory category : materialClasses) {
            //先在集合中找到需要的类 循环找不到 也直接返回
            if (catCode.equals(category.getCatCode())){
                //判断父节点是不是最上级节点 如果是添加分类编码 退出递归  如果不是 添加分类编码 记录当前的父id 再次递归
                if ("0".equals(category.getParentCode())){
                    strings.add(category);
                    return strings;
                } else {
                    strings.add(category);
                    catCode = category.getParentCode() + "";
                    getParentCodes(catCode,strings,materialClasses);
                }
            }
        }
        return strings;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean importCategory(List<CategoryImport> list) {
        //大类去重处理
        long countTop = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getTopCatCode())).count();
        if(countTop==0){
            return true;
        }
        List<CategoryImport> topCatList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getTopCatCode())).collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(
                Comparator.comparing(CategoryImport::getTopCatCode
                ))), ArrayList::new));
        //查询已存在的大类
        List<MdmCategory> topExist = categoryMapper.selectList(Wrappers.<MdmCategory>lambdaQuery()
                .in(MdmCategory::getCatCode, topCatList.stream().map(CategoryImport::getTopCatCode).collect(Collectors.toList()))
                .eq(MdmCategory::getCatLevel, 1)
        );
        Map<String, String> mapTop = new HashMap<>();
        if(ObjectUtil.isNotEmpty(topExist)){
            mapTop = topExist.stream().collect(Collectors.toMap(MdmCategory::getCatCode, MdmCategory::getId));
        }
        //遍历组装
        List<MdmCategory> categoryList = new ArrayList<>();
        Map<String, String> finalMapTop = mapTop;
        topCatList.forEach(t -> {
            MdmCategory category = new MdmCategory();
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
        if(countMiddle==0){
            saveOrUpdateBatch(categoryList);
            return true;
        }
        List<CategoryImport> middleCatList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getMiddleCatCode())).collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(
                Comparator.comparing(CategoryImport::getMiddleCatCode
                ))), ArrayList::new));
        //查询已存在的中类
        List<MdmCategory> middleExist = categoryMapper.selectList(Wrappers.<MdmCategory>lambdaQuery()
                .in(MdmCategory::getCatCode, middleCatList.stream().map(CategoryImport::getMiddleCatCode).collect(Collectors.toList()))
                .eq(MdmCategory::getCatLevel, 2)
        );
        Map<String, String> middleMap = new HashMap<>();
        if(ObjectUtil.isNotEmpty(middleExist)){
            middleMap = middleExist.stream().collect(Collectors.toMap(MdmCategory::getCatCode, MdmCategory::getId));
        }
        //遍历组装
        Map<String, String> finalMiddleMap = middleMap;
        middleCatList.forEach(t -> {
            MdmCategory category = new MdmCategory();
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
        if(countSubclass==0){
            saveOrUpdateBatch(categoryList);
            return true;
        }
        List<CategoryImport> subclassCatList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getSubclassCatCode())).collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(
                Comparator.comparing(CategoryImport::getSubclassCatCode
                ))), ArrayList::new));
        //查询已存在的小类
        List<MdmCategory> subclassExist = categoryMapper.selectList(Wrappers.<MdmCategory>lambdaQuery()
                .in(MdmCategory::getCatCode, subclassCatList.stream().map(CategoryImport::getSubclassCatCode).collect(Collectors.toList()))
                .eq(MdmCategory::getCatLevel, 3)
        );
        Map<String, String> subclassMap = new HashMap<>();
        if(ObjectUtil.isNotEmpty(subclassExist)){
            subclassMap = subclassExist.stream().collect(Collectors.toMap(MdmCategory::getCatCode, MdmCategory::getId));
        }
        //遍历组装
        Map<String, String> finalSubclassMap = subclassMap;
        subclassCatList.forEach(t -> {
            MdmCategory category = new MdmCategory();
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
        if(countCat==0){
            saveOrUpdateBatch(categoryList);
            return true;
        }
        List<CategoryImport> catList = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getCatCode())).collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(
                Comparator.comparing(CategoryImport::getCatCode
                ))), ArrayList::new));
        //查询已存在的品类
        List<MdmCategory> catExist = categoryMapper.selectList(Wrappers.<MdmCategory>lambdaQuery()
                .in(MdmCategory::getCatCode, catList.stream().map(CategoryImport::getCatCode).collect(Collectors.toList()))
                .eq(MdmCategory::getCatLevel, 4)
        );
        Map<String, String> catMap = new HashMap<>();
        if(ObjectUtil.isNotEmpty(catExist)){
            catMap = catExist.stream().collect(Collectors.toMap(MdmCategory::getCatCode, MdmCategory::getId));
        }
        //遍历组装
        Map<String, String> finalCatMap = catMap;
        catList.forEach(t -> {
            MdmCategory category = new MdmCategory();
            category.setId(finalCatMap.get(t.getCatCode()));
            category.setCatCode(t.getCatCode());
            category.setParentCode(t.getSubclassCatCode());
            category.setCatName(t.getCatName());
            category.setCatLevel(4);
            category.setState("1");
            category.setUnit(t.getUnit());
            category.setUnitCode(t.getUnitCode());
            category.setCategoryAttributeRules(t.getCategoryAttributeRules());
            category.setStandardPackage(t.getStandardPackage());
            category.setMaterialClassification(t.getMaterialClassification());
            category.setMaterialClassificationCode(t.getMaterialClassificationCode());
            categoryList.add(category);
        });

        saveOrUpdateBatch(categoryList);
        //处理特性
        //删除所有此次更新的特性
        if(ObjectUtil.isNotEmpty(catExist)){
            attributiveMapper.delete(Wrappers.<MdmAttributive>lambdaQuery().in(MdmAttributive::getCatCode, catExist.stream().map(MdmCategory::getCatCode).collect(Collectors.toList())));
        }
        //组装特性列表
        dealAttrList(list);
        return true;
    }

    @Override
    public String getCompleteDescription(String catCode) {
        List<MdmCategory> allCategoryList = baseMapper.selectList(new QueryWrapper<>());
        Map<String, MdmCategory> codeCategryMap = allCategoryList.stream().collect(Collectors.toMap(MdmCategory::getCatCode, i -> i));
        //通过递归从底层开始拼接描述
        return buildCompleteDescription( catCode, 4, codeCategryMap);
    }

    @Override
    public Map<String, String> getManyCompleteDescription(Set<String> catCodes) {
        List<MdmCategory> allCategoryList = baseMapper.selectList(new QueryWrapper<>());
        Map<String, MdmCategory> codeCategryMap = allCategoryList.stream().collect(Collectors.toMap(MdmCategory::getCatCode, i -> i));
        //通过递归从底层开始拼接描述
        Map<String, String> result = new HashMap<>();
        for (String catCode : catCodes) {
            String fullPath = buildCompleteDescription(catCode, 4, codeCategryMap);
            result.put(catCode, fullPath);
        }
        return result;
    }

    @Override
    public List<MdmCategoryTreeVO> getLazyCategoryTree(String parentCode) {
        //如果catCode为空，那么返回第一层级的节点，否则返回以该节点为父节点的所有分类
        if (StringUtils.isBlank(parentCode)) {
            parentCode = CategoryConstant.TOP_LEVEL_KEY;
        }
        return categoryMapper.selectChildren(parentCode);
    }

    @Override
    public MdmCategoryVO getDetailByCode(String catCode) {
        MdmCategory category = categoryMapper.selectOne(Wrappers.<MdmCategory>lambdaQuery()
                .eq(MdmCategory::getCatCode, catCode)
                .eq(MdmCategory::getState, "1"));
        if(ObjectUtil.isNull(category)){
            throw new ValidateCodeException("当前分类已被删除");
        }
        MdmCategoryVO categoryVo = new MdmCategoryVO();
        BeanUtil.copyProperties(category, categoryVo);
        return categoryVo;
    }

    private String buildCompleteDescription(String catCode, int catlevel, Map<String, MdmCategory> codeCategryMap) {
        MdmCategory category = codeCategryMap.get(catCode);
        if (ObjectUtil.isEmpty(category)) {
            return "";
        }
        if (catlevel == 1) {
            return category.getCatCode() + category.getCatName();
        }
        return buildCompleteDescription(category.getParentCode(), catlevel - 1, codeCategryMap) + "-" + category.getCatCode() + category.getCatName();
    }

    @Override
    public List<MdmCategoryChildDTO> getCatLevelRelationOnAssociated() {
        List<MdmCategoryChildDTO> result = new ArrayList<>();
        // code:MdmCategoryChildDTO 节点map
        Map<String, MdmCategoryChildDTO> nodeMap = new HashMap<>();
        List<MdmCategory> mdmCategories = baseMapper.selectList(Wrappers.<MdmCategory>lambdaQuery()
                .eq(MdmCategory::getState, "1")
                .select(MdmCategory::getCatCode, MdmCategory::getCatName, MdmCategory::getParentCode, MdmCategory::getCatLevel, MdmCategory::getIcon));
        // 初始化节点map
        for (MdmCategory category : mdmCategories) {
            MdmCategoryChildDTO dto = new MdmCategoryChildDTO();
            dto.setCatName(category.getCatName());
            dto.setCatCode(category.getCatCode());
            dto.setIcon(category.getIcon());
            dto.setChild(new ArrayList<>());
            nodeMap.put(category.getCatCode(), dto);
        }
        // 遍历节点，构建树
        for (MdmCategory category : mdmCategories) {
            MdmCategoryChildDTO currentNode = nodeMap.get(category.getCatCode());
            String parentCode = category.getParentCode();
            if (null == parentCode || parentCode.isEmpty() || "0".equals(parentCode)) {
                // 顶层根节点
                result.add(currentNode);
            } else {
                if (nodeMap.containsKey(parentCode)) {
                    // 将当前节点添加到父节点的子节点上
                    nodeMap.get(parentCode).getChild().add(currentNode);
                }
            }
        }
        return result;
    }

    @Override
    public List<StandardCategoryDTO> queryCurrentCatAllUnderlying(String catCode) {
        List<StandardCategoryDTO> result = new ArrayList<>();
        MdmCategory currCat = baseMapper.selectOne(Wrappers.<MdmCategory>lambdaQuery()
                .eq(MdmCategory::getCatCode, catCode)
                .eq(MdmCategory::getState, "1")
                .last("limit 1")
        );
        if (ObjectUtils.isEmpty(currCat)) {
            return result;
        }
        // 查询当前品类层级的所有下级品类

        return result;
    }

    private void dealAttrList(List<CategoryImport> list){
        //初始化特性列表
        List<MdmAttributive> attributives = new ArrayList<>();
        //依次组装
        list.forEach(l -> {
            if(CharSequenceUtil.isNotBlank(l.getAttrCode1())&&CharSequenceUtil.isNotBlank(l.getAttrName1())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(1);
                attr.setAttrCode(l.getAttrCode1());
                attr.setAttrName(l.getAttrName1());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode2())&&CharSequenceUtil.isNotBlank(l.getAttrName2())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(2);
                attr.setAttrCode(l.getAttrCode2());
                attr.setAttrName(l.getAttrName2());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode3())&&CharSequenceUtil.isNotBlank(l.getAttrName3())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(3);
                attr.setAttrCode(l.getAttrCode3());
                attr.setAttrName(l.getAttrName3());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode4())&&CharSequenceUtil.isNotBlank(l.getAttrName4())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(4);
                attr.setAttrCode(l.getAttrCode4());
                attr.setAttrName(l.getAttrName4());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode5())&&CharSequenceUtil.isNotBlank(l.getAttrName5())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(5);
                attr.setAttrCode(l.getAttrCode5());
                attr.setAttrName(l.getAttrName5());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode6())&&CharSequenceUtil.isNotBlank(l.getAttrName6())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(6);
                attr.setAttrCode(l.getAttrCode6());
                attr.setAttrName(l.getAttrName6());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode7())&&CharSequenceUtil.isNotBlank(l.getAttrName7())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(7);
                attr.setAttrCode(l.getAttrCode7());
                attr.setAttrName(l.getAttrName7());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode8())&&CharSequenceUtil.isNotBlank(l.getAttrName8())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(8);
                attr.setAttrCode(l.getAttrCode8());
                attr.setAttrName(l.getAttrName8());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode9())&&CharSequenceUtil.isNotBlank(l.getAttrName9())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(9);
                attr.setAttrCode(l.getAttrCode9());
                attr.setAttrName(l.getAttrName9());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode10())&&CharSequenceUtil.isNotBlank(l.getAttrName10())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(10);
                attr.setAttrCode(l.getAttrCode10());
                attr.setAttrName(l.getAttrName10());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }

            if(CharSequenceUtil.isNotBlank(l.getAttrCode11())&&CharSequenceUtil.isNotBlank(l.getAttrName11())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(11);
                attr.setAttrCode(l.getAttrCode11());
                attr.setAttrName(l.getAttrName11());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode12())&&CharSequenceUtil.isNotBlank(l.getAttrName12())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(12);
                attr.setAttrCode(l.getAttrCode12());
                attr.setAttrName(l.getAttrName12());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode13())&&CharSequenceUtil.isNotBlank(l.getAttrName13())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(13);
                attr.setAttrCode(l.getAttrCode13());
                attr.setAttrName(l.getAttrName13());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode14())&&CharSequenceUtil.isNotBlank(l.getAttrName14())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(14);
                attr.setAttrCode(l.getAttrCode14());
                attr.setAttrName(l.getAttrName14());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode15())&&CharSequenceUtil.isNotBlank(l.getAttrName15())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(15);
                attr.setAttrCode(l.getAttrCode15());
                attr.setAttrName(l.getAttrName15());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode16())&&CharSequenceUtil.isNotBlank(l.getAttrName16())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(16);
                attr.setAttrCode(l.getAttrCode16());
                attr.setAttrName(l.getAttrName16());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode17())&&CharSequenceUtil.isNotBlank(l.getAttrName17())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(17);
                attr.setAttrCode(l.getAttrCode17());
                attr.setAttrName(l.getAttrName17());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode18())&&CharSequenceUtil.isNotBlank(l.getAttrName18())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(18);
                attr.setAttrCode(l.getAttrCode18());
                attr.setAttrName(l.getAttrName18());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode19())&&CharSequenceUtil.isNotBlank(l.getAttrName19())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(19);
                attr.setAttrCode(l.getAttrCode19());
                attr.setAttrName(l.getAttrName19());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
            if(CharSequenceUtil.isNotBlank(l.getAttrCode20())&&CharSequenceUtil.isNotBlank(l.getAttrName20())){
                MdmAttributive attr = new MdmAttributive();
                attr.setCatCode(l.getCatCode());
                attr.setAttrLevel(20);
                attr.setAttrCode(l.getAttrCode20());
                attr.setAttrName(l.getAttrName20());
                attr.setDelFlag(0);
                attr.setRevision(0);
                attributives.add(attr);
            }
        });
        if(ObjectUtil.isNotEmpty(attributives)){
            attributiveMapper.insertBatchSomeColumn(attributives);
        }
    }
}
