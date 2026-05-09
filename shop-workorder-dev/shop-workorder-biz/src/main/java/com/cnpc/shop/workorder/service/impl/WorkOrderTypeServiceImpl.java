package com.cnpc.shop.workorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.workorder.dto.WorkOrderTypeDTO;
import com.cnpc.shop.workorder.entity.WorkOrderType;
import com.cnpc.shop.workorder.mapper.WorkOrderTypeMapper;
import com.cnpc.shop.workorder.query.WorkOrderTypeQuery;
import com.cnpc.shop.workorder.service.WorkOrderTypeService;
import com.cnpc.shop.workorder.vo.WorkOrderTypeVO;
import lombok.AllArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 工单类别表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Service
@AllArgsConstructor
public class WorkOrderTypeServiceImpl extends ServiceImpl<WorkOrderTypeMapper, WorkOrderType> implements WorkOrderTypeService {


    /**
     * 工单类别Mapper
     */
    private final WorkOrderTypeMapper workOrderTypeMapper;

    /**
     * 分页查询
     *
     * @param page  分页对象
     * @param query 查询条件
     * @return 分页列表
     */
    @Override
    public IPage<WorkOrderTypeVO> getWorkOrderTypePage(Page<WorkOrderType> page, WorkOrderTypeQuery query) {
        //根据查询条件获取所有工单类别
        Page<WorkOrderType> workOrderTypePage = workOrderTypeMapper.selectPage(page, Wrappers.<WorkOrderType>lambdaQuery()
                .like(StringUtils.isNotBlank(query.getTypeName()), WorkOrderType::getTypeName, query.getTypeName())
        );
        List<WorkOrderType> records = workOrderTypePage.getRecords();
        //获取返回值
        if (CollectionUtils.isEmpty(records)) {
            return new Page<>(workOrderTypePage.getCurrent(), workOrderTypePage.getSize(), workOrderTypePage.getTotal());
        }
        // 找出二级类别的 parentId
        Set<Long> parentIds = records.stream()
                .filter(workOrderType -> workOrderType.getParentId() != null)
                .map(WorkOrderType::getParentId)
                .collect(Collectors.toSet());

        //处理组装一级二级分类
        List<WorkOrderTypeVO> rootList = getWorkOrderType(records, parentIds);
        // 封装分页结果
        IPage<WorkOrderTypeVO> voPage = new Page<>();
        voPage.setCurrent(workOrderTypePage.getCurrent());
        voPage.setSize(workOrderTypePage.getSize());
        voPage.setTotal(workOrderTypePage.getTotal());
        voPage.setRecords(rootList);
        return voPage;
    }

    /**
     * 新增工单类别表
     * @param workOrderTypeDTO  工单类别
     * @return Boolean
     */
    @Override
    public Boolean saveWorkOrderType(WorkOrderTypeDTO workOrderTypeDTO) {
        //创建实体
        WorkOrderType workOrderType = new WorkOrderType();
        //属性复制
        BeanUtil.copyProperties(workOrderTypeDTO,workOrderType);
        if (ObjectUtils.isEmpty(workOrderType.getParentId())) {
            workOrderType.setLevel("1");
        } else {
            workOrderType.setLevel("2");
        }
        // 保存数据
        this.save(workOrderType);
        return Boolean.TRUE;
    }

