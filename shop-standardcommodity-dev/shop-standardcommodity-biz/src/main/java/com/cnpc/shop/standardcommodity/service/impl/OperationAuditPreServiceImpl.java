package com.cnpc.shop.standardcommodity.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.OperationBatchConstant;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.operationpre.ImportOperationPreAudit;
import com.cnpc.shop.standardcommodity.dto.operationpre.ImportOperationPreAuditResult;
import com.cnpc.shop.standardcommodity.dto.operationpre.OperationPreAuditDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.entity.es.RejectedProduct;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.handler.ExportDataValidationHandler;
import com.cnpc.shop.standardcommodity.handler.ListProperty;
import com.cnpc.shop.standardcommodity.listener.ExcelBatchReadListener;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.mapper.es.EsRejectedProductMapper;
import com.cnpc.shop.standardcommodity.query.OperationProductPreQuery;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.vo.ProductInMdmInfoVO;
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 运营机构审核业务表-待办
 *
 * @author yangmingquan
 * @date 2024-12-27 18:34:39
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OperationAuditPreServiceImpl implements OperationAuditPreService {

    private final NeedsRequestMapper needsRequestMapper;
    private final OperationAuditMapper operationAuditMapper;
    private final EsRejectedProductMapper esRejectedProductMapper;
    private final OperationAuditService operationAuditService;
    private final CnpcProductService cnpcProductService;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;
    private final ProcessAuditRecordService processAuditRecordService;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;
    private final CategoryReviewTeamService categoryReviewTeamService;
    private final CategoryReviewTeamUserMapper categoryReviewTeamUserMapper;
    private final AuditReferencePriceMapper auditReferencePriceMapper;
    private final NeedsRequestService needsRequestService;
    private final OperationBatchMapper operationBatchMapper;

    private final CategoryReviewTeamMapper categoryReviewTeamMapper;
    private static final String MSG_DATA_EXPIRE = "数据不是最新，请刷新后重试!";
    private static final String EXCEL_SUFFIX = ".xlsx";
    private static final String APPLICATION_FORM = "采购申请表";


    /**
     * 校验用户权限
     *
     * @param query
     */
    public void userCheckMdgCodes(OperationProductPreQuery query) {
        List<String> mdgTopCodes = categoryReviewTeamService.queryMdgTopCodeListByUserName(SecurityUtils.getUser().getUsername());
        if (ObjectUtil.isEmpty(mdgTopCodes)) {
            throw new ValidateCodeException("当前用户未配置采购品类，请配置后重试！");
        }
        query.setMdgTopCodes(mdgTopCodes);
    }

    @Override
    public IPage<NeedsRequestListVO> getNeedsRequestPage(Page<NeedsRequestListVO> page, OperationProductPreQuery query) {
        if(ObjectUtil.isNotEmpty(query.getProcessStartTime()) && ObjectUtil.isNotEmpty(query.getProcessEndTime())){
            NeedRequestAuditEnum enterpriseStatePass = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS;
            query.setAuditStatus(enterpriseStatePass.getCode());
        }
        Page<NeedsRequestListVO> requestPage = getNeedsRequest(page, query);
        //查询商品信息
        List<Long> reqIds = requestPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>();
        if (!reqIds.isEmpty()) {
            List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                    .in(NeedsRequestThirdProduct::getNeedsRequestId, reqIds));
            if (!products.isEmpty()) {
                map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
            }
        }
        //查询商品信息
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        //处理
        return requestPage.convert(e -> {
            if (productMap.get(e.getId()) != null) {
                //设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            return e;
        });
    }


    @Override
    public Page<NeedsRequestListVO> getNeedsRequest(Page<NeedsRequestListVO> page, OperationProductPreQuery query) {
        Page<NeedsRequestListVO> requestPage = null;
        //判断当前用户是否是初审人员，不是则不展示
        List<CategoryReviewTeamUser> users = getUserLevelObject();
        if (users.isEmpty()) {
            return new Page<>();
        }
        String[] auditState = null;
        //去除合并数据
        query.setQueryMerge(WhetherEnum.YES.getCode());
        //查询【电商采购管理员初次】合并数量
        Integer mergeLevel = MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode();
        Integer[] mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode()};
        //设置用户可以查询的mdg分类
        userCheckMdgCodes(query);
        switch (query.getPageType()) {
            case "0":
                // 未审核(电商采购管理员提交)
                query.setAuditState(NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode());
                query.setUndertakerPreReviewLevel(1);
                break;
            case "1":
                // 审核通过(品类组已通过)
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS.getCode(),

                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REJECT.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(),

                        NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),

                        NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                };
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "2":
                // 审核拒绝
                query.setAuditState(NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_REJECT.getCode());
                break;
            case "3":
                // 审核驳回
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN.getCode()};
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "4":
                // 电商运营专员驳回、电商运营复核驳回
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode()};
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "5":
                // 组长单位驳回
                auditState = new String[]{NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode()};
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "6":
                // 品类组复审驳回
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode()};
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "7":
                // 工程和物装管理部评审驳回、工程和物装管理部会审驳回
                auditState = new String[]{NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode()};
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()
                };
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            default:
                throw new ValidateCodeException("分页类型参数不能为空！");
        }
        query.setMergeLevels(Arrays.asList(mergerLevels));
        query.setMergeLevel(mergeLevel);
        requestPage = operationAuditMapper.getUndertakerPreRequestPage(page, query);
        updateState(requestPage.getRecords());
        //补充审批部门的公司
        needsRequestService.getAuditRecordInfo(requestPage.getRecords());
        return requestPage;
    }

    public void updateState(List<NeedsRequestListVO> needsRequests) {
        for (NeedsRequestListVO needsRequest : needsRequests) {
            if (StringUtils.isNotBlank(needsRequest.getRecordAuditState()) && !needsRequest.getRecordAuditState().equals(needsRequest.getSubmitState())) {
                needsRequest.setSubmitState(needsRequest.getRecordAuditState());
            }
        }
    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public R<List<ProductInMdmInfoVO>> approveRequest(OperationPreAuditDTO dto) {
//        //校验三级级审核是否配置完成
//        checkLevelAudit();
//        String[] status = new String[]{NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode(),
//                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode(),
//                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode(),
//        };
//        List<NeedsRequest> needsRequests = needsRequestMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class)
//                .in(NeedsRequest::getId, dto.getNeedsRequestIds())
//                .in(NeedsRequest::getSubmitState, Arrays.asList(status)));
//        if (needsRequests.size() != dto.getNeedsRequestIds().size()) {
//            throw new ValidateCodeException("提报商品不存在，请刷新后重试!");
//        }
//        needsRequestService.checkDataIntegrityAndFullMdg(needsRequests);
//        needsRequestService.checkDataMoney(needsRequests);
//        //校验商品在商品库、限制库存在
//        R<List<ProductInMdmInfoVO>> result = cnpcProductService.checkNeedsRequestHaveAudit(needsRequests);
//        if (CommonConstants.SUCCESS != result.getCode()) {
//            return result;
//        }
//        //查询【局级单位】所有的合并
//        List<Long> allIds = new ArrayList<>(dto.getNeedsRequestIds());
//        List<Long> mergeIds = getMergeRequestIds(dto.getNeedsRequestIds(), MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE);
//        allIds.addAll(mergeIds);
//        //更新状态
//        NeedRequestAuditEnum updateAudit = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS;
//        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
//                .set(NeedsRequest::getSubmitState, updateAudit.getCode())
//                .set(NeedsRequest::getUpdatedBy, SecurityUtils.getUser().getUsername())
//                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
//                .in(NeedsRequest::getId, allIds)
//                .in(NeedsRequest::getSubmitState, Arrays.asList(status))
//        );
//        //提交成功，插入数据
//        if (num != allIds.size()) {
//            throw new ValidateCodeException("商品状态已变更，请刷新后操作!");
//        }
//        //更新复核
//        updateFirstPass(allIds, dto);
//        //更新备审
//        updateSecondPass( needsRequests, dto);
//        //查询当前登陆人对应审核组名称
//        CategoryReviewTeam currentUserReviewTeam = getCurrentUserReviewTeam();
//        //保存审核记录
//        processAuditRecordService.insertAuditRecordListByGroup(allIds, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
//                updateAudit.getCode(), updateAudit.getDesc(),currentUserReviewTeam);
//        return R.ok();
//    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<List<ProductInMdmInfoVO>> approveRequest(OperationPreAuditDTO dto) {
        //校验三级级审核是否配置完成
        checkLevelAudit();
        String[] status = new String[]{NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode()
        };
        List<NeedsRequest> needsRequests = needsRequestMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class)
                .in(NeedsRequest::getId, dto.getNeedsRequestIds())
                .in(NeedsRequest::getSubmitState, Arrays.asList(status)));
        if (needsRequests.size() != dto.getNeedsRequestIds().size()) {
            throw new ValidateCodeException("提报商品不存在，请刷新后重试!");
        }
        needsRequestService.checkDataIntegrityAndFullMdg(needsRequests);
        needsRequestService.checkDataMoney(needsRequests);
        //校验商品在商品库、限制库存在
        R<List<ProductInMdmInfoVO>> result = cnpcProductService.checkNeedsRequestHaveAudit(needsRequests);
        if (CommonConstants.SUCCESS != result.getCode()) {
            return result;
        }
        //查询【局级单位】所有的合并
        List<Long> allIds = new ArrayList<>(dto.getNeedsRequestIds());
        List<Long> mergeIds = getMergeRequestIds(dto.getNeedsRequestIds(), MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE);
        allIds.addAll(mergeIds);
        //更新状态
        NeedRequestAuditEnum updateAudit = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS;
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, updateAudit.getCode())
                .set(NeedsRequest::getUpdatedBy, SecurityUtils.getUser().getUsername())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .in(NeedsRequest::getId, allIds)
                .in(NeedsRequest::getSubmitState, Arrays.asList(status))
        );
        //提交成功，插入数据
        if (num != allIds.size()) {
            throw new ValidateCodeException("商品状态已变更，请刷新后操作!");
        }
        //更新复核
        updateSecondPass(allIds, dto);
        //查询当前登陆人对应审核组名称
        CategoryReviewTeam currentUserReviewTeam = getCurrentUserReviewTeam();
        //保存审核记录
        processAuditRecordService.insertAuditRecordListByGroup(allIds, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                updateAudit.getCode(), updateAudit.getDesc(),currentUserReviewTeam);
        return R.ok();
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

