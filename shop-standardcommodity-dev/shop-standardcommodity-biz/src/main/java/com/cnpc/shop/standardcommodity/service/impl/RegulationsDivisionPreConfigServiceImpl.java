package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.dto.SubordinateDeptTreeDTO;
import com.cnpc.shop.admin.api.dto.TransferDeptTreeDTO;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.dto.RegulationsDivisionPreConfigDTO;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.RegulationsDivisionPreConfig;
import com.cnpc.shop.standardcommodity.enums.NeedRequestLevelAuditEnum;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.mapper.RegulationsDivisionPreConfigMapper;
import com.cnpc.shop.standardcommodity.service.RegulationsDivisionPreConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 局级单位前置多级审核配置表-二级、三级单位
 *
 * @author yangmingquan
 * @date 2025-06-04 09:53:36
 */
@Service
@RequiredArgsConstructor
public class RegulationsDivisionPreConfigServiceImpl extends ServiceImpl<RegulationsDivisionPreConfigMapper, RegulationsDivisionPreConfig> implements RegulationsDivisionPreConfigService {

    private final RemoteDeptService remoteDeptService;
    private final NeedsRequestMapper needsRequestMapper;

    @Override
    public Boolean addApprovalConfig(RegulationsDivisionPreConfigDTO divisionConfig) {
        // 保存
        RegulationsDivisionPreConfig regulationsDivisionConfig = new RegulationsDivisionPreConfig();
        BeanUtils.copyProperties(divisionConfig, regulationsDivisionConfig, "id");
        regulationsDivisionConfig.setCreatedByName(SecurityUtils.getUser().getFullname());
        return this.save(regulationsDivisionConfig);
    }

    @Override
    public Boolean updateApprovalConfig(RegulationsDivisionPreConfigDTO divisionConfigDTO) {
        RegulationsDivisionPreConfig config = new RegulationsDivisionPreConfig();
        config.setId(divisionConfigDTO.getId());
        config.setAuditDeptId(divisionConfigDTO.getAuditDeptId());
        config.setAuditDeptName(divisionConfigDTO.getAuditDeptName());
        config.setAuditUserNames(divisionConfigDTO.getAuditUserNames());
        config.setAuditUserFullNames(divisionConfigDTO.getAuditUserFullNames());
        return this.updateById(config);
    }

    @Override
    public Boolean delById(Long id) {
        RegulationsDivisionPreConfig divisionConfig = this.getById(id);
        List<RegulationsDivisionPreConfig> divisionConfigs = this.list(Wrappers.<RegulationsDivisionPreConfig>lambdaQuery()
                .in(RegulationsDivisionPreConfig::getAuditDeptId, divisionConfig.getAuditDeptId())
        );
        if (CollectionUtils.isEmpty(divisionConfigs)) {
            return false;
        }
        // 校验不能有正在审核中的业务数据
        R<List<SysDept>> deptResult = remoteDeptService.getBelongBureauDeptBranchDept(divisionConfig.getAuditDeptId(), SecurityConstants.FROM_IN);
        if (CollectionUtils.isNotEmpty(deptResult.getData())) {
            List<Integer> deptIds = deptResult.getData().stream().map(SysDept::getDeptId).distinct().collect(Collectors.toList());
            int count = needsRequestMapper.selectCount(Wrappers.<NeedsRequest>lambdaQuery()
                    .in(NeedsRequest::getDeptId, deptIds)
                    .eq(NeedsRequest::getWhetherEnterprisePreReview, "1")
                    .eq(NeedsRequest::getEnterprisePreReviewState, NeedRequestLevelAuditEnum.UNAUDITED.getCode())
            );
            if (count > 0) {
                throw new ValidateCodeException("存在待审的业务数据，不能删除配置！");
            }
        }
        return this.removeById(id);
    }

    @Override
    public List<TransferDeptTreeDTO> getUnitTreeOfSpecifiedUnit(SubordinateDeptTreeDTO dto) {
        List<RegulationsDivisionPreConfig> divisionPreConfigs = this.list(Wrappers.<RegulationsDivisionPreConfig>lambdaQuery()
                .eq(RegulationsDivisionPreConfig::getAuditDeptId, dto.getCurrentDeptId())
                .select(RegulationsDivisionPreConfig::getAuditDeptId)
        );
        if (CollectionUtils.isNotEmpty(divisionPreConfigs)) {
            List<Integer> auditDeptIds = divisionPreConfigs.stream().map(RegulationsDivisionPreConfig::getAuditDeptId).distinct().collect(Collectors.toList());
            dto.setExcludedDeptIds(auditDeptIds);
        }
        return remoteDeptService.querySubordinateDeptTree(dto, SecurityConstants.FROM_IN).getData();
    }