    /**
     * 获取一级类型
     * @param query 查询条件
     * @return      分页列表
     */
    @Override
    public List<WorkOrderTypeVO> getWorkOrderTypeParentList(WorkOrderTypeQuery query) {
        // 执行查询
        List<WorkOrderType> workOrderTypes = workOrderTypeMapper.selectList(Wrappers.<WorkOrderType>lambdaQuery()
                .like(StringUtils.isNotBlank(query.getTypeName()), WorkOrderType::getTypeName, query.getTypeName())
                .isNull(WorkOrderType::getParentId)
        );

        // 将 WorkOrderType 实体类转换为 WorkOrderTypeVO
        return workOrderTypes.stream()
                .map(workOrderType -> {
                    WorkOrderTypeVO vo = new WorkOrderTypeVO();
                    BeanUtils.copyProperties(workOrderType, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 修改工单类别表
     * @param workOrderTypeDTO 工单类别表
     * @return R
     */
    @Override
    public Boolean updateWorkOrderType(WorkOrderTypeDTO workOrderTypeDTO) {
        // 检查 DTO 中的 ID 是否为空
        if (workOrderTypeDTO.getId() == null) {
            throw new ValidateCodeException("工单类别 ID 不能为空");
        }
        // 校验不能选自己为上级
        if (workOrderTypeDTO.getId().equals(workOrderTypeDTO.getParentId())) {
            throw new ValidateCodeException("不能选择自己作为上级类别");
        }
        // 创建更新包装器
        LambdaUpdateWrapper<WorkOrderType> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(WorkOrderType::getId, workOrderTypeDTO.getId());

        // 创建要更新的实体对象
        WorkOrderType workOrderType = new WorkOrderType();
        workOrderType.setTypeName(workOrderTypeDTO.getTypeName());
        workOrderType.setLogoImageUrl(workOrderTypeDTO.getLogoImageUrl());
        workOrderType.setLogoImageName(workOrderTypeDTO.getLogoImageName());
        workOrderType.setRemark(workOrderTypeDTO.getRemark());
        workOrderType.setLevel(workOrderTypeDTO.getLevel());
        workOrderType.setParentId(workOrderTypeDTO.getParentId());
        workOrderType.setStatus(workOrderTypeDTO.getStatus());
        workOrderType.setIsTransferableComplaint(workOrderTypeDTO.getIsTransferableComplaint());

        // 执行更新操作
        this.update(workOrderType, updateWrapper);
        return Boolean.TRUE;
    }

    /**
     * 批量删除工单类别（支持级联删除一级类别及其所有二级类别）
     * @param ids 要删除的工单类别ID列表
     * @return 删除是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteWorkOrderType(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ValidateCodeException("请选择要删除的工单类型");
        }

        // 收集所有需要删除的ID（包括一级类别及其所有二级子类别）
        Set<Long> allDeleteIds = new HashSet<>();
        for (Long id : ids) {
            WorkOrderType workOrderType = this.getById(id);
            if (workOrderType == null) {
                throw new ValidateCodeException("工单类别 ID[" + id + "] 不存在");
            }

            // 若是一级类别，递归查询所有二级子类别
            if (workOrderType.getParentId() == null) {
                // 递归获取所有子类别ID
                Set<Long> childIds = getChildIdsRecursively(id);
                // 添加子类别ID
                allDeleteIds.addAll(childIds);
            }
            // 添加当前ID
            allDeleteIds.add(id);
        }

        // 检查是否存在待删除的一级类别下仍有未被级联的子类别（可能因并发导致）
        for (Long id : allDeleteIds) {
            WorkOrderType type = this.getById(id);
            // 一级类别
            if (type != null && type.getParentId() == null) {
                LambdaQueryWrapper<WorkOrderType> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(WorkOrderType::getParentId, id)
                        // 排除已收集的ID
                        .notIn(WorkOrderType::getId, allDeleteIds);
                int count = this.count(queryWrapper);
                if (count > 0) {
                    throw new ValidateCodeException("一级类别 [" + type.getTypeName() + "] 下仍有未级联的子类别，删除失败");
                }
            }
        }

        // 执行批量删除
        return this.removeByIds(allDeleteIds);
    }

    /**
     * 类别集合
     * @param query 查询条件
     * @return      类别集合
     */
    @Override
    public List<WorkOrderTypeVO> getWorkOrderTypeList(WorkOrderTypeQuery query) {
        //根据查询条件获取所有工单类别
        List<WorkOrderType> workOrderTypes = workOrderTypeMapper.selectList(Wrappers.<WorkOrderType>lambdaQuery()
                .like(StringUtils.isNotBlank(query.getTypeName()), WorkOrderType::getTypeName, query.getTypeName())
                .eq(WorkOrderType::getStatus, "1")
        );
        // 找出二级类别的 parentId
        Set<Long> parentIds = workOrderTypes.stream()
                .filter(workOrderType -> workOrderType.getParentId() != null)
                .map(WorkOrderType::getParentId)
                .collect(Collectors.toSet());

        // 找出查询结果中已存在的一级类别 ID
        return getWorkOrderType(workOrderTypes, parentIds);
    }

    /**
     * 处理组装一级二级分类
     * @param workOrderTypes    分类
     * @param parentIds         父级id
     * @return                  返回
     */
    private List<WorkOrderTypeVO> getWorkOrderType(List<WorkOrderType> workOrderTypes, Set<Long> parentIds) {
        Set<Long> existingParentIds = workOrderTypes.stream()
                .filter(workOrderType -> workOrderType.getParentId() == null)
                .map(WorkOrderType::getId)
                .collect(Collectors.toSet());

        // 过滤掉已经存在的一级类别 ID
        parentIds.removeAll(existingParentIds);
        if (!parentIds.isEmpty()) {
            // 查询一级类别
            LambdaQueryWrapper<WorkOrderType> parentQueryWrapper = new LambdaQueryWrapper<>();
            parentQueryWrapper.in(WorkOrderType::getId, parentIds);
            List<WorkOrderType> parentRecords = workOrderTypeMapper.selectList(parentQueryWrapper);
            workOrderTypes.addAll(parentRecords);
        }
        // 将 WorkOrderType 转换为 WorkOrderTypeVO 并构建树形结构
        Map<Long, WorkOrderTypeVO> voMap = workOrderTypes.parallelStream()
                .map(record -> {
                    WorkOrderTypeVO vo = new WorkOrderTypeVO();
                    BeanUtil.copyProperties(record, vo);
                    return vo;
                })
                .collect(Collectors.toMap(WorkOrderTypeVO::getId, Function.identity()));

        List<WorkOrderTypeVO> rootList = new ArrayList<>();
        for (WorkOrderTypeVO vo : voMap.values()) {
            if (vo.getParentId() == null) {
                rootList.add(vo);
            } else {
                WorkOrderTypeVO parentVO = voMap.get(vo.getParentId());
                if (parentVO != null) {
                    if (parentVO.getWorkOrderTypes() == null) {
                        parentVO.setWorkOrderTypes(new ArrayList<>());
                    }
                    parentVO.getWorkOrderTypes().add(vo);
                }
            }
        }
        return rootList;
    }

    /**
     * 递归查询一级类别下的所有二级子类别ID（包括多级子类别，如需支持多级嵌套）
     * @param parentId 一级类别ID
     * @return 子类别ID集合
     */
    private Set<Long> getChildIdsRecursively(Long parentId) {
        Set<Long> childIds = new HashSet<>();
        LambdaQueryWrapper<WorkOrderType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkOrderType::getParentId, parentId);
        List<WorkOrderType> children = this.list(queryWrapper);
        if (CollUtil.isNotEmpty(children)) {
            children.forEach(child -> {
                childIds.add(child.getId());
                // 递归查询子级的子级（如需支持多级
                childIds.addAll(getChildIdsRecursively(child.getId()));
            });
        }
        return childIds;
    }
}