//    public void updateFirstPass(List<Long> allIds, OperationPreAuditDTO dto) {
//        //补充审核信息
//        OperationAudit operationAudit = fillOperationAudit();
//        //插入字段拓展表
//        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
//                .in(OperationAudit::getNeedsRequestId, allIds));
//        //有的更新
//        if (!auditList.isEmpty()) {
//            List<Long> auditIds = auditList.stream().map(OperationAudit::getId).collect(Collectors.toList());
//            operationAuditMapper.update(operationAudit, Wrappers.<OperationAudit>lambdaUpdate()
//                    .set(OperationAudit::getAuditTime, LocalDateTime.now())
//                    .set(OperationAudit::getUndertakerPreId, SecurityUtils.getUser().getId())
//                    .set(OperationAudit::getUndertakerPreName, SecurityUtils.getUser().getUsername())
//                    .set(OperationAudit::getUndertakerPreFullName, SecurityUtils.getUser().getFullname())
//                    .set(OperationAudit::getUndertakerPreAuditRemark, dto.getAuditRemark())
//                    .set(OperationAudit::getUndertakerPreTime, LocalDateTime.now())
//                    .set(OperationAudit::getUndertakerPreReviewDoubt, WhetherEnum.NO.getCode())
//                    .in(OperationAudit::getId, auditIds)
//            );
//        }
//    }

    public void updateSecondPass(List<Long> allIds, OperationPreAuditDTO dto) {
        //补充审核信息
        OperationAudit operationAudit = fillOperationAudit();
        //插入字段拓展表
        //查询所有【复核驳回】的提报商品
        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
                .in(OperationAudit::getNeedsRequestId, allIds));
        //有的更新
        if (!auditList.isEmpty()) {
            List<Long> auditIds = auditList.stream().map(OperationAudit::getId).collect(Collectors.toList());
            operationAuditMapper.update(operationAudit, Wrappers.<OperationAudit>lambdaUpdate()
                    .set(OperationAudit::getAuditTime, LocalDateTime.now())
                    .set(OperationAudit::getUndertakerPreId, SecurityUtils.getUser().getId())
                    .set(OperationAudit::getUndertakerPreName, SecurityUtils.getUser().getUsername())
                    .set(OperationAudit::getUndertakerPreFullName, SecurityUtils.getUser().getFullname())
                    .set(OperationAudit::getUndertakerPreAuditRemark, dto.getAuditRemark())
                    .set(OperationAudit::getUndertakerPreTime, LocalDateTime.now())
                    .set(OperationAudit::getUndertakerPreReviewDoubt, WhetherEnum.NO.getCode())
                    .in(OperationAudit::getId, auditIds)
            );
        }
    }

