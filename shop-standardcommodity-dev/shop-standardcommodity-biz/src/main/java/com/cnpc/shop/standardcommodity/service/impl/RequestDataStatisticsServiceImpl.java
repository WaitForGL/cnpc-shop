package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.entity.SysRole;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.mapping.RemoteUserMdmMapService;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCatVO;
import com.cnpc.shop.standardcommodity.constant.OperationBatchConstant;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAdminUnauditedQueryDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestQueryDTO;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.OperationBatch;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.enums.OperateBatchStateEnum;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.mapper.OperationAuditMapper;
import com.cnpc.shop.standardcommodity.mapper.RequestDataStatisticsMapper;
import com.cnpc.shop.standardcommodity.query.OperationBatchDetailQuery;
import com.cnpc.shop.standardcommodity.query.OperationBatchQuery;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.service.OperationAuditService;
import com.cnpc.shop.standardcommodity.service.OperationBatchService;
import com.cnpc.shop.standardcommodity.service.RequestDataStatisticsService;
import com.cnpc.shop.standardcommodity.vo.datastatistics.*;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.provider.authentication.OAuth2AuthenticationDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.YearMonth;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * @author Created by liu2Yuan
 * @description 业务数据统计
 * @date Created in 2025/1/14 8:32
 * @modified by ***
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RequestDataStatisticsServiceImpl implements RequestDataStatisticsService {

    private final RemoteRoleService remoteRoleService;
    private final NeedsRequestMapper needsRequestMapper;
    private final RemoteDeptService remoteDeptService;
    private final RemoteUserMdmMapService remoteUserMdmMapService;
    private final OperationAuditMapper operationAuditMapper;
    private final RequestDataStatisticsMapper requestDataStatisticsMapper;
    private final NeedsRequestService needsRequestService;
    private final OperationAuditService operationAuditService;
    private final OperationBatchService operationBatchService;

    @Override
    public StatisticsRoleVO getStatisticsRole() {
        StatisticsRoleVO roleVo = new StatisticsRoleVO();
        roleVo.setRoleCode(CharSequenceUtil.EMPTY);
        roleVo.setRoleFlag(StandardCommodityConstant.ROLE_NO_FLAG);
        List<String> roleCodes = getRoleCodes();
        if (ObjectUtil.isEmpty(roleCodes)) {
            throw new ValidateCodeException("当前登陆人没有角色身份");
        }
        //角色判断
        //电商采购专员
        if (roleCodes.contains(StandardCommodityConstant.ROLE_DEMAND_REPORTER)) {
            roleVo.setRoleCode(StandardCommodityConstant.ROLE_DEMAND_REPORTER);
            roleVo.setRoleFlag(StandardCommodityConstant.ROLE_DEMAND_REPORTER_FLAG);
        }
        //电商采购管理员
        if (roleCodes.contains(StandardCommodityConstant.ROLE_ENTERPRISE_EC_ADMIN)) {
            roleVo.setRoleCode(StandardCommodityConstant.ROLE_ENTERPRISE_EC_ADMIN);
            roleVo.setRoleFlag(StandardCommodityConstant.ROLE_ENTERPRISE_EC_ADMIN_FLAG);
        }
        //电商运营专员
        if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_CLERK)) {
            roleVo.setRoleCode(StandardCommodityConstant.ROLE_OPERATION_CLERK);
            roleVo.setRoleFlag(StandardCommodityConstant.ROLE_OPERATION_CLERK_FLAG);
        }
        //电商运营管理员
        if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_MANAGER)) {
            roleVo.setRoleCode(StandardCommodityConstant.ROLE_OPERATION_MANAGER);
            roleVo.setRoleFlag(StandardCommodityConstant.ROLE_OPERATION_MANAGER_FLAG);
        }
        //组长单位
        if (roleCodes.contains(StandardCommodityConstant.ROLE_LEADER_UNIT)) {
            roleVo.setRoleCode(StandardCommodityConstant.ROLE_LEADER_UNIT);
            roleVo.setRoleFlag(StandardCommodityConstant.ROLE_LEADER_UNIT_FLAG);
        }
        //管理小组
        if (roleCodes.contains(StandardCommodityConstant.ROLE_MANAGEMENT_TEAM)) {
            roleVo.setRoleCode(StandardCommodityConstant.ROLE_MANAGEMENT_TEAM);
            roleVo.setRoleFlag(StandardCommodityConstant.ROLE_MANAGEMENT_TEAM_FLAG);
        }
        //物装管理部
        if (roleCodes.contains(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)) {
            roleVo.setRoleCode(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT);
            roleVo.setRoleFlag(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT_FLAG);
        }
        //运营复核岗
        if (roleCodes.contains(StandardCommodityConstant.ROLE_YUNYING_FUHE)) {
            roleVo.setRoleCode(StandardCommodityConstant.ROLE_YUNYING_FUHE);
            roleVo.setRoleFlag(StandardCommodityConstant.ROLE_YUNYING_FUHE_FLAG);
        }
        return roleVo;
    }

    @Override
    public DemandReporterStatisticsVO getDemandReporterStatisticsVO() {
        //统计初始化
        DemandReporterStatisticsVO statisticsVo = new DemandReporterStatisticsVO();
        statisticsVo.setSubmitSumCount(0);
        statisticsVo.setTemporaryCount(0);
        statisticsVo.setSubmitCount(0);
        statisticsVo.setPassCount(0);
        statisticsVo.setFailCount(0);
        statisticsVo.setCancelCount(0);
        //登陆人信息
        ShopUser shopUser = SecurityUtils.getUser();
        //查询所有填报数据
        List<NeedsRequest> needsRequests = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
                .eq(NeedsRequest::getCreatedBy, shopUser.getUsername())
        );
        if (ObjectUtil.isEmpty(needsRequests)) {
            return statisticsVo;
        }
        //过滤状态计数
        NeedsRequestQueryDTO query = new NeedsRequestQueryDTO();
        //提报总数（个）
        //暂存（个）
        query.setPageType("0");
        long temporaryCount = needsRequestService.getNeedsRequestPage(new Page<>(1, 1), query).getTotal();
        //已提交
        query = new NeedsRequestQueryDTO();
        query.setPageType("1");
        long submitCount = needsRequestService.getNeedsRequestPage(new Page<>(1, 1), query).getTotal();
        //已通过
        query = new NeedsRequestQueryDTO();
        query.setPageType("2");
        long passCount = needsRequestService.getNeedsRequestPage(new Page<>(1, 1), query).getTotal();
        //未通过
        query = new NeedsRequestQueryDTO();
        query.setPageType("3");
        long failCount = needsRequestService.getNeedsRequestPage(new Page<>(1, 1), query).getTotal();
        //已取消
        query = new NeedsRequestQueryDTO();
        query.setPageType("-2");
        long cancelCount = needsRequestService.getNeedsRequestPage(new Page<>(1, 1), query).getTotal();

        statisticsVo.setSubmitSumCount((int) (temporaryCount + submitCount + passCount + failCount + cancelCount));
        statisticsVo.setTemporaryCount((int) temporaryCount);
        statisticsVo.setSubmitCount((int) submitCount);
        statisticsVo.setPassCount((int) passCount);
        statisticsVo.setFailCount((int) failCount);
        statisticsVo.setCancelCount((int) cancelCount);
        return statisticsVo;
    }

    @Override
    public EnterpriseEcAdminStatisticsVO getEnterpriseEcAdminStatisticsVO() {
        //初始化
        EnterpriseEcAdminStatisticsVO statisticsVo = new EnterpriseEcAdminStatisticsVO();
        statisticsVo.setUnSubmittedCount(0);
        statisticsVo.setSubmittedCount(0);
        statisticsVo.setCancelCount(0);
        //过滤状态计数
        NeedsRequestQueryDTO query = new NeedsRequestQueryDTO();
        //未提交
        long unSubmittedCount = needsRequestService.getAdminUnauditedPage(new Page<>(1, 1), new NeedsRequestAdminUnauditedQueryDTO()).getTotal();
        //已提交
        query.setPageType("1");
        long submittedCount = needsRequestService.getAdminPage(new Page<>(1, 1), query).getTotal();
        //已取消
        query = new NeedsRequestQueryDTO();
        query.setPageType("2");
        long cancelCount = needsRequestService.getAdminPage(new Page<>(1, 1), query).getTotal();
        statisticsVo.setUnSubmittedCount((int) unSubmittedCount);
        statisticsVo.setSubmittedCount((int) submittedCount);
        statisticsVo.setCancelCount((int) cancelCount);
        return statisticsVo;
    }

    @Override
    public RoleOperationClerkStatisticsVO getRoleOperationClerkStatisticsVO() {
        //初始化
        long pendingCount = 0;
        long toBeDeterminedCount = 0;
        long reviewRejectedCount = 0;
        long secondDeduplicationCount = 0;
        long teamLeaderRejectedCount = 0;
        RoleOperationClerkStatisticsVO statisticsVo = new RoleOperationClerkStatisticsVO();
        //待审核
        OperationProductQuery query = new OperationProductQuery();
        pendingCount = operationAuditService.getOperationProductGroupPage(new Page<>(1, 1), query).getTotal();
        statisticsVo.setPendingCount((int) pendingCount);
        //特性值待定
        query = new OperationProductQuery();
        query.setPageType("4");
        toBeDeterminedCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        //复核驳回
        query = new OperationProductQuery();
        query.setPageType("6");
        reviewRejectedCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        //组长单位驳回
//        query = new OperationProductQuery();
//        query.setPageType("7");
//        teamLeaderRejectedCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        //二次排重
        OperationBatchQuery operationBatchQuery = new OperationBatchQuery();
        operationBatchQuery.setPageStatus(OperationBatchConstant.OPERATION_INSTITUTION_BUSINESS_STAFF_SECONDARY_DEDUPLICATION);
        secondDeduplicationCount = operationBatchService.pageList(new Page<>(1, 1), operationBatchQuery).getTotal();

        statisticsVo.setPendingCount((int) pendingCount);
        statisticsVo.setToBeDeterminedCount((int) toBeDeterminedCount);
        statisticsVo.setReviewRejectedCount((int) reviewRejectedCount);
        statisticsVo.setTeamLeaderRejectedCount((int) teamLeaderRejectedCount);
        statisticsVo.setSecondDeduplicationCount((int) secondDeduplicationCount);
        return statisticsVo;
    }

    @Override
    public RoleOperationAdminStatisticsVO getRoleOperationAdminStatisticsVO() {
        if (1 == 1) {
            return parallelRoleOperationAdminStatistics();
        }
        RoleOperationAdminStatisticsVO statisticsVo = new RoleOperationAdminStatisticsVO();
        long pendingCount = 0;
        long passCount = 0;
        long rejectedCount = 0;
        long disallowCount = 0;
        long announcementCount = 0;
        //过滤状态计数
        //待审核
        OperationProductQuery query = new OperationProductQuery();
        pendingCount = operationAuditService.getOperationProductGroupPage(new Page<>(1, 1), query).getTotal();
        //审核通过
        query = new OperationProductQuery();
        query.setPageType("1");
        passCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        //审核拒绝
        query = new OperationProductQuery();
        query.setPageType("2");
        rejectedCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        //审核驳回
        query = new OperationProductQuery();
        query.setPageType("3");
        disallowCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        //已公示商品
        announcementCount = operationAuditService.getAnnouncementProduct(new Page<>(1, 1), new OperationBatchDetailQuery()).getTotal();
        statisticsVo.setPendingCount((int) pendingCount);
        statisticsVo.setPassCount((int) passCount);
        statisticsVo.setRejectedCount((int) rejectedCount);
        statisticsVo.setDisallowCount((int) disallowCount);
        statisticsVo.setAnnouncementCount((int) announcementCount);
        return statisticsVo;
    }

    // 电商运营管理员-业务统计;并行执行5个查询，返回合并结果
    @SneakyThrows
    public RoleOperationAdminStatisticsVO parallelRoleOperationAdminStatistics() {
        RoleOperationAdminStatisticsVO statisticsVo = new RoleOperationAdminStatisticsVO();
        long pendingCount = 0;
        long passCount = 0;
        long rejectedCount = 0;
        long disallowCount = 0;
        long announcementCount = 0;
        // 建议使用自定义线程池（避免使用公共线程池带来的资源竞争）
        ExecutorService executor = Executors.newFixedThreadPool(5);
        //待审核
        OperationProductQuery query = new OperationProductQuery();
        // 在父线程捕获所有必要的上下文
        SecurityContext securityContext = SecurityContextHolder.getContext();
        // 获取访问令牌 - 使用更通用的方式
        String accessToken = getAccessTokenFromContext(securityContext);
        try {
            // 1. 提交并行任务
            CompletableFuture<Long> futureA = CompletableFuture.supplyAsync(() -> {
                setThreadAuth(securityContext, accessToken);
                return operationAuditService.getOperationProductGroupPage(new Page<>(1, 1), query).getTotal();
            }, executor);
            CompletableFuture<Long> futureB = CompletableFuture.supplyAsync(() -> {
                setThreadAuth(securityContext, accessToken);
                query.setPageType("1");
                return operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
            }, executor);
            CompletableFuture<Long> futureC = CompletableFuture.supplyAsync(() -> {
                setThreadAuth(securityContext, accessToken);
                //待审核
                OperationProductQuery query2 = new OperationProductQuery();
                query2.setPageType("2");
                return operationAuditService.getNeedsRequest(new Page<>(1, 1), query2).getTotal();
            }, executor);
            CompletableFuture<Long> futureD = CompletableFuture.supplyAsync(() -> {
                setThreadAuth(securityContext, accessToken);
                //待审核
                OperationProductQuery query3 = new OperationProductQuery();
                query3.setPageType("3");
                return operationAuditService.getNeedsRequest(new Page<>(1, 1), query3).getTotal();
            }, executor);
            CompletableFuture<Long> futureE = CompletableFuture.supplyAsync(() -> {
                setThreadAuth(securityContext, accessToken);
                return needsRequestMapper.selectAnnouncementProduct(new Page<>(1, 1), new OperationBatchDetailQuery()).getTotal();
            }, executor);

            // 2. 等待所有任务完成（不阻塞当前线程，可做其他操作）
            CompletableFuture<Void> allDone = CompletableFuture.allOf(futureA, futureB, futureC, futureD, futureE);
            // 3. 阻塞等待所有任务完成，并获取结果
            allDone.get();
            // 若需非阻塞，可使用whenComplete()回调
            pendingCount = futureA.get();
            passCount = futureB.get();
            rejectedCount = futureC.get();
            disallowCount = futureD.get();
            announcementCount = futureE.get();

            // 4. 处理合并结果
            log.info("所有查询完成，结果已合并。");
            statisticsVo.setPendingCount((int) pendingCount);
            statisticsVo.setPassCount((int) passCount);
            statisticsVo.setRejectedCount((int) rejectedCount);
            statisticsVo.setDisallowCount((int) disallowCount);
            statisticsVo.setAnnouncementCount((int) announcementCount);
        } finally {
            executor.shutdown(); // 关闭线程池
        }
        return statisticsVo;
    }

    private void setThreadAuth(SecurityContext securityContext, String accessToken) {
        // 将父线程的安全上下文绑定到当前子线程
        SecurityContextHolder.setContext(securityContext);
        // 创建最小化请求属性
        RequestAttributes mockAttributes = createMinimalRequestAttributes(accessToken);
        RequestContextHolder.setRequestAttributes(mockAttributes, true);
    }

    /**
     * 核心令牌获取方法
     *
     * @param securityContext 上下文请求
     */
    private String getAccessTokenFromContext(SecurityContext securityContext) {
        if (securityContext.getAuthentication() == null) {
            log.warn("安全上下文缺少认证信息");
            return null;
        }

        Object details = securityContext.getAuthentication().getDetails();

        if (details instanceof OAuth2AuthenticationDetails) {
            return ((OAuth2AuthenticationDetails) details).getTokenValue();
        }

        log.warn("无法从认证详情中提取令牌，详情类型: {}",
                details != null ? details.getClass().getName() : "null");
        return null;
    }

    /**
     * 最小化请求属性创建
     *
     * @param accessToken 认证
     */
    private RequestAttributes createMinimalRequestAttributes(String accessToken) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (accessToken != null) {
            request.addHeader("Authorization", "Bearer " + accessToken);
        }
        return new ServletRequestAttributes(request);
    }

    @Override
    public RoleLeaderUnitStatisticsVO getRoleLeaderUnitStatisticsVO() {
        RoleLeaderUnitStatisticsVO statisticsVo = new RoleLeaderUnitStatisticsVO();
        long pendingCount = 0;
        long passCount = 0;
        long disallowCount = 0;
        long pendingReviewCount = 0;
        long pendingJointReviewCount = 0;
        long pendingSubmitCount = 0;
        //过滤状态计数
        //待审核
        OperationProductQuery query = new OperationProductQuery();
        query.setPageType("36");
        pendingCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        //审核通过
        query = new OperationProductQuery();
        query.setPageType("33");
        passCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        //审核驳回
        query = new OperationProductQuery();
        query.setPageType("35");
        disallowCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();

        //待评审批次
        OperationBatchQuery operationBatchQuery = new OperationBatchQuery();
        operationBatchQuery.setListState("0");
        operationBatchQuery.setPageStatus("3");
        operationBatchQuery.setState("-1");
        pendingReviewCount = operationBatchService.pageList(new Page<>(1, 1), operationBatchQuery).getTotal();
        //待会审批次
        operationBatchQuery.setState("4");
        pendingJointReviewCount = operationBatchService.pageList(new Page<>(1, 1), operationBatchQuery).getTotal();
        //待提报批次
        operationBatchQuery.setState(null);
        pendingSubmitCount = operationBatchService.pageList(new Page<>(1, 1), operationBatchQuery).getTotal();
        statisticsVo.setPendingCount((int) pendingCount);
        statisticsVo.setPassCount((int) passCount);
        statisticsVo.setDisallowCount((int) disallowCount);
        statisticsVo.setPendingReviewCount((int) pendingReviewCount);
        statisticsVo.setPendingJointReviewCount((int) pendingJointReviewCount);
        statisticsVo.setPendingSubmitCount((int) pendingSubmitCount);
        return statisticsVo;
    }

    @Override
    public ReCheckStatisticsVO getReCheckStatisticsVO() {
        if (1 == 1) {
            return parallelReCheckStatistics();
        }
        ReCheckStatisticsVO statisticsVo = new ReCheckStatisticsVO();
        long pendingCount = 0;
        long passCount = 0;
        long disallowCount = 0;

        //过滤状态计数
        //待审核
        OperationProductQuery query = new OperationProductQuery();
        query.setPageType("20");
        pendingCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        //审核通过
        query = new OperationProductQuery();
        query.setPageType("21");
        passCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        //审核驳回
        query = new OperationProductQuery();
        query.setPageType("22");
        disallowCount = operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
        statisticsVo.setPendingCount((int) pendingCount);
        statisticsVo.setPassCount((int) passCount);
        statisticsVo.setDisallowCount((int) disallowCount);
        return statisticsVo;
    }

    // 运营复核岗-业务统计;并行执行三个查询，返回合并结果
    @SneakyThrows
    public ReCheckStatisticsVO parallelReCheckStatistics() {
        ReCheckStatisticsVO statisticsVo = new ReCheckStatisticsVO();
        long pendingCount = 0;
        long passCount = 0;
        long disallowCount = 0;
        // 建议使用自定义线程池（避免使用公共线程池带来的资源竞争）
        ExecutorService executor = Executors.newFixedThreadPool(3);
        //待审核
        try {
            // 1. 提交三个并行任务
            CompletableFuture<Long> futureA = CompletableFuture.supplyAsync(() -> {
                OperationProductQuery query = new OperationProductQuery();
                query.setPageType("20");
                return operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
            }, executor);

            CompletableFuture<Long> futureB = CompletableFuture.supplyAsync(() -> {
                OperationProductQuery query = new OperationProductQuery();
                query.setPageType("21");
                return operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
            }, executor);

            CompletableFuture<Long> futureC = CompletableFuture.supplyAsync(() -> {
                OperationProductQuery query = new OperationProductQuery();
                query.setPageType("22");
                return operationAuditService.getNeedsRequest(new Page<>(1, 1), query).getTotal();
            }, executor);
            // 2. 等待所有任务完成（不阻塞当前线程，可做其他操作）
            CompletableFuture<Void> allDone = CompletableFuture.allOf(futureA, futureB, futureC);
            // 3. 阻塞等待所有任务完成，并获取结果
            allDone.get();
            // 若需非阻塞，可使用whenComplete()回调
            pendingCount = futureA.get();
            passCount = futureB.get();
            disallowCount = futureC.get();

            // 4. 处理合并结果
            log.info("所有查询完成，结果已合并。计数分别{} {} {}", pendingCount, passCount, disallowCount);
            statisticsVo.setPendingCount((int) pendingCount);
            statisticsVo.setPassCount((int) passCount);
            statisticsVo.setDisallowCount((int) disallowCount);
        } finally {
            executor.shutdown(); // 关闭线程池
        }
        return statisticsVo;
    }

    @Override
    public ManagementTeamStatisticsVO getManagementTeamStatisticsVO() {
        ManagementTeamStatisticsVO statisticsVo = new ManagementTeamStatisticsVO();
        long pendingCount = 0;
        long reviewedCount = 0;
        //过滤状态计数
        //待评审
        OperationBatchQuery operationBatchQuery = new OperationBatchQuery();
        operationBatchQuery.setPageStatus("4");
        operationBatchQuery.setListState("0");
        pendingCount = operationBatchService.pageList(new Page<>(1, 1), operationBatchQuery).getTotal();
        //已评审
        operationBatchQuery.setListState("1");
        reviewedCount = operationBatchService.pageList(new Page<>(1, 1), operationBatchQuery).getTotal();
        statisticsVo.setPendingCount((int) pendingCount);
        statisticsVo.setReviewedCount((int) reviewedCount);
        return statisticsVo;
    }

    @Override
    public EquipmentDeptStatisticsVO getEquipmentDeptStatisticsVO() {
        EquipmentDeptStatisticsVO statisticsVo = new EquipmentDeptStatisticsVO();
        long announcingCount = 0;
        long announcedCount = 0;
        long disallowCount = 0;
        //过滤状态计数
        //公示结果待执行
        OperationBatchQuery operationBatchQuery = new OperationBatchQuery();
        operationBatchQuery.setPageStatus("5");
        announcingCount = operationBatchService.count(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_SUBMITTED.getCode())
        );
        //公示结果已执行
        announcedCount = operationBatchService.count(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_COMPLETED.getCode())
        );
        //已驳回
        operationBatchQuery.setState(OperateBatchStateEnum.BATCH_STATE_SEND_BACK.getCode());
        disallowCount = operationBatchService.pageList(new Page<>(1, 1), operationBatchQuery).getTotal();
        statisticsVo.setAnnouncingCount((int) announcingCount);
        statisticsVo.setAnnouncedCount((int) announcedCount);
        statisticsVo.setDisallowCount((int) disallowCount);
        return statisticsVo;
    }

    @Override
    public List<DemandReporterMonthlyVO> getDemandReporterMonthly() {
        List<DemandReporterMonthlyVO> monthlyVoList;
        monthlyVoList = requestDataStatisticsMapper.getDemandReporterMonthly(SecurityUtils.getUser().getUsername(), null);
        //补充空缺月份
        return fillMonthVoList(monthlyVoList);
    }

    @Override
    public List<DemandReporterMonthlyVO> getEnterpriseEcAdminMonthly() {
        List<DemandReporterMonthlyVO> monthlyVoList;
        //获取所属二级单位下的部门
        List<SysDept> deptList = getBranchDept();
        List<Integer> deptIds = deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
        monthlyVoList = requestDataStatisticsMapper.getDemandReporterMonthlyAdmin(null, deptIds);
        //补充空缺月份
        return fillMonthVoList(monthlyVoList);
    }

    @Override
    public List<DemandReporterMonthlyVO> getRoleOperationClerkMonthly() {
        List<DemandReporterMonthlyVO> monthlyVoList;
        //获取负责的mdm分类编码
        List<String> mdmCatCodes = getUserMdmCode();
        monthlyVoList = requestDataStatisticsMapper.getRoleOperationClerkMonthly(SecurityUtils.getUser().getId().toString(), mdmCatCodes);
        //补充空缺月份
        return fillMonthVoList(monthlyVoList);
    }

    @Override
    public List<DemandReporterMonthlyVO> getRoleOperationAdminMonthly() {
        List<DemandReporterMonthlyVO> monthlyVoList;
        monthlyVoList = requestDataStatisticsMapper.getRoleOperationClerkMonthlyAdmin(null);
        //补充空缺月份
        return fillMonthVoList(monthlyVoList);
    }

    @Override
    public List<DemandReporterMonthlyVO> getRoleLeaderUnitMonthly() {
        List<DemandReporterMonthlyVO> monthlyVoList;
        monthlyVoList = requestDataStatisticsMapper.getRoleLeaderUnitMonthly();
        //补充空缺月份
        return fillMonthVoList(monthlyVoList);
    }

    @Override
    public List<DemandReporterMonthlyVO> getRoleManagementTeamMonthly() {
        List<DemandReporterMonthlyVO> monthlyVoList;
        monthlyVoList = requestDataStatisticsMapper.getRoleManagementTeamMonthly(SecurityUtils.getUser().getUsername());
        //补充空缺月份
        return fillMonthVoList(monthlyVoList);
    }

    @Override
    public List<DemandReporterMonthlyVO> getRoleYunyingFuheMonthly() {
        List<DemandReporterMonthlyVO> monthlyVoList;
        monthlyVoList = requestDataStatisticsMapper.getRoleYunyingFuheMonthly(SecurityUtils.getUser().getUsername());
        //补充空缺月份
        return fillMonthVoList(monthlyVoList);
    }

    @Override
    public List<DemandReporterMonthlyVO> getRoleEquipmentManagementMonthly() {
        List<DemandReporterMonthlyVO> monthlyVoList;
        monthlyVoList = requestDataStatisticsMapper.getRoleEquipmentManagementMonthly();
        //补充空缺月份
        return fillMonthVoList(monthlyVoList);
    }

    /**
     * 补充空白月份数据
     *
     * @param originMonthList 月份统计列表
     * @return list
     */
    private List<DemandReporterMonthlyVO> fillMonthVoList(List<DemandReporterMonthlyVO> originMonthList) {
        List<DemandReporterMonthlyVO> monthlyVos = new ArrayList<>();
        if (ObjectUtil.isEmpty(originMonthList)) {
            return originMonthList;
        }
        // 使用 Stream 流来找出最小对象
        Optional<DemandReporterMonthlyVO> minMonthOptional = originMonthList.stream()
                .min((obj1, obj2) -> {
                    String field1 = obj1.getMonthStr();
                    String field2 = obj2.getMonthStr();
                    return field1.compareTo(field2);
                });
        String startMonth = CharSequenceUtil.EMPTY;
        if (minMonthOptional.isPresent()) {
            startMonth = minMonthOptional.get().getMonthStr();
        }
        // 使用 Stream 流来找出最大对象
        Optional<DemandReporterMonthlyVO> maxMonthOptional = originMonthList.stream()
                .max((obj1, obj2) -> {
                    String field1 = obj1.getMonthStr();
                    String field2 = obj2.getMonthStr();
                    return field1.compareTo(field2);
                });
        String endMonth = CharSequenceUtil.EMPTY;
        if (maxMonthOptional.isPresent()) {
            endMonth = maxMonthOptional.get().getMonthStr();
        }
        // 起始年月
        YearMonth start = YearMonth.parse(startMonth);
        // 结束年月
        YearMonth end = YearMonth.parse(endMonth);
        // 存储月份的列表
        List<YearMonth> months = new ArrayList<>();
        // 从起始年月开始添加，直到结束年月
        while (!start.isAfter(end)) {
            months.add(start);
            // 增加一个月
            start = start.plusMonths(1);
        }
        // 打印结果
        for (YearMonth month : months) {
            DemandReporterMonthlyVO monthlyVo = new DemandReporterMonthlyVO();
            monthlyVo.setMonthStr(month.toString());
            monthlyVo.setCount(0);
            monthlyVos.add(monthlyVo);
        }
        //遍历匹配月份
        Map<String, Integer> originMontMap = originMonthList.stream().collect(Collectors.toMap(DemandReporterMonthlyVO::getMonthStr, DemandReporterMonthlyVO::getCount));
        monthlyVos.forEach(m -> {
            Integer count = originMontMap.get(m.getMonthStr());
            if (ObjectUtil.isNotNull(count)) {
                m.setCount(count);
            }
        });
        return monthlyVos;
    }

    private List<String> getRoleCodes() {
        //获取角色id列表
        List<Integer> roleIds = SecurityUtils.getRoles();
        //获取角色列表
        List<SysRole> roles = remoteRoleService.getRoleListByIds(roleIds, SecurityConstants.FROM_IN).getData();
        //角色编码集
        return roles.stream().map(SysRole::getRoleCode).collect(Collectors.toList());
    }

    private List<SysDept> getBranchDept() {
        R<List<SysDept>> deptResult = remoteDeptService.getBelongBureauDeptBranchDept(SecurityUtils.getUser().getDeptId(), SecurityConstants.FROM_IN);
        if (deptResult == null || CommonConstants.FAIL.equals(deptResult.getCode())) {
            throw new ValidateCodeException("部门数据有问题!");
        }
        List<SysDept> deptList = deptResult.getData();
        if (deptList.isEmpty()) {
            throw new ValidateCodeException("部门数据为空!");
        }
        return deptResult.getData();
    }

    private List<String> getUserMdmCode() {
        List<MdmCatVO> mdmCatVOList = remoteUserMdmMapService.getListByUserId(SecurityUtils.getUser().getId(), SecurityConstants.FROM_IN).getData();
        if (null == mdmCatVOList || mdmCatVOList.isEmpty()) {
            throw new ValidateCodeException("该用户没有配置mdm分类");
        }
        return mdmCatVOList.stream().map(MdmCatVO::getCatCode).collect(Collectors.toList());
    }
}
