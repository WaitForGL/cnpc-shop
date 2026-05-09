package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.constant.OperationBatchConstant;
import com.cnpc.shop.standardcommodity.dto.operationbatchpublish.ImportPublishProductAddCode;
import com.cnpc.shop.standardcommodity.dto.operationbatchpublish.ImportPublishProductAddCodeResult;
import com.cnpc.shop.standardcommodity.dto.operationbatchpublish.OperationBatchPublishAddDTO;
import com.cnpc.shop.standardcommodity.dto.operationbatchpublish.PublishProductDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustBatchStateEnum;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcMdmProductMapper;
import com.cnpc.shop.standardcommodity.query.NeedsRequestSimpleQuery;
import com.cnpc.shop.standardcommodity.query.operationbatchpublish.OperationBatchPublishQuery;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.service.OperationPublishBatchService;
import com.cnpc.shop.standardcommodity.service.ProductBatchLogService;
import com.cnpc.shop.standardcommodity.vo.AdjustEncodingFlagCountVO;
import com.cnpc.shop.standardcommodity.vo.EncodingFlagCountVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 调价-发布批次
 *
 * @author yangmingquan
 * @date 2025-08-14 08:40:21
 */
@Service
@RequiredArgsConstructor
public class OperationPublishBatchServiceImpl extends ServiceImpl<OperationPublishBatchMapper, OperationPublishBatch> implements OperationPublishBatchService {