//    public void updateSecondPass(List<Long> allIds, OperationPreAuditDTO dto) {
//        //补充审核信息
//        OperationAudit operationAudit = fillOperationAudit();
//        operationAudit.setUndertakerPreReviewLevel(3);
//        //插入字段拓展表
//        //查询所有备审驳回提报商品
//        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
//                .in(OperationAudit::getNeedsRequestId, allIds));
//        //有的更新
//        if (!auditList.isEmpty()) {
//            List<Long> auditIds = auditList.stream().map(OperationAudit::getId).collect(Collectors.toList());
//            operationAuditMapper.update(operationAudit, Wrappers.<OperationAudit>lambdaUpdate()
//                    .set(OperationAudit::getAuditTime, LocalDateTime.now())
//                    .set(OperationAudit::getUndertakerPreId, SecurityUtils.getUser().getId())
//                    .set(OperationAudit::getUndertakerPreName, SecurityUtils.getUser().getUsername())
//                    .set(OperationAudit::getUndertakerPreFullName, SecurityUtils.getUser().getFullname())
//                    .set(OperationAudit::getUndertakerPreAuditRemark, dto.getAuditRemark())
//                    .set(OperationAudit::getUndertakerPreTime, LocalDateTime.now())
//                    .set(OperationAudit::getUndertakerPreReviewDoubt, WhetherEnum.NO.getCode())
//                    .in(OperationAudit::getId, auditIds)
//            );
//        }
//    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<List<ProductInMdmInfoVO>> toReturnApprove(OperationPreAuditDTO dto) {
        //校验三级级审核是否配置完成
        checkLevelAudit();
        String[] status = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode()
        };
        List<NeedsRequest> needsRequests = needsRequestMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class)
                .in(NeedsRequest::getId, dto.getNeedsRequestIds())
                .in(NeedsRequest::getSubmitState, Arrays.asList(status)));
        if (needsRequests.size() != dto.getNeedsRequestIds().size()) {
            throw new ValidateCodeException("提报商品不存在，请刷新后重试!");
        }
        needsRequestService.checkDataIntegrityAndFullMdg(needsRequests);
        needsRequestService.checkDataMoney(needsRequests);
        //评审驳回
        toReturnApproveToEvaluationReturn(needsRequests, dto);
        //其他驳回(运营机构驳回、运营机构复核驳回、组长单位驳回、会审驳回)
        toReturnApproveToOtherReturn(needsRequests, dto);
        return R.ok();
    }


    /**
     * 武装部评审驳回
     *
     * @param requestsUnAudit
     * @param dto
     */
    public void toReturnApproveToEvaluationReturn(List<NeedsRequest> requestsUnAudit, OperationPreAuditDTO dto) {
        //评审驳回
        List<NeedsRequest> reviewReturnList = requestsUnAudit.stream().filter(n -> NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode().equals(n.getSubmitState())).collect(Collectors.toList());
        if (!reviewReturnList.isEmpty()) {
            List<Long> ids = reviewReturnList.stream().map(NeedsRequest::getId).collect(Collectors.toList());
            List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.<OperationAudit>lambdaUpdate().in(OperationAudit::getNeedsRequestId, ids));
            Set<String> batchSet = auditList.stream().map(OperationAudit::getEvaluationBatchCode).collect(Collectors.toSet());
            //对批次号进行分组
            Map<String, List<OperationAudit>> auditMap = auditList.stream().collect(Collectors.groupingBy(OperationAudit::getEvaluationBatchCode));
            Map<Long, NeedsRequest> needRequstMap = reviewReturnList.stream().collect(Collectors.toMap(NeedsRequest::getId, Function.identity()));
            //查询评审批次
            List<OperationBatch> commitedBatchList = operationBatchMapper.selectList(Wrappers.<OperationBatch>lambdaQuery()
                    .in(OperationBatch::getBatchCode, batchSet)
                    .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
            );
            //已提交批次
            List<String> commitBatch = new ArrayList<>();
            //未提交批次
            List<String> noCommitBatch = new ArrayList<>();
            for (OperationBatch batch : commitedBatchList) {
                //评审未开始
                if (OperateBatchStateEnum.BATCH_STATE_MERGING.getCode().equals(batch.getState()) || OperateBatchStateEnum.BATCH_STATE_NOT_STARTED.getCode().equals(batch.getState())) {
                    noCommitBatch.add(batch.getBatchCode());
                }
                //评审已开始
                else {
                    commitBatch.add(batch.getBatchCode());
                }
            }
            //已开始的批次
            if (!commitBatch.isEmpty()) {
                List<OperationAudit> commitAuditList = commitBatch.stream().map(auditMap::get)
                        .filter(Objects::nonNull).flatMap(List::stream).collect(Collectors.toList());

                List<NeedsRequest> commitRequestList = commitAuditList.stream().map(OperationAudit::getNeedsRequestId)
                        .map(needRequstMap::get).filter(Objects::nonNull).collect(Collectors.toList());
                commitBatchToPass(commitRequestList, dto);
            }
            //未开始的批次
            if (!noCommitBatch.isEmpty()) {
                List<OperationAudit> noCommitAuditList = noCommitBatch.stream().map(auditMap::get)
                        .filter(Objects::nonNull).flatMap(List::stream).collect(Collectors.toList());

                List<NeedsRequest> noCommitRequestList = noCommitAuditList.stream().map(OperationAudit::getNeedsRequestId)
                        .map(needRequstMap::get).filter(Objects::nonNull).collect(Collectors.toList());
                noCommitBatchToPass(noCommitRequestList, dto);
            }

        }
    }


    public void commitBatchToPass(List<NeedsRequest> commitRequestList, OperationPreAuditDTO dto) {
        List<Long> needRequestIds = commitRequestList.stream().map(NeedsRequest::getId).collect(Collectors.toList());
        //查询【局级单位】所有的合并
        List<Long> allIds = new ArrayList<>(needRequestIds);
        List<Long> mergeIds = getMergeRequestIds(needRequestIds, MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY);
        allIds.addAll(mergeIds);
        NeedRequestAuditEnum passEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS;
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, passEnum.getCode())
                .set(NeedsRequest::getUpdatedBy, SecurityUtils.getUser().getUsername())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .in(NeedsRequest::getId, allIds)
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode())
        );
        //提交成功，插入数据
        if (num != allIds.size()) {
            throw new ValidateCodeException("商品状态已变更，请刷新后操作!");
        }
        //补充审核信息
        OperationAudit operationAudit = fillOperationAudit();
        operationAuditMapper.update(operationAudit, Wrappers.<OperationAudit>lambdaUpdate()
                //清空评审相关信息
                .set(OperationAudit::getEvaluationBatchCode, null)
                .set(OperationAudit::getEvaluationBatchName, null)
                .set(OperationAudit::getEvaluationInBatchNo, null)
                .set(OperationAudit::getEvaluationState, null)
                //情况武装部审批信息
                .set(OperationAudit::getEquipmentApproved, "0")
                .set(OperationAudit::getEquipmentApprovedUserName, null)
                .set(OperationAudit::getEquipmentApprovedFullName, null)
                .set(OperationAudit::getEquipmentApprovedTime, null)
                .set(OperationAudit::getDeduplicationCompleted, WhetherEnum.NO.getCode())
                //设置审核人信息
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getUndertakerPreId, SecurityUtils.getUser().getId())
                .set(OperationAudit::getUndertakerPreName, SecurityUtils.getUser().getUsername())
                .set(OperationAudit::getUndertakerPreFullName, SecurityUtils.getUser().getFullname())
                .set(OperationAudit::getUndertakerPreAuditRemark, dto.getAuditRemark())
                .set(OperationAudit::getUndertakerPreTime, LocalDateTime.now())
                .in(OperationAudit::getNeedsRequestId, allIds)
        );
        //更新状态
        NeedRequestAuditEnum logEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS;
        //保存审核记录
        processAuditRecordService.insertAuditRecordList(allIds, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                logEnum.getCode(), logEnum.getDesc());
        //删除【运营机构专员】层级合并的记录
        Integer[] mergerLevelArr = new Integer[]{MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()};
        needsRequestMergeMapper.delete(Wrappers.<NeedsRequestMerge>lambdaQuery()
                .in(NeedsRequestMerge::getMainNeedRequestId, allIds)
                .in(NeedsRequestMerge::getMergeLevel, Arrays.asList(mergerLevelArr))
        );

    }

    public void noCommitBatchToPass(List<NeedsRequest> noCommitRequestList, OperationPreAuditDTO dto) {
        ShopUser shopUser = SecurityUtils.getUser();
        List<Long> updateReviewReturnList = new ArrayList<>();
        List<ProcessAuditRecord> recordList = new ArrayList<>();
        List<Long> ids = noCommitRequestList.stream().map(NeedsRequest::getId).collect(Collectors.toList());
        //查询合并数据
        List<NeedsRequestMerge> mergeRequests = getMergeRequest(ids, MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY);
        NeedRequestAuditEnum updateState = NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS;
        //记录审核日志
        updateCreate(noCommitRequestList, mergeRequests, dto.getAuditRemark(), NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS, recordList);
        //更新数据
        updateReviewReturnList.addAll(ids);
        updateReviewReturnList.addAll(mergeRequests.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList()));
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, updateState.getCode())
                .set(NeedsRequest::getUpdatedBy, shopUser.getUsername())
                .in(NeedsRequest::getId, updateReviewReturnList)
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode())
        );
        if (num < updateReviewReturnList.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //更新附属表信息
        operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                .set(OperationAudit::getAuditRemark, dto.getAuditRemark())
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getUndertakerId, shopUser.getId())
                .set(OperationAudit::getUndertakerName, shopUser.getUsername())
                .set(OperationAudit::getUndertakerFullName, shopUser.getFullname())
                .set(OperationAudit::getUndertakerTime, LocalDateTime.now())
                .set(OperationAudit::getEquipmentApproved, "0")
                .set(OperationAudit::getEquipmentApprovedUserName, null)
                .set(OperationAudit::getEquipmentApprovedFullName, null)
                .set(OperationAudit::getEquipmentApprovedTime, null)
                .in(OperationAudit::getNeedsRequestId, ids)
        );
        //设置审核记录
        processAuditRecordService.saveBatch(recordList);
    }

    /**
     * 其他驳回(运营机构驳回、运营机构复核驳回、组长单位驳回、会审驳回)
     *
     * @param requestsUnAudit
     * @param dto
     */
    public void toReturnApproveToOtherReturn(List<NeedsRequest> requestsUnAudit, OperationPreAuditDTO dto) {
        Map<String, List<NeedsRequest>> needRequestMap = requestsUnAudit.stream().filter(n -> !NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode().equals(n.getSubmitState()))
                .collect(Collectors.groupingBy(NeedsRequest::getSubmitState));
        needRequestMap.forEach((key, simpleNeedsRequests) -> {
            List<Long> needRequestIds = simpleNeedsRequests.stream().map(NeedsRequest::getId).collect(Collectors.toList());
            //查询【局级单位】所有的合并
            List<Long> allIds = new ArrayList<>(needRequestIds);
            List<Long> mergeIds = getMergeRequestIds(needRequestIds, MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY);
            allIds.addAll(mergeIds);
            NeedRequestAuditEnum passEnum = getPassEnum(key);
            int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                    .set(NeedsRequest::getSubmitState, passEnum.getCode())
                    .set(NeedsRequest::getUpdatedBy, SecurityUtils.getUser().getUsername())
                    .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                    .in(NeedsRequest::getId, allIds)
                    .eq(NeedsRequest::getSubmitState, key)
            );
            //提交成功，插入数据
            if (num != allIds.size()) {
                throw new ValidateCodeException("商品状态已变更，请刷新后操作!");
            }
            OperationAudit operationAudit = null;
            if (NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode().equals(key)) {
                //补充审核信息
                operationAudit = fillOperationAudit();
                //排重标志清空
                operationAudit.setDeduplicationCompleted(WhetherEnum.NO.getCode());
            }
            operationAuditMapper.update(operationAudit, Wrappers.<OperationAudit>lambdaUpdate()
                    .set(OperationAudit::getAuditTime, LocalDateTime.now())
                    .set(OperationAudit::getUndertakerPreId, SecurityUtils.getUser().getId())
                    .set(OperationAudit::getUndertakerPreName, SecurityUtils.getUser().getUsername())
                    .set(OperationAudit::getUndertakerPreFullName, SecurityUtils.getUser().getFullname())
                    .set(OperationAudit::getUndertakerPreAuditRemark, dto.getAuditRemark())
                    .set(OperationAudit::getUndertakerPreTime, LocalDateTime.now())
                    .in(OperationAudit::getNeedsRequestId, allIds)
            );
            //更新状态
            NeedRequestAuditEnum logEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS;
            //保存审核记录
            processAuditRecordService.insertAuditRecordList(allIds, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                    logEnum.getCode(), logEnum.getDesc());
            //如果是会审驳回，删除关联关系
            if (NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode().equals(key)) {
                //删除【运营机构专员】层级合并的记录
                Integer[] mergerLevelArr = new Integer[]{MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()};
                needsRequestMergeMapper.delete(Wrappers.<NeedsRequestMerge>lambdaQuery()
                        .in(NeedsRequestMerge::getMainNeedRequestId, allIds)
                        .in(NeedsRequestMerge::getMergeLevel, Arrays.asList(mergerLevelArr))
                );
            }
        });
    }

    public NeedRequestAuditEnum getPassEnum(String status) {
        NeedRequestAuditEnum currentEnum = NeedRequestAuditEnum.fromCode(status);
        NeedRequestAuditEnum result = null;
        switch (currentEnum) {
            case ONLINE_RETAILERS_STATE_RETURN:
                result = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS;
                break;
            case ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE:
                result = NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS;
                break;
            case GROUP_LEADER_STATE_FIRST_RETURN:
                result = NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS;
                break;
            case GROUP_LEADER_STATE_JOINT_REVIEW_RETURN:
                result = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS;
                break;
            default:
                break;
        }
        return result;
    }

    /**
     * 记录审核日志
     *
     * @param list
     * @param mergeRequests
     * @param auditRemark
     * @param needRequestAuditEnum
     * @param recordList
     */
    public void updateCreate(List<NeedsRequest> list, List<NeedsRequestMerge> mergeRequests, String auditRemark, NeedRequestAuditEnum needRequestAuditEnum
            , List<ProcessAuditRecord> recordList) {

        list.forEach(n -> {
            ProcessAuditRecord auditRecord = processAuditRecordService.buildAuditRecord(n.getId(), NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(),
                    ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), auditRemark,
                    needRequestAuditEnum.getCode(), needRequestAuditEnum.getDesc());
            recordList.add(auditRecord);
        });
        mergeRequests.forEach(merge -> {
            ProcessAuditRecord auditRecord = processAuditRecordService.buildAuditRecord(merge.getMergedNeedRequestId(), NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(),
                    ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), auditRemark,
                    needRequestAuditEnum.getCode(), needRequestAuditEnum.getDesc());
            recordList.add(auditRecord);
        });
    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public R<List<ProductInMdmInfoVO>> toApprovePending(OperationPreAuditDTO dto) {
//        String[] status = new String[]{NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(),
//                NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_SHELF_REJECT.getCode()};
//        List<NeedsRequest> needsRequests = needsRequestMapper.selectList(Wrappers.lambdaQuery(NeedsRequest.class)
//                .in(NeedsRequest::getId, dto.getNeedsRequestIds())
//                .in(NeedsRequest::getSubmitState, Arrays.asList(status)));
//        //校验三级级审核是否配置完成
//        checkLevelAudit();
//        if (needsRequests.size() != dto.getNeedsRequestIds().size()) {
//            throw new ValidateCodeException("提报商品不存在，请刷新后重试!");
//        }
//        needsRequestService.checkDataIntegrityAndFullMdg(needsRequests);
//        needsRequestService.checkDataMoney(needsRequests);
//        //校验商品在商品库、限制库存在
//        R<List<ProductInMdmInfoVO>> result = cnpcProductService.checkNeedsRequestHaveAudit(needsRequests);
//        if (CommonConstants.SUCCESS != result.getCode()) {
//            return result;
//        }
//        //查询【局级单位】所有的合并
//        List<Long> allIds = new ArrayList<>(dto.getNeedsRequestIds());
//        List<Long> mergeIds = getMergeRequestIds(dto.getNeedsRequestIds(), MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE);
//        allIds.addAll(mergeIds);
//        //更新状态
//        NeedRequestAuditEnum updateAudit = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS_PENDING;
//        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
//                .set(NeedsRequest::getSubmitState, updateAudit.getCode())
//                .set(NeedsRequest::getUpdatedBy, SecurityUtils.getUser().getUsername())
//                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
//                .in(NeedsRequest::getId, allIds)
//                .in(NeedsRequest::getSubmitState, Arrays.asList(status))
//        );
//        //提交成功，插入数据
//        if (num != allIds.size()) {
//            throw new ValidateCodeException("商品状态已变更，请刷新后操作!");
//        }
//        OperationAudit operationAudit = fillOperationAudit();
//        //插入字段拓展表
//        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
//                .in(OperationAudit::getNeedsRequestId, allIds));
//        //有的更新
//        if (!auditList.isEmpty()) {
//            List<Long> auditIds = auditList.stream().map(OperationAudit::getId).collect(Collectors.toList());
//            operationAuditMapper.update(operationAudit, Wrappers.<OperationAudit>lambdaUpdate()
//                    .set(OperationAudit::getAuditTime, LocalDateTime.now())
//                    .set(OperationAudit::getUndertakerPreId, SecurityUtils.getUser().getId())
//                    .set(OperationAudit::getUndertakerPreName, SecurityUtils.getUser().getUsername())
//                    .set(OperationAudit::getUndertakerPreFullName, SecurityUtils.getUser().getFullname())
//                    .set(OperationAudit::getUndertakerPreAuditRemark, dto.getAuditRemark())
//                    .set(OperationAudit::getUndertakerPreTime, LocalDateTime.now())
//                    .in(OperationAudit::getNeedsRequestId, auditIds)
//            );
//        }
//        //保存审核记录
//        processAuditRecordService.insertAuditRecordList(allIds, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(), ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
//                updateAudit.getCode(), updateAudit.getDesc());
//        return R.ok();
//    }

    /**
     * 校验多级审核是否配置完成
     *
     * @return
     */
    public void checkLevelAudit() {
        CategoryReviewTeamUser user = categoryReviewTeamUserMapper.selectOne(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .eq(CategoryReviewTeamUser::getUserId, SecurityUtils.getUser().getId())
                .last("limit 1")
        );
        if (user == null) {
            throw new ValidateCodeException("请配置当前用户为审核用户");
        }
        List<CategoryReviewTeamUser> categoryReviewTeamUsers = categoryReviewTeamUserMapper.selectList(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .eq(CategoryReviewTeamUser::getReviewTeamId, user.getReviewTeamId())
                .orderByDesc(CategoryReviewTeamUser::getReviewLevel)
        );
        if (categoryReviewTeamUsers.isEmpty()) {
            throw new ValidateCodeException("用户类目配置必须配置三级审核人员，请重新调整");
        }
        CategoryReviewTeamUser maxLevel = categoryReviewTeamUsers.get(0);
        int level = maxLevel.getReviewLevel() == null ? 0 : maxLevel.getReviewLevel();
        if (level != 3) {
            throw new ValidateCodeException("用户类目配置必须配置三级审核人员，请重新调整");
        }
    }

    public OperationAudit fillOperationAudit() {
        OperationAudit operationAudit = new OperationAudit();
        operationAudit.setWhetherUndertakerPreReview(WhetherEnum.YES.getCode());
        operationAudit.setUndertakerPreReviewLevel(3);
        operationAudit.setUndertakerPreReviewTime(LocalDateTime.now());
        operationAudit.setUndertakerPreReviewState(NeedRequestLevelAuditEnum.UNAUDITED.getCode());
        return operationAudit;
    }

    static final String[] RETURN_REJECT_STATUS = new String[]{NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode(),
            NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_RETURN.getCode(),
            NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT.getCode(),
            NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode(),
            NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode(),
            NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
            NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode(),
            NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),
    };

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean rejectRequest(OperationPreAuditDTO dto) {
        //组装所有被更新数据
        List<Long> allRequestIds = new ArrayList<>(dto.getNeedsRequestIds());
        allRequestIds.addAll(getMergeRequestIds(dto.getNeedsRequestIds(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY));

        NeedRequestAuditEnum updateAudit = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_REJECT;
        //更新所有的数据（包括被合并的） //审核状态【电商管理员已提交、运营驳回】
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, updateAudit.getCode())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .in(NeedsRequest::getId, allRequestIds)
                .in(NeedsRequest::getSubmitState, Arrays.asList(RETURN_REJECT_STATUS))
        );
        if (num < allRequestIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        //更新所有的数据（包括被合并的）
        operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getUndertakerPreId, shopUser.getId())
                .set(OperationAudit::getUndertakerPreName, shopUser.getUsername())
                .set(OperationAudit::getUndertakerPreFullName, shopUser.getFullname())
                .set(OperationAudit::getUndertakerPreAuditRemark, dto.getAuditRemark())
                .set(OperationAudit::getUndertakerPreTime, LocalDateTime.now())
                .in(OperationAudit::getNeedsRequestId, allRequestIds)
        );
        //查询当前登陆人审核组名称
        CategoryReviewTeam currentUserReviewTeam = getCurrentUserReviewTeam();
        //设置审核记录
        processAuditRecordService.insertAuditRecordListByGroup(allRequestIds, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                updateAudit.getCode(), updateAudit.getDesc(),currentUserReviewTeam);
        //查询拒绝的所有数据
        List<RejectedProduct> rejectedProductList = new ArrayList<>();
        List<NeedsRequest> needsRequests = needsRequestMapper.selectBatchIds(dto.getNeedsRequestIds());
        needsRequests.forEach(n ->
                //继续组装
                rejectedProductList.add(buildSingleRejectProduct(n, dto.getAuditRemark()))
        );
        //进入拒绝池
        esRejectedProductMapper.insertBatch(rejectedProductList);
        return true;

    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean sendBackRequest(OperationPreAuditDTO dto) {
        //组装所有被更新数据
        List<Long> allRequestIds = new ArrayList<>(dto.getNeedsRequestIds());

        MergeLevelEnum mergeLevelEnum = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY;
        allRequestIds.addAll(getMergeRequestIds(dto.getNeedsRequestIds(), mergeLevelEnum));
        //驳回（【电商采购管理员已提交】、【运营初审驳回】
        NeedRequestAuditEnum updateAudit = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN;
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, updateAudit.getCode())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .set(NeedsRequest::getOperationFirstMergedUnitName, null)
                .set(NeedsRequest::getOperationSecondMergedUnitName, null)
                .in(NeedsRequest::getId, allRequestIds)
                .in(NeedsRequest::getSubmitState, Arrays.asList(RETURN_REJECT_STATUS))
        );
        if (num < allRequestIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        //更新拓展表
        operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                //清空评审相关信息
                .set(OperationAudit::getEvaluationBatchCode, null)
                .set(OperationAudit::getEvaluationBatchName, null)
                .set(OperationAudit::getEvaluationInBatchNo, null)
                .set(OperationAudit::getDeduplicationCompleted, WhetherEnum.NO.getCode())
                //审核信息
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getUndertakerPreId, shopUser.getId())
                .set(OperationAudit::getUndertakerPreName, shopUser.getUsername())
                .set(OperationAudit::getUndertakerPreFullName, shopUser.getFullname())
                .set(OperationAudit::getUndertakerPreAuditRemark, dto.getAuditRemark())
                .set(OperationAudit::getUndertakerPreTime, LocalDateTime.now())
                .set(OperationAudit::getDeduplicationCompleted, WhetherEnum.NO.getCode())
                //匹配条件
                .in(OperationAudit::getNeedsRequestId, allRequestIds)
        );
        //根据当前登陆人查询对应审核组名称
        CategoryReviewTeam currentUserReviewTeam = getCurrentUserReviewTeam();
        //设置审核记录
        processAuditRecordService.insertAuditRecordListByGroup(allRequestIds, NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                updateAudit.getCode(), updateAudit.getDesc(),currentUserReviewTeam);
        //删除【运营机构专员】层级合并的记录
        Integer[] mergerLevelArr = new Integer[]{MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()};
        needsRequestMergeMapper.delete(Wrappers.<NeedsRequestMerge>lambdaQuery()
                .in(NeedsRequestMerge::getMainNeedRequestId, allRequestIds)
                .in(NeedsRequestMerge::getMergeLevel, Arrays.asList(mergerLevelArr))
        );
        return true;
    }

    public List<CategoryReviewTeamUser> getUserLevelObject() {
        List<CategoryReviewTeamUser> users = categoryReviewTeamUserMapper.selectList(Wrappers.<CategoryReviewTeamUser>lambdaQuery()
                .eq(CategoryReviewTeamUser::getUserId, SecurityUtils.getUser().getId())
                .eq(CategoryReviewTeamUser::getReviewLevel, 1)
                .last("limit 1")
        );
        return users;
    }


    @Override
    public void export(OperationProductPreQuery query, HttpServletRequest req, HttpServletResponse resp) {
        Page<NeedsRequestListVO> queryPage = new Page<>(-1, -1);
        try {
            //导出
            query.setIsExported(WhetherEnum.YES.getCode());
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
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);) {
            ExportDataValidationHandler exportDataValidationHandler = new ExportDataValidationHandler();
            List<ListProperty> listProperties = new ArrayList<>();
            ListProperty lp = new ListProperty();
            lp.setDataCol(33);
            lp.setDataRow(exports.size());
            lp.setTitle("审核结果");
            lp.setDataValidationDescList(Arrays.asList(OperationPreAuditFirstResultEnum.PASS.getDesc(),
                    OperationPreAuditFirstResultEnum.RETURN.getDesc(), OperationPreAuditFirstResultEnum.REJECT.getDesc()));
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
            //如果组长单位选择基准价商品，则在导出时加上
            if (referencePrice != null) {
                exportVO.setPricingUrl(referencePrice.getPricingUrl());
                exportVO.setSuggestBasePrice(ObjectUtil.isNotNull(referencePrice.getProductPrice()) ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
            }
            exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
            exportVO.setReferenceGoodsLink(needsRequestVO.getLink());
            exportVO.setBasePrice(ObjectUtil.isNotNull(needsRequestVO.getBasePrice()) ? needsRequestVO.getBasePrice().setScale(2, RoundingMode.HALF_UP) : null);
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

    /**
     * 组装拒绝商品信息
     *
     * @param n 需求
     * @return rp 拒绝商品
     */
    private RejectedProduct buildSingleRejectProduct(NeedsRequest n, String auditRemark) {
        RejectedProduct rejectedProduct = new RejectedProduct();
        BeanUtil.copyProperties(n, rejectedProduct, "id");
        //创建时间
        rejectedProduct.setCreatedTime(LocalDateTime.now());
        rejectedProduct.setUpdatedTime(LocalDateTime.now());
        rejectedProduct.setBusinessKey(n.getId());
        //【电商运营人员】审核人信息
        rejectedProduct.setUndertakerFullName(SecurityUtils.getUser().getFullname());
        rejectedProduct.setUndertakerTime(LocalDateTime.now());
        rejectedProduct.setOperationAuditRemark(auditRemark);
        //拒绝信息
        rejectedProduct.setRefusalCause(auditRemark);
        rejectedProduct.setRejectionTime(LocalDateTime.now());
        rejectedProduct.setState(StandardCommodityConstant.REJECTED_PRODUCT_STATE_TAKE_EFFECT);
        return rejectedProduct;
    }


    public List<Long> getMergeRequestIds(List<Long> requestIds, MergeLevelEnum mergeLevelEnum) {
        List<NeedsRequestMerge> mergeList = getMergeRequest(requestIds, mergeLevelEnum);
        List<Long> mergeRequestIds = new ArrayList<>();
        if (!mergeList.isEmpty()) {
            mergeRequestIds = mergeList.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList());
        }
        return mergeRequestIds;
    }

    public List<NeedsRequestMerge> getMergeRequest(List<Long> requestIds, MergeLevelEnum mergeLevelEnum) {
        //查询以前局级单位合并的所有数据
        Integer[] mergerLevel = null;
        switch (mergeLevelEnum) {
            case PURCHASE_MANAGER_MERGE_STATE:
                mergerLevel = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode()};
                break;
            case ONLINE_RETAILERS_MERGE_STATE_FIRST:
                mergerLevel = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()
                };
                break;
            case ONLINE_RETAILERS_MERGE_STATE_APPLY:
                mergerLevel = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()};
                break;
            default:
                throw new ValidateCodeException("未设置要查询的合并级别");
        }
        return needsRequestMergeMapper.selectAllMergedId(requestIds, Arrays.asList(mergerLevel));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ImportOperationPreAuditResult importAudit(MultipartFile file) throws Exception {
        //是否多级审核是否配置完成
        checkLevelAudit();
        //业务逻辑
        ImportOperationPreAuditResult importResult = new ImportOperationPreAuditResult();
        List<ImportOperationPreAudit> failList = new ArrayList<>();
        //处理数据
        List<ProcessAuditRecord> logs = new ArrayList<>();
        //处理超时数据
        List<NeedsRequest> updateNeedsRequests = new ArrayList<>();
        List<OperationAudit> updateOperations = new ArrayList<>();
        Map<Long, String> rejectRequestMap = new HashMap<>();
        // 使用EasyExcel进行读取，注册分页读取监听器
        List<Integer> successList = new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            EasyExcelFactory.read(inputStream, ImportOperationPreAudit.class, new ExcelBatchReadListener<ImportOperationPreAudit>(dataList -> {
                successList.add(dataList.size());
                for (int i = dataList.size() - 1; i >= 0; i--) {
                    ImportOperationPreAudit overdueOrderImport = dataList.get(i);
                    //校验必填项
                    String errorMsg = checkRequireColumn(overdueOrderImport);
                    if (StringUtils.isNotBlank(errorMsg)) {
                        overdueOrderImport.setErrorMsg(errorMsg);
                        failList.add(overdueOrderImport);
                        dataList.remove(i);
                    }
                }
                if (dataList.isEmpty()) {
                    return;
                }
                processData(dataList, updateNeedsRequests, updateOperations, failList, logs, rejectRequestMap);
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
                //数据进入拒绝库
                if (!rejectRequestMap.isEmpty()) {
                    //查询拒绝的所有数据
                    List<RejectedProduct> rejectedProductList = new ArrayList<>();
                    List<NeedsRequest> needsRequests = needsRequestMapper.selectBatchIds(rejectRequestMap.keySet());
                    needsRequests.forEach(n ->
                            //继续组装
                            rejectedProductList.add(buildSingleRejectProduct(n, rejectRequestMap.get(n.getId())))
                    );
                    int batchSize = 3000;
                    for (int i = 0; i < rejectedProductList.size(); i += batchSize) {
                        List<RejectedProduct> rejectedProductSubList = rejectedProductList.subList(i, Math.min(rejectedProductList.size(), i + batchSize));
                        //进入拒绝池
                        esRejectedProductMapper.insertBatch(rejectedProductSubList);
                    }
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
            log.info(e.getMessage(), e);
            throw e;
        }
        return importResult;
    }

    public String checkRequireColumn(ImportOperationPreAudit importOperationPreAudit) {
        String errorMsg = "";
        if (StringUtils.isBlank(importOperationPreAudit.getPurchaseRecord())) {
            errorMsg += "提报单号不能为空!";
        }
        String auditResultCode = OperationPreAuditFirstResultEnum.getCodeByDesc(importOperationPreAudit.getUndertakerPreAuditResult());
        if (StringUtils.isBlank(auditResultCode)) {
            errorMsg += "审核结果不能为空!";
        } else if (!OperationPreAuditFirstResultEnum.PASS.getDesc().equals(importOperationPreAudit.getUndertakerPreAuditResult())
                && StringUtils.isBlank(importOperationPreAudit.getUndertakerPreAuditRemark())) {
            errorMsg += "审核结果是驳回或拒绝时，审核意见不能为空!";
        }
        return errorMsg;
    }

    public void processData(List<ImportOperationPreAudit> dataList, List<NeedsRequest> updateNeedsRequests, List<OperationAudit> updateOperations,
                            List<ImportOperationPreAudit> failList, List<ProcessAuditRecord> logs, Map<Long, String> rejectRequestMap) {
        //可以审核的提报数据状态
        Set<String> canAuditStates = getCanAuditStates();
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
        //创建集合存储最终修改的商品id
        List<Long> finallyNeedRequestIds = new ArrayList<>(needRequestIds);
        //判断是否存在被合并id
        if (ObjectUtil.isNotEmpty(needRequestMergedList)) {
            //遍历获取被合并id
            needRequestMergedList.forEach(n ->
                    finallyNeedRequestIds.addAll(Arrays.stream(n.getAllChainsAreMerged().split(","))
                            .map(Long::parseLong)
                            .collect(Collectors.toList()))
            );
        }
        //3.查询所有的审核主表信息
        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.lambdaQuery(OperationAudit.class)
                .in(OperationAudit::getNeedsRequestId, finallyNeedRequestIds));
        Map<Long, OperationAudit> auditMap = auditList.stream().collect(Collectors.toMap(OperationAudit::getNeedsRequestId, Function.identity(),
                (exist, replace) -> exist));
        Map<String, ImportOperationPreAudit> importAuditMap = dataList.stream().collect(Collectors.toMap(ImportOperationPreAudit::getPurchaseRecord, Function.identity()
                , (exist, replace) -> exist));
        importAuditMap.forEach((purchaseRecord, importOperationPreAudit) -> {
            NeedsRequest needsRequest = needRequestMap.get(purchaseRecord);
            if (needsRequest == null) {
                importOperationPreAudit.setErrorMsg("采购需求不存在");
                failList.add(importOperationPreAudit);
                return;
            }
            //只有通过的数据才需要校验必填项
            if (OperationPreAuditFirstResultEnum.PASS.getDesc().equals(importOperationPreAudit.getUndertakerPreAuditResult())) {
                //校验必填项
                String msg = checkRequire(Collections.singletonList(needsRequest));
                if (StringUtils.isNotBlank(msg)) {
                    importOperationPreAudit.setErrorMsg(msg);
                    failList.add(importOperationPreAudit);
                    return;
                }
            }
            if (!canAuditStates.contains(needsRequest.getSubmitState())) {
                importOperationPreAudit.setErrorMsg("采购需求处于【" + NeedRequestAuditEnum.getDescByCode(needsRequest.getSubmitState()) + "】，无法审核");
                failList.add(importOperationPreAudit);
                return;
            }

            NeedRequestAuditEnum statusEnum;
            //通过
            if (OperationPreAuditFirstResultEnum.PASS.getDesc().equals(importOperationPreAudit.getUndertakerPreAuditResult())) {
                statusEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS;
            }
            //拒绝
            else if (OperationPreAuditFirstResultEnum.REJECT.getDesc().equals(importOperationPreAudit.getUndertakerPreAuditResult())) {
                statusEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_REJECT;
                rejectRequestMap.put(needsRequest.getId(), importOperationPreAudit.getUndertakerPreAuditRemark());
            }
            //驳回
            else {
                statusEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_RETURN;
            }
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
                updateNeedRequest.setSubmitState(statusEnum.getCode());
                updateNeedsRequests.add(updateNeedRequest);
                //设置审核信息
                OperationAudit operationAudit = auditMap.get(requestId);
                if (operationAudit != null) {
                    OperationAudit updateAudit = fillOperationAudit();

                    updateAudit.setId(operationAudit.getId());
                    updateAudit.setAuditTime(LocalDateTime.now());
                    updateAudit.setUndertakerPreId(SecurityUtils.getUser().getId());
                    updateAudit.setUndertakerPreName(SecurityUtils.getUser().getUsername());
                    updateAudit.setUndertakerPreFullName(SecurityUtils.getUser().getFullname());
                    updateAudit.setUndertakerPreAuditRemark(importOperationPreAudit.getUndertakerPreAuditRemark());
                    updateAudit.setUndertakerPreTime(LocalDateTime.now());
                    updateOperations.add(updateAudit);
                }
                //审核记录信息
                ProcessAuditRecord processAuditRecord = processAuditRecordService.buildAuditRecord(
                        requestId,
                        NeedsRequestEditUserType.ROLE_OPERATION_PRE.getDesc(),
                        ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(),
                        importOperationPreAudit.getUndertakerPreAuditRemark(),
                        statusEnum.getCode(),
                        statusEnum.getDesc()
                );
                logs.add(processAuditRecord);
            }
        });
    }

    public Set<String> getCanAuditStates() {
        Set<String> canAuditState = new HashSet<>();
        canAuditState.add(NeedRequestAuditEnum.ENTERPRISE_STATE_PASS.getCode());
        return canAuditState;
    }

    public String checkRequire(List<NeedsRequest> needsRequests) {
        String msg = "";
        try {
            needsRequestService.checkDataIntegrityAndFullMdg(needsRequests);
            needsRequestService.checkDataMoney(needsRequests);
        } catch (Exception e) {
            msg = e.getMessage();
        }
        return msg;
    }

}
