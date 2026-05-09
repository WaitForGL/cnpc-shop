package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.RemoteCategoryService;
import com.cnpc.shop.mdgcode.api.feign.RemoteMdmCategoryService;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestQueryDTO;
import com.cnpc.shop.standardcommodity.dto.operationpre.ImportOperationPreAudit;
import com.cnpc.shop.standardcommodity.dto.operationpre.ImportOperationPreAuditResult;
import com.cnpc.shop.standardcommodity.dto.operationpre.OperationPreAuditDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.handler.ExportDataValidationHandler;
import com.cnpc.shop.standardcommodity.handler.ListProperty;
import com.cnpc.shop.standardcommodity.listener.ExcelBatchReadListener;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.query.OperationProductPreQuery;
import com.cnpc.shop.standardcommodity.query.ProcessRecordDistinctQuery;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.vo.InnerReviewTeamUserVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedRequestMergedVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import com.cnpc.shop.standardcommodity.vo.operationpre.PreAuditAfterExportVO;
import com.cnpc.shop.standardcommodity.vo.operationpre.PreAuditExportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OperationAuditPreLevelServiceImpl implements OperationAuditPreLevelService {

    private final NeedsRequestService needsRequestService;

    private final NeedsRequestMapper needsRequestMapper;

    private final RemoteRoleService remoteRoleService;

    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;

    private final RemoteDeptService remoteDeptService;

    private final RemoteCategoryService remoteCategoryService;

    private final RemoteMdmCategoryService remoteMdmCategoryService;

    private final ProcessAuditRecordMapper processAuditRecordMapper;
    private final OperationAuditMapper operationAuditMapper;
    private final OperationAuditService operationAuditService;
    private final ProcessAuditRecordService processAuditRecordService;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;
    private final CategoryReviewTeamUserMapper categoryReviewTeamUserMapper;
    private final CategoryReviewTeamService categoryReviewTeamService;
    private final AuditReferencePriceMapper auditReferencePriceMapper;

    private final CategoryReviewTeamMapper categoryReviewTeamMapper;

    private static final String EXCEL_SUFFIX = ".xlsx";
    private static final String APPLICATION_FORM = "采购申请表";
    private static final Integer LEVEL_THREE = 3;
    private static final Integer LEVEL_TWO = 2;

    @Override
    public IPage getPage(Page<NeedsRequestListVO> page, NeedsRequestQueryDTO query) {
        if(ObjectUtil.isNotEmpty(query.getProcessStartTime()) && ObjectUtil.isNotEmpty(query.getProcessEndTime())){
            NeedRequestAuditEnum enterpriseStatePass = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_PASS;
            query.setAuditStatus(enterpriseStatePass.getCode());
        }
        Page<NeedsRequestListVO> needsRequestPage = getNeedsRequest(page, query);
        List<Long> preIds = needsRequestPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>();
        if (!preIds.isEmpty()) {
            List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                    .in(NeedsRequestThirdProduct::getNeedsRequestId, preIds));
            if (!products.isEmpty()) {
                map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
            }
        }
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        //处理
        return needsRequestPage.convert(e -> {
            if (productMap.get(e.getId()) != null) {//设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            return e;
        });
    }

    public Page<NeedsRequestListVO> getNeedsRequest(Page<NeedsRequestListVO> page, NeedsRequestQueryDTO query) {
        //电商管理员合并
        query.setMergeLevel(MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode());
        //是否查询合并
        query.setQueryMerge(WhetherEnum.YES.getCode());
        List<String> mdgTopCodes = categoryReviewTeamService.queryMdgTopCodeListByUserName(SecurityUtils.getUser().getUsername());
        if (ObjectUtil.isEmpty(mdgTopCodes)) {
            throw new ValidateCodeException("当前用户未配置采购品类，请配置后重试！");
        }
        String[] status;
        switch (query.getPageType()) {
            // 未审核
            case "0":
                //补充查询条件
                fillQuery(query);
                //设置mdg大类
                query.setMdgTopCodes(mdgTopCodes);
                //设置查询层级
                List<Integer> levels = getUserLevel();
                if (ObjectUtil.isEmpty(levels)) {
                    return page;
                }
                query.setUndertakerPreReviewLevels(levels);
                if (levels.contains(LEVEL_TWO)) {
                    // 复核
                    status = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(),
                    NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS.getCode(),};
                } else {
                    status = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode()};
                }
                query.setEqStatuses(Arrays.asList(status));
                query.setUndertakerPreReviewState(NeedRequestLevelAuditEnum.UNAUDITED.getCode());
                break;
            // 已通过
            case "1":
                String[] recordAuditStatuses = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS.getCode()};
                query.setRecordAuditor(SecurityUtils.getUser().getUsername());
                query.setRecordAuditStatuses(Arrays.asList(recordAuditStatuses));
                // 查询已通过,2026/3/20日添加，因复审与备案审核顺序变换，导致审核层级从1-2-3，变为1-3-2。为了兼容历史已通过数据能够查询到，添加此标识
                query.setQueryAlreadyPassedFlag("1");
