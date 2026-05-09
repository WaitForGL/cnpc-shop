package com.cnpc.shop.mdgcode.util;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.ThirdPartyCategoryTreeVO;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 构建树相关工具
 * @author gongzhenhuan
 * @date 2024/12/31 16:41
 */
public class TreeBuildUtil {
    private TreeBuildUtil(){
        throw new IllegalStateException("工具类不允许被实例化");
    }
    /**
     * 通过递归方式从底开始获得MDG树结构
     * @param result 最终结果储存的位置
     * @param leafMdgCategoryTreeVOList 叶子结点的列表
     * @param allMdgCategoryMap 所有的MDG分类
     */
    public static void recursionBuildMdgTree(List<MdgCategoryTreeVO> result, List<MdgCategoryTreeVO> leafMdgCategoryTreeVOList, Map<String, MdgCategoryTreeVO> allMdgCategoryMap) {
        //将叶子节点按照父节点的编码进行聚合，如果居合道的父节点为0，那么说明聚合完成，反之继续聚合
        //如果叶子列表是空的那么直接返回
        if(CollectionUtils.isEmpty(leafMdgCategoryTreeVOList)) {
            return;
        }
        Map<String, List<MdgCategoryTreeVO>> parentCodeMdgCategoryMap = leafMdgCategoryTreeVOList.stream().collect(Collectors.groupingBy(MdgCategoryTreeVO::getParentCode));
        //由于叶子节点肯定都在同一层，因此当父节点包含0时就说明聚合完成了
        if (!parentCodeMdgCategoryMap.containsKey(CategoryConstant.TOP_LEVEL_KEY)) {
            List<MdgCategoryTreeVO> upperLevelList = new ArrayList<>();
            //为父节点生成对象
            parentCodeMdgCategoryMap.forEach((parentCode, mdgCategoryTreeVOList) -> {
                MdgCategoryTreeVO upperLevel = new MdgCategoryTreeVO();
                BeanUtil.copyProperties(allMdgCategoryMap.get(parentCode), upperLevel);
                upperLevel.setChildren(mdgCategoryTreeVOList);
                upperLevelList.add(upperLevel);
            });
            //进行下一层聚合
            recursionBuildMdgTree(result, upperLevelList, allMdgCategoryMap);
        } else {
            result.addAll(parentCodeMdgCategoryMap.get(CategoryConstant.TOP_LEVEL_KEY));
        }
    }

    /**
     * 通过递归方式从底开始获得MDM树结构
     * @param result 最终结果储存的位置
     * @param leafMdmCategoryTreeVOList 叶子结点的列表
     * @param allMdmCategoryMap 所有的MDM分类
     */
    public static void recursionBuildMdmTree(List<MdmCategoryTreeVO> result, List<MdmCategoryTreeVO> leafMdmCategoryTreeVOList, Map<String, MdmCategoryTreeVO> allMdmCategoryMap) {
        //将叶子节点按照父节点的编码进行聚合，如果居合道的父节点为0，那么说明聚合完成，反之继续聚合
        //如果叶子列表是空的那么直接返回
        if(CollectionUtils.isEmpty(leafMdmCategoryTreeVOList)) {
            return;
        }
        Map<String, List<MdmCategoryTreeVO>> parentCodeMdmCategoryMap = leafMdmCategoryTreeVOList.stream().collect(Collectors.groupingBy(MdmCategoryTreeVO::getParentCode));
        //由于叶子节点肯定都在同一层，因此当父节点包含0时就说明聚合完成了
        if (!parentCodeMdmCategoryMap.containsKey(CategoryConstant.TOP_LEVEL_KEY)) {
            List<MdmCategoryTreeVO> upperLevelList = new ArrayList<>();
            //为父节点生成对象
            parentCodeMdmCategoryMap.forEach((parentCode, mdmCategoryTreeVOList) -> {
                MdmCategoryTreeVO upperLevel = new MdmCategoryTreeVO();
                BeanUtil.copyProperties(allMdmCategoryMap.get(parentCode), upperLevel);
                upperLevel.setChildren(mdmCategoryTreeVOList);
                upperLevelList.add(upperLevel);
            });
            //进行下一层聚合
            recursionBuildMdmTree(result, upperLevelList, allMdmCategoryMap);
        } else {
            result.addAll(parentCodeMdmCategoryMap.get(CategoryConstant.TOP_LEVEL_KEY));
        }
    }

