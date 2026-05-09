package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeam;
import com.cnpc.shop.standardcommodity.entity.ProcessAuditRecord;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.mapper.ProcessAuditRecordMapper;
import com.cnpc.shop.standardcommodity.query.processaudit.AuditRecordPageQuery;
import com.cnpc.shop.standardcommodity.service.ProcessAuditRecordService;
import com.cnpc.shop.standardcommodity.vo.processaudit.ProcessAuditRecordExcelVO;
import com.cnpc.shop.standardcommodity.vo.processaudit.ProcessAuditRecordPageVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 流程审核记录表
 *
 * @author yangmingquan
 * @date 2024-12-10 10:59:36
 */
@Service
@RequiredArgsConstructor
public class ProcessAuditRecordServiceImpl extends ServiceImpl<ProcessAuditRecordMapper, ProcessAuditRecord> implements ProcessAuditRecordService {


    @Override
    public IPage<ProcessAuditRecordPageVO> getAuditRecordPage(Page<ProcessAuditRecordPageVO> page, AuditRecordPageQuery query) {
        if (StringUtils.isNotBlank(query.getAuditStage())) {
            String[] codeArr;
            switch (query.getAuditStage()) {
                //1.运营机构初审
                case "1":
                    codeArr = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REJECT.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode()};
                    query.setEqAuditStatuses(Arrays.asList(codeArr));
                    break;
                //2.运营机构复核
                case "2":
                    codeArr = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(),NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode()};
                    query.setEqAuditStatuses(Arrays.asList(codeArr));
                    break;
                //3.组长单位初审
                case "3":
                    codeArr = new String[]{NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode()};
                    query.setEqAuditStatuses(Arrays.asList(codeArr));
                    break;
                //4.品类组初审
                case "4":
                    codeArr = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_REJECT.getCode()};
                    query.setEqAuditStatuses(Arrays.asList(codeArr));
                    break;
                //5.品类组复核
                case "5":
                    codeArr = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode()};
                    query.setEqAuditStatuses(Arrays.asList(codeArr));
                    break;
                default:
                    break;
            }
        } else {
            String[] codeArr = new String[]{
                    NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_REJECT.getCode(),
                    NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode(),
                    NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REJECT.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(),
                    NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(),NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode(),
                    NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode()
            };
            query.setEqAuditStatuses(Arrays.asList(codeArr));
        }
        return baseMapper.getAuditRecordPage(page, query);
    }

    @Override
    public void export(AuditRecordPageQuery query, HttpServletRequest req, HttpServletResponse resp) {
        Page<ProcessAuditRecordPageVO> page = new Page<>(-1, -1);
        List<ProcessAuditRecordPageVO> result = getAuditRecordPage(page, query).getRecords();
        List<ProcessAuditRecordExcelVO> exportList = new ArrayList<>();
        for (ProcessAuditRecordPageVO vo : result) {
            ProcessAuditRecordExcelVO excelVO = new ProcessAuditRecordExcelVO();
            BeanUtil.copyProperties(vo, excelVO);
            exportList.add(excelVO);
        }

        //文件下载
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, "审批记录.xlsx")) {
            EasyExcelFactory.write(outputStream, ProcessAuditRecordExcelVO.class)
                    .excelType(ExcelTypeEnum.XLSX).sheet("sheet")
                    .doWrite(exportList);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * 插入审核记录表
     *
     * @param businessId    业务id
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    @Override
    public void insertAuditRecord(Long businessId, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName) {
        ProcessAuditRecord processAuditRecord = new ProcessAuditRecord();
        processAuditRecord.setAuditStatus(status);
        processAuditRecord.setAuditStatusName(statusName);
        processAuditRecord.setAuditUserRoleName(auditUserRoleName);
        processAuditRecord.setAuditor(SecurityUtils.getUser().getUsername());
        processAuditRecord.setAuditorUserId(SecurityUtils.getUser().getId());
        processAuditRecord.setAuditorFullName(SecurityUtils.getUser().getFullname());
        processAuditRecord.setAuditTime(LocalDateTime.now());
        processAuditRecord.setAuditRemark(auditRemark);
        processAuditRecord.setBusinessTable(businessTable);
        processAuditRecord.setBusinessId(businessId);
        processAuditRecord.setRevision(0);
        processAuditRecord.setDelFlag(0);
        this.baseMapper.insert(processAuditRecord);
    }

    /**
     * 插入审核记录表集合
     *
     * @param businessIds   业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    @Override
    public void insertAuditRecordList(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName) {
        List<ProcessAuditRecord> processAuditRecords = buildAuditRecordList(businessIds, auditUserRoleName, businessTable, auditRemark, status, statusName);
        baseMapper.insertBatchSomeColumn(processAuditRecords);
    }

    @Override
    public void insertAuditRecordListByGroup(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, CategoryReviewTeam currentUserReviewTeam) {
        List<ProcessAuditRecord> processAuditRecords = buildAuditRecordListByGroup(businessIds, auditUserRoleName, businessTable, auditRemark, status, statusName, currentUserReviewTeam);
        baseMapper.insertBatchSomeColumn(processAuditRecords);
    }

    /**
     * 插入审核记录表集合
     *
     * @param businessIds   业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    @Override
    public void insertAuditRecordList(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, Map<Long, Integer> businessIdTypeMap) {
        List<ProcessAuditRecord> processAuditRecords = buildAuditRecordList(businessIds, auditUserRoleName, businessTable, auditRemark, status, statusName, businessIdTypeMap);
        baseMapper.insertBatchSomeColumn(processAuditRecords);
    }

    @Override
    public void insertAuditRecordListByGroup(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, Map<Long, Integer> businessIdTypeMap, CategoryReviewTeam currentUserReviewTeam) {
        List<ProcessAuditRecord> processAuditRecords = buildAuditRecordListByGroup(businessIds, auditUserRoleName, businessTable, auditRemark, status, statusName, businessIdTypeMap, currentUserReviewTeam);
        baseMapper.insertBatchSomeColumn(processAuditRecords);
    }

    /**
     * 插入审核记录表
     *
     * @param businessId    业务id
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    @Override
    public ProcessAuditRecord buildAuditRecord(Long businessId, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName) {
        ProcessAuditRecord processAuditRecord = new ProcessAuditRecord();
        processAuditRecord.setAuditStatus(status);
        processAuditRecord.setAuditUserRoleName(auditUserRoleName);
        processAuditRecord.setAuditStatusName(statusName);
        processAuditRecord.setAuditor(SecurityUtils.getUser().getUsername());
        processAuditRecord.setAuditorUserId(SecurityUtils.getUser().getId());
        processAuditRecord.setAuditorFullName(SecurityUtils.getUser().getFullname());
        processAuditRecord.setAuditTime(LocalDateTime.now());
        processAuditRecord.setAuditRemark(auditRemark);
        processAuditRecord.setBusinessTable(businessTable);
        processAuditRecord.setBusinessId(businessId);
        processAuditRecord.setRevision(0);
        processAuditRecord.setDelFlag(0);
        return processAuditRecord;
    }

    @Override
    public ProcessAuditRecord buildAuditRecordByGroup(Long businessId, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, CategoryReviewTeam currentUserReviewTeam) {
        ProcessAuditRecord processAuditRecord = new ProcessAuditRecord();
        processAuditRecord.setAuditStatus(status);
        processAuditRecord.setAuditUserRoleName(auditUserRoleName);
        processAuditRecord.setAuditStatusName(statusName);
        processAuditRecord.setAuditor(SecurityUtils.getUser().getUsername());
        processAuditRecord.setAuditorUserId(SecurityUtils.getUser().getId());
        processAuditRecord.setAuditorFullName(SecurityUtils.getUser().getFullname());
        processAuditRecord.setAuditTime(LocalDateTime.now());
        processAuditRecord.setAuditRemark(auditRemark);
        processAuditRecord.setBusinessTable(businessTable);
        processAuditRecord.setBusinessId(businessId);
        processAuditRecord.setRevision(0);
        processAuditRecord.setDelFlag(0);
        //设置审核组名称以及审核组id
        if (ObjectUtil.isNotEmpty(currentUserReviewTeam)) {
            processAuditRecord.setReviewTeamId(currentUserReviewTeam.getId());
            processAuditRecord.setCategoryReviewTeamName(currentUserReviewTeam.getTeamName());
        }
        return processAuditRecord;
    }


    /**
     * 插入审核记录表
     *
     * @param businessIds   业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    public List<ProcessAuditRecord> buildAuditRecordList(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName) {
        List<ProcessAuditRecord> processAuditRecords = new ArrayList<>();
        for (Long businessId : businessIds) {
            processAuditRecords.add(buildAuditRecord(businessId, auditUserRoleName, businessTable, auditRemark, status, statusName));
        }
        return processAuditRecords;
    }


    /**
     * 插入审核记录表带审核组名称
     *
     * @param businessIds   业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    public List<ProcessAuditRecord> buildAuditRecordListByGroup(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, CategoryReviewTeam currentUserReviewTeam) {
        List<ProcessAuditRecord> processAuditRecords = new ArrayList<>();
        for (Long businessId : businessIds) {
            processAuditRecords.add(buildAuditRecordByGroup(businessId, auditUserRoleName, businessTable, auditRemark, status, statusName, currentUserReviewTeam));
        }
        return processAuditRecords;
    }

    /**
     * 插入审核记录表
     *
     * @param businessIds   业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    public List<ProcessAuditRecord> buildAuditRecordList(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, Integer processType) {
        List<ProcessAuditRecord> processAuditRecords = new ArrayList<>();
        for (Long businessId : businessIds) {
            ProcessAuditRecord record = buildAuditRecord(businessId, auditUserRoleName, businessTable, auditRemark, status, statusName);
            record.setProcessType(processType);
            processAuditRecords.add(record);
        }
        return processAuditRecords;
    }

    /**
     * 插入审核记录表
     *
     * @param businessIds   业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    public List<ProcessAuditRecord> buildAuditRecordList(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, Map<Long, Integer> businessIdTypeMap) {
        List<ProcessAuditRecord> processAuditRecords = new ArrayList<>();
        for (Long businessId : businessIds) {
            ProcessAuditRecord record = buildAuditRecord(businessId, auditUserRoleName, businessTable, auditRemark, status, statusName);
            record.setProcessType(businessIdTypeMap.get(businessId));
            processAuditRecords.add(record);
        }
        return processAuditRecords;
    }


    /**
     * 插入审核记录表
     *
     * @param businessIds   业务id集合
     * @param businessTable 业务表
     * @param auditRemark   审核备注
     * @param status        审核状态
     * @param statusName    审核状态名称
     */
    public List<ProcessAuditRecord> buildAuditRecordListByGroup(List<Long> businessIds, String auditUserRoleName, String businessTable, String auditRemark, String status, String statusName, Map<Long, Integer> businessIdTypeMap, CategoryReviewTeam currentUserReviewTeam) {
        List<ProcessAuditRecord> processAuditRecords = new ArrayList<>();
        for (Long businessId : businessIds) {
            ProcessAuditRecord record = buildAuditRecordByGroup(businessId, auditUserRoleName, businessTable, auditRemark, status, statusName, currentUserReviewTeam);
            record.setProcessType(businessIdTypeMap.get(businessId));
            processAuditRecords.add(record);
        }
        return processAuditRecords;
    }


}
