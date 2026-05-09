package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.dto.EquipmentApprovedDTO;
import com.cnpc.shop.standardcommodity.entity.EvaluationReviewRecord;
import com.cnpc.shop.standardcommodity.entity.NeedsRequestThirdProduct;
import com.cnpc.shop.standardcommodity.entity.OperationAudit;
import com.cnpc.shop.standardcommodity.enums.EquipmentApprovedStatusEnum;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.handler.ExportDataValidationHandler;
import com.cnpc.shop.standardcommodity.handler.ListProperty;
import com.cnpc.shop.standardcommodity.mapper.CategoryReviewTeamMdgCatMapper;
import com.cnpc.shop.standardcommodity.mapper.EvaluationReviewRecordMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestThirdProductMapper;
import com.cnpc.shop.standardcommodity.mapper.OperationAuditMapper;
import com.cnpc.shop.standardcommodity.query.EquipmentApprovedQuery;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.service.EquipmentApprovedService;
import com.cnpc.shop.standardcommodity.service.EvaluationReviewService;
import com.cnpc.shop.standardcommodity.service.OperationAuditService;
import com.cnpc.shop.standardcommodity.vo.EquipmentApprovedExportVO;
import com.cnpc.shop.standardcommodity.vo.EquipmentApprovedVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author gongzhenhuan
 */
@Service
@AllArgsConstructor
public class EquipmentApprovedServiceImpl implements EquipmentApprovedService {

    private final OperationAuditService operationAuditService;
    private final OperationAuditMapper operationAuditMapper;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;
    private final EvaluationReviewRecordMapper evaluationReviewRecordMapper;
    private final CategoryReviewTeamMdgCatMapper categoryReviewTeamMdgCatMapper;
    private final EvaluationReviewService evaluationReviewService;

