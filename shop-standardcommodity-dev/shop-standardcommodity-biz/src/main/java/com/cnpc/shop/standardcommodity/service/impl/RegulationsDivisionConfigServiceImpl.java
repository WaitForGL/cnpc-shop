package com.cnpc.shop.standardcommodity.service.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.dto.RegulationsDivisionConfigDTO;
import com.cnpc.shop.standardcommodity.entity.OperationAudit;
import com.cnpc.shop.standardcommodity.entity.RegulationsDivisionConfig;
import com.cnpc.shop.standardcommodity.enums.NeedRequestLevelAuditEnum;
import com.cnpc.shop.standardcommodity.mapper.RegulationsDivisionConfigMapper;
import com.cnpc.shop.standardcommodity.service.OperationAuditService;
import com.cnpc.shop.standardcommodity.service.RegulationsDivisionConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 局级单位多级审核配置表
 *
 * @author yangmingquan
 * @date 2025-06-04 09:53:36
 */
@Service
@RequiredArgsConstructor
public class RegulationsDivisionConfigServiceImpl extends ServiceImpl<RegulationsDivisionConfigMapper, RegulationsDivisionConfig> implements RegulationsDivisionConfigService {

    private final RemoteDeptService remoteDeptService;
    private final OperationAuditService operationAuditService;

    @Override
    public Boolean addApprovalConfig(RegulationsDivisionConfigDTO divisionConfig) {
        // 1.校验审核级别要大于二，且顺序递增，审核用户不能为空
        Integer level = divisionConfig.getLevel();
        if (ObjectUtils.isEmpty(level) || level < 2) {
            throw new ValidateCodeException("审核层级不能为空，且必须大于等于2！");
        }
        // 2.校验审核层级必须是顺序递增的
        List<RegulationsDivisionConfig> regulationsDivisionConfigs = this.list(Wrappers.<RegulationsDivisionConfig>lambdaQuery()
                .eq(RegulationsDivisionConfig::getRegulationsDeptId, divisionConfig.getRegulationsDeptId())
        );
        if (CollectionUtils.isEmpty(regulationsDivisionConfigs)) {
            if (divisionConfig.getLevel() != 2) {
                throw new ValidateCodeException("审核层级有误，可配置的第一层级应该是2级！");
            }
        } else {
            List<Integer> integers = regulationsDivisionConfigs.stream().map(RegulationsDivisionConfig::getLevel).sorted().collect(Collectors.toList());
            integers.add(level);
            // 判断 integers 是否是从2开始的线性数组
            boolean b = isSequentialList(integers);
            if (!b) {
                throw new ValidateCodeException("添加失败，请按照审核层级从2开始从小到大依次添加！");
            }
        }
        // 保存
        RegulationsDivisionConfig regulationsDivisionConfig = new RegulationsDivisionConfig();
        BeanUtils.copyProperties(divisionConfig, regulationsDivisionConfig, "id");
        return this.save(regulationsDivisionConfig);
    }

    @Override
    public Boolean updateApprovalConfig(RegulationsDivisionConfigDTO divisionConfigDTO) {
        RegulationsDivisionConfig config = new RegulationsDivisionConfig();
        config.setId(divisionConfigDTO.getId());
        config.setAuditUserNames(divisionConfigDTO.getAuditUserNames());
        config.setAuditUserFullNames(divisionConfigDTO.getAuditUserFullNames());
        return this.updateById(config);
    }

    @Override
    public Boolean delById(Long id) {
        RegulationsDivisionConfig divisionConfig = this.getById(id);
        List<RegulationsDivisionConfig> divisionConfigs = this.list(Wrappers.<RegulationsDivisionConfig>lambdaQuery()
                .in(RegulationsDivisionConfig::getRegulationsDeptId, divisionConfig.getRegulationsDeptId())
        );
        if (CollectionUtils.isEmpty(divisionConfigs)) {
            return false;
        }
        List<Integer> integers = divisionConfigs.stream().filter(o->!id.equals(o.getId())).map(RegulationsDivisionConfig::getLevel).sorted().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(integers)) {
            boolean b = isSequentialList(integers);
            if (!b) {
                throw new ValidateCodeException("删除失败，请按照审核层级从大到小依次删除。");
            }
        }
        // 校验不能有正在审核中的业务数据
        R<List<SysDept>> deptResult = remoteDeptService.getBelongBureauDeptBranchDept(divisionConfig.getRegulationsDeptId(), SecurityConstants.FROM_IN);
        if (CollectionUtils.isNotEmpty(deptResult.getData())) {
            List<Integer> deptIds = deptResult.getData().stream().map(SysDept::getDeptId).distinct().collect(Collectors.toList());
            int count = operationAuditService.count(Wrappers.<OperationAudit>lambdaQuery()
                    .in(OperationAudit::getDeptId, deptIds)
                    .eq(OperationAudit::getWhetherRegulationsReview, "1")
                    .eq(OperationAudit::getRegulationsReviewLevel, divisionConfig.getLevel())
                    .eq(OperationAudit::getRegulationsReviewState, NeedRequestLevelAuditEnum.UNAUDITED.getCode())
            );
            if (count > 0) {
                throw new ValidateCodeException("存在待审的业务数据，不能删除配置！");
            }
        }
        return this.removeById(id);
    }

    private boolean isSequentialList(List<Integer> list) {
        if (list == null || list.isEmpty()) {
            return false;
        }
        // 检查第一个元素是否为2
        if (list.get(0) != 2) {
            return false;
        }
        // 检查后续元素是否连续递增
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i) != list.get(i - 1) + 1) {
                return false;
            }
        }
        return true;
    }

}
