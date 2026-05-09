package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.constant.DeptConstant;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.RemoteCategoryService;
import com.cnpc.shop.mdgcode.api.feign.RemoteMdmCategoryService;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAdminAuditDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestQueryDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.query.ProcessRecordDistinctQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestLevelService;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.service.OperationAuditService;
import com.cnpc.shop.standardcommodity.service.ProcessAuditRecordService;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class NeedsRequestLevelServiceImpl implements NeedsRequestLevelService {

    private final NeedsRequestService needsRequestService;

    private final NeedsRequestMapper needsRequestMapper;

    private final RemoteRoleService remoteRoleService;

    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;

    private final RemoteDeptService remoteDeptService;

    private final RemoteCategoryService remoteCategoryService;

    private final RemoteMdmCategoryService remoteMdmCategoryService;

    private final RegulationsDivisionConfigMapper regulationsDivisionConfigMapper;

    private final ProcessAuditRecordMapper processAuditRecordMapper;
    private final OperationAuditMapper operationAuditMapper;
    private final OperationAuditService operationAuditService;
    private final ProcessAuditRecordService processAuditRecordService;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;

    @Override
    public IPage getPage(Page<NeedsRequestListVO> page, NeedsRequestQueryDTO query) {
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
        switch (query.getPageType()) {
            // 未审核
            case "0":
                //补充查询条件
                fillQuery(query);
                query.setStatus(NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode());
                query.setRegulationsReviewState(NeedRequestLevelAuditEnum.UNAUDITED.getCode());
                break;
            // 已通过
            case "1":
                Page<ProcessAuditRecord> auditRecordPage = getBusinessIds(page.getCurrent(), page.getSize());
                if (auditRecordPage.getRecords().isEmpty()) {
                    return page;
                }
                List<Long> businessIds = auditRecordPage.getRecords().stream().map(ProcessAuditRecord::getBusinessId).collect(Collectors.toList());
                query.setIds(businessIds);
                break;
            // 已驳回
            case "2":
                query.setStatus(NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_REJECT.getCode());
                query.setRegulationsReviewUserName(SecurityUtils.getUser().getUsername());
                break;
            default:
                throw new ValidateCodeException("分页类型参数不能为空！");
        }
        //查询商品信息
        return needsRequestMapper.getNeedsRequestLevelPage(page, query);
    }

    public void fillQuery(NeedsRequestQueryDTO query) {
        List<SysDept> deptList = needsRequestService.getDept();
        //设置要需要多级审核的条件
        query.setWhetherRegulationsReview(WhetherEnum.YES.getCode());
        //设置能查询的所有审批层级
        query.setRegulationsLevels(getUserLevel(deptList));
        //设置要查询的所有部门
        List<Integer> deptIds = deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList());
        query.setDeptIds(deptIds);
    }

    public List<Integer> getUserLevel(List<SysDept> deptList) {
        List<RegulationsDivisionConfig> list = getUserLevelObject(deptList);
        return list.stream().map(RegulationsDivisionConfig::getLevel).collect(Collectors.toList());
    }

    public List<RegulationsDivisionConfig> getUserLevelObject(List<SysDept> deptList) {
        Integer regulationsDeptId = getRegulationsDeptId(deptList);
        List<RegulationsDivisionConfig> list = regulationsDivisionConfigMapper.selectList(Wrappers.<RegulationsDivisionConfig>lambdaQuery()
                .eq(RegulationsDivisionConfig::getRegulationsDeptId, regulationsDeptId)
                .apply("(FIND_IN_SET({0}, audit_user_names))", SecurityUtils.getUser().getUsername())
        );
        if (list.isEmpty()) {
            throw new ValidateCodeException("当前用户无权限!");
        }
        return list;
    }

    public Integer getRegulationsDeptId(List<SysDept> deptList) {
        Integer regulationsDeptId = deptList.stream().filter(s -> DeptConstant.DEPT_TYPE_SECONDARY_UNIT.equals(s.getDeptType())).map(SysDept::getDeptId).findFirst().orElse(null);
        if (regulationsDeptId == null) {
            throw new ValidateCodeException("当前用户部门无二级单位，请检查配置!");
        }
        return regulationsDeptId;
    }


    public Page<ProcessAuditRecord> getBusinessIds(long current, long size) {
        Page<ProcessAuditRecord> auditRecordPage = new Page<>(current, size);
        ProcessRecordDistinctQuery recordDistinctQuery = new ProcessRecordDistinctQuery();
        recordDistinctQuery.setAuditor(SecurityUtils.getUser().getUsername());
        recordDistinctQuery.setAuditStatus(NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_PASS.getCode());
        return processAuditRecordMapper.selectAuditBusinessIds(auditRecordPage, recordDistinctQuery);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean passNeedRequest(NeedsRequestAdminAuditDTO dto) {
        //查询二级部门Id
        List<SysDept> deptList = needsRequestService.getDept();
        Integer regulationsDeptId = getRegulationsDeptId(deptList);
        //查询二级部门下的最大级别
        Integer maxLevel = regulationsDivisionConfigMapper.selectMaxLevel(regulationsDeptId);
        if (maxLevel == null) {
            throw new ValidateCodeException("多级审批配置出现问题，请刷新界面或联系管理员");
        }
        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
                .in(OperationAudit::getNeedsRequestId, dto.getNeedsRequestIds())
                .in(OperationAudit::getDeptId, deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList()))
        );
        if (auditList.isEmpty() || auditList.size() != dto.getNeedsRequestIds().size()) {
            throw new ValidateCodeException("数据不存在");
        }
        List<OperationAudit> auditMaxLevelList = auditList.stream().filter(operationAudit -> maxLevel.equals(operationAudit.getRegulationsReviewLevel())).collect(Collectors.toList());
        if (!auditMaxLevelList.isEmpty()) {
            //批量更新
            OperationAudit auditMaxLevelUpdate = new OperationAudit();
            auditMaxLevelUpdate.setAuditTime(LocalDateTime.now());
            auditMaxLevelUpdate.setRegulationsReviewState(NeedRequestLevelAuditEnum.PASSED.getCode());
            auditMaxLevelUpdate.setRegulationsReviewUserName(SecurityUtils.getUser().getUsername());
            auditMaxLevelUpdate.setRegulationsReviewFullName(SecurityUtils.getUser().getFullname());
            //更新数据库
            updateLevelAudit(auditMaxLevelUpdate, auditMaxLevelList, maxLevel);
        }

        Map<Integer, List<OperationAudit>> map = auditList.stream().filter(operationAudit -> !maxLevel.equals(operationAudit.getRegulationsReviewLevel()))
                .collect(Collectors.groupingBy(OperationAudit::getRegulationsReviewLevel));
        map.forEach((level, list) -> {
            OperationAudit auditUpdate = new OperationAudit();
            auditUpdate.setAuditTime(LocalDateTime.now());
            auditUpdate.setRegulationsReviewLevel(level + 1);
            auditUpdate.setRegulationsReviewUserName(SecurityUtils.getUser().getUsername());
            auditUpdate.setRegulationsReviewFullName(SecurityUtils.getUser().getFullname());
            updateLevelAudit(auditUpdate, list, level);

        });

        //查询自己合并的提报id
        List<NeedsRequestMerge> merges = needsRequestMergeMapper.selectList(Wrappers.<NeedsRequestMerge>lambdaQuery()
                .eq(NeedsRequestMerge::getMergeLevel, MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode())
                .in(NeedsRequestMerge::getMainNeedRequestId, dto.getNeedsRequestIds()));
        List<Long> requestIds = merges.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        List<Long> allRequestId = new ArrayList<>(dto.getNeedsRequestIds());
        allRequestId.addAll(requestIds);
        //整理id与type的对应关系
        Map<Long, Integer> businessIdTypeMap = auditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, OperationAudit::getRegulationsReviewLevel));
        merges.forEach(merge -> {
            Integer type = businessIdTypeMap.get(merge.getMainNeedRequestId());
            if (null != type) {
                businessIdTypeMap.put(merge.getMergedNeedRequestId(), type);
            }
        });
        processAuditRecordService.insertAuditRecordList(allRequestId, NeedsRequestEditUserType.ENTERPRISE_EC_ADMIN.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_PASS.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_PASS.getDesc(), businessIdTypeMap);
        return Boolean.TRUE;
    }

    public void updateLevelAudit(OperationAudit auditUpdate, List<OperationAudit> list, Integer level) {
        //更新数据库
        int lessNum = operationAuditMapper.update(auditUpdate, Wrappers.<OperationAudit>lambdaUpdate()
                .in(OperationAudit::getId, list.stream().map(OperationAudit::getId).collect(Collectors.toList()))
                .eq(OperationAudit::getRegulationsReviewLevel, level)
        );
        if (lessNum != list.size()) {
            throw new ValidateCodeException("更新失败，请刷新后重试！");
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean rejectNeedRequest(NeedsRequestAdminAuditDTO dto) {
        //查询二级部门Id
        List<SysDept> deptList = needsRequestService.getDept();
        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
                .in(OperationAudit::getNeedsRequestId, dto.getNeedsRequestIds())
                .in(OperationAudit::getDeptId, deptList.stream().map(SysDept::getDeptId).collect(Collectors.toList()))
        );
        if (auditList.isEmpty() || auditList.size() != dto.getNeedsRequestIds().size()) {
            throw new ValidateCodeException("数据不存在");
        }
        //查询自己合并的提报id
        List<NeedsRequestMerge> merges = needsRequestMergeMapper.selectList(Wrappers.<NeedsRequestMerge>lambdaQuery()
                .eq(NeedsRequestMerge::getMergeLevel, MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode())
                .in(NeedsRequestMerge::getMainNeedRequestId, dto.getNeedsRequestIds()));
        List<Long> requestIds = merges.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        List<Long> allRequestId = new ArrayList<>(dto.getNeedsRequestIds());
        allRequestId.addAll(requestIds);

        //变更字段
        NeedsRequest updateNeedsRequest = new NeedsRequest();
        updateNeedsRequest.setSubmitState(NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_REJECT.getCode());
        //更新数据库
        int num = needsRequestMapper.update(updateNeedsRequest, Wrappers.lambdaUpdate(NeedsRequest.class)
                .in(NeedsRequest::getId, allRequestId)
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode())
        );
        if (num != allRequestId.size()) {
            throw new ValidateCodeException("更新失败，请刷新后重试！");
        }

        //批量更新
        OperationAudit audit = new OperationAudit();
        audit.setAuditTime(LocalDateTime.now());
        audit.setRegulationsReviewState(NeedRequestLevelAuditEnum.REJECTED.getCode());
        audit.setRegulationsReviewUserName(SecurityUtils.getUser().getUsername());
        audit.setRegulationsReviewFullName(SecurityUtils.getUser().getFullname());
        //更新数据库
        operationAuditMapper.update(audit, Wrappers.<OperationAudit>lambdaUpdate()
                .in(OperationAudit::getNeedsRequestId, dto.getNeedsRequestIds())
        );
        //删除电商采购管理员合并记录
        needsRequestMergeMapper.delete(Wrappers.<NeedsRequestMerge>lambdaQuery()
                .eq(NeedsRequestMerge::getMergeLevel, MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode())
                .in(NeedsRequestMerge::getMainNeedRequestId, dto.getNeedsRequestIds()));
        //整理id与type的对应关系
        Map<Long, Integer> businessIdTypeMap = auditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, OperationAudit::getRegulationsReviewLevel));
        merges.forEach(merge -> {
            Integer type = businessIdTypeMap.get(merge.getMainNeedRequestId());
            if (null != type) {
                businessIdTypeMap.put(merge.getMergedNeedRequestId(), type);
            }
        });
        processAuditRecordService.insertAuditRecordList(allRequestId, NeedsRequestEditUserType.ENTERPRISE_EC_ADMIN.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_REJECT.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_LEVEL_REJECT.getDesc(), businessIdTypeMap);
        return Boolean.TRUE;
    }

    @Override
    public R<Boolean> checkUserPermission() {
        List<SysDept> deptList = needsRequestService.getDept();
        try {
            List<Integer> list = getUserLevel(deptList);
            if (!list.isEmpty()) {
                return R.ok(Boolean.TRUE);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return R.failed(Boolean.TRUE);
    }

}
