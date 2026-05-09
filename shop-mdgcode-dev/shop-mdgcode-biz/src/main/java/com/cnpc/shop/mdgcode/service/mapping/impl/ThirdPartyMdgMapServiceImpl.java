package com.cnpc.shop.mdgcode.service.mapping.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.dto.mapping.MdgThirdPartyMapDTO;
import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyMdgMap;
import com.cnpc.shop.mdgcode.enums.ThirdPartyCategoryEnum;
import com.cnpc.shop.mdgcode.mapper.CategoryMapper;
import com.cnpc.shop.mdgcode.mapper.MdmCategoryMapper;
import com.cnpc.shop.mdgcode.mapper.mapping.ThirdPartyCategoryMapper;
import com.cnpc.shop.mdgcode.mapper.mapping.ThirdPartyMdgMapMapper;
import com.cnpc.shop.mdgcode.query.mapping.MdgCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.ThirdPartyCategoryTreeQuery;
import com.cnpc.shop.mdgcode.service.mapping.ThirdPartyMdgMapService;
import com.cnpc.shop.mdgcode.util.TreeBuildUtil;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdgMapMdmCatVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.ThirdPartyCategoryTreeVO;
import com.cnpc.shop.standardcommodity.api.feign.RemoteNeedsRequestService;
import com.cnpc.shop.standardcommodity.dto.CategoryNeedsRequestDTO;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.query.CategoryNeedsRequestQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author yangmingquan
 * @date 2024-12-24 08:32:23
 */
@Service
@RequiredArgsConstructor
public class ThirdPartyMdgMapServiceImpl extends ServiceImpl<ThirdPartyMdgMapMapper, ThirdPartyMdgMap> implements ThirdPartyMdgMapService {

    private final ThirdPartyCategoryMapper thirdPartyCategoryMapper;

    private final RemoteNeedsRequestService remoteNeedsRequestService;

    private final MdmCategoryMapper mdmCategoryMapper;

    private final ThirdPartyMdgMapMapper thirdPartyMdgMapMapper;

    private final CategoryMapper categoryMapper;


    @Override
    public List<ThirdPartyCategoryTreeVO> getThirdPartyTree(ThirdPartyCategoryTreeQuery thirdPartyCategoryTreeQuery) {
        List<ThirdPartyCategoryTreeVO> allCategoryList = thirdPartyCategoryMapper.selectThirdPartyCategoryTree();
        List<ThirdPartyCategoryTreeVO> result = new ArrayList<>();
        //将数据按照来源分组
        Map<String, List<ThirdPartyCategoryTreeVO>> allCategoryTreeSourceMap = allCategoryList.stream()
                .collect(Collectors.groupingBy(ThirdPartyCategoryTreeVO::getSource));
        //如果查询条件中的第三方分类没有值，那么返回符合条件的树整棵树，否则只返回与第三方分类有对应关系的那些MDG分类
        if (StringUtils.isNotBlank(thirdPartyCategoryTreeQuery.getMdgCode())) {
            List<ThirdPartyCategoryTreeVO> leafThirdPartyCategoryTreeVOList = thirdPartyCategoryMapper.filterForTree(thirdPartyCategoryTreeQuery);
            if (ObjectUtil.isEmpty(leafThirdPartyCategoryTreeVOList)) {
                return result;
            }
            //将数据按照来源分组
            Map<String, List<ThirdPartyCategoryTreeVO>> sourceLeafmap = leafThirdPartyCategoryTreeVOList.stream()
                    .collect(Collectors.groupingBy(ThirdPartyCategoryTreeVO::getSource));
            //为所有的来源分别建树
            sourceLeafmap.keySet().forEach(source -> {
                //生成根节点
                ThirdPartyCategoryTreeVO root = new ThirdPartyCategoryTreeVO();
                root.setSource(source);
                root.setCatLevel(0);
                root.setCatNameAndCode(ThirdPartyCategoryEnum.fromCode(source).getDesc());
                //将该来源的全部数据以分类编码为键存入Map，方便后续快速查找
                List<ThirdPartyCategoryTreeVO> allCategoryTreeVOList = allCategoryTreeSourceMap.get(source);
                Map<String, ThirdPartyCategoryTreeVO> allCategoryTreeMap = allCategoryTreeVOList.stream().collect(Collectors.toMap(ThirdPartyCategoryTreeVO::getThirdPartyCatId, i -> i));
                //通过递归方式建树
                TreeBuildUtil.recursionBuildThirdPartyTree(root, sourceLeafmap.get(source), allCategoryTreeMap);
                result.add(root);
            });
        } else {
            //对于每个来源，从顶到底的生成树结构
            allCategoryTreeSourceMap.keySet().forEach(source -> {
                ThirdPartyCategoryTreeVO root = new ThirdPartyCategoryTreeVO();
                root.setSource(source);
                root.setCatLevel(0);
                root.setCatNameAndCode(ThirdPartyCategoryEnum.fromCode(source).getDesc());
                // 将所有节点以分类编码为键存入Map，方便后续快速查找
                List<ThirdPartyCategoryTreeVO> allCategoryTreeVOList = allCategoryTreeSourceMap.get(source);
                Map<String, ThirdPartyCategoryTreeVO> nodes = allCategoryTreeVOList.stream().collect(Collectors.toMap(ThirdPartyCategoryTreeVO::getThirdPartyCatId, i -> i));
                TreeBuildUtil.buildThirdPartyTreeFromTop(root, allCategoryTreeVOList, nodes);
                result.add(root);
            });
        }
        return result;
    }