    private final OperationBatchMapper operationBatchMapper;
    private final OperationAuditMapper operationAuditMapper;
    private final AdjustBatchMapper adjustBatchMapper;
    private final NeedsRequestMapper needsRequestMapper;
    private final EsCnpcMdmProductMapper esCnpcMdmProductMapper;
    private final RemoteUserService remoteUserService;
    private final ProductBatchLogService productBatchLogService;
    private final AuditReferencePriceMapper auditReferencePriceMapper;
    private final NeedsRequestService needsRequestService;
    private final AdjustNeedsRequestMapper adjustNeedsRequestMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addBatch(OperationBatchPublishAddDTO dto) {
        //校验评审批次和调价批次是否已发布
        checkEvaluationBatchIsPublish(dto);
        //校验发布批次是否存在
        List<OperationPublishBatch> currentList = baseMapper.selectList(Wrappers.<OperationPublishBatch>lambdaQuery()
                .and(w ->
                        w.eq(OperationPublishBatch::getBatchCode, dto.getBatchCode())
                                .or()
                                .eq(OperationPublishBatch::getBatchName, dto.getBatchName())
                )
        );
        if (!currentList.isEmpty()) {
            throw new ValidateCodeException("发布批次code或name已存在");
        }
        //插入数据
        OperationPublishBatch insert = new OperationPublishBatch();
        insert.setBatchName(dto.getBatchName());
        insert.setBatchCode(dto.getBatchCode());
        insert.setPublishState(PulishBatchStateEnum.NO.getCode());
        insert.setCreatedByFullName(SecurityUtils.getUser().getFullname());
        insert.setUpdatedByFullName(SecurityUtils.getUser().getFullname());
        int insertNum = baseMapper.insert(insert);
        if (insertNum == 0) {
            throw new ValidateCodeException("发布批次创建失败！");
        }
        List<String> evaluationBatchCodes = dto.getEvaluationBatchCodes() == null ? new ArrayList<>() : dto.getEvaluationBatchCodes().stream().distinct().collect(Collectors.toList());
        if (!evaluationBatchCodes.isEmpty()) {
            //更新发布批次号
            int operationBatchNum = operationBatchMapper.update(null, Wrappers.lambdaUpdate(OperationBatch.class)
                    .set(OperationBatch::getPublishBatchCode, insert.getBatchCode())
                    .set(OperationBatch::getPublishBatchName, insert.getBatchName())
                    .in(OperationBatch::getBatchCode, evaluationBatchCodes)
                    .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                    .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_PUBLIC_NOTICE_COMPLETED.getCode())
                    .isNull(OperationBatch::getPublishBatchCode)
            );
            if (operationBatchNum < evaluationBatchCodes.size()) {
                throw new ValidateCodeException("数据已过期请刷新后重试！");
            }
        }
        List<String> adjustBatchCodes = dto.getAdjustBatchCodes() == null ? new ArrayList<>() : dto.getAdjustBatchCodes();
        if (!adjustBatchCodes.isEmpty()) {
            //更新发布批次号
            int adjustBatchNum = adjustBatchMapper.update(null, Wrappers.lambdaUpdate(AdjustBatch.class)
                    .set(AdjustBatch::getPublishBatchCode, insert.getBatchCode())
                    .set(AdjustBatch::getPublishBatchName, insert.getBatchName())
                    .set(AdjustBatch::getState, AdjustBatchStateEnum.STATE_CONFIRMED.getCode())
                    .in(AdjustBatch::getBatchCode, adjustBatchCodes)
                    .isNull(AdjustBatch::getPublishBatchCode)
                    .eq(AdjustBatch::getState, AdjustBatchStateEnum.STATE_RELEASED.getCode())
            );
            if (adjustBatchNum < adjustBatchCodes.size()) {
                throw new ValidateCodeException("数据已过期请刷新后重试！");
            }
        }
        return Boolean.TRUE;
    }

    public void checkEvaluationBatchIsPublish(OperationBatchPublishAddDTO dto) {
        int codeSize = 0;
        codeSize += dto.getEvaluationBatchCodes() == null ? 0 : dto.getEvaluationBatchCodes().size();
        codeSize += dto.getAdjustBatchCodes() == null ? 0 : dto.getAdjustBatchCodes().size();
        if (codeSize == 0) {
            throw new ValidateCodeException("请选择批次！");
        }
        int size = 0;
        if (null != dto.getEvaluationBatchCodes() && !dto.getEvaluationBatchCodes().isEmpty()) {
            List<String> evaluationBatchCodes = dto.getEvaluationBatchCodes().stream().distinct().collect(Collectors.toList());
            //校验评审批次
            List<OperationBatch> operationBatches = operationBatchMapper.selectList(Wrappers.lambdaQuery(OperationBatch.class)
                    .in(OperationBatch::getBatchCode, evaluationBatchCodes)
                    .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                    .isNull(OperationBatch::getPublishBatchCode)
                    .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_PUBLIC_NOTICE_COMPLETED.getCode())
            );
            if (operationBatches.size() < evaluationBatchCodes.size()) {
                throw new ValidateCodeException("需求评审批次已存在发布批次中！");
            }
            size += operationBatches.size();
        }
        if (null != dto.getAdjustBatchCodes() && !dto.getAdjustBatchCodes().isEmpty()) {
            List<String> adjustBatchCodes = dto.getAdjustBatchCodes().stream().distinct().collect(Collectors.toList());
            List<AdjustBatch> adjustBatches = adjustBatchMapper.selectList(Wrappers.lambdaQuery(AdjustBatch.class)
                            .in(AdjustBatch::getBatchCode, adjustBatchCodes)
                            .isNull(AdjustBatch::getPublishBatchCode)
//                    .eq(AdjustBatch::getState, AdjustBatchStateEnum.STATE_RELEASED.getCode())
            );
            if (adjustBatches.size() < adjustBatchCodes.size()) {
                throw new ValidateCodeException("调价批次已存在发布批次中！");
            }
            size += adjustBatches.size();
        }
        if (size == 0) {
            throw new ValidateCodeException("选择的批次无法使用，请刷新后使用");
        }

    }

    @Override
    public IPage<OperationPublishBatch> getBatchPage(Page<OperationPublishBatch> page, OperationBatchPublishQuery query) {
        Page<OperationPublishBatch> result = baseMapper.getBatchPage(page, query);
        Map<String, List<OperationBatch>> operationBatchMap = new HashMap<>();
        Map<String, List<AdjustBatch>> adjustBatchMap = new HashMap<>();

        if (!result.getRecords().isEmpty()) {
            List<String> publishBatchCodes = result.getRecords().stream().map(OperationPublishBatch::getBatchCode).collect(Collectors.toList());
            List<OperationBatch> operationBatches = operationBatchMapper.selectList(Wrappers.<OperationBatch>lambdaQuery()
                    .in(OperationBatch::getPublishBatchCode, publishBatchCodes)
                    .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
            );
            operationBatchMap = operationBatches.stream().collect(Collectors.groupingBy(OperationBatch::getPublishBatchCode));
            if (!operationBatches.isEmpty()) {
                //查询未补充完成数量（已公示、正常上架、未补码）
                NeedsRequestSimpleQuery simpleQuery = new NeedsRequestSimpleQuery();
                simpleQuery.setEvaluationBatchCodes(operationBatches.stream().map(OperationBatch::getBatchCode).collect(Collectors.toList()));
                simpleQuery.setEncodingFlag(WhetherEnum.NO.getCode());
                simpleQuery.setEqStatuses(Collections.singletonList(NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode()));
                simpleQuery.setTemporarilyNotShelf(WhetherEnum.NO.getCode());
                List<EncodingFlagCountVO> flagCountVOList = operationAuditMapper.selectEncodingFlagCount(simpleQuery);
                //对数据进行分组
                Map<String, EncodingFlagCountVO> flagCountMap = new HashMap<>();
                flagCountMap = flagCountVOList.stream().collect(Collectors.toMap(EncodingFlagCountVO::getEvaluationBatchCode, Function.identity()));
                for (OperationBatch operationBatch : operationBatches) {
                    EncodingFlagCountVO count = flagCountMap.get(operationBatch.getBatchCode());
                    operationBatch.setNoEncodingFlagNum(count == null ? 0 : count.getFlagNum());
                }
            }

            List<AdjustBatch> adjustBatchList = adjustBatchMapper.selectList(Wrappers.<AdjustBatch>lambdaQuery()
                    .in(AdjustBatch::getPublishBatchCode, publishBatchCodes)
            );
            if (!adjustBatchList.isEmpty()) {
                List<AdjustEncodingFlagCountVO> count = adjustNeedsRequestMapper.selectEncodingFlagCount(adjustBatchList.stream().map(AdjustBatch::getBatchCode).collect(Collectors.toList())
                        , ShelfStateEnum.PUT_ON_SHELF.getCode());
                Map<String, AdjustEncodingFlagCountVO> flagCountMap = count.stream().collect(Collectors.toMap(AdjustEncodingFlagCountVO::getAdjustBatchCode, Function.identity()));
                for (AdjustBatch adjustBatch : adjustBatchList) {
                    AdjustEncodingFlagCountVO countVO = flagCountMap.get(adjustBatch.getBatchCode());
                    adjustBatch.setNoEncodingFlagNum(countVO == null ? 0 : countVO.getFlagNum());
                }
            }
            adjustBatchMap = adjustBatchList.stream().collect(Collectors.groupingBy(AdjustBatch::getPublishBatchCode));

        }
        Map<String, List<OperationBatch>> finalOperationBatchMap = operationBatchMap;
        Map<String, List<AdjustBatch>> finalAdjustBatchMap = adjustBatchMap;
        return result.convert(publishBatch -> {
            publishBatch.setFillEncodingFlag(WhetherEnum.YES.getCode());
            List<OperationBatch> operationBatches = finalOperationBatchMap.get(publishBatch.getBatchCode());
            if (null != operationBatches) {
                int count = operationBatches.stream().mapToInt(OperationBatch::getNoEncodingFlagNum).sum();
                if (count > 0) {
                    publishBatch.setFillEncodingFlag(WhetherEnum.NO.getCode());
                }
                publishBatch.setOperationBatchList(operationBatches);
            }
            List<AdjustBatch> adjustBatches = finalAdjustBatchMap.get(publishBatch.getBatchCode());
            if (null != adjustBatches) {
                int count = adjustBatches.stream().mapToInt(AdjustBatch::getNoEncodingFlagNum).sum();
                if (count > 0) {
                    publishBatch.setFillEncodingFlag(WhetherEnum.NO.getCode());
                }
                publishBatch.setAdjustBatchList(adjustBatches);
            }
            return publishBatch;
        });
    }

    @Override
    public IPage<OperationBatch> canAddEvaluationPage(Page<OperationBatch> page, OperationBatchPublishQuery query) {
        Page<OperationBatch> resultPage = operationBatchMapper.selectPage(page, Wrappers.<OperationBatch>lambdaQuery().
                eq(StringUtils.isNotBlank(query.getBatchCode()), OperationBatch::getBatchCode, query.getBatchCode())
                .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_PUBLIC_NOTICE_COMPLETED.getCode())
                .isNull(OperationBatch::getPublishBatchCode)
                .orderByDesc(OperationBatch::getCreatedTime)
        );

        //获取创建人姓名
        String userNames = resultPage.getRecords().stream().map(OperationBatch::getCreatedBy).distinct().collect(Collectors.joining(StrUtil.COMMA));
        Map<String, SysUser> sysUserMap = remoteUserService.getUserByUsernames(userNames, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
        return resultPage.convert(operationBatch -> {
            operationBatch.setCreatedByName(sysUserMap.get(operationBatch.getCreatedBy()).getFullname());
            return operationBatch;
        });
    }

    @Override
    public OperationPublishBatch getAddEvaluation(Page<OperationBatch> page, Long publishBatchId) {
        OperationPublishBatch publishBatch = baseMapper.selectById(publishBatchId);
        if (publishBatch == null) {
            throw new ValidateCodeException("发布批次不存在");
        }
        List<OperationBatch> operationBatchList = operationBatchMapper.selectList(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                .eq(OperationBatch::getPublishBatchCode, publishBatch.getBatchCode())
        );
        //获取创建人姓名
        if (!operationBatchList.isEmpty()) {
            String userNames = operationBatchList.stream().map(OperationBatch::getCreatedBy).distinct().collect(Collectors.joining(StrUtil.COMMA));
            Map<String, SysUser> sysUserMap = remoteUserService.getUserByUsernames(userNames, SecurityUtils.getUser().getTenantId().toString(), SecurityConstants.FROM_IN).getData();
            operationBatchList.forEach(operationBatch -> {
                operationBatch.setCreatedByName(sysUserMap.get(operationBatch.getCreatedBy()).getFullname());
            });
        }

        List<AdjustBatch> adjustBatchList = adjustBatchMapper.selectList(Wrappers.<AdjustBatch>lambdaQuery()
                .eq(AdjustBatch::getPublishBatchCode, publishBatch.getBatchCode())
        );
        publishBatch.setAdjustBatchList(adjustBatchList);
        publishBatch.setOperationBatchList(operationBatchList);
        return publishBatch;
    }


    @Override
    public IPage<OperationPublishBatch> publishPage(Page<OperationPublishBatch> page, OperationBatchPublishQuery query) {
        query.setPublishState(PulishBatchStateEnum.YES.getCode());
        IPage<OperationPublishBatch> result = this.getBatchPage(page, query);
        return result;
    }
}