    @Override
    public IPage<EquipmentApprovedVO> pageList(Page<EquipmentApprovedVO> page, EquipmentApprovedQuery equipmentApprovedQuery) {
        Page<EquipmentApprovedVO> requestPage = operationAuditMapper.getNeedsRequestPageForEquipment(page, equipmentApprovedQuery);
        for (EquipmentApprovedVO needsRequest : requestPage.getRecords()) {
            if (StringUtils.isNotBlank(needsRequest.getRecordAuditState()) && !needsRequest.getRecordAuditState().equals(needsRequest.getSubmitState())) {
                needsRequest.setSubmitState(needsRequest.getRecordAuditState());
            }
        }
        //查询商品信息
        List<Long> reqIds = requestPage.getRecords().stream().map(EquipmentApprovedVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>(12);
        if (!reqIds.isEmpty()) {
            List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                    .in(NeedsRequestThirdProduct::getNeedsRequestId, reqIds));
            if (!products.isEmpty()) {
                map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
            }
        }
        //查询商品信息
        Map<Long, List<EvaluationReviewRecord>> reviewRecordMap = new HashMap<>(12);

        //存疑数据单独处理
        if (!reqIds.isEmpty()) {
            List<EvaluationReviewRecord> evaluationReviewRecords = evaluationReviewRecordMapper.selectList(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                            .eq(EvaluationReviewRecord::getEvaluationBatchCode, equipmentApprovedQuery.getEvaluationBatchCode())
                            //暂不过滤存疑类型
//                    .eq(EvaluationReviewRecord::getAuditState,ReviewRecordStateEnum.STATE_DOUBT.getCode())
                            .in(EvaluationReviewRecord::getNeedRequestId, reqIds)
            );
            if (!evaluationReviewRecords.isEmpty()) {
                reviewRecordMap = evaluationReviewRecords.stream().collect(Collectors.groupingBy(EvaluationReviewRecord::getNeedRequestId));
            }
        }
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        Map<Long, List<EvaluationReviewRecord>> reviewRecordMapFinal = reviewRecordMap;
        //定义查询实体
        OperationProductQuery query = new OperationProductQuery();
        // 查询品类组信息
        Map<String, Map<String, Object>> rawMap = categoryReviewTeamMdgCatMapper.selectTeamNameMapByCatCode(query);
        Map<String, String> categoryTeamNameMap = rawMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> (String) entry.getValue().get("team_name")
                ));

        //处理
        return requestPage.convert(e -> {
            if (productMap.get(e.getId()) != null) {
                //设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            if (reviewRecordMapFinal.get(e.getId()) != null) {
                //存疑记录
                e.setEvaluationReviewRecords(reviewRecordMapFinal.get(e.getId()));
            }
            e.setCategoryReviewTeamName(categoryTeamNameMap.get(e.getMdgCatCodeTop()));
            return e;
        });
    }

    @Override
    public Boolean approveBatch(EquipmentApprovedDTO equipmentApprovedDTO) {
        if (ObjectUtil.isEmpty(equipmentApprovedDTO.getNeedRequestIdList())) {
            throw new ValidateCodeException("请选择要通过的数据");
        }

        // 获取相关数据
        List<OperationAudit> operationAuditList = operationAuditService.list(Wrappers.<OperationAudit>lambdaQuery()
                .in(OperationAudit::getNeedsRequestId, equipmentApprovedDTO.getNeedRequestIdList()));

        long rejectedCount = operationAuditList.stream().filter(operationAudit -> "2".equals(operationAudit.getEquipmentApproved())).count();
        if (rejectedCount > 0) {
            throw new ValidateCodeException("已被驳回的数据无法修改状态");
        }

        ShopUser shopUser = SecurityUtils.getUser();
        operationAuditList.forEach(operationAudit -> {
            operationAudit.setEquipmentApproved("1");
            operationAudit.setEquipmentApprovedUserName(shopUser.getUsername());
            operationAudit.setEquipmentApprovedFullName(shopUser.getFullname());
            operationAudit.setEquipmentApprovedTime(LocalDateTime.now());
        });
        operationAuditService.updateBatchById(operationAuditList);
        return true;
    }

    @Override
    @SneakyThrows
    public void export(EquipmentApprovedQuery query, HttpServletResponse resp) {
        List<EquipmentApprovedVO> requestList = operationAuditMapper.getNeedsRequestListForEquipment(query);
        for (EquipmentApprovedVO needsRequest : requestList) {
            if (StringUtils.isNotBlank(needsRequest.getRecordAuditState()) && !needsRequest.getRecordAuditState().equals(needsRequest.getSubmitState())) {
                needsRequest.setSubmitState(needsRequest.getRecordAuditState());
            }
        }
        //查询商品信息
        List<Long> reqIds = requestList.stream().map(EquipmentApprovedVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>(12);
        if (!reqIds.isEmpty()) {
            List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                    .in(NeedsRequestThirdProduct::getNeedsRequestId, reqIds));
            if (!products.isEmpty()) {
                map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
            }
        }
        //查询商品信息
        Map<Long, List<EvaluationReviewRecord>> reviewRecordMap = new HashMap<>(12);

        //存疑数据单独处理
        if (!reqIds.isEmpty()) {
            List<EvaluationReviewRecord> evaluationReviewRecords = evaluationReviewRecordMapper.selectList(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                            .eq(EvaluationReviewRecord::getEvaluationBatchCode, query.getEvaluationBatchCode())
                            //暂不过滤存疑类型
//                    .eq(EvaluationReviewRecord::getAuditState,ReviewRecordStateEnum.STATE_DOUBT.getCode())
                            .in(EvaluationReviewRecord::getNeedRequestId, reqIds)
            );
            if (!evaluationReviewRecords.isEmpty()) {
                reviewRecordMap = evaluationReviewRecords.stream().collect(Collectors.groupingBy(EvaluationReviewRecord::getNeedRequestId));
            }
        }
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        Map<Long, List<EvaluationReviewRecord>> reviewRecordMapFinal = reviewRecordMap;
        //处理
        List<EquipmentApprovedExportVO> exportVOList =  requestList.stream().map(e -> {
            if (productMap.get(e.getId()) != null) {
                //设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            if (reviewRecordMapFinal.get(e.getId()) != null) {
                //存疑记录
                e.setEvaluationReviewRecords(reviewRecordMapFinal.get(e.getId()));
            }
            EquipmentApprovedExportVO exportVO = new EquipmentApprovedExportVO();
            BeanUtil.copyProperties(e, exportVO);
            if (ObjectUtil.isNotEmpty(e.getEquipmentApproved())) {
                exportVO.setEquipmentApproved(EquipmentApprovedStatusEnum.getDesc(e.getEquipmentApproved()));
            } else {
                exportVO.setEquipmentApproved(EquipmentApprovedStatusEnum.NOT_REVIEW.getDesc());
            }
            if (ObjectUtil.isNotEmpty(e.getSubmitState())) {
                exportVO.setSubmitState(NeedRequestAuditEnum.getDescByCode(exportVO.getSubmitState()));
            }
            return exportVO;
        }).collect(Collectors.toList());

        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("批次商品表.xlsx", "UTF-8");
        resp.setHeader("Content-Disposition", "attachment;filename=" + fileName);

        ExportDataValidationHandler exportDataValidationHandler = new ExportDataValidationHandler();
        List<ListProperty> listProperties = new ArrayList<>();
        ListProperty lp = new ListProperty();
        lp.setDataCol(38);
        lp.setDataRow(exportVOList.size());
        lp.setTitle("物装部是否通过");
        lp.setDataValidationDescList(Arrays.asList(EquipmentApprovedStatusEnum.APPROVE.getDesc(), EquipmentApprovedStatusEnum.REJECT.getDesc()
        ,EquipmentApprovedStatusEnum.NOT_REVIEW.getDesc()));
        listProperties.add(lp);
        exportDataValidationHandler.setListProperties(listProperties);

        EasyExcel.write(resp.getOutputStream(), EquipmentApprovedExportVO.class)
                .registerWriteHandler(exportDataValidationHandler)
                .sheet("审核数据")
                .doWrite(exportVOList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean importFile(List<EquipmentApprovedExportVO> inputList) {
        // 增加校验，必须是一个批次
        List<String> batchCodeList = inputList.stream().map(EquipmentApprovedExportVO::getEvaluationBatchCode).distinct().collect(Collectors.toList());
        if (ObjectUtil.isEmpty(batchCodeList)) {
            throw new ValidateCodeException("没有相关批次号");
        }
        if (batchCodeList.size() >= 2) {
            throw new ValidateCodeException("一次导入只能导入一个批次的信息");
        }

        // 只能将未审核或者已通过改为驳回，或者将未审核改为通过
        List<EquipmentApprovedVO> rejectedList;
        List<Long> approvedList;
        // 先获取原有数据
        EquipmentApprovedQuery query = new EquipmentApprovedQuery();
        List<String> recordsList = inputList.stream().map(EquipmentApprovedExportVO::getPurchaseRecord).collect(Collectors.toList());

        Map<String, String> inputStatusMap = inputList.stream()
                .collect(Collectors.toMap(EquipmentApprovedExportVO::getPurchaseRecord, e -> EquipmentApprovedStatusEnum.getCode(e.getEquipmentApproved())));
        Map<String, String> remarkMap = new HashMap<>(12);
        for (EquipmentApprovedExportVO vo : inputList) {
            if (vo.getPurchaseRecord() != null) {
                remarkMap.put(vo.getPurchaseRecord(), vo.getAuditRemark());
            } else {
                throw new ValidateCodeException("有提报单号为空");
            }
        }
        if (ObjectUtil.isEmpty(recordsList)) {
            throw new ValidateCodeException("没有对应的订单");
        }
        query.setPurchaseRecordsList(recordsList);
        List<EquipmentApprovedVO> equipmentApprovedVOList = operationAuditMapper.getNeedsRequestListForEquipment(query);
        if (ObjectUtil.isEmpty(equipmentApprovedVOList)) {
            throw new ValidateCodeException("查询不到对应的订单");
        }

        rejectedList = equipmentApprovedVOList.stream().filter(equipmentApprovedVO -> {
            String oldStatus = equipmentApprovedVO.getEquipmentApproved();
            if (ObjectUtil.isEmpty(oldStatus)) {
                oldStatus = EquipmentApprovedStatusEnum.NOT_REVIEW.getCode();
            }

            String inputStatus = inputStatusMap.get(equipmentApprovedVO.getPurchaseRecord());
            if (ObjectUtil.isEmpty(inputStatus)) {
                throw new ValidateCodeException(equipmentApprovedVO.getPurchaseRecord() + "数据错误");
            }
            return "2".equals(inputStatus) && !"2".equals(oldStatus);
        }).peek(equipmentApprovedVO -> {
            String aduitRemark = remarkMap.get(equipmentApprovedVO.getPurchaseRecord());
            if (ObjectUtil.isEmpty(aduitRemark)) {
                throw new ValidateCodeException("驳回必须要填原因");
            }
            equipmentApprovedVO.setAuditRemark(aduitRemark);
        }).collect(Collectors.toList());

        approvedList = equipmentApprovedVOList.stream().filter(equipmentApprovedVO -> {
            String oldStatus = equipmentApprovedVO.getEquipmentApproved();
            if (ObjectUtil.isEmpty(oldStatus)) {
                oldStatus = EquipmentApprovedStatusEnum.NOT_REVIEW.getCode();
            }
            String inputStatus = inputStatusMap.get(equipmentApprovedVO.getPurchaseRecord());
            if (ObjectUtil.isEmpty(inputStatus)) {
                throw new ValidateCodeException(equipmentApprovedVO.getPurchaseRecord() + "数据错误");
            }
            return "1".equals(inputStatus) && "0".equals(oldStatus);
        }).map(EquipmentApprovedVO::getId).collect(Collectors.toList());

        if (ObjectUtil.isNotEmpty(rejectedList)) {
            evaluationReviewService.rejectionEquipment(rejectedList);
        }

        if (ObjectUtil.isNotEmpty(approvedList)) {
            EquipmentApprovedDTO equipmentApprovedDTO  = new EquipmentApprovedDTO();
            equipmentApprovedDTO.setNeedRequestIdList(approvedList);
            this.approveBatch(equipmentApprovedDTO);
        }
        return true;
    }
}
