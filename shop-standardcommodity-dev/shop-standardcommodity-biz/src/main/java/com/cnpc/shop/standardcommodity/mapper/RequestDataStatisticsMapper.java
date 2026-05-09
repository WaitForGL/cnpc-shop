package com.cnpc.shop.standardcommodity.mapper;

import com.cnpc.shop.standardcommodity.vo.datastatistics.DemandReporterMonthlyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  统计mapper
 * @date Created in 2025/1/14 14:58
 * @modified by ***
 */
@Mapper
public interface RequestDataStatisticsMapper {

    /**
     * 采购专员-月度统计
     * @param username 用户名
     * @param deptIds 部门id列表
     * @return list
     */
    List<DemandReporterMonthlyVO> getDemandReporterMonthly(@Param("username")String username,@Param("deptIds")List<Integer> deptIds);

    /**
     * 采购管理员-月度统计
     * @param username 用户名
     * @param deptIds 部门id列表
     * @return list
     */
    List<DemandReporterMonthlyVO> getDemandReporterMonthlyAdmin(@Param("username")String username,@Param("deptIds")List<Integer> deptIds);

    /**
     * 运营专员-月度统计
     * @param undertakerId 承办人id
     * @param mdmCatCodes  mdm分类code
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleOperationClerkMonthly(@Param("undertakerId")String undertakerId,@Param("mdmCatCodes")List<String> mdmCatCodes);

    /**
     * 运营管理员-月度统计
     * @param mdmCatCodes  mdm分类code
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleOperationClerkMonthlyAdmin(@Param("mdmCatCodes")List<String> mdmCatCodes);

    /**
     * 组长单位
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleLeaderUnitMonthly();

    /**
     * 管理小组-月度统计
     * @param username 用户名
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleManagementTeamMonthly(@Param("username")String username);

    /**
     * 运营复核-月度统计
     * @param username 用户名
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleYunyingFuheMonthly(@Param("username")String username);

    /**
     * 物装部-月度统计
     * @return list
     */
    List<DemandReporterMonthlyVO> getRoleEquipmentManagementMonthly();
}