//                //设置查询层级
//                query.setUndertakerPreReviewLevels(Collections.singletonList(3));
                break;
            // 已驳回
            case "2":
                status = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode()};
                query.setEqStatuses(Arrays.asList(status));
                query.setUndertakerPreReviewUserName(SecurityUtils.getUser().getUsername());
                break;
            default:
                throw new ValidateCodeException("分页类型参数不能为空！");
        }
        //查询商品信息
        Page<NeedsRequestListVO> result = needsRequestMapper.getOperationAuditPreLevelPage(page, query);
        updateState(result.getRecords());
        //补充审批部门的公司
        needsRequestService.getAuditRecordInfo(result.getRecords());
        return result;
    }

    public void updateState(List<NeedsRequestListVO> needsRequests) {
        for (NeedsRequestListVO needsRequest : needsRequests) {
            if (StringUtils.isNotBlank(needsRequest.getRecordAuditState()) && !needsRequest.getRecordAuditState().equals(needsRequest.getSubmitState())) {
                needsRequest.setSubmitState(needsRequest.getRecordAuditState());
            }
        }
    }

    public void fillQuery(NeedsRequestQueryDTO query) {
        //设置要需要多级审核的条件
        query.setWhetherUndertakerPreReview(WhetherEnum.YES.getCode());
    }

    public List<Integer> getUserLevel() {
        List<CategoryReviewTeamUser> users = categoryReviewTeamUserMapper.selectList(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .eq(CategoryReviewTeamUser::getUserId, SecurityUtils.getUser().getId())
                .ge(CategoryReviewTeamUser::getReviewLevel, 2)
                .last("limit 1")
        );
        return users.stream().map(CategoryReviewTeamUser::getReviewLevel).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean passNeedRequest(OperationPreAuditDTO dto) {
        //查询当前用户配置信息
        InnerReviewTeamUserVO innerReviewTeamUserVO = isMaxLevel();
        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
                .in(OperationAudit::getNeedsRequestId, dto.getNeedsRequestIds())
                .eq(OperationAudit::getUndertakerPreReviewState, NeedRequestLevelAuditEnum.UNAUDITED.getCode())
                .eq(OperationAudit::getUndertakerPreReviewLevel, innerReviewTeamUserVO.getReviewLevel())
        );
        if (auditList.size() != dto.getNeedsRequestIds().size()) {
            throw new ValidateCodeException("数据已过期，请刷新后重新后重试");
        }
        // 备审
        if (LEVEL_THREE.equals(innerReviewTeamUserVO.getReviewLevel())) {
            //批量更新
            OperationAudit auditMaxLevelUpdate = new OperationAudit();
            auditMaxLevelUpdate.setAuditTime(LocalDateTime.now());
            auditMaxLevelUpdate.setUndertakerPreReviewLevel(LEVEL_TWO);
            auditMaxLevelUpdate.setUndertakerPreReviewUserName(SecurityUtils.getUser().getUsername());
            auditMaxLevelUpdate.setUndertakerPreReviewFullName(SecurityUtils.getUser().getFullname());
            auditMaxLevelUpdate.setUndertakerPreReviewTime(LocalDateTime.now());
            //更新数据库
            updateLevelAudit(auditMaxLevelUpdate, auditList, LEVEL_THREE);
        }
        // 复核
        if (LEVEL_TWO.equals(innerReviewTeamUserVO.getReviewLevel())) {
            OperationAudit auditUpdate = new OperationAudit();
            auditUpdate.setAuditTime(LocalDateTime.now());
            auditUpdate.setUndertakerPreReviewState(NeedRequestLevelAuditEnum.PASSED.getCode());
            auditUpdate.setUndertakerPreReviewUserName(SecurityUtils.getUser().getUsername());
            auditUpdate.setUndertakerPreReviewFullName(SecurityUtils.getUser().getFullname());
            auditUpdate.setUndertakerPreReviewTime(LocalDateTime.now());
            updateLevelAudit(auditUpdate, auditList, LEVEL_TWO);
        }
        //查询自己合并的提报id
        List<NeedsRequestMerge> merges = needsRequestMergeMapper.selectList(Wrappers.<NeedsRequestMerge>lambdaQuery()
                .eq(NeedsRequestMerge::getMergeLevel, MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode())
                .in(NeedsRequestMerge::getMainNeedRequestId, dto.getNeedsRequestIds()));
        List<Long> requestIds = merges.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        List<Long> allRequestId = new ArrayList<>(dto.getNeedsRequestIds());
        allRequestId.addAll(requestIds);
        //整理id与type的对应关系
        Map<Long, Integer> businessIdTypeMap = auditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, OperationAudit::getUndertakerPreReviewLevel));
        merges.forEach(merge -> {
            Integer type = businessIdTypeMap.get(merge.getMainNeedRequestId());
            if (null != type) {
                businessIdTypeMap.put(merge.getMergedNeedRequestId(), type);
            }
        });
        NeedRequestAuditEnum auditEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_PASS;
        if (LEVEL_THREE.equals(innerReviewTeamUserVO.getReviewLevel())) {
            auditEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_PASS;
        }
        //根据当前登录人查询对应审核组名称
        CategoryReviewTeam currentUserReviewTeam = getCurrentUserReviewTeam();
        processAuditRecordService.insertAuditRecordListByGroup(allRequestId, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                auditEnum.getCode(), auditEnum.getDesc(), businessIdTypeMap,currentUserReviewTeam);
        return Boolean.TRUE;
    }

    /**
     * 获取当前登录用户的审核团队信息
     */
    public CategoryReviewTeam getCurrentUserReviewTeam() {
        // 1. 查询当前登录用户所在的审核团队关系
        CategoryReviewTeamUser user = categoryReviewTeamUserMapper.selectOne(
                Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                        .eq(CategoryReviewTeamUser::getUserId, SecurityUtils.getUser().getId())
                        .last("limit 1")
        );

        // 如果用户没有关联审核团队，返回null
        if (user == null || user.getReviewTeamId() == null) {
            return null;
        }

        // 2. 根据审核团队ID查询对应的审核团队信息
        return categoryReviewTeamMapper.selectById(user.getReviewTeamId());
    }

    public void updateLevelAudit(OperationAudit auditUpdate, List<OperationAudit> list, Integer level) {
        //更新数据库
        int lessNum = operationAuditMapper.update(auditUpdate, Wrappers.<OperationAudit>lambdaUpdate()
                .in(OperationAudit::getId, list.stream().map(OperationAudit::getId).collect(Collectors.toList()))
                .eq(OperationAudit::getUndertakerPreReviewLevel, level)
                .eq(OperationAudit::getUndertakerPreReviewState, NeedRequestLevelAuditEnum.UNAUDITED.getCode())
        );
        if (lessNum != list.size()) {
            throw new ValidateCodeException("更新失败，请刷新后重试！");
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean rejectNeedRequest(OperationPreAuditDTO dto) {
        //查询当前用户配置信息
        InnerReviewTeamUserVO innerReviewTeamUserVO = isMaxLevel();
        //查询提报信息
        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
                .in(OperationAudit::getNeedsRequestId, dto.getNeedsRequestIds())
                .eq(OperationAudit::getUndertakerPreReviewState, NeedRequestLevelAuditEnum.UNAUDITED.getCode())
                .eq(OperationAudit::getUndertakerPreReviewLevel, innerReviewTeamUserVO.getReviewLevel())
        );
        if (auditList.size() != dto.getNeedsRequestIds().size()) {
            throw new ValidateCodeException("数据不存在");
        }
        //查询自己合并的提报id
        List<NeedsRequestMerge> merges = needsRequestMergeMapper.selectList(Wrappers.<NeedsRequestMerge>lambdaQuery()
                .eq(NeedsRequestMerge::getMergeLevel, MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode())
                .in(NeedsRequestMerge::getMainNeedRequestId, dto.getNeedsRequestIds()));
        List<Long> requestIds = merges.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        List<Long> allRequestId = new ArrayList<>(dto.getNeedsRequestIds());
        allRequestId.addAll(requestIds);
        if (LEVEL_TWO.equals(innerReviewTeamUserVO.getReviewLevel())) {
            // 复审
            rejectNeedRequest(dto, allRequestId, auditList, merges);
        } else if (LEVEL_THREE.equals(innerReviewTeamUserVO.getReviewLevel())) {
            // 备审
            rejectNeedRequestMax(dto, allRequestId, auditList, merges);
        }
        return Boolean.TRUE;
    }

    public void rejectNeedRequest(OperationPreAuditDTO dto, List<Long> allRequestId, List<OperationAudit> auditList, List<NeedsRequestMerge> merges) {
        //变更字段
        NeedsRequest updateNeedsRequest = new NeedsRequest();
        updateNeedsRequest.setSubmitState(NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode());
        //更新数据库
        int num = needsRequestMapper.update(updateNeedsRequest, Wrappers.lambdaUpdate(NeedsRequest.class)
                .in(NeedsRequest::getId, allRequestId)
                .in(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode())
        );
        if (num != allRequestId.size()) {
            throw new ValidateCodeException("更新失败，请刷新后重试！");
        }

        //批量更新
        OperationAudit audit = new OperationAudit();
        audit.setAuditTime(LocalDateTime.now());
        audit.setUndertakerPreReviewState(NeedRequestLevelAuditEnum.REJECTED.getCode());
        audit.setUndertakerPreReviewUserName(SecurityUtils.getUser().getUsername());
        audit.setUndertakerPreReviewFullName(SecurityUtils.getUser().getFullname());
        audit.setUndertakerPreReviewTime(LocalDateTime.now());
        audit.setUndertakerPreReviewDoubt(WhetherEnum.YES.getCode());
        //更新数据库
        operationAuditMapper.update(audit, Wrappers.<OperationAudit>lambdaUpdate()
                .in(OperationAudit::getNeedsRequestId, dto.getNeedsRequestIds())
        );
        //整理id与type的对应关系
        Map<Long, Integer> businessIdTypeMap = auditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, OperationAudit::getUndertakerPreReviewLevel));
        merges.forEach(merge -> {
            Integer type = businessIdTypeMap.get(merge.getMainNeedRequestId());
            if (null != type) {
                businessIdTypeMap.put(merge.getMergedNeedRequestId(), type);
            }
        });
        //获取当前登陆人对应审核组信息
        CategoryReviewTeam currentUserReviewTeam = getCurrentUserReviewTeam();
        processAuditRecordService.insertAuditRecordListByGroup(allRequestId, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getDesc(), businessIdTypeMap,currentUserReviewTeam);
    }


    public void rejectNeedRequestMax(OperationPreAuditDTO dto, List<Long> allRequestId, List<OperationAudit> auditList, List<NeedsRequestMerge> merges) {
//        List<NeedsRequest> needsRequests = needsRequestMapper.selectBatchIds(dto.getNeedsRequestIds());
//        //提报信息不为空
//        if (!needsRequests.isEmpty()) {
//            //变更字段
//            NeedsRequest updateNeedsRequest = new NeedsRequest();
//            updateNeedsRequest.setSubmitState(NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode());
//            //更新数据库
//            int num = needsRequestMapper.update(updateNeedsRequest, Wrappers.lambdaUpdate(NeedsRequest.class)
//                    .in(NeedsRequest::getId, allRequestId)
//                    .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode())
//            );
//            if (num != allRequestId.size()) {
//                throw new ValidateCodeException("更新失败，请刷新后重试！");
//            }

            //批量更新
            OperationAudit audit = new OperationAudit();
            audit.setAuditTime(LocalDateTime.now());
            audit.setUndertakerPreReviewLevel(LEVEL_TWO);
//            audit.setUndertakerPreReviewState(NeedRequestLevelAuditEnum.REJECTED.getCode());
            audit.setUndertakerPreReviewUserName(SecurityUtils.getUser().getUsername());
            audit.setUndertakerPreReviewFullName(SecurityUtils.getUser().getFullname());
            audit.setUndertakerPreReviewTime(LocalDateTime.now());
//            audit.setUndertakerPreReviewDoubt(WhetherEnum.YES.getCode());
            //更新数据库
            operationAuditMapper.update(audit, Wrappers.<OperationAudit>lambdaUpdate()
                    .in(OperationAudit::getNeedsRequestId, dto.getNeedsRequestIds())
            );
            //整理id与type的对应关系
            Map<Long, Integer> businessIdTypeMap = auditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, OperationAudit::getUndertakerPreReviewLevel));
            merges.forEach(merge -> {
                Integer type = businessIdTypeMap.get(merge.getMainNeedRequestId());
                if (null != type) {
                    businessIdTypeMap.put(merge.getMergedNeedRequestId(), type);
                }
            });
            //获取当前登陆人审核组信息
            CategoryReviewTeam currentUserReviewTeam = getCurrentUserReviewTeam();
            processAuditRecordService.insertAuditRecordListByGroup(allRequestId, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                    NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS.getDesc(), businessIdTypeMap,currentUserReviewTeam);