    @Override
    public Integer getSuperiorReviewDept(Integer deptId) {
        int count = this.count(Wrappers.<RegulationsDivisionPreConfig>lambdaQuery()
                .eq(RegulationsDivisionPreConfig::getAuditDeptId, deptId)
        );
        // 当前部门配置了审核人，则返回当前部门待审
        if (count > 0) {
            return deptId;
        }
        // 查询部门树
        SubordinateDeptTreeDTO dto = new SubordinateDeptTreeDTO();
        dto.setCurrentDeptId(0);
        List<TransferDeptTreeDTO> deptTrees = remoteDeptService.querySubordinateDeptTree(dto, SecurityConstants.FROM_IN).getData();
        if (CollectionUtils.isEmpty(deptTrees)) {
            return null;
        }
        // 查找当前部门的上级部门，判断是否配置了审核人
        List<RegulationsDivisionPreConfig> divisionPreConfigs = this.list();
        if (CollectionUtils.isEmpty(divisionPreConfigs)) {
            return null;
        }
        List<Integer> parentDeptIds = getParentDeptIds(deptTrees, deptId);
        if (CollectionUtils.isEmpty(parentDeptIds)) {
            return null;
        }
        return parentDeptIds.get(0);
    }

    @Override
    public Integer getSuperiorReviewDeptNotSelf(Integer deptId) {
        // 查询部门树
        SubordinateDeptTreeDTO dto = new SubordinateDeptTreeDTO();
        dto.setCurrentDeptId(0);
        List<TransferDeptTreeDTO> deptTrees = remoteDeptService.querySubordinateDeptTree(dto, SecurityConstants.FROM_IN).getData();
        if (CollectionUtils.isEmpty(deptTrees)) {
            return null;
        }
        // 查找当前部门的上级部门，判断是否配置了审核人
        List<RegulationsDivisionPreConfig> divisionPreConfigs = this.list();
        if (CollectionUtils.isEmpty(divisionPreConfigs)) {
            return null;
        }
        List<Integer> parentDeptIds = getParentDeptIds(deptTrees, deptId);
        if (CollectionUtils.isEmpty(parentDeptIds)) {
            return null;
        }
        return parentDeptIds.get(0);
    }

    /**
     * 从指定部门ID开始，查找所有父节点ID（最近上级 → 最远上级）
     * 过滤掉 deptType = '4' 的父节点
     * @param deptTrees 所有部门树节点列表（扁平/树形均可）
     * @param targetDeptId 目标部门ID
     * @return 父节点ID列表（最近上级在前，根节点在后），无符合条件的父节点返回空列表
     */
    public List<Integer> getParentDeptIds(List<TransferDeptTreeDTO> deptTrees, int targetDeptId) {
        // 1. 参数校验
        if (CollectionUtils.isEmpty(deptTrees) || targetDeptId <= 0) {
            return Collections.emptyList();
        }

        // 2. 构建部门ID → 节点的映射（扁平化所有节点，无论树形层级）
        Map<Integer, TransferDeptTreeDTO> deptIdNodeMap = buildDeptIdMap(deptTrees);

        // 3. 迭代查找父节点ID（过滤 deptType = '4' 的节点）
        List<Integer> parentIds = new ArrayList<>();
        TransferDeptTreeDTO currentNode = deptIdNodeMap.get(targetDeptId);

        // 若目标节点不存在，直接返回空
        if (currentNode == null) {
            return Collections.emptyList();
        }

        // 循环向上查找父节点，直到父节点ID为0（根节点）或无父节点
        while (true) {
            int parentId = currentNode.getParentId();
            // 根节点（父ID为0）或父节点不存在，终止循环
            if (parentId <= 0 || !deptIdNodeMap.containsKey(parentId)) {
                break;
            }

            // 获取父节点对象，判断 deptType 是否为 '4'
            TransferDeptTreeDTO parentNode = deptIdNodeMap.get(parentId);
            // 若父节点的 deptType 不等于 '4'，才加入列表
            if (parentNode != null && !"4".equals(parentNode.getDeptType())) {
                parentIds.add(parentId);
            }

            // 切换为父节点，继续向上查找（即使父节点 deptType=4，也需继续查其上一级）
            currentNode = parentNode;
        }

        return parentIds;
    }

    /**
     * 扁平化部门树，构建ID到节点的映射（递归处理树形结构）
     */
    private Map<Integer, TransferDeptTreeDTO> buildDeptIdMap(List<TransferDeptTreeDTO> deptTrees) {
        Map<Integer, TransferDeptTreeDTO> deptIdMap = new HashMap<>();
        for (TransferDeptTreeDTO node : deptTrees) {
            // 存入当前节点
            deptIdMap.put(node.getId(), node);
            // 递归处理子节点
            if (!CollectionUtils.isEmpty(node.getChildren())) {
                deptIdMap.putAll(buildDeptIdMap(node.getChildren()));
            }
        }
        return deptIdMap;
    }

//    private boolean isSequentialList(List<Integer> list) {
//        if (list == null || list.isEmpty()) {
//            return false;
//        }
//        // 检查第一个元素是否为1
//        if (list.get(0) != 1) {
//            return false;
//        }
//        // 检查后续元素是否连续递增
//        for (int i = 1; i < list.size(); i++) {
//            if (list.get(i) != list.get(i - 1) + 1) {
//                return false;
//            }
//        }
//        return true;
//    }

}
