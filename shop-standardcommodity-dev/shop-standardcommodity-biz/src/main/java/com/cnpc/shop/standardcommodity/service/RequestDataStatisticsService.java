package com.cnpc.shop.standardcommodity.service;

import com.cnpc.shop.standardcommodity.vo.datastatistics.*;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  业务数据统计
 * @date Created in 2025/1/14 8:31
 * @modified by ***
 */
public interface RequestDataStatisticsService {

    /**
     * 获取角色
     * @return StatisticsRoleVO
     */
    StatisticsRoleVO getStatisticsRole();

    /**
     * 电商采购专员-业务统计
     * @return DemandReporterStatisticsVO
     */
    DemandReporterStatisticsVO getDemandReporterStatisticsVO();

    /**
     * 电商采购管理员-业务统计
     * @return EnterpriseEcAdminStatisticsVO
     */
    EnterpriseEcAdminStatisticsVO getEnterpriseEcAdminStatisticsVO();

    /**
     * 电商运营专员-业务统计
     * @return RoleOperationClerkStatisticsVO
     */
    RoleOperationClerkStatisticsVO getRoleOperationClerkStatisticsVO();

    /**
     * 电商运营管理员-业务统计
     * @return RoleOperationAdminStatisticsVO
     */
    RoleOperationAdminStatisticsVO getRoleOperationAdminStatisticsVO();

    /**
     * 组长单位-业务统计
     * @return RoleLeaderUnitStatisticsVO
     */
    RoleLeaderUnitStatisticsVO getRoleLeaderUnitStatisticsVO();

    /**
     * 运营复核岗-业务统计
     * @return ReCheckStatisticsVO
     */
    ReCheckStatisticsVO getReCheckStatisticsVO();

    /**
     * 管理小组-业务统计
     * @return ManagementTeamStatisticsVO
     */
    ManagementTeamStatisticsVO getManagementTeamStatisticsVO();

    /**
     * 物装部-业务统计
     * @return EquipmentDeptStatisticsVO
     */
    EquipmentDeptStatisticsVO getEquipmentDeptStatisticsVO();

    /**
     * 电商采购专员-月度统计
     * @return list
     */
    List<DemandReporterMonthlyVO> getDemandReporterMonthly();

    /**
     * 电商采购管理员-月度统计
     * @return list
     */
    List<DemandReporterMonthlyVO> getEnterpriseEcAdminMonthly();

    /**
     * 电商运营专员-月度统计
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleOperationClerkMonthly();

    /**
     * 电商运营管理员-月度统计
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleOperationAdminMonthly();

    /**
     * 组长单位-月度统计
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleLeaderUnitMonthly();

    /**
     * 管理小组-月度统计
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleManagementTeamMonthly();

    /**
     * 运营复核-月度统计
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleYunyingFuheMonthly();

    /**
     * 物装部-月度统计
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleEquipmentManagementMonthly();
}