    /**
     * 通过递归方式从底开始获得MDG树结构
     * @param targetVO 最终结果储存的位置
     * @param thirdPartyCategoryList 叶子结点的列表
     * @param idThirdPartyCategoryMap 所有的第三方分类
     */
    public static void recursionBuildThirdPartyTree(ThirdPartyCategoryTreeVO targetVO, List<ThirdPartyCategoryTreeVO> thirdPartyCategoryList, Map<String, ThirdPartyCategoryTreeVO> idThirdPartyCategoryMap) {
        //将边缘节点按照父节点编码聚合，如果聚合的父节点代码不为0，说明需要下一步的聚合，否则将对应的节点加到根节点上
        //如果叶子列表是空的那么直接返回
        if(CollectionUtils.isEmpty(thirdPartyCategoryList)) {
            return;
        }
        Map<String, List<ThirdPartyCategoryTreeVO>> parentIdThirdPartyCategoryMap = thirdPartyCategoryList.stream().collect(Collectors.groupingBy(ThirdPartyCategoryTreeVO::getParentCode));
        //由于关联到的是同一层级，因此只要父节点代码包含0就说明已经全部聚合完了，反之说明还需要聚合
        if (!parentIdThirdPartyCategoryMap.containsKey(CategoryConstant.TOP_LEVEL_KEY)) {
            List<ThirdPartyCategoryTreeVO> upperLevelList = new ArrayList<>();
            parentIdThirdPartyCategoryMap.forEach((parentId, children) -> {
                //为父节点生成对象
                ThirdPartyCategoryTreeVO upperLevelVO = new ThirdPartyCategoryTreeVO();
                BeanUtil.copyProperties(idThirdPartyCategoryMap.get(parentId), upperLevelVO);
                upperLevelVO.setChildren(children);
                upperLevelList.add(upperLevelVO);
            });
            //进行下一层的聚合
            recursionBuildThirdPartyTree(targetVO, upperLevelList, idThirdPartyCategoryMap);
        } else {
            //如果聚合完成，将列表聚合到根节点上，结束递归
            targetVO.setChildren(parentIdThirdPartyCategoryMap.get(CategoryConstant.TOP_LEVEL_KEY));
        }
    }

    /**
     * 从顶层开始生成MDG树
     */
    public static List<MdgCategoryTreeVO> buildMdgTreeFromTop(List<MdgCategoryTreeVO> categoryList, Map<String, MdgCategoryTreeVO> nodes) {
        List<MdgCategoryTreeVO> result = new ArrayList<>();
        for (MdgCategoryTreeVO root : categoryList) {
            if (CategoryConstant.TOP_LEVEL_KEY.equals(root.getParentCode())) {
                root.setChildren(new ArrayList<>());
                result.add(root);
            }
        }
        categoryList.stream()
                .filter(category ->!CategoryConstant.TOP_LEVEL_KEY.equals(category.getParentCode()))
                .forEach(category -> {
                    MdgCategoryTreeVO parentNode = nodes.get(category.getParentCode());
                    if (parentNode!= null) {
                        if (parentNode.getChildren() == null) {
                            // 如果父节点的子节点列表为null，初始化一个空列表
                            parentNode.setChildren(new ArrayList<>());
                        }
                        // 将当前节点添加到父节点的子节点列表中
                        parentNode.getChildren().add(category);
                    }
                });
        return result;
    }

    /**
     * 从顶层开始生成MDM树
     */
    public static List<MdmCategoryTreeVO> buildMdmTreeFromTop(List<MdmCategoryTreeVO> categoryList, Map<String, MdmCategoryTreeVO> nodes) {
        List<MdmCategoryTreeVO> result = new ArrayList<>();
        for (MdmCategoryTreeVO root : categoryList) {
            if (CategoryConstant.TOP_LEVEL_KEY.equals(root.getParentCode())) {
                root.setChildren(new ArrayList<>());
                result.add(root);
            }
        }
        categoryList.stream()
                .filter(category ->!CategoryConstant.TOP_LEVEL_KEY.equals(category.getParentCode()))
                .forEach(category -> {
                    MdmCategoryTreeVO parentNode = nodes.get(category.getParentCode());
                    if (parentNode!= null) {
                        if (parentNode.getChildren() == null) {
                            // 如果父节点的子节点列表为null，初始化一个空列表
                            parentNode.setChildren(new ArrayList<>());
                        }
                        // 将当前节点添加到父节点的子节点列表中
                        parentNode.getChildren().add(category);
                    }
                });
        return result;
    }

    /**
     * 从顶层开始生成第三方分类树
     */
    public static void buildThirdPartyTreeFromTop(ThirdPartyCategoryTreeVO root, List<ThirdPartyCategoryTreeVO> allCategoryTreeVOList, Map<String, ThirdPartyCategoryTreeVO> nodes) {
        List<ThirdPartyCategoryTreeVO> sourceResult = new ArrayList<>();
        for (ThirdPartyCategoryTreeVO r : allCategoryTreeVOList) {
            if (CategoryConstant.TOP_LEVEL_KEY.equals(r.getParentCode())) {
                r.setChildren(new ArrayList<>());
                sourceResult.add(r);
            }
        }
        allCategoryTreeVOList.stream()
                .filter(category -> !"0".equals(category.getParentCode()))
                .forEach(category -> {
                    ThirdPartyCategoryTreeVO parentNode = nodes.get(category.getParentCode());
                    if (parentNode != null) {
                        if (parentNode.getChildren() == null) {
                            // 如果父节点的子节点列表为null，初始化一个空列表
                            parentNode.setChildren(new ArrayList<>());
                        }
                        // 将当前节点添加到父节点的子节点列表中
                        parentNode.getChildren().add(category);
                    }
                });
        root.setChildren(sourceResult);
    }

    public static Set<String> getDifferenceSet(List<String> minuend, List<String> subtrahend) {
        Set<String> minuendSet = new HashSet<>(minuend);
        Set<String> subtrahendSet = new HashSet<>(subtrahend);
        // 差集
        Set<String> result = new HashSet<>(minuendSet);
        if (!org.springframework.util.CollectionUtils.isEmpty(subtrahendSet)) {
            result.removeAll(subtrahendSet);
        }
        return result;
    }
}