    @Override
    public List<MdgCategoryTreeVO> getMdgCategoryTree(MdgCategoryTreeQuery query) {
        List<MdgCategoryTreeVO> categoryList = categoryMapper.selectMdgCategoryTree();
        if (ObjectUtil.isEmpty(categoryList)) {
            return Collections.emptyList();
        }

        // 筛选关联的分类
        List<String> mdgCodeList = new ArrayList<>();

        if (ObjectUtil.isNotEmpty(query.getThirdPartyCategory())) {
            List<ThirdPartyMdgMap> thirdPartyMdgMapList = thirdPartyMdgMapMapper.selectList(Wrappers.<ThirdPartyMdgMap>lambdaQuery()
                    .eq(ThirdPartyMdgMap::getThirdPartyCategory, query.getThirdPartyCategory())
                    .eq(ThirdPartyMdgMap::getSource, query.getSource()));
            if (ObjectUtil.isEmpty(thirdPartyMdgMapList)) {
                return Collections.emptyList();
            }
            mdgCodeList = thirdPartyMdgMapList.stream().map(ThirdPartyMdgMap::getMdgCode).collect(Collectors.toList());
        }

        categoryList = categoryList.stream().sorted(Comparator.comparing(MdgCategoryTreeVO::getCatLevel).reversed()).collect(Collectors.toList());
        Map<String, MdgCategoryTreeVO> categoryMap = categoryList.stream().collect(Collectors.toMap(MdgCategoryTreeVO::getCatCode, mdgCategoryTreeVO -> mdgCategoryTreeVO));

        // 最后只选取最顶级
        return generateTree(categoryList, mdgCodeList, categoryMap, query);
    }
    @Override
    public Boolean removeConnection(ThirdPartyMdgMap thirdPartyMdgMap) {
        if (ObjectUtil.isEmpty(thirdPartyMdgMap.getThirdPartyCategory()) || ObjectUtil.isEmpty(thirdPartyMdgMap.getMdgCode()) || ObjectUtil.isEmpty(thirdPartyMdgMap.getSource())) {
            throw new ValidateCodeException("请补全参数");
        }
        LambdaQueryWrapper<ThirdPartyMdgMap> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ThirdPartyMdgMap::getThirdPartyCategory, thirdPartyMdgMap.getThirdPartyCategory())
                .eq(ThirdPartyMdgMap::getSource, thirdPartyMdgMap.getSource())
                .eq(ThirdPartyMdgMap::getMdgCode, thirdPartyMdgMap.getMdgCode());
        ThirdPartyMdgMap thirdPartyMdgMap1 = thirdPartyMdgMapMapper.selectOne(queryWrapper);
        if (ObjectUtil.isNotEmpty(thirdPartyMdgMap1)) {
            //进行校验，如果已经有填报中的数据使用了这一关联，那么不能删除
            CategoryNeedsRequestQuery categoryNeedsRequestQuery = new CategoryNeedsRequestQuery();
            categoryNeedsRequestQuery.setThirdPartyCategory(thirdPartyMdgMap1.getThirdPartyCategory());
            categoryNeedsRequestQuery.setSource(thirdPartyMdgMap1.getSource());
            categoryNeedsRequestQuery.setMdgCatCode(thirdPartyMdgMap1.getMdgCode());
            R<List<CategoryNeedsRequestDTO>> categoryRemoteR = remoteNeedsRequestService.getNeedsRequestListByCategoryRemote(categoryNeedsRequestQuery, SecurityConstants.FROM_IN);
            if (ObjectUtil.isNotEmpty(categoryRemoteR)) {
                List<CategoryNeedsRequestDTO> categoryNeedsRequestDTOList = categoryRemoteR.getData();
                if (ObjectUtil.isNotEmpty(categoryNeedsRequestDTOList)) {
                    //如果有审核状态在-1.电商管理员已拒绝，0.未提交，1.已提交，11.电商管理员已提交，23.运营专员驳回的数据，那么不允许修改
                    List<String> checkList = new ArrayList<>();
                    checkList.add(NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode());
                    checkList.add(NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode());
                    checkList.add(NeedRequestAuditEnum.STATE_PENDING.getCode());
                    checkList.add(NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode());
                    checkList.add(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode());
                    long number = categoryNeedsRequestDTOList.stream().filter(i -> checkList.contains(i.getSubmitState())).count();
                    if (number > 0) {
                        throw new ValidateCodeException("该映射已经被使用，不能删除");
                    }
                }
            }
            thirdPartyMdgMapMapper.deleteById(thirdPartyMdgMap1.getId());
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveDetails(List<ThirdPartyMdgMap> newList, String mdgCode, String mdgName) {
        if (ObjectUtil.isEmpty(mdgCode) || ObjectUtil.isEmpty(mdgName)) {
            throw new ValidateCodeException("参数id不能为空！");
        }
        newList.forEach(thirdPartyMdgMap -> {
            thirdPartyMdgMap.setMdgCode(mdgCode);
            thirdPartyMdgMap.setMdgName(mdgName);
        });
        Set<String> newThirdPartyCategoryList = newList.stream().map(ThirdPartyMdgMap::getThirdPartyCategory).collect(Collectors.toSet());
        Set<String> oldThirdPartyCategoryList = new HashSet<>();

        List<ThirdPartyMdgMap> oldList = this.list(new LambdaQueryWrapper<ThirdPartyMdgMap>().eq(ThirdPartyMdgMap::getMdgCode, mdgCode));
        if (ObjectUtil.isNotEmpty(oldList)) {
            oldThirdPartyCategoryList = oldList.stream().map(ThirdPartyMdgMap::getThirdPartyCategory).collect(Collectors.toSet());
        }

        //将存在于新列表而不在旧列表的数据新增
        // 差集
        Set<String> insertCatIds = getDifferenceSet(newThirdPartyCategoryList, oldThirdPartyCategoryList);
        List<ThirdPartyMdgMap> insertList = new ArrayList<>();
        for (ThirdPartyMdgMap o : newList) {
            if (insertCatIds.contains(o.getThirdPartyCategory())) {
                o.setDelFlag(0);
                o.setRevision(0);
                o.setId(null);
                insertList.add(o);
            }
        }
        // 插入
        if (!org.springframework.util.CollectionUtils.isEmpty(insertList)) {
            thirdPartyMdgMapMapper.insertBatchSomeColumn(insertList);
        }

        //将存在于旧列表而不在新列表的数据删除
        Set<String> removeCatIds = getDifferenceSet(oldThirdPartyCategoryList, newThirdPartyCategoryList);
        for (ThirdPartyMdgMap o : oldList) {
            if (removeCatIds.contains(o.getThirdPartyCategory())) {
                //进行校验，如果已经有填报中的数据使用了这一关联，那么不能删除
                CategoryNeedsRequestQuery categoryNeedsRequestQuery = new CategoryNeedsRequestQuery();
                categoryNeedsRequestQuery.setThirdPartyCategory(o.getThirdPartyCategory());
                categoryNeedsRequestQuery.setSource(o.getSource());
                categoryNeedsRequestQuery.setMdgCatCode(o.getMdgCode());
                R<List<CategoryNeedsRequestDTO>> categoryRemoteR = remoteNeedsRequestService.getNeedsRequestListByCategoryRemote(categoryNeedsRequestQuery, SecurityConstants.FROM_IN);
                if (ObjectUtil.isNotEmpty(categoryRemoteR)) {
                    List<CategoryNeedsRequestDTO> categoryNeedsRequestDTOList = categoryRemoteR.getData();
                    if (ObjectUtil.isNotEmpty(categoryNeedsRequestDTOList)) {
                        //如果有审核状态在-1.电商管理员已拒绝，0.未提交，1.已提交，11.电商管理员已提交，23.运营专员驳回的数据，那么不允许修改
                        List<String> checkList = new ArrayList<>();
                        checkList.add(NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode());
                        checkList.add(NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode());
                        checkList.add(NeedRequestAuditEnum.STATE_PENDING.getCode());
                        checkList.add(NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode());
                        checkList.add(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode());
                        long number = categoryNeedsRequestDTOList.stream().filter(i -> checkList.contains(i.getSubmitState())).count();
                        if (number > 0) {
                            throw new ValidateCodeException(String.format("与%s的映射已经被使用，不能删除", o.getThirdPartyCategoryName()));
                        }
                    }
                }
                thirdPartyMdgMapMapper.deleteById(o.getId());
            }
        }
        return true;
    }

    @Override
    public List<MdmCategoryTreeVO> getMdmCategoryTree(MdmCategoryTreeQuery mdmCategoryTreeQuery) {
        List<MdmCategoryTreeVO> categoryList = mdmCategoryMapper.selectMdmCategoryTree();
        if (ObjectUtil.isEmpty(categoryList)) {
            return Collections.emptyList();
        }
        // 第一步：将所有节点以分类编码为键存入Map，方便后续快速查找
        Map<String, MdmCategoryTreeVO> nodes = categoryList.stream().collect(Collectors.toMap(MdmCategoryTreeVO::getCatCode, i -> i));

        List<MdmCategoryTreeVO> result = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(mdmCategoryTreeQuery.getThirdPartyCategory()) || ObjectUtil.isNotEmpty(mdmCategoryTreeQuery.getMdgCode())) {
            //如果查询条件中的第三方分类和MDG分类没有值，那么返回符合条件的树整棵树，否则只返回与第三方分类和MDG分类有对应关系的那些MDG分类
            List<MdmCategoryTreeVO> leafMdmCategoryTreeVOList = thirdPartyMdgMapMapper.filterForMdmTree(mdmCategoryTreeQuery);
            //该列表为要展示的叶子节点的列表，获取完整的信息填入
            leafMdmCategoryTreeVOList.forEach(vo -> {
                MdmCategoryTreeVO mdmCategoryTreeVO = nodes.get(vo.getCatCode());
                if (ObjectUtil.isNotEmpty(mdmCategoryTreeVO)) {
                    BeanUtil.copyProperties(mdmCategoryTreeVO, vo);
                }
            });
            TreeBuildUtil.recursionBuildMdmTree(result, leafMdmCategoryTreeVOList, nodes);
        } else {
            result = TreeBuildUtil.buildMdmTreeFromTop(categoryList, nodes);
        }
        return result;
    }

