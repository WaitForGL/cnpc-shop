package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAdminAuditDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestQueryDTO;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestThirdProduct;
import com.cnpc.shop.standardcommodity.entity.ProcessAuditRecord;
import com.cnpc.shop.standardcommodity.entity.RegulationsDivisionPreConfig;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestThirdProductMapper;
import com.cnpc.shop.standardcommodity.mapper.ProcessAuditRecordMapper;
import com.cnpc.shop.standardcommodity.mapper.RegulationsDivisionPreConfigMapper;
import com.cnpc.shop.standardcommodity.query.ProcessRecordDistinctQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestAdminPreLevelService;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.service.ProcessAuditRecordService;
import com.cnpc.shop.standardcommodity.service.RegulationsDivisionPreConfigService;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
public class NeedsRequestAdminPreLevelServiceImpl implements NeedsRequestAdminPreLevelService {
    private final NeedsRequestService needsRequestService;
    private final NeedsRequestMapper needsRequestMapper;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;
    private final ProcessAuditRecordMapper processAuditRecordMapper;
    private final ProcessAuditRecordService processAuditRecordService;
    private final RegulationsDivisionPreConfigMapper regulationsDivisionPreConfigMapper;
    private final RegulationsDivisionPreConfigService regulationsDivisionPreConfigService;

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
        //判断当前用户是否可以查询数据
        boolean canQuery = checkUserCanQuery();
        if (!canQuery) {
            return page;
        }
        switch (query.getPageType()) {
            // 未审核
            case "0":
                //补充查询条件
                fillQuery(query);
                query.setStatus(NeedRequestAuditEnum.STATE_PENDING.getCode());
                query.setEnterprisePreReviewState(NeedRequestLevelAuditEnum.UNAUDITED.getCode());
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
                query.setStatus(NeedRequestAuditEnum.ENTERPRISE_STATE_PRE_LEVEL_RETURN.getCode());
                query.setEnterprisePreReviewUserName(SecurityUtils.getUser().getUsername());
                break;
            default:
                throw new ValidateCodeException("分页类型参数不能为空！");
        }
        //查询商品信息
        Page<NeedsRequestListVO> result = needsRequestMapper.getNeedsRequestAdminPreLevelPage(page, query);
        updateState(result.getRecords());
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
        query.setWhetherEnterprisePreReview(WhetherEnum.YES.getCode());
        //设置要被当前部门审批的部门
        query.setEnterprisePreReviewPendingDeptId(SecurityUtils.getUser().getDeptId());
    }

    public boolean checkUserCanQuery() {
        RegulationsDivisionPreConfig config = regulationsDivisionPreConfigMapper.selectOne(Wrappers.<RegulationsDivisionPreConfig>lambdaQuery()
                .eq(RegulationsDivisionPreConfig::getAuditDeptId, SecurityUtils.getUser().getDeptId())
                .apply("(FIND_IN_SET({0}, audit_user_names))", SecurityUtils.getUser().getUsername())
                .last("limit 1")
        );
        return config != null;
    }

//    public Integer getUserLevel(List<SysDept> deptList) {
//        RegulationsDivisionPreConfig config = getUserLevelObject(deptList);
//        return config.getLevel();
//    }
//
//    public RegulationsDivisionPreConfig getUserLevelObject(List<SysDept> deptList) {
//        Integer regulationsDeptId = getRegulationsDeptId(deptList);
//        RegulationsDivisionPreConfig config = regulationsDivisionPreConfigMapper.selectOne(Wrappers.<RegulationsDivisionPreConfig>lambdaQuery()
//                .eq(RegulationsDivisionPreConfig::getRegulationsDeptId, regulationsDeptId)
//                .apply("(FIND_IN_SET({0}, audit_user_names))", SecurityUtils.getUser().getUsername())
//                .last("limit 1")
//        );
//        if (config == null) {
//            throw new ValidateCodeException("当前用户无权限!");
//        }
//        return config;
//    }

