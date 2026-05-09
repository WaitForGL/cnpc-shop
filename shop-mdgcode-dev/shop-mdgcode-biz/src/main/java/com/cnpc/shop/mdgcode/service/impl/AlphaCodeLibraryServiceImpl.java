package com.cnpc.shop.mdgcode.service.impl;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.dto.alphacode.AlphaCodeLibraryAddDTO;
import com.cnpc.shop.mdgcode.entity.AlphaCodeLibrary;
import com.cnpc.shop.mdgcode.entity.Attributive;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.mapper.AlphaCodeLibraryMapper;
import com.cnpc.shop.mdgcode.mapper.AttributiveMapper;
import com.cnpc.shop.mdgcode.mapper.AttributiveValueMapper;
import com.cnpc.shop.mdgcode.mapper.CategoryMapper;
import com.cnpc.shop.mdgcode.query.alphacode.AlphaCodeLibraryExportQuery;
import com.cnpc.shop.mdgcode.query.alphacode.AlphaCodeLibraryQuery;
import com.cnpc.shop.mdgcode.service.AlphaCodeLibraryService;
import com.cnpc.shop.mdgcode.vo.AttributiveValueMember;
import com.cnpc.shop.mdgcode.vo.alphacode.AlphaCodeAttrValueVO;
import com.cnpc.shop.mdgcode.vo.alphacode.AlphaCodeLibraryExportVO;
import com.cnpc.shop.mdgcode.vo.alphacode.ImportAlphaCodeLibraryAdd;
import com.cnpc.shop.mdgcode.vo.alphacode.ImportAlphaCodeLibraryResult;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.standardcommodity.util.MyStringUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * A码库
 *
 * @author yangmingquan
 * @date 2025-06-23 11:17:15
 */
@Slf4j
@Service
@AllArgsConstructor
public class AlphaCodeLibraryServiceImpl extends ServiceImpl<AlphaCodeLibraryMapper, AlphaCodeLibrary> implements AlphaCodeLibraryService {

    private final CategoryMapper categoryMapper;
    private final AttributiveValueMapper attributiveValueMapper;
    private final AttributiveMapper attributiveMapper;

    @Override
    public Page<AlphaCodeLibrary> getAlphaCodePage(Page<AlphaCodeLibrary> page, AlphaCodeLibraryQuery query) {
        if (StringUtils.isNotBlank(query.getMdgParentCode())) {
            //查询指定mdg节点的第四级孙子节点
            List<MdgCategoryTreeVO> mdgCodeList = categoryMapper.selectAllChildren(query.getMdgParentCode());
            query.setAlphaMaterialGroups(mdgCodeList.stream().map(MdgCategoryTreeVO::getCatCode).collect(Collectors.toList()));
        }
        page = baseMapper.getAlphaCodePage(page, query);
        return page;
    }

    @Override
    public List<AlphaCodeLibraryExportVO> getAlphaCodeSimpleMdg(AlphaCodeLibraryExportQuery query) {
        //返回空集合
        if (StringUtils.isBlank(query.getMdgParentCode()) && ObjectUtil.isEmpty(query.getIds())) {
            return Collections.emptyList();
        }
        List<MdgCategoryTreeVO> mdgCodeList = new ArrayList<>();
        if (StringUtils.isNotBlank(query.getMdgParentCode())) {
            //查询指定mdg节点的第四级孙子节点
            mdgCodeList = categoryMapper.selectAllChildren(query.getMdgParentCode());
        }
        List<AlphaCodeLibrary> list = baseMapper.selectList(Wrappers.lambdaQuery(AlphaCodeLibrary.class)
                .in(!mdgCodeList.isEmpty(), AlphaCodeLibrary::getAlphaMaterialGroup, mdgCodeList.stream().map(MdgCategoryTreeVO::getCatCode).collect(Collectors.toList()))
                //查询指定id集合的数据
                .in(ObjectUtil.isNotEmpty(query.getIds()), AlphaCodeLibrary::getId, query.getIds())
        );

        List<AlphaCodeLibraryExportVO> result = new ArrayList<>();
        list.forEach(alphaCodeLibrary -> {
                    AlphaCodeLibraryExportVO export = new AlphaCodeLibraryExportVO();
                    BeanUtil.copyProperties(alphaCodeLibrary, export);
                    result.add(export);
                }
        );
        return result;
    }