//        }

    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public ImportOperationPreAuditResult importAudit(MultipartFile file) throws Exception {
        InnerReviewTeamUserVO innerReviewTeamUserVO = isMaxLevel();
        ImportOperationPreAuditResult importResult = new ImportOperationPreAuditResult();
        List<ImportOperationPreAudit> failList = new ArrayList<>();
        //处理数据
        List<ProcessAuditRecord> logs = new ArrayList<>();
        //处理超时数据
        List<NeedsRequest> updateNeedsRequests = new ArrayList<>();
        List<OperationAudit> updateOperations = new ArrayList<>();
        // 使用EasyExcel进行读取，注册分页读取监听器
        List<Integer> successList = new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            EasyExcelFactory.read(inputStream, ImportOperationPreAudit.class, new ExcelBatchReadListener<ImportOperationPreAudit>(dataList -> {
                successList.add(dataList.size());
                for (int i = dataList.size() - 1; i >= 0; i--) {
                    ImportOperationPreAudit overdueOrderImport = dataList.get(i);
                    //校验必填项
                    String errorMsg = checkRequireColumn(overdueOrderImport, innerReviewTeamUserVO);
                    if (StringUtils.isNotBlank(errorMsg)) {
                        overdueOrderImport.setErrorMsg(errorMsg);
                        failList.add(overdueOrderImport);
                        dataList.remove(i);
                    }
                }
                if (dataList.isEmpty()) {
                    return;
                }
                processData(dataList, updateNeedsRequests, updateOperations, failList, logs, innerReviewTeamUserVO);
            })).sheet().doRead();
            if (ObjectUtil.isEmpty(failList)) {
                //更新数据
                if (!updateNeedsRequests.isEmpty()) {
                    needsRequestService.updateBatchById(updateNeedsRequests);
                }
                //更新数据
                if (!updateOperations.isEmpty()) {
                    operationAuditService.updateBatchById(updateOperations);
                }
                //更新数据
                if (!logs.isEmpty()) {
                    //获取当前登陆人对应审核组信息
                    CategoryReviewTeam currentUserReviewTeam = getCurrentUserReviewTeam();
                    //设置审核组名称以及审核组id
                    if (ObjectUtil.isNotEmpty(currentUserReviewTeam)) {
                        for (ProcessAuditRecord log : logs) {
                            log.setReviewTeamId(currentUserReviewTeam.getId());
                            log.setCategoryReviewTeamName(currentUserReviewTeam.getTeamName());
                        }
                    }
                    //设置审核记录
                    processAuditRecordService.saveBatch(logs);
                }
                importResult.setSuccessSize(successList.isEmpty() ? 0 : successList.stream().mapToInt(Integer::intValue).sum());
            } else {
                importResult.setSuccessSize(0);
            }
            importResult.setFailSize(failList.size());
            importResult.setErrorList(failList);
        } catch (Exception e) {
            log.info(e.getMessage(),e);
            throw e;
        }
        return importResult;
    }

    public String checkRequireColumn(ImportOperationPreAudit importOperationPreAudit, InnerReviewTeamUserVO innerReviewTeamUserVO) {
        String errorMsg = "";
        if (StringUtils.isBlank(importOperationPreAudit.getPurchaseRecord())) {
            errorMsg += "提报单号不能为空!";
        }
        if (LEVEL_TWO.equals(innerReviewTeamUserVO.getReviewLevel())) {
            String auditResultCode = OperationPreAuditFirstResultEnum.getCodeByDesc(importOperationPreAudit.getUndertakerPreAuditResult());
            if (StringUtils.isBlank(auditResultCode)) {
                errorMsg += "审核结果不能为空!";
            } else if (!OperationPreAuditFirstResultEnum.PASS.getDesc().equals(importOperationPreAudit.getUndertakerPreAuditResult()) && StringUtils.isBlank(importOperationPreAudit.getUndertakerPreAuditRemark())) {
                errorMsg += "审核结果是驳回时，审核意见不能为空!";
            }
        } else {
            String auditResultCode = OperationPreAuditSecondResultEnum.getCodeByDesc(importOperationPreAudit.getUndertakerPreAuditResult());
            if (StringUtils.isBlank(auditResultCode)) {
                errorMsg += "审核结果不能为空!";
            } else if (!OperationPreAuditSecondResultEnum.AGREE.getDesc().equals(importOperationPreAudit.getUndertakerPreAuditResult()) && StringUtils.isBlank(importOperationPreAudit.getUndertakerPreAuditRemark())) {
                errorMsg += "审核结果是" + OperationPreAuditSecondResultEnum.DISAGREE.getDesc() + "时，审核意见不能为空!";
            }
        }
        return errorMsg;
    }

    public void processData(List<ImportOperationPreAudit> dataList, List<NeedsRequest> updateNeedsRequests, List<OperationAudit> updateOperations,
                            List<ImportOperationPreAudit> failList, List<ProcessAuditRecord> logs, InnerReviewTeamUserVO innerReviewTeamUserVO) {
        //1.查询所有的需求提报主表
        List<String> purchaseRecords = dataList.stream().map(ImportOperationPreAudit::getPurchaseRecord).collect(Collectors.toList());
        List<NeedsRequest> needsRequests = needsRequestMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class)
                .in(NeedsRequest::getPurchaseRecord, purchaseRecords));
        Map<String, NeedsRequest> needRequestMap = needsRequests.stream().collect(Collectors.toMap(NeedsRequest::getPurchaseRecord, Function.identity()));

        //2.根据提报id查询合并前的商品id
        List<Long> needRequestIds = needsRequests.stream().map(NeedsRequest::getId).collect(Collectors.toList());
        List<NeedRequestMergedVO> needRequestMergedList = needsRequestMergeMapper.selectNeedRequestId(needRequestIds);
        Map<Long, NeedRequestMergedVO> mergedMap = needRequestMergedList.stream().collect(Collectors.toMap(a -> Long.parseLong(a.getAinNeedRequestId()), Function.identity(),
                (exist, replace) -> exist));

        //3.查询所有的审核主表信息
        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
                .in(OperationAudit::getNeedsRequestId, needRequestIds));
        Map<Long, OperationAudit> auditMap = auditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, Function.identity(),
                (exist, replace) -> exist));
        Map<String, ImportOperationPreAudit> importAuditMap = dataList.stream().collect(Collectors.toMap(ImportOperationPreAudit::getPurchaseRecord, Function.identity()
                , (exist, replace) -> exist));
        importAuditMap.forEach((purchaseRecord, importOperationPreAudit) -> {
            NeedsRequest needsRequest = needRequestMap.get(purchaseRecord);
            String errorMsg = checkCanAudit(needsRequest, importOperationPreAudit, auditMap, innerReviewTeamUserVO);
            //判断是否可以审批
            if (StringUtils.isNotBlank(errorMsg)) {
                importOperationPreAudit.setErrorMsg(errorMsg);
                failList.add(importOperationPreAudit);
                return;
            }

            //判断审核信息，并对提报信息赋状态
            NeedRequestAuditEnum statusEnum = null;
            String auditCode = "";
            String auditDesc = "";
            OperationAudit audit = auditMap.get(needsRequest.getId());
            // 复核
            if (LEVEL_TWO.equals(innerReviewTeamUserVO.getReviewLevel())) {
                //通过
                if (OperationPreAuditFirstResultEnum.PASS.getDesc().equals(importOperationPreAudit.getUndertakerPreAuditResult())) {
                    audit.setUndertakerPreReviewState(NeedRequestLevelAuditEnum.PASSED.getCode());
                    auditCode = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_PASS.getCode();
                    auditDesc = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_PASS.getDesc();
                }
                //驳回
                else {
                    statusEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN;
                    audit.setUndertakerPreReviewState(NeedRequestLevelAuditEnum.REJECTED.getCode());
                    audit.setUndertakerPreReviewDoubt(WhetherEnum.YES.getCode());
                    auditCode = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode();
                    auditDesc = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getDesc();
                }
            }
            // 备审
            if (LEVEL_THREE.equals(innerReviewTeamUserVO.getReviewLevel())) {
                //通过
                if (OperationPreAuditSecondResultEnum.AGREE.getDesc().equals(importOperationPreAudit.getUndertakerPreAuditResult())) {
                    audit.setUndertakerPreReviewLevel(2);
                    auditCode = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_PASS.getCode();
                    auditDesc = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_PASS.getDesc();
                }
                //不同意
                else {
                    statusEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS;
                    audit.setUndertakerPreReviewLevel(2);
                    auditCode = statusEnum.getCode();
                    auditDesc = statusEnum.getDesc();
                }
            }
            organizeData(needsRequest, auditMap, mergedMap, importOperationPreAudit, statusEnum, auditCode, auditDesc, updateNeedsRequests, logs, updateOperations);
        });
    }


    public void organizeData(NeedsRequest needsRequest, Map<Long, OperationAudit> auditMap, Map<Long, NeedRequestMergedVO> mergedMap, ImportOperationPreAudit importOperationPreAudit,
                             NeedRequestAuditEnum statusEnum, String auditCode, String auditDesc,
                             List<NeedsRequest> updateNeedsRequests, List<ProcessAuditRecord> logs, List<OperationAudit> updateOperations) {
        NeedRequestMergedVO mergedVO = mergedMap.get(needsRequest.getId());
        List<Long> simpleRequestAndMergeIds = new ArrayList<>();
        simpleRequestAndMergeIds.add(needsRequest.getId());
        if (mergedVO != null) {
            simpleRequestAndMergeIds.addAll(Arrays.stream(mergedVO.getAllChainsAreMerged().split(","))
                    .map(Long::parseLong).collect(Collectors.toList()));
        }
        for (Long requestId : simpleRequestAndMergeIds) {
            //设置需求提报信息
            NeedsRequest updateNeedRequest = new NeedsRequest();
            updateNeedRequest.setId(requestId);
            if (statusEnum == null || NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS.getCode().equals(statusEnum.getCode())) {
                updateNeedRequest.setSubmitState(needsRequest.getSubmitState());
            } else {
                updateNeedRequest.setSubmitState(statusEnum.getCode());
            }
            updateNeedsRequests.add(updateNeedRequest);
            //设置审核信息
            OperationAudit operationAudit = auditMap.get(requestId);
            if (operationAudit != null) {
                OperationAudit updateAudit = new OperationAudit();
                updateAudit.setId(operationAudit.getId());
                updateAudit.setAuditTime(LocalDateTime.now());
                updateAudit.setUndertakerPreReviewUserName(SecurityUtils.getUser().getUsername());
                updateAudit.setUndertakerPreReviewFullName(SecurityUtils.getUser().getFullname());
                updateAudit.setUndertakerPreReviewLevel(operationAudit.getUndertakerPreReviewLevel());
                updateAudit.setUndertakerPreReviewState(operationAudit.getUndertakerPreReviewState());
                updateAudit.setUndertakerPreReviewDoubt(operationAudit.getUndertakerPreReviewDoubt());
                updateAudit.setUndertakerPreReviewTime(LocalDateTime.now());
                updateOperations.add(updateAudit);
            }
            //审核记录信息
            ProcessAuditRecord processAuditRecord = processAuditRecordService.buildAuditRecord(requestId, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(),
                    ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), importOperationPreAudit.getUndertakerPreAuditRemark(),
                    auditCode, auditDesc
            );
            logs.add(processAuditRecord);
        }
    }

    public String checkCanAudit(NeedsRequest needsRequest, ImportOperationPreAudit importOperationPreAudit, Map<Long, OperationAudit> auditMap, InnerReviewTeamUserVO innerReviewTeamUserVO) {
        String errorMsg = "";
        if (needsRequest == null) {
            errorMsg = "采购需求不存在";
            return errorMsg;
        }
        OperationAudit audit = auditMap.get(needsRequest.getId());
        if (audit == null) {
            errorMsg = "采购需求被合并";
            return errorMsg;
        }
        Set<String> canAuditStates = getCanAuditStates();
        if (!canAuditStates.contains(needsRequest.getSubmitState())) {
            errorMsg = "采购需求处于【" + NeedRequestAuditEnum.getDescByCode(needsRequest.getSubmitState()) + "】，无法审核";
        }
        if (!innerReviewTeamUserVO.getReviewLevel().equals(audit.getUndertakerPreReviewLevel()) || audit.getUndertakerPreReviewState().equals(NeedRequestLevelAuditEnum.PASSED.getCode())) {
            importOperationPreAudit.setErrorMsg("采购需求已被审批");
        }
        return errorMsg;
    }


    public InnerReviewTeamUserVO isMaxLevel() {
        //查询当前用户所在审核组的最大审核层级
        Integer maxLevel = categoryReviewTeamUserMapper.selectMaxLevel(SecurityUtils.getUser().getId());
        if (maxLevel == null) {
            throw new ValidateCodeException("品类审核多级审批配置出现问题，请刷新界面或联系管理员");
        }

        CategoryReviewTeamUser categoryReviewTeamUser = categoryReviewTeamService.getUserReviewAuthority();
        if (categoryReviewTeamUser == null) {
            throw new ValidateCodeException("当前用户未配置审核权限");
        }
        int level = categoryReviewTeamUser.getReviewLevel() == null ? 1 : categoryReviewTeamUser.getReviewLevel();
        if (level <= 1) {
            throw new ValidateCodeException("当前用户无审核权限");
        }
        InnerReviewTeamUserVO innerReviewTeamUserVO = new InnerReviewTeamUserVO();
        BeanUtil.copyProperties(categoryReviewTeamUser, innerReviewTeamUserVO);
        if (level == maxLevel) {
            innerReviewTeamUserVO.setWhetherMaxLevel(WhetherEnum.YES.getCode());
        } else {
            innerReviewTeamUserVO.setWhetherMaxLevel(WhetherEnum.NO.getCode());
        }
        return innerReviewTeamUserVO;
    }


    public Set<String> getCanAuditStates() {
        Set<String> canAuditState = new HashSet<>();
        canAuditState.add(NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode());
        return canAuditState;
    }


    @Override
    public void export(NeedsRequestQueryDTO query, HttpServletRequest req, HttpServletResponse resp) {
        Page<NeedsRequestListVO> queryPage = new Page<>(-1, -1);
        try {
            //导出
            Page<NeedsRequestListVO> listPage = getNeedsRequest(queryPage, query);
            if ("0".equals(query.getPageType())) {
                preFirstExportDown(listPage, req, resp);
            } else {
                preAuditExport(listPage, req, resp);
            }
        } catch (Exception e) {
            log.error("导出报错！", e);
        }
    }

    public Map<Long, AuditReferencePrice> getpriceMap(Page<NeedsRequestListVO> listPage) {
        //查询关联价格链接
        List<AuditReferencePrice> priceList = auditReferencePriceMapper.selectList(Wrappers.<AuditReferencePrice>lambdaQuery()
                .eq(AuditReferencePrice::getTeamLeaderSelected, StandardCommodityConstant.TEAM_LEADER_SELECTED_YES)
                .in(AuditReferencePrice::getNeedRequestId, listPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList()))
        );
        Map<Long, AuditReferencePrice> priceMap = new HashMap<>(priceList.size());
        if (CollUtil.isNotEmpty(priceList)) {
            priceMap = priceList.stream().collect(Collectors.toMap(AuditReferencePrice::getNeedRequestId, Function.identity(), (o1, o2) -> o1));
        }
        return priceMap;
    }

    public void preFirstExportDown(Page<NeedsRequestListVO> listPage, HttpServletRequest req, HttpServletResponse resp) {
        InnerReviewTeamUserVO innerReviewTeamUserVO = isMaxLevel();
        List<PreAuditExportVO> exports = new ArrayList<>();
        Map<Long, AuditReferencePrice> priceMap = getpriceMap(listPage);
        //初始化文件下载
        for (NeedsRequestListVO needsRequestVO : listPage.getRecords()) {
            PreAuditExportVO exportVO = new PreAuditExportVO();
            BeanUtil.copyProperties(needsRequestVO, exportVO);
            exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
            AuditReferencePrice referencePrice = priceMap.get(needsRequestVO.getId());
            //如果选择基准价商品，则在导出时加上
            if (referencePrice != null) {
                exportVO.setPricingUrl(referencePrice.getPricingUrl());
                exportVO.setSuggestBasePrice(ObjectUtil.isNotNull(referencePrice.getProductPrice()) ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
            }
            exportVO.setReferenceGoodsLink(needsRequestVO.getLink());
            exportVO.setBasePrice(ObjectUtil.isNotNull(needsRequestVO.getBasePrice()) ? needsRequestVO.getBasePrice().setScale(2, RoundingMode.HALF_UP) : null);
            exports.add(exportVO);
        }
        List<String> auditResultList = new ArrayList<>();
        if (LEVEL_TWO.equals(innerReviewTeamUserVO.getReviewLevel())) {
            auditResultList.add(OperationPreAuditFirstResultEnum.PASS.getDesc());
            auditResultList.add(OperationPreAuditFirstResultEnum.RETURN.getDesc());
        }
        if (LEVEL_THREE.equals(innerReviewTeamUserVO.getReviewLevel())) {
            auditResultList.add(OperationPreAuditSecondResultEnum.AGREE.getDesc());
            auditResultList.add(OperationPreAuditSecondResultEnum.DISAGREE.getDesc());
        }
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);) {
            ExportDataValidationHandler exportDataValidationHandler = new ExportDataValidationHandler();
            List<ListProperty> listProperties = new ArrayList<>();
            ListProperty lp = new ListProperty();
            lp.setDataCol(33);
            lp.setDataRow(exports.size());
            lp.setTitle("审核结果");
            lp.setDataValidationDescList(auditResultList);
            listProperties.add(lp);
            exportDataValidationHandler.setListProperties(listProperties);
            EasyExcelFactory.write(outputStream, PreAuditExportVO.class)
                    .registerWriteHandler(exportDataValidationHandler)
                    .excelType(ExcelTypeEnum.XLSX).sheet("sheet")
                    .doWrite(exports);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    public void preAuditExport(Page<NeedsRequestListVO> listPage, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<PreAuditAfterExportVO> exports = new ArrayList<>();
        Map<Long, AuditReferencePrice> priceMap = getpriceMap(listPage);
        //初始化文件下载
        for (NeedsRequestListVO needsRequestVO : listPage.getRecords()) {
            PreAuditAfterExportVO exportVO = new PreAuditAfterExportVO();
            BeanUtil.copyProperties(needsRequestVO, exportVO);
            AuditReferencePrice referencePrice = priceMap.get(needsRequestVO.getId());
            //如果选择基准价商品，则在导出时加上
            if (referencePrice != null) {
                exportVO.setPricingUrl(referencePrice.getPricingUrl());
                exportVO.setSuggestBasePrice(ObjectUtil.isNotNull(referencePrice.getProductPrice()) ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
            }
            exportVO.setReferenceGoodsLink(needsRequestVO.getLink());
            exportVO.setBasePrice(ObjectUtil.isNotNull(needsRequestVO.getBasePrice()) ? needsRequestVO.getBasePrice().setScale(2, RoundingMode.HALF_UP) : null);
            exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
            exports.add(exportVO);
        }
        //写入信息
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);) {
            EasyExcelFactory.write(outputStream, PreAuditAfterExportVO.class)
                    .excelType(ExcelTypeEnum.XLSX).sheet("sheet")
                    .doWrite(exports);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

}