//    public Integer getRegulationsDeptId(List<SysDept> deptList) {
//        Integer regulationsDeptId = deptList.stream().filter(s -> DeptConstant.DEPT_TYPE_SECONDARY_UNIT.equals(s.getDeptType())).map(SysDept::getDeptId).findFirst().orElse(null);
//        if (regulationsDeptId == null) {
//            throw new ValidateCodeException("当前用户部门无二级单位，请检查配置!");
//        }
//        return regulationsDeptId;
//    }


    public Page<ProcessAuditRecord> getBusinessIds(long current, long size) {
        Page<ProcessAuditRecord> auditRecordPage = new Page<>(current, size);
        ProcessRecordDistinctQuery recordDistinctQuery = new ProcessRecordDistinctQuery();
        recordDistinctQuery.setAuditor(SecurityUtils.getUser().getUsername());
        recordDistinctQuery.setAuditStatus(NeedRequestAuditEnum.ENTERPRISE_STATE_PRE_LEVEL_PASS.getCode());
        return processAuditRecordMapper.selectAuditBusinessIds(auditRecordPage, recordDistinctQuery);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean passNeedRequest(NeedsRequestAdminAuditDTO dto) {
        //查询需求提报数据
        List<NeedsRequest> needsRequests = needsRequestService.list(Wrappers.lambdaQuery(NeedsRequest.class)
                .in(NeedsRequest::getId, dto.getNeedsRequestIds())
                .eq(NeedsRequest::getEnterprisePreReviewPendingDeptId, SecurityUtils.getUser().getDeptId())
                .eq(NeedsRequest::getEnterprisePreReviewState, NeedRequestLevelAuditEnum.UNAUDITED.getCode())
        );
        if (needsRequests.isEmpty() || needsRequests.size() != dto.getNeedsRequestIds().size()) {
            throw new ValidateCodeException("数据不存在");
        }
        // 校验【是否存在以品牌指定等方式违反招标六项禁令】
        for (NeedsRequest needsRequest : needsRequests) {
            if (StringUtils.isBlank(needsRequest.getWhetherViolateTenderBan()) || !WhetherEnum.NO.getCode().equals(needsRequest.getWhetherViolateTenderBan())) {
                throw new ValidateCodeException("该商品以品牌指定等方式违反招标六项禁令，禁止提交！");
            }
        }
        //查询下级审核部门
        Integer nextAuditDept = getNextAuditDept();
        if (null == nextAuditDept) {
            //批量更新
            NeedsRequest auditMaxLevelUpdate = new NeedsRequest();
            auditMaxLevelUpdate.setEnterprisePreReviewTime(LocalDateTime.now());
            auditMaxLevelUpdate.setEnterprisePreReviewState(NeedRequestLevelAuditEnum.PASSED.getCode());
            auditMaxLevelUpdate.setEnterprisePreReviewUserName(SecurityUtils.getUser().getUsername());
            auditMaxLevelUpdate.setEnterprisePreReviewFullName(SecurityUtils.getUser().getFullname());
            //更新数据库
            updateLevelAudit(auditMaxLevelUpdate, needsRequests);
        } else {
            NeedsRequest auditUpdate = new NeedsRequest();
            auditUpdate.setEnterprisePreReviewTime(LocalDateTime.now());
            auditUpdate.setEnterprisePreReviewPendingDeptId(nextAuditDept);
            auditUpdate.setEnterprisePreReviewUserName(SecurityUtils.getUser().getUsername());
            auditUpdate.setEnterprisePreReviewFullName(SecurityUtils.getUser().getFullname());
            updateLevelAudit(auditUpdate, needsRequests);
        }
        processAuditRecordService.insertAuditRecordList(dto.getNeedsRequestIds(), NeedsRequestEditUserType.ENTERPRISE_EC_ADMIN.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                NeedRequestAuditEnum.ENTERPRISE_STATE_PRE_LEVEL_PASS.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_PRE_LEVEL_PASS.getDesc());
        return Boolean.TRUE;
    }

    public Integer getNextAuditDept() {
        return regulationsDivisionPreConfigService.getSuperiorReviewDeptNotSelf(SecurityUtils.getUser().getDeptId());
    }

    public void updateLevelAudit(NeedsRequest auditUpdate, List<NeedsRequest> list) {
        //更新数据库
        int lessNum = needsRequestMapper.update(auditUpdate, Wrappers.<NeedsRequest>lambdaUpdate()
                .in(NeedsRequest::getId, list.stream().map(NeedsRequest::getId).collect(Collectors.toList()))
                .eq(NeedsRequest::getEnterprisePreReviewPendingDeptId, SecurityUtils.getUser().getDeptId())
        );
        if (lessNum != list.size()) {
            throw new ValidateCodeException("更新失败，请刷新后重试！");
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean returnNeedRequest(NeedsRequestAdminAuditDTO dto) {
        //查询需求提报数据
        List<NeedsRequest> needsRequests = needsRequestService.list(Wrappers.lambdaQuery(NeedsRequest.class)
                .in(NeedsRequest::getId, dto.getNeedsRequestIds())
                .eq(NeedsRequest::getEnterprisePreReviewPendingDeptId, SecurityUtils.getUser().getDeptId())
                .eq(NeedsRequest::getEnterprisePreReviewState, NeedRequestLevelAuditEnum.UNAUDITED.getCode())
        );
        if (needsRequests.isEmpty() || needsRequests.size() != dto.getNeedsRequestIds().size()) {
            throw new ValidateCodeException("数据不存在");
        }
        //变更字段
        NeedsRequest updateNeedsRequest = new NeedsRequest();
        updateNeedsRequest.setEnterprisePreReviewTime(LocalDateTime.now());
        updateNeedsRequest.setEnterprisePreReviewState(NeedRequestLevelAuditEnum.REJECTED.getCode());
        updateNeedsRequest.setEnterprisePreReviewUserName(SecurityUtils.getUser().getUsername());
        updateNeedsRequest.setEnterprisePreReviewFullName(SecurityUtils.getUser().getFullname());
        updateNeedsRequest.setSubmitState(NeedRequestAuditEnum.ENTERPRISE_STATE_PRE_LEVEL_RETURN.getCode());
        //更新数据库
        int num = needsRequestMapper.update(updateNeedsRequest, Wrappers.lambdaUpdate(NeedsRequest.class)
                .in(NeedsRequest::getId, dto.getNeedsRequestIds())
                .eq(NeedsRequest::getEnterprisePreReviewPendingDeptId, SecurityUtils.getUser().getDeptId())
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.STATE_PENDING.getCode())
        );
        if (num != dto.getNeedsRequestIds().size()) {
            throw new ValidateCodeException("更新失败，请刷新后重试！");
        }
        processAuditRecordService.insertAuditRecordList(dto.getNeedsRequestIds(), NeedsRequestEditUserType.ENTERPRISE_EC_ADMIN.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                NeedRequestAuditEnum.ENTERPRISE_STATE_PRE_LEVEL_RETURN.getCode(), NeedRequestAuditEnum.ENTERPRISE_STATE_PRE_LEVEL_RETURN.getDesc());
        return Boolean.TRUE;
    }
}
