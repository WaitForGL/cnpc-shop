package com.cnpc.shop.standardcommodity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.standardcommodity.dto.RegulationsDivisionConfigDTO;
import com.cnpc.shop.standardcommodity.entity.RegulationsDivisionConfig;

import java.util.List;

/**
 * 局级单位多级审核配置表
 *
 * @author yangmingquan
 * @date 2025-06-04 09:53:36
 */
public interface RegulationsDivisionConfigService extends IService<RegulationsDivisionConfig> {

    /**
     * 新增局级单位多级审核配置表
     * @param divisionConfig
     * @return
     */
    Boolean addApprovalConfig(RegulationsDivisionConfigDTO divisionConfig);

    /**
     * 修改局级单位多级审核配置表
     * @param divisionConfigDTO
     * @return
     */
    Boolean updateApprovalConfig(RegulationsDivisionConfigDTO divisionConfigDTO);

    /**
     * 通过id批量删除局级单位多级审核配置表
     * @param id
     * @return
     */
    Boolean delById(Long id);
}