    @Override
    public MdgMapMdmCatVO getDefaultOne(MdmCategoryTreeQuery mdmCategoryTreeQuery) {
        //如果商品来源、第三方分类  有空值 则返回报错。
        if (StringUtils.isBlank(mdmCategoryTreeQuery.getThirdPartyCategory()) || StringUtils.isBlank(mdmCategoryTreeQuery.getSource())) {
            return null;
        }
        List<MdgMapMdmCatVO> voList = thirdPartyMdgMapMapper.getMdgMapMdm(mdmCategoryTreeQuery);
        if (ObjectUtil.isEmpty(voList)) {
            return null;
        }
        return voList.stream().filter(vo -> StringUtils.isNotBlank(vo.getMdmCatCode())).findFirst().orElse(voList.get(0));
    }

    @Override
    public List<ThirdPartyCategoryTreeVO> getThirdPartyCategoryList(ThirdPartyCategoryTreeQuery thirdPartyCategoryTreeQuery) {
        return thirdPartyCategoryMapper.filterForTree(thirdPartyCategoryTreeQuery);
    }

    @Override
    public List<ThirdPartyCategoryTreeVO> getThirdPartyUnMapList(MdmCategoryTreeQuery mdmCategoryTreeQuery) {
        List<ThirdPartyCategoryTreeVO> result = new ArrayList<>();
        List<ThirdPartyCategoryTreeVO> allCategoryList = thirdPartyCategoryMapper.selectThirdPartyCategoryTree();
        //将数据按照来源分组
        Map<String, List<ThirdPartyCategoryTreeVO>> allCategoryTreeSourceMap = allCategoryList.stream()
                .collect(Collectors.groupingBy(ThirdPartyCategoryTreeVO::getSource));
        List<ThirdPartyCategoryTreeVO> leafThirdPartyCategoryTreeVOList = thirdPartyMdgMapMapper.getNoMdgMapThird(mdmCategoryTreeQuery);
        if (ObjectUtil.isEmpty(leafThirdPartyCategoryTreeVOList)) {
            return result;
        }
        //将数据按照来源分组
        Map<String, List<ThirdPartyCategoryTreeVO>> sourceLeafmap = leafThirdPartyCategoryTreeVOList.stream()
                .collect(Collectors.groupingBy(ThirdPartyCategoryTreeVO::getSource));
        //为所有的来源分别建树
        sourceLeafmap.keySet().forEach(source -> {
            //生成根节点
            ThirdPartyCategoryTreeVO root = new ThirdPartyCategoryTreeVO();
            root.setSource(source);
            root.setCatLevel(0);
            root.setCatNameAndCode(ThirdPartyCategoryEnum.fromCode(source).getDesc());
            //将该来源的全部数据以分类编码为键存入Map，方便后续快速查找
            List<ThirdPartyCategoryTreeVO> allCategoryTreeVOList = allCategoryTreeSourceMap.get(source);
            Map<String, ThirdPartyCategoryTreeVO> allCategoryTreeMap = allCategoryTreeVOList.stream().collect(Collectors.toMap(ThirdPartyCategoryTreeVO::getThirdPartyCatId, i -> i));
            //通过递归方式建树
            TreeBuildUtil.recursionBuildThirdPartyTree(root, sourceLeafmap.get(source), allCategoryTreeMap);
            result.add(root);
        });
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveThirdPartyMdgMap(MdgThirdPartyMapDTO mdgThirdPartyMapDTO) {
        if (ObjectUtil.isEmpty(mdgThirdPartyMapDTO.getThirdPartyCategory()) || ObjectUtil.isEmpty(mdgThirdPartyMapDTO.getThirdPartyCategoryName())
         || ObjectUtil.isEmpty(mdgThirdPartyMapDTO.getThirdPartyCatId()) || ObjectUtil.isEmpty(mdgThirdPartyMapDTO.getThirdPartyCatName())
        || ObjectUtil.isEmpty(mdgThirdPartyMapDTO.getSource())) {
            throw new ValidateCodeException("参数不能为空！");
        }
        List<ThirdPartyMdgMap> newList = mdgThirdPartyMapDTO.getThirdPartyMdgMapDetailList();
        newList.forEach(thirdPartyMdgMap -> {
            thirdPartyMdgMap.setThirdPartyCategory(mdgThirdPartyMapDTO.getThirdPartyCategory());
            thirdPartyMdgMap.setThirdPartyCategoryName(mdgThirdPartyMapDTO.getThirdPartyCategoryName());
            thirdPartyMdgMap.setThirdPartyCatId(mdgThirdPartyMapDTO.getThirdPartyCatId());
            thirdPartyMdgMap.setThirdPartyCatName(mdgThirdPartyMapDTO.getThirdPartyCatName());
            thirdPartyMdgMap.setSource(mdgThirdPartyMapDTO.getSource());
        });
        Set<String> newThirdPartyCategoryList = newList.stream().map(ThirdPartyMdgMap::getThirdPartyCategory).collect(Collectors.toSet());
        Set<String> oldThirdPartyCategoryList = new HashSet<>();

        List<ThirdPartyMdgMap> oldList = this.list(new LambdaQueryWrapper<ThirdPartyMdgMap>().eq(ThirdPartyMdgMap::getThirdPartyCategory, mdgThirdPartyMapDTO.getThirdPartyCategory()));
        if (ObjectUtil.isNotEmpty(oldList)) {
            oldThirdPartyCategoryList = oldList.stream().map(ThirdPartyMdgMap::getThirdPartyCategory).collect(Collectors.toSet());
        }

        //将存在于新列表而不在旧列表的数据新增
        // 差集
        Set<String> insertCatIds = getDifferenceSet(newThirdPartyCategoryList, oldThirdPartyCategoryList);
        List<ThirdPartyMdgMap> insertList = new ArrayList<>();
        for (ThirdPartyMdgMap o : newList) {
            if (insertCatIds.contains(o.getThirdPartyCategory())) {
                o.setDelFlag(0);
                o.setRevision(0);
                o.setId(null);
                insertList.add(o);
            }
        }
        // 插入
        if (!org.springframework.util.CollectionUtils.isEmpty(insertList)) {
            thirdPartyMdgMapMapper.insertBatchSomeColumn(insertList);
        }

        //将存在于旧列表而不在新列表的数据新增
        Set<String> removeCatIds = getDifferenceSet(oldThirdPartyCategoryList, newThirdPartyCategoryList);
        for (ThirdPartyMdgMap o : oldList) {
            if (removeCatIds.contains(o.getThirdPartyCategory())) {
                //进行校验，如果已经有填报中的数据使用了这一关联，那么不能删除
                CategoryNeedsRequestQuery categoryNeedsRequestQuery = new CategoryNeedsRequestQuery();
                categoryNeedsRequestQuery.setThirdPartyCategory(o.getThirdPartyCategory());
                categoryNeedsRequestQuery.setSource(o.getSource());
                categoryNeedsRequestQuery.setMdgCatCode(o.getMdgCode());
                R<List<CategoryNeedsRequestDTO>> categoryRemoteR = remoteNeedsRequestService.getNeedsRequestListByCategoryRemote(categoryNeedsRequestQuery, SecurityConstants.FROM_IN);
                if (ObjectUtil.isNotEmpty(categoryRemoteR)) {
                    List<CategoryNeedsRequestDTO> categoryNeedsRequestDTOList = categoryRemoteR.getData();
                    if (ObjectUtil.isNotEmpty(categoryNeedsRequestDTOList)) {
                        //如果有审核状态在-1.电商管理员已拒绝，0.未提交，1.已提交，11.电商管理员已提交，23.运营专员驳回的数据，那么不允许修改
                        List<String> checkList = new ArrayList<>();
                        checkList.add(NeedRequestAuditEnum.ENTERPRISE_STATE_REJECT.getCode());
                        checkList.add(NeedRequestAuditEnum.STATE_UNCOMMITTED.getCode());
                        checkList.add(NeedRequestAuditEnum.STATE_PENDING.getCode());
                        checkList.add(NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode());
                        checkList.add(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode());
                        long number = categoryNeedsRequestDTOList.stream().filter(i -> checkList.contains(i.getSubmitState())).count();
                        if (number > 0) {
                            throw new ValidateCodeException(String.format("与%s的映射已经被使用，不能删除", o.getThirdPartyCategoryName()));
                        }
                    }
                }
                thirdPartyMdgMapMapper.deleteById(o.getId());
            }
        }
        return true;
    }

    @Override
    public Integer getUnMapNumber() {
        List<ThirdPartyCategoryTreeVO> leafThirdPartyCategoryTreeVOList = thirdPartyMdgMapMapper.getNoMdgMapThird(new MdmCategoryTreeQuery());
        return leafThirdPartyCategoryTreeVOList.size();
    }

    private List<MdgCategoryTreeVO> generateTree(List<MdgCategoryTreeVO> categoryList, List<String> mdgCodeList, Map<String, MdgCategoryTreeVO> categoryMap, MdgCategoryTreeQuery query) {
        List<MdgCategoryTreeVO> resultList = new ArrayList<>();
        for (MdgCategoryTreeVO mdgCategoryTreeVO : categoryList) {
            if (mdgCategoryTreeVO.getCatLevel() == 4) {
                boolean codeFlag = true;
                if (ObjectUtil.isNotEmpty(mdgCodeList)) {
                    codeFlag = mdgCodeList.contains(mdgCategoryTreeVO.getCatCode());
                }

                boolean ecommerceFlag = true;
                if (ObjectUtil.isNotEmpty(query.getEcommerceFlag())) {
                    ecommerceFlag = query.getEcommerceFlag().equals(mdgCategoryTreeVO.getEcommerceFlag());
                }

                // 最底层如果满足条件将自己填入父级
                if (codeFlag && ecommerceFlag) {
                    addToParentChildren(mdgCategoryTreeVO, categoryMap);
                }
            } else {
                // 其他层级如果没有子级那么跳过
                if (ObjectUtil.isNotEmpty(mdgCategoryTreeVO.getChildren())) {
                    if (mdgCategoryTreeVO.getCatLevel() == 1) {
                        resultList.add(mdgCategoryTreeVO);
                    } else {
                        addToParentChildren(mdgCategoryTreeVO, categoryMap);
                    }
                }
            }
        }
        return resultList;
    }

    private void addToParentChildren(MdgCategoryTreeVO mdgCategoryTreeVO, Map<String, MdgCategoryTreeVO> categoryMap) {
        MdgCategoryTreeVO parentNode = categoryMap.get(mdgCategoryTreeVO.getParentCode());
        if (ObjectUtil.isEmpty(parentNode.getChildren())) {
            parentNode.setChildren(new ArrayList<>());
            parentNode.getChildren().add(mdgCategoryTreeVO);
        } else {
            parentNode.getChildren().add(mdgCategoryTreeVO);
        }
    }

    Set<String> getDifferenceSet(Set<String> minuend, Set<String> subtrahend) {
        // 差集
        Set<String> result = new HashSet<>(minuend);
        if (!org.springframework.util.CollectionUtils.isEmpty(subtrahend)) {
            result.removeAll(subtrahend);
        }
        return result;
    }

}
