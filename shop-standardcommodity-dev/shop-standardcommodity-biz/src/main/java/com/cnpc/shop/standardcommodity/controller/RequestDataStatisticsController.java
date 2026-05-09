package com.cnpc.shop.standardcommodity.controller;

import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.service.RequestDataStatisticsService;
import com.cnpc.shop.standardcommodity.vo.datastatistics.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  需求提报数据统计
 * @date Created in 2025/1/13 15:52
 * @modified by ***
 */
@RestController
@AllArgsConstructor
@RequestMapping("/requestDataStatistics" )
@Api(value = "requestDataStatistics", tags = "需求提报数据统计")
public class RequestDataStatisticsController {

    private final RequestDataStatisticsService requestDataStatisticsService;


    @GetMapping("/getStatisticsRole")
    @ApiOperation(value = "获取角色-业务统计", notes = "获取角色-业务统计")
    public R<StatisticsRoleVO> getStatisticsRole(){
        return R.ok(requestDataStatisticsService.getStatisticsRole());
    }

    @GetMapping("/getDemandReporterStatisticsVO")
    @ApiOperation(value = "电商采购专员-业务统计", notes = "电商采购专员-业务统计")
    public R<DemandReporterStatisticsVO> getDemandReporterStatisticsVO(){
        return R.ok(requestDataStatisticsService.getDemandReporterStatisticsVO());
    }

    @GetMapping("/getEnterpriseEcAdminStatisticsVO")
    @ApiOperation(value = "电商采购管理员-业务统计", notes = "电商采购管理员-业务统计")
    public R<EnterpriseEcAdminStatisticsVO> getEnterpriseEcAdminStatisticsVO(){
        return R.ok(requestDataStatisticsService.getEnterpriseEcAdminStatisticsVO());
    }

    @GetMapping("/getRoleOperationClerkStatisticsVO")
    @ApiOperation(value = "电商运营专员-业务统计", notes = "电商运营专员-业务统计")
    public R<RoleOperationClerkStatisticsVO> getRoleOperationClerkStatisticsVO(){
        return R.ok(requestDataStatisticsService.getRoleOperationClerkStatisticsVO());
    }

    @GetMapping("/getRoleOperationAdminStatisticsVO")
    @ApiOperation(value = "电商运营管理员-业务统计", notes = "电商运营管理员-业务统计")
    public R<RoleOperationAdminStatisticsVO> getRoleOperationAdminStatisticsVO(){
        return R.ok(requestDataStatisticsService.getRoleOperationAdminStatisticsVO());
    }

    @GetMapping("/getRoleLeaderUnitStatisticsVO")
    @ApiOperation(value = "组长单位-业务统计", notes = "组长单位-业务统计")
    public R<RoleLeaderUnitStatisticsVO> getRoleLeaderUnitStatisticsVO(){
        return R.ok(requestDataStatisticsService.getRoleLeaderUnitStatisticsVO());
    }

    @GetMapping("/getReCheckStatisticsVO")
    @ApiOperation(value = "运营复核岗-业务统计", notes = "运营复核岗-业务统计")
    public R<ReCheckStatisticsVO> getReCheckStatisticsVO(){
        return R.ok(requestDataStatisticsService.getReCheckStatisticsVO());
    }

    @GetMapping("/getManagementTeamStatisticsVO")
    @ApiOperation(value = "管理小组-业务统计", notes = "管理小组-业务统计")
    public R<ManagementTeamStatisticsVO> getManagementTeamStatisticsVO(){
        return R.ok(requestDataStatisticsService.getManagementTeamStatisticsVO());
    }

    @GetMapping("/getEquipmentDeptStatisticsVO")
    @ApiOperation(value = "物装部-业务统计", notes = "物装部-业务统计")
    public R<EquipmentDeptStatisticsVO> getEquipmentDeptStatisticsVO(){
        return R.ok(requestDataStatisticsService.getEquipmentDeptStatisticsVO());
    }

    @GetMapping("/getMonthly")
    @ApiOperation(value = "月度统计", notes = "月度统计")
    public R<List<DemandReporterMonthlyVO>> getMonthly(){
        StatisticsRoleVO roleVo = requestDataStatisticsService.getStatisticsRole();
        String type = roleVo.getRoleFlag();
        List<DemandReporterMonthlyVO> monthlyVoList = new ArrayList<>();
        if(StandardCommodityConstant.ROLE_DEMAND_REPORTER_FLAG.equals(type)){
            monthlyVoList = requestDataStatisticsService.getDemandReporterMonthly();
        }
        if(StandardCommodityConstant.ROLE_ENTERPRISE_EC_ADMIN_FLAG.equals(type)){
            monthlyVoList = requestDataStatisticsService.getEnterpriseEcAdminMonthly();
        }
        if(StandardCommodityConstant.ROLE_OPERATION_CLERK_FLAG.equals(type)){
            monthlyVoList = requestDataStatisticsService.getRoleOperationClerkMonthly();
        }
        if(StandardCommodityConstant.ROLE_OPERATION_MANAGER_FLAG.equals(type)){
            monthlyVoList = requestDataStatisticsService.getRoleOperationAdminMonthly();
        }

        if(StandardCommodityConstant.ROLE_LEADER_UNIT_FLAG.equals(type)){
            monthlyVoList = requestDataStatisticsService.getRoleLeaderUnitMonthly();
        }
        if(StandardCommodityConstant.ROLE_MANAGEMENT_TEAM_FLAG.equals(type)){
            monthlyVoList = requestDataStatisticsService.getRoleManagementTeamMonthly();
        }
        if(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT_FLAG.equals(type)){
            monthlyVoList = requestDataStatisticsService.getRoleEquipmentManagementMonthly();
        }
        if(StandardCommodityConstant.ROLE_YUNYING_FUHE_FLAG.equals(type)){
            monthlyVoList = requestDataStatisticsService.getRoleYunyingFuheMonthly();
        }
        return R.ok(monthlyVoList);
    }

}