    @Override
    public ImportAlphaCodeLibraryResult importAlphaCodeLibrary(MultipartFile upload, String fileName) throws Exception {
        //导入参数
        ImportParams importParams = new ImportParams();
        //设置必需校验
        importParams.setNeedVerify(true);
        //查询参数
        ExcelImportResult<ImportAlphaCodeLibraryAdd> result = ExcelImportUtil.importExcelMore(upload.getInputStream(), ImportAlphaCodeLibraryAdd.class, importParams);
        //导入结果
        ImportAlphaCodeLibraryResult importResult = new ImportAlphaCodeLibraryResult();
        //获取项目信息
        List<ImportAlphaCodeLibraryAdd> successlist = result.getList();
        //校验失败记录
        List<ImportAlphaCodeLibraryAdd> failList = result.getFailList();

        List<AlphaCodeLibrary> addList = new ArrayList<>();
        if (!successlist.isEmpty()) {
            //查询数据库中已有的数据
            Set<String> alphaCodes = successlist.stream().map(ImportAlphaCodeLibraryAdd::getAlphaCode).collect(Collectors.toSet());
            List<AlphaCodeLibrary> alphaCodeLibraryList = baseMapper.selectList(Wrappers.lambdaQuery(AlphaCodeLibrary.class).in(AlphaCodeLibrary::getAlphaCode, alphaCodes));
            Map<String, Long> map = alphaCodeLibraryList.stream().collect(Collectors.toMap(AlphaCodeLibrary::getAlphaCode, AlphaCodeLibrary::getId));
            //组装数据
            for (ImportAlphaCodeLibraryAdd importNeedsRequestAdd : successlist) {
                AlphaCodeLibrary add = new AlphaCodeLibrary();
                BeanUtil.copyProperties(importNeedsRequestAdd, add);
                //设置Id
                add.setId(map.get(importNeedsRequestAdd.getAlphaCode()));
                addList.add(add);
            }
            this.saveOrUpdateBatch(addList);
        }

        importResult.setSuccessSize(addList.size());
        importResult.setFailSize(failList.size());
        importResult.setErrorList(failList);
        return importResult;
    }

    @Override
    public Boolean add(AlphaCodeLibraryAddDTO dto) {
        AlphaCodeLibrary current = baseMapper.selectOne(Wrappers.<AlphaCodeLibrary>lambdaQuery()
                .eq(AlphaCodeLibrary::getAlphaCode, dto.getAlphaCode())
                .last("limit 1")
        );
        if (current != null) {
            throw new ValidateCodeException("A码已存在!");
        }

        String description = joinMdgAttr(dto.getAlphaMaterialGroup(),dto.getMdgAttributiveValueMemberList());
        AlphaCodeLibrary insert = new AlphaCodeLibrary();
        BeanUtil.copyProperties(dto, insert);
        insert.setId(null);
        insert.setDelFlag(0);
        insert.setRevision(0);
        insert.setAlphaDescription(description);
        baseMapper.insert(insert);
        return Boolean.TRUE;
    }

