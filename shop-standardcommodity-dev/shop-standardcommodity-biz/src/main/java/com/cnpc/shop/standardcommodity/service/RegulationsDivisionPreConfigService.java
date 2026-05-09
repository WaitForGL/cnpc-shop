package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.admin.api.dto.SubordinateDeptTreeDTO;
import com.cnpc.shop.admin.api.dto.TransferDeptTreeDTO;
import com.cnpc.shop.standardcommodity.dto.RegulationsDivisionPreConfigDTO;
import com.cnpc.shop.standardcommodity.entity.RegulationsDivisionPreConfig;

import java.util.List;

/**
 * 局级单位前置多级审核配置表-二级、三级单位
 *
 * @author yangmingquan
 * @date 2025-06-04 09:53:36
 */
public interface RegulationsDivisionPreConfigService extends IService<RegulationsDivisionPreConfig> {

    /**
     * 新增局级单位多级审核配置表
     * @param divisionConfig
     * @return
     */
    Boolean addApprovalConfig(RegulationsDivisionPreConfigDTO divisionConfig);

    /**
     * 修改局级单位多级审核配置表
     * @param divisionConfigDTO
     * @return
     */
    Boolean updateApprovalConfig(RegulationsDivisionPreConfigDTO divisionConfigDTO);

    /**
     * 通过id批量删除局级单位多级审核配置表
     * @param id
     * @return
     */
    Boolean delById(Long id);

    List<TransferDeptTreeDTO> getUnitTreeOfSpecifiedUnit(SubordinateDeptTreeDTO dto);

    /**
     * 获取上级审核部门id,包含当前部门
     * @param deptId 部门id
     * @return 上级审核部门id
     */
    Integer getSuperiorReviewDept(Integer deptId);

    /**
     * 获取上级审核部门id，不包含当前部门
     * @param deptId 部门id
     * @return 上级审核部门id
     */
    Integer getSuperiorReviewDeptNotSelf(Integer deptId);
}
