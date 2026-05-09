package com.cnpc.shop.standardcommodity.service;

import com.cnpc.shop.standardcommodity.dto.InitialReviewRejectedDTO;
import com.cnpc.shop.standardcommodity.dto.teamleader.ImportTeamLeaderAuditResult;
import com.cnpc.shop.standardcommodity.dto.teamleader.TeamLeaderUnitAuditDTO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestExportVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @title: TeamLeaderUnitController
 * @Author: wangyangyang
 * @Data: 2025/2/20 9:17
 * @Version 1.0
 */
public interface TeamLeaderUnitService {

    /**
     * 组长单位初审驳回
     * @param initialReviewRejectedDTO  初审驳回参数
     * @return                          Boolean
     */
    Boolean initialReviewRejected(InitialReviewRejectedDTO initialReviewRejectedDTO);

    /**
     * 获取导出列表
     * @param initialReviewRejectedDTO  导出报审批次商品数据
     * @return                          商品数据信息
     */
    List<NeedsRequestExportVO> exportApplyBatchGoods(InitialReviewRejectedDTO initialReviewRejectedDTO);

    /**
     * 根据最终提报id查询所有商品id(包含合并前)
     * @param mainNeedRequestIds    最终提报id集
     * @return                      合并前商品集
     */
    List<Long>getMainNeedRequestIds(List<Long> mainNeedRequestIds);

    Boolean initialReviewPassed(TeamLeaderUnitAuditDTO teamLeaderUnitAuditDTO);

    ImportTeamLeaderAuditResult importTeamLeaderAudit(MultipartFile file) throws Exception;
}