    @Override
    public AlphaCodeAttrValueVO getAlphaCodeAttrValue(String alphaCode) {
        if(CharSequenceUtil.isBlank(alphaCode)){
            return null;
        }
        //查询A码
        AlphaCodeLibrary alphaCodeLibrary = baseMapper.selectOne(Wrappers.<AlphaCodeLibrary>lambdaQuery()
                .eq(AlphaCodeLibrary::getAlphaCode, alphaCode)
                .last("limit 1")
        );
        if (ObjectUtil.isEmpty(alphaCodeLibrary)) {
            return null;
        }
        //查询分类信息
        Category category = categoryMapper.selectOne(Wrappers.<Category>lambdaQuery()
                .eq(Category::getCatCode, alphaCodeLibrary.getAlphaMaterialGroup())
                .last("limit 1")
        );
        if (ObjectUtil.isEmpty(category)) {
            return null;
        }
        AlphaCodeAttrValueVO alphaCodeAttrValueVo = new AlphaCodeAttrValueVO();
        alphaCodeAttrValueVo.setCategory(category);
        //匹配特性值信息
        String alphaDescription = alphaCodeLibrary.getAlphaDescription();
        //获取拆分的描述
        alphaDescription = MyStringUtils.characterEscapeReplace(alphaDescription);
        //Map<Integer, String> 级数-描述映射
        Map<Integer, String> ruleMap = buildAttributeRuleMap(category.getCategoryAttributeRules(), alphaDescription);
        if (CollUtil.isEmpty(ruleMap)) {
            return alphaCodeAttrValueVo;
        }
        //转换为 Map<String, String> 特征code-描述映射
        List<Attributive> attributiveList = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                .eq(Attributive::getCatCode, alphaCodeLibrary.getAlphaMaterialGroup())
        );
        if(CollUtil.isEmpty(attributiveList)){
            return null;
        }
        Map<Integer, String> levelMap = attributiveList.stream().collect(Collectors.toMap(Attributive::getAttrLevel, Attributive::getAttrCode));
        Map<String, String> attrNameMap = attributiveList.stream().collect(Collectors.toMap(Attributive::getAttrCode, Attributive::getAttrName));
        Map<String, String> codeMap = new HashMap<>(16);
        for (Map.Entry<Integer, String> entry : ruleMap.entrySet()) {
            if(entry.getKey()==0){
                continue;
            }
            codeMap.put(levelMap.get(entry.getKey()), entry.getValue());
        }
        //匹配特性值
        List<AttributiveValue> attributiveValues = attributiveValueMapper.selectList(Wrappers.<AttributiveValue>lambdaQuery()
                .in(AttributiveValue::getAttrCode, codeMap.keySet())
                .in(AttributiveValue::getAttrValueDescriptionZh, codeMap.values())
        );
        if(CollUtil.isEmpty(attributiveValues)){
            return null;
        }
        //遍历筛选，若有一项不匹配则失败
        Map<String, Integer> levelCodeMap = swapKeysAndValues(levelMap);
        List<AttributiveValueMember> members = new ArrayList<>();
        for (Map.Entry<String, String> codeEntry : codeMap.entrySet()) {
            Optional<AttributiveValue> op = attributiveValues.stream().filter(a -> codeEntry.getKey().equals(a.getAttrCode())
                    &&codeEntry.getValue().equals(a.getAttrValueDescriptionZh())).findFirst();
            if (!op.isPresent()) {
                return null;
            }
            AttributiveValue attributiveValue = op.get();
            AttributiveValueMember valueMember = new AttributiveValueMember();
            BeanUtil.copyProperties(attributiveValue, valueMember);
            valueMember.setAttrLevel(levelCodeMap.get(codeEntry.getKey()));
            valueMember.setAttrName(attrNameMap.get(valueMember.getAttrCode()));
            members.add(valueMember);
        }
        alphaCodeAttrValueVo.setAttributiveValueMembers(members);
        return alphaCodeAttrValueVo;
    }

    public static <K, V> Map<V, K> swapKeysAndValues(Map<K, V> originalMap) {
        return originalMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
    }

    /**
     * 构建特征级数与描述的对应Map
     * @param categoryAttributeRules 特征级数拼接字符串（多分隔符）
     * @param categoryAttributeRuleNames 对应描述拼接字符串（空格分隔）
     * @return Map<Integer, String> 级数-描述映射
     */
    public static Map<Integer, String> buildAttributeRuleMap(String categoryAttributeRules, String categoryAttributeRuleNames) {
        Map<Integer, String> resultMap = new HashMap<>(16);
        // 1. 定义特征级数的分隔符正则：匹配 空格、-、*、&、~、/ 中的任意一种
        String ruleSeparatorRegex = "[\\s\\-*&~/]";
        Pattern rulePattern = Pattern.compile(ruleSeparatorRegex);
        // 分割特征级数，得到字符串数组
        String[] ruleArray = rulePattern.split(categoryAttributeRules);
        // 2. 定义描述的分隔符正则：匹配 空格、-、*、&、~、/ 中的任意一种
        String nameSeparatorRegex = "[\\s\\-*&~/]";
        Pattern namePattern = Pattern.compile(nameSeparatorRegex);
        // 分割描述，得到字符串数组
        String[] nameArray = namePattern.split(categoryAttributeRuleNames);
        // 3. 校验数组长度一致性，避免索引越界
        if (ruleArray.length != nameArray.length) {
            log.info("特征级数与描述的数量不匹配！级数数量：{}，描述数量：{}", ruleArray.length, nameArray.length);
            return new HashMap<>(16);
        }
        // 4. 遍历数组，构建Map
        for (int i = 0; i < ruleArray.length; i++) {
            try {
                // 将级数字符串转为Integer
                Integer ruleKey = Integer.parseInt(ruleArray[i].trim());
                // 描述去除前后空白（避免原始字符串首尾有空格）
                String nameValue = nameArray[i].trim();
                resultMap.put(ruleKey, nameValue);
            } catch (NumberFormatException e) {
                log.info("第{}个特征级数不是有效数字：{}", i + 1, ruleArray[i], e);
                return new HashMap<>(16);
            }
        }
        return resultMap;
    }


    public String joinMdgAttr(String mdgCode, List<AttributiveValueMember> mdgAttributiveValueMemberList) {
        //规则字符串
        Category category = categoryMapper.selectOne(Wrappers.lambdaQuery(Category.class)
                .eq(Category::getCatCode, mdgCode)
                .eq(Category::getCatLevel, 4)
                .last("limit 1")
        );
        if (category == null) {
            throw new ValidateCodeException("mdg编码不是四级编码！");
        }

        List<Attributive> list = attributiveMapper.selectList(Wrappers.<Attributive>lambdaQuery()
                .eq(Attributive::getCatCode, mdgCode)
        );
        List <AttributiveValueMember> errorList = mdgAttributiveValueMemberList.stream().filter(member -> {
            return StringUtils.isBlank(member.getAttrValue()) || StringUtils.isBlank(member.getAttrCode());
        }).collect(Collectors.toList());
        if (list.size() != mdgAttributiveValueMemberList.size() || !errorList.isEmpty()) {
            throw new ValidateCodeException("mdg特性值未选择完整！");
        }
        String attrRule =  MyStringUtils.characterEscapeReplace(category.getCategoryAttributeRules());
        //替换特殊字符0
        attrRule = attrRule.replace(" ", ", ,");
        attrRule = attrRule.replace("-", ",-,");
        attrRule = attrRule.replace("*", ",*,");
        attrRule = attrRule.replace("&", ",&,");
        attrRule = attrRule.replace("~", ",~,");
        attrRule = attrRule.replace("/", ",/,");
        //分割规则对象
        String[] ruleStrList = attrRule.split(StrUtil.COMMA);
        //前端mdg数据处理
        Map<String, AttributiveValueMember> attrGroupMap = mdgAttributiveValueMemberList.stream().collect(Collectors.toMap(
                s -> String.valueOf(s.getAttrLevel()), Function.identity()));
        //短描述初始化
        StringBuilder description = new StringBuilder();
        //遍历组装
        for (String s : ruleStrList) {
            if ("0".equals(s)) {
                description.append(category.getCatName());
                continue;
            }
            AttributiveValueMember ab = attrGroupMap.get(s);
            if (ObjectUtil.isNotNull(ab)) {
                description.append(ab.getAttrValueDescriptionZh());
            } else {
                description.append(s);
            }
        }
        return description.toString();
    }
}
