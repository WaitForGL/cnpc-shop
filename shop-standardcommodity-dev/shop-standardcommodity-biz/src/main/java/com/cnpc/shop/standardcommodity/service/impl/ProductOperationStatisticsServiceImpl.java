package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.mapper.ProcessAuditRecordMapper;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.query.operationstatistics.OperationStatisticsQuery;
import com.cnpc.shop.standardcommodity.query.operationstatistics.WorkloadStatisticsQuery;
import com.cnpc.shop.standardcommodity.service.OperationAuditService;
import com.cnpc.shop.standardcommodity.service.ProductOperationStatisticsService;
import com.cnpc.shop.standardcommodity.vo.operationstatistics.ProductOperationStatisticsListVO;
import com.cnpc.shop.standardcommodity.vo.operationstatistics.WorkloadStatisticsListVO;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant.ROLE_OPERATION_CLERK;

/**
 * 委托记录表(品类专员、运营专员使用)
 *
 * @author yangmingquan
 * @date 2025-06-10 16:27:50
 */
@Service
@AllArgsConstructor
public class ProductOperationStatisticsServiceImpl implements ProductOperationStatisticsService {

    private final RemoteRoleService remoteRoleService;
    private final RemoteUserService remoteUserService;
    private final OperationAuditService operationAuditService;
    private final ProcessAuditRecordMapper processAuditRecordMapper;
    private final NeedsRequestMapper needsRequestMapper;

    @Override
    public ProductOperationStatisticsListVO getStatistics(OperationStatisticsQuery oQuery) {
        ProductOperationStatisticsListVO vo = new ProductOperationStatisticsListVO();
        OperationProductQuery query;
        //运营初审通过
        query = getOperationProductQuery(oQuery);
        query.setPageType("1");
        vo.setOnlineRetailersPassNum((int) operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal());
        //运营初审驳回
        query = getOperationProductQuery(oQuery);
        query.setPageType("3");
        vo.setOnlineRetailersReturnNum((int) operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal());
        //运营复审通过
        query = getOperationProductQueryFillAuditTime(oQuery);
        query.setPageType("21");
        vo.setOnlineRetailersReviewPassNum((int) operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal());
        //运营复审驳回
        query = getOperationProductQueryFillAuditTime(oQuery);
        query.setPageType("22");
        vo.setOnlineRetailersReviewReturnNum((int) operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal());
        //组长单位初审通过
        query = getOperationProductQueryFillAuditTime(oQuery);
        query.setPageType("33");
        vo.setGroupLeaderPassNum((int) operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal());
        //组长单位初审驳回
        query = getOperationProductQueryFillAuditTime(oQuery);
        query.setPageType("35");
        vo.setGroupLeaderReturnNum((int) operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal());
        //提交商品数量
        int num = needsRequestMapper.selectCount(Wrappers.<NeedsRequest>lambdaQuery()
                .between(NeedsRequest::getReporterSubmitDate, oQuery.getStartTime(), oQuery.getEndTime())
                .isNotNull(NeedsRequest::getReporterSubmitDate)
        );
        vo.setNeedsRequestNum(num);
        //待运营机构初审数，审核时间为需求汇总审核时间
        query = getOperationProductQueryFillAuditTime(oQuery);
        query.setPageType("0");
        vo.setOnlineRetailersPendingNum((int) operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal());
        //待运营机构复核数，审核时间为运营机构初审时间
        query = getOperationProductQueryFillAuditTime(oQuery);
        query.setPageType("20");
        vo.setOnlineRetailersReviewPendingNum((int) operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal());
        //累计通过电商采购管理员审核的数量，审核时间为需求汇总审核时间
        oQuery.setAuditStatus(NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode());
        int enterpriseAdminCount = processAuditRecordMapper.cumulativeNum(oQuery);
        vo.setApprovedPurchaseCount(enterpriseAdminCount);
        return vo;
    }

    public OperationProductQuery getOperationProductQuery(OperationStatisticsQuery oQuery) {
        OperationProductQuery query = new OperationProductQuery();
        query.setUndertakerTimeStart(oQuery.getStartTime());
        query.setUndertakerTimeEnd(oQuery.getEndTime());
        return query;
    }

    public OperationProductQuery getOperationProductQueryFillAuditTime(OperationStatisticsQuery oQuery) {
        OperationProductQuery query = new OperationProductQuery();
        query.setAuditTimeDateStart(oQuery.getStartTime());
        query.setAuditTimeDateEnd(oQuery.getEndTime());
        return query;
    }

    @Override
    public List<WorkloadStatisticsListVO> getWorkloadStatistics(WorkloadStatisticsQuery query) {
        R<List<SysUser>> allUserListR = remoteUserService.userListByRoleCode(ROLE_OPERATION_CLERK, SecurityConstants.FROM_IN);
        if (ObjectUtil.isEmpty(allUserListR.getData())) {
            return Collections.emptyList();
        }
        List<SysUser> userList = allUserListR.getData();
        query.setAuditors(userList.stream().map(SysUser::getUsername).collect(Collectors.toList()));
        //运营初审通过
        query.setOnlineRetailersPassStatus(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode());
        //运营初审驳回
        query.setOnlineRetailersReturnStatus(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode());
        //运营复审通过
        query.setOnlineRetailersReviewPassStatus(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode());
        //运营复审驳回
        query.setOnlineRetailersReviewReturnStatus(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode());
        //统计数据
        List<WorkloadStatisticsListVO> workloadStatistics = processAuditRecordMapper.getWorkloadStatistics(query);
        if (!workloadStatistics.isEmpty()) {
            //查询用户信息
            String userNames = workloadStatistics.stream().map(WorkloadStatisticsListVO::getAuditor).collect(Collectors.joining(","));
            Map<String, SysUser> userMap = remoteUserService.getUserByUsernames(userNames, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
            //设置中文名
            workloadStatistics.forEach(workloadStatisticsListVO -> {
                SysUser sysUser = userMap.get(workloadStatisticsListVO.getAuditor());
                if (ObjectUtil.isNotEmpty(sysUser)) {
                    workloadStatisticsListVO.setAuditorFullName(sysUser.getFullname());
                }
            });
        }
        return workloadStatistics;
    }
}
