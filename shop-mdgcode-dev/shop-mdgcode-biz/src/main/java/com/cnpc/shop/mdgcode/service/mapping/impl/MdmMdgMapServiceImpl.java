package com.cnpc.shop.mdgcode.service.mapping.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.mdgcode.dto.mapping.MdmMdgMapDTO;
import com.cnpc.shop.mdgcode.entity.mapping.MdmMdgMap;
import com.cnpc.shop.mdgcode.mapper.CategoryMapper;
import com.cnpc.shop.mdgcode.mapper.MdmCategoryMapper;
import com.cnpc.shop.mdgcode.mapper.mapping.MdmMdgMapMapper;
import com.cnpc.shop.mdgcode.query.mapping.MdgCategoryTreeQuery;
import com.cnpc.shop.mdgcode.query.mapping.MdmCategoryTreeQuery;
import com.cnpc.shop.mdgcode.service.mapping.MdmMdgMapService;
import com.cnpc.shop.mdgcode.util.TreeBuildUtil;
import com.cnpc.shop.mdgcode.vo.mapping.MdgCategoryTreeVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCategoryTreeVO;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.standardcommodity.api.feign.RemoteNeedsRequestService;
import com.cnpc.shop.standardcommodity.dto.CategoryNeedsRequestDTO;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.query.CategoryNeedsRequestQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 品类与8位码映射
 *
 * @author yangmingquan
 * @date 2024-11-14 09:56:41
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MdmMdgMapServiceImpl extends ServiceImpl<MdmMdgMapMapper, MdmMdgMap> implements MdmMdgMapService {

    private final MdmMdgMapMapper mdmMdgMapMapper;

    private final RemoteNeedsRequestService remoteNeedsRequestService;

    private final CategoryMapper categoryMapper;

    private final MdmCategoryMapper mdmCategoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveDetails(MdmMdgMapDTO mdmMdgMapDTO) {
        List<MdmMdgMap> newList = mdmMdgMapDTO.getMdmMdgMapDetailList();
        String mdmCode = mdmMdgMapDTO.getMdmCode();
        String mdmName = mdmMdgMapDTO.getMdmName();

        if (ObjectUtil.isEmpty(mdmCode) || ObjectUtil.isEmpty(mdmName)) {
            throw new ValidateCodeException("参数id不能为空！");
        }
        List<MdmMdgMap> oldList = this.list(new LambdaQueryWrapper<MdmMdgMap>()
                .eq(MdmMdgMap::getMdmCode, mdmCode));

        Set<String> oldMdgCodes = new HashSet<>();
        Set<String> newMdgCodes = new HashSet<>();
        if (ObjectUtil.isNotEmpty(oldList)) {
            oldMdgCodes = oldList.stream().map(MdmMdgMap::getMdgCode).collect(Collectors.toSet());
        }
        if (!org.springframework.util.CollectionUtils.isEmpty(newList)) {
            newList.forEach(o-> {
                o.setMdmCode(mdmCode);
                o.setMdmName(mdmName);
            });
            newMdgCodes = newList.stream().map(MdmMdgMap::getMdgCode).collect(Collectors.toSet());
        }
        // 原来不存在的新增
        if (!org.springframework.util.CollectionUtils.isEmpty(newList)) {
            // 差集
            Set<String> insertMdgCodes = getDifferenceSet(newMdgCodes, oldMdgCodes);
            List<MdmMdgMap> insertList = new ArrayList<>();
            for (MdmMdgMap mdmMdgMap : newList) {
                if (insertMdgCodes.contains(mdmMdgMap.getMdgCode())) {
                    mdmMdgMap.setDelFlag(0);
                    mdmMdgMap.setRevision(0);
                    mdmMdgMap.setId(null);
                    insertList.add(mdmMdgMap);
                }
            }
            // 插入
            if (!org.springframework.util.CollectionUtils.isEmpty(insertList)) {
                mdmMdgMapMapper.insertBatchSomeColumn(insertList);
            }
        }

        // 在旧列表不在新列表的数据删除
        if (!org.springframework.util.CollectionUtils.isEmpty(oldList)) {
            // 差集
            Set<String> removeMdgCodes = getDifferenceSet(oldMdgCodes, newMdgCodes);
            for (MdmMdgMap mdmMdgMap : oldList) {
                if (removeMdgCodes.contains(mdmMdgMap.getMdgCode())) {
                    // 删除
                    CategoryNeedsRequestQuery categoryNeedsRequestQuery = new CategoryNeedsRequestQuery();
                    categoryNeedsRequestQuery.setMdgCatCode(mdmMdgMap.getMdgCode());
                    categoryNeedsRequestQuery.setMdmCatCode(mdmMdgMap.getMdmCode());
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
                                throw new ValidateCodeException(String.format("与%s的映射已经被使用，不能删除", mdmMdgMap.getMdgName()));
                            }
                        }
                    }
                    mdmMdgMapMapper.deleteById(mdmMdgMap.getId());
                }
            }
        }

        return true;
    }
    @Override
    public List<MdgCategoryTreeVO> getMdgCategoryTreeForSearch(MdgCategoryTreeQuery query) {
        long startTime = System.currentTimeMillis();

        // 1. 全量加载有效节点（仅查一次，复用结果）
        List<MdgCategoryTreeVO> allValidNodes = categoryMapper.selectMdgCategoryTree(); // 原查询，仅含有效节点（del_flag=0, state=1）
        if (ObjectUtil.isEmpty(allValidNodes)) {
            log.info("无有效分类节点，耗时: {}ms", System.currentTimeMillis() - startTime);
            return Collections.emptyList();
        }

        // 2. 预构建核心映射（一次性构建，全局复用）
        // 2.1 编码→节点映射（快速查节点）
        Map<String, MdgCategoryTreeVO> codeToNodeMap = allValidNodes.stream()
                .collect(Collectors.toMap(MdgCategoryTreeVO::getCatCode, node -> node));
        // 2.2 父编码→子节点列表映射（快速查下级，替代多次filter）
        Map<String, List<MdgCategoryTreeVO>> parentToChildrenMap = allValidNodes.stream()
                .collect(Collectors.groupingBy(node -> {
                    String parentCode = node.getParentCode();
                    return ObjectUtil.isEmpty(parentCode) ? "ROOT" : parentCode; // 统一处理根节点
                }));

        // 3. 高效过滤搜索节点（并行流加速）
        List<MdgCategoryTreeVO> filteredNodes = filterBySearchKeyParallel(allValidNodes, query.getSearchKey());

        // 4. 补全上下级（迭代方式，避免递归）
        Set<MdgCategoryTreeVO> fullLevelNodes = new HashSet<>(filteredNodes.size() * 4); // 预设容量，减少扩容
        for (MdgCategoryTreeVO node : filteredNodes) {
            // 4.1 补全上级（迭代向上）
            addAncestorsIterative(node, codeToNodeMap, fullLevelNodes);
            // 4.2 补全下级（迭代向下，基于预构建的子节点映射）
            addDescendantsIterative(node, parentToChildrenMap, fullLevelNodes);
            // 4.3 加入当前节点
            fullLevelNodes.add(node);
        }

        // 5. 构建树形结果（基于预构建的子节点映射）
        List<MdgCategoryTreeVO> result = buildTree(fullLevelNodes, parentToChildrenMap,codeToNodeMap);

        log.info("查询完成，总耗时: {}ms，节点总数: {}，过滤后节点数: {}",
                System.currentTimeMillis() - startTime,
                allValidNodes.size(),
                fullLevelNodes.size());
        return result;
    }


    @Override
    public List<MdgCategoryTreeVO> getMdgCategoryTree(MdgCategoryTreeQuery mdgCategoryTreeQuery) {
        List<MdgCategoryTreeVO> categoryList = categoryMapper.selectMdgCategoryTree();
        if (ObjectUtil.isEmpty(categoryList)) {
            return Collections.emptyList();
        }
        // 第一步：将所有节点以分类编码为键存入Map，方便后续快速查找
        Map<String, MdgCategoryTreeVO> nodes = categoryList.stream().collect(Collectors.toMap(MdgCategoryTreeVO::getCatCode, i -> i));

        List<MdgCategoryTreeVO> result = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(mdgCategoryTreeQuery.getMdmCode())) {
            //如果查询条件中的第三方分类没有值，那么返回符合条件的树整棵树，否则只返回与第三方分类有对应关系的那些MDG分类
            List<MdgCategoryTreeVO> leafMdgCategoryTreeVOList = mdmMdgMapMapper.filterForMdgTree(mdgCategoryTreeQuery);
            //该列表为要展示的叶子节点的列表，获取完整的信息填入
            leafMdgCategoryTreeVOList.forEach(vo -> {
                MdgCategoryTreeVO mdgCategoryTreeVO = nodes.get(vo.getCatCode());
                if (ObjectUtil.isNotEmpty(mdgCategoryTreeVO)) {
                    BeanUtil.copyProperties(mdgCategoryTreeVO, vo);
                }
            });
            TreeBuildUtil.recursionBuildMdgTree(result, leafMdgCategoryTreeVOList, nodes);
        } else {
            result = TreeBuildUtil.buildMdgTreeFromTop(categoryList, nodes);
        }
        return result;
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
        if (ObjectUtil.isNotEmpty(mdmCategoryTreeQuery.getMdgCode())) {
            //如果查询条件中的第三方分类没有值，那么返回符合条件的树整棵树，否则只返回与第三方分类有对应关系的那些MDG分类
            List<MdmCategoryTreeVO> leafMdmCategoryTreeVOList = mdmMdgMapMapper.filterForMdmTree(mdmCategoryTreeQuery);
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

    /**
     * 并行流过滤搜索节点（利用多核加速）
     */
    private List<MdgCategoryTreeVO> filterBySearchKeyParallel(List<MdgCategoryTreeVO> allNodes, String searchKey) {
        if (ObjectUtil.isEmpty(searchKey)) {
            return allNodes; // 无搜索时返回全量
        }
        String lowerKey = searchKey.toLowerCase();
        // 并行流过滤（数据量大时效率提升明显）
        return allNodes.parallelStream()
                .filter(node -> {
                    // 提前判空，减少字符串操作
                    String catName = node.getCatName();
                    boolean matchName = catName != null && catName.toLowerCase().contains(lowerKey);
                    if (matchName) {
                        return true;
                    }

                    String catCode = node.getCatCode();
                    return catCode != null && catCode.toLowerCase().contains(lowerKey);
                })
                .collect(Collectors.toList());
    }

    /**
     * 迭代补全上级（替代递归，减少栈开销）
     */
    private void addAncestorsIterative(MdgCategoryTreeVO node, Map<String, MdgCategoryTreeVO> codeToNodeMap, Set<MdgCategoryTreeVO> result) {
        MdgCategoryTreeVO current = node;
        while (true) {
            String parentCode = current.getParentCode();
            if (ObjectUtil.isEmpty(parentCode)) {
                break;
            }

            MdgCategoryTreeVO parent = codeToNodeMap.get(parentCode);
            if (parent == null) {
                break; // 上级不存在（理论上不会出现）
            }

            result.add(parent);
            // 到1级则停止
            if (parent.getCatLevel() != null && parent.getCatLevel() == 1) {
                break;
            }
            current = parent;
        }
    }

    /**
     * 迭代补全下级（基于预构建的子节点映射，替代递归+filter）
     */
    private void addDescendantsIterative(MdgCategoryTreeVO node, Map<String, List<MdgCategoryTreeVO>> parentToChildrenMap, Set<MdgCategoryTreeVO> result) {
        // 用ArrayDeque（高效队列）实现层级遍历
        Queue<MdgCategoryTreeVO> queue = new ArrayDeque<>();
        queue.add(node);

        while (!queue.isEmpty()) {
            MdgCategoryTreeVO current = queue.poll();
            int currentLevel = current.getCatLevel() == null ? 1 : current.getCatLevel();
            if (currentLevel >= 4) {
                continue; // 4级无下级
            }

            // 从预构建映射中直接获取子节点（O(1)效率）
            List<MdgCategoryTreeVO> children = parentToChildrenMap.getOrDefault(current.getCatCode(), Collections.emptyList());
            for (MdgCategoryTreeVO child : children) {
                result.add(child);
                queue.add(child); // 继续遍历子节点的下级
            }
        }
    }

    /**
     * 基于预构建的子节点映射构建树形结构（避免重复计算）
     */
    private List<MdgCategoryTreeVO> buildTree(Set<MdgCategoryTreeVO> nodes,
                                              Map<String, List<MdgCategoryTreeVO>> parentToChildrenMap,
                                              Map<String, MdgCategoryTreeVO> codeToNodeMap) {
        List<MdgCategoryTreeVO> nodeList = new ArrayList<>(nodes);

        // 1. 为每个节点设置子节点，并按catCode升序排序（处理null值）
        nodeList.forEach(node -> {
            List<MdgCategoryTreeVO> allChildren = parentToChildrenMap.getOrDefault(node.getCatCode(), Collections.emptyList());
            List<MdgCategoryTreeVO> childrenInSet = allChildren.stream()
                    .filter(nodes::contains)
                    // 子节点按catCode排序，null值放最后
                    .sorted(Comparator.comparing(
                            MdgCategoryTreeVO::getCatCode,
                            Comparator.nullsLast(String::compareTo)
                    ))
                    .collect(Collectors.toList());
            node.setChildren(childrenInSet);
        });

        // 2. 找出根节点，并按catCode升序排序（处理null值）
        return nodeList.stream()
                .filter(node -> {
                    String parentCode = node.getParentCode();
                    return ObjectUtil.isEmpty(parentCode) || !nodes.contains(codeToNodeMap.get(parentCode));
                })
                // 根节点按catCode排序，null值放最后
                .sorted(Comparator.comparing(
                        MdgCategoryTreeVO::getCatCode,
                        Comparator.nullsLast(String::compareTo)
                ))
                .collect(Collectors.toList());
    }


    @Override
    public List<MdmCategoryTreeVO> getMdmCategoryTreeForSearch(MdmCategoryTreeQuery query) {
        long startTime = System.currentTimeMillis();

        // 1. 全量加载有效节点（复用原查询）
        List<MdmCategoryTreeVO> allValidNodes = mdmCategoryMapper.selectMdmCategoryTree();
        if (ObjectUtil.isEmpty(allValidNodes)) {
            log.info("Mdm分类树无有效节点，耗时: {}ms", System.currentTimeMillis() - startTime);
            return Collections.emptyList();
        }

        // 2. 预构建核心映射（一次性构建，提升查询效率）
        // 2.1 编码→节点映射（O(1)查找节点）
        Map<String, MdmCategoryTreeVO> codeToNodeMap = allValidNodes.stream()
                .collect(Collectors.toMap(MdmCategoryTreeVO::getCatCode, node -> node));
        // 2.2 父编码→子节点列表映射（快速查下级，替代多次filter）
        Map<String, List<MdmCategoryTreeVO>> parentToChildrenMap = allValidNodes.stream()
                .collect(Collectors.groupingBy(node -> {
                    String parentCode = node.getParentCode();
                    return ObjectUtil.isEmpty(parentCode) ? "ROOT" : parentCode; // 统一顶级节点父键
                }));

        // 3. 处理搜索条件（并行流过滤，加速匹配）
        List<MdmCategoryTreeVO> filteredNodes = filterBySearchKey(allValidNodes, query.getSearchKey());

        // 4. 补全搜索节点的上下级（迭代方式，避免递归开销）
        Set<MdmCategoryTreeVO> fullLevelNodes = new HashSet<>(filteredNodes.size() * 4); // 预设容量
        for (MdmCategoryTreeVO node : filteredNodes) {
            addAncestors(node, codeToNodeMap, fullLevelNodes); // 补全上级（1-当前级）
            addDescendants(node, parentToChildrenMap, fullLevelNodes); // 补全下级（当前级-4级）
            fullLevelNodes.add(node); // 包含当前节点
        }

        // 5. 构建最终树形结构（基于预构建映射，高效组装）
        List<MdmCategoryTreeVO> result = buildResultTree(fullLevelNodes, parentToChildrenMap, codeToNodeMap, query);

        log.info("Mdm分类树查询完成，总耗时: {}ms，节点总数: {}，处理后节点数: {}",
                System.currentTimeMillis() - startTime,
                allValidNodes.size(),
                fullLevelNodes.size());
        return result;
    }

    /**
     * 并行流过滤搜索节点（cat_name或cat_code模糊匹配）
     */
    private List<MdmCategoryTreeVO> filterBySearchKey(List<MdmCategoryTreeVO> allNodes, String searchKey) {
        if (ObjectUtil.isEmpty(searchKey)) {
            return allNodes; // 无搜索时返回全量
        }
        String lowerKey = searchKey.toLowerCase();
        // 并行流利用多核加速过滤
        return allNodes.parallelStream()
                .filter(node -> {
                    // 优先匹配名称，命中则直接返回
                    String catName = node.getCatName();
                    if (catName != null && catName.toLowerCase().contains(lowerKey)) {
                        return true;
                    }
                    // 名称未命中则匹配编码
                    String catCode = node.getCatCode();
                    return catCode != null && catCode.toLowerCase().contains(lowerKey);
                })
                .collect(Collectors.toList());
    }

    /**
     * 迭代补全上级节点（从当前节点向上直到1级）
     */
    private void addAncestors(MdmCategoryTreeVO node, Map<String, MdmCategoryTreeVO> codeToNodeMap, Set<MdmCategoryTreeVO> result) {
        MdmCategoryTreeVO current = node;
        while (true) {
            String parentCode = current.getParentCode();
            if (ObjectUtil.isEmpty(parentCode)) {
                break; // 无上级节点，终止
            }
            MdmCategoryTreeVO parent = codeToNodeMap.get(parentCode);
            if (parent == null) {
                break; // 上级节点不存在（理论上不会发生）
            }
            result.add(parent);
            // 已到1级节点，无需继续向上
            if (parent.getCatLevel() != null && parent.getCatLevel() == 1) {
                break;
            }
            current = parent;
        }
    }

    /**
     * 迭代补全下级节点（从当前节点向下直到4级）
     */
    private void addDescendants(MdmCategoryTreeVO node, Map<String, List<MdmCategoryTreeVO>> parentToChildrenMap, Set<MdmCategoryTreeVO> result) {
        // 用高效队列实现层级遍历（替代递归）
        Queue<MdmCategoryTreeVO> queue = new ArrayDeque<>();
        queue.add(node);

        while (!queue.isEmpty()) {
            MdmCategoryTreeVO current = queue.poll();
            int currentLevel = current.getCatLevel() == null ? 1 : current.getCatLevel();
            if (currentLevel >= 4) {
                continue; // 4级为最后一级，无下级
            }
            // 从预构建映射中直接获取子节点（O(1)效率）
            List<MdmCategoryTreeVO> children = parentToChildrenMap.getOrDefault(current.getCatCode(), Collections.emptyList());
            for (MdmCategoryTreeVO child : children) {
                result.add(child);
                queue.add(child); // 继续遍历子节点的下级
            }
        }
    }

    /**
     * 构建最终树形结果（兼容原有mdgCode条件逻辑）
     */
    private List<MdmCategoryTreeVO> buildResultTree(Set<MdmCategoryTreeVO> nodes,
                                                    Map<String, List<MdmCategoryTreeVO>> parentToChildrenMap,
                                                    Map<String, MdmCategoryTreeVO> codeToNodeMap,
                                                    MdmCategoryTreeQuery query) {
        List<MdmCategoryTreeVO> result = new ArrayList<>();

        if (ObjectUtil.isNotEmpty(query.getMdgCode())) {
            // 处理mdgCode条件：只保留与第三方分类关联的叶子节点，并排序
            List<MdmCategoryTreeVO> leafList = mdmMdgMapMapper.filterForMdmTree(query);
            leafList.forEach(vo -> {
                MdmCategoryTreeVO fullNode = codeToNodeMap.get(vo.getCatCode());
                if (fullNode != null && nodes.contains(fullNode)) {
                    BeanUtil.copyProperties(fullNode, vo);
                    // 为叶子节点的子节点排序（如果有子节点）
                    List<MdmCategoryTreeVO> children = parentToChildrenMap.getOrDefault(vo.getCatCode(), Collections.emptyList()).stream()
                            .filter(nodes::contains)
                            .sorted(Comparator.comparing(MdmCategoryTreeVO::getCatCode, Comparator.nullsLast(String::compareTo)))
                            .collect(Collectors.toList());
                    vo.setChildren(children);
                }
            });
            // 基于过滤后的节点构建树，并对根节点排序
            TreeBuildUtil.recursionBuildMdmTree(result, leafList, codeToNodeMap);
            // 对最终结果的根节点按catCode排序
            result.sort(Comparator.comparing(MdmCategoryTreeVO::getCatCode, Comparator.nullsLast(String::compareTo)));
        } else {
            // 无mdgCode：直接用补全的节点构建完整树，并排序
            List<MdmCategoryTreeVO> nodeList = new ArrayList<>(nodes);
            // 为每个节点设置子节点（仅保留当前集合中的子节点，并按catCode排序）
            nodeList.forEach(node -> {
                List<MdmCategoryTreeVO> children = parentToChildrenMap.getOrDefault(node.getCatCode(), Collections.emptyList()).stream()
                        .filter(nodes::contains)
                        .sorted(Comparator.comparing(MdmCategoryTreeVO::getCatCode, Comparator.nullsLast(String::compareTo))) // 子节点排序
                        .collect(Collectors.toList());
                node.setChildren(children);
            });
            // 查找顶级节点（根节点），并按catCode排序
            result = nodeList.stream()
                    .filter(node -> {
                        String parentCode = node.getParentCode();
                        return ObjectUtil.isEmpty(parentCode) || !nodes.contains(codeToNodeMap.get(parentCode));
                    })
                    .sorted(Comparator.comparing(MdmCategoryTreeVO::getCatCode, Comparator.nullsLast(String::compareTo))) // 根节点排序
                    .collect(Collectors.toList());
        }

        return result;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeConnection(MdmMdgMap mdmMdgMap) {
        if (ObjectUtil.isNull(mdmMdgMap.getMdmCode()) || ObjectUtil.isNull(mdmMdgMap.getMdgCode())) {
            throw new ValidateCodeException("请补全参数");
        }
        LambdaQueryWrapper<MdmMdgMap> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MdmMdgMap::getMdmCode, mdmMdgMap.getMdmCode())
                .eq(MdmMdgMap::getMdgCode, mdmMdgMap.getMdgCode());
        MdmMdgMap mdmMdgMap1 = mdmMdgMapMapper.selectOne(queryWrapper);
        if (ObjectUtil.isNotEmpty(mdmMdgMap1)) {
            //进行校验，如果已经有填报中的数据使用了这一关联，那么不能删除
            CategoryNeedsRequestQuery categoryNeedsRequestQuery = new CategoryNeedsRequestQuery();
            categoryNeedsRequestQuery.setMdgCatCode(mdmMdgMap1.getMdgCode());
            categoryNeedsRequestQuery.setMdmCatCode(mdmMdgMap1.getMdmCode());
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
            mdmMdgMapMapper.deleteById(mdmMdgMap1.getId());
        }
        return true;

    }

    @Override
    public List<MdgCategoryTreeVO> getMdgCategoryList(MdgCategoryTreeQuery mdgCategoryTreeQuery) {
        return mdmMdgMapMapper.filterForMdgTree(mdgCategoryTreeQuery);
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
