package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.alibaba.excel.write.style.row.SimpleRowHeightStyleStrategy;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.CommonConstants;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.RemoteCategoryService;
import com.cnpc.shop.mdgcode.api.feign.mapping.RemoteUserMdmMapService;
import com.cnpc.shop.mdgcode.entity.Attributive;
import com.cnpc.shop.mdgcode.vo.CategoryVO;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCatVO;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.NeedsArmedUnitRequestBatchInExportDTO;
import com.cnpc.shop.standardcommodity.dto.NeedsRequestBatchInExportDTO;
import com.cnpc.shop.standardcommodity.dto.productoperationaudit.*;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.entity.es.RejectedProduct;
import com.cnpc.shop.standardcommodity.enums.*;
import com.cnpc.shop.standardcommodity.handler.ExportDataValidationHandler;
import com.cnpc.shop.standardcommodity.handler.ListProperty;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.mapper.es.EsRejectedProductMapper;
import com.cnpc.shop.standardcommodity.query.OperationBatchDetailQuery;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.util.ProdInfoUtils;
import com.cnpc.shop.standardcommodity.vo.*;
import com.cnpc.shop.standardcommodity.vo.needsrequest.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 运营机构审核业务表-待办
 *
 * @author yangmingquan
 * @date 2024-12-27 18:34:39
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OperationAuditServiceImpl extends ServiceImpl<OperationAuditMapper, OperationAudit> implements OperationAuditService {

    private final NeedsRequestMapper needsRequestMapper;
    private final OperationAuditMapper operationAuditMapper;
    private final EsRejectedProductMapper esRejectedProductMapper;
    private final RemoteUserMdmMapService remoteUserMdmMapService;
    private final RemoteRoleService remoteRoleService;
    private final CnpcProductService cnpcProductService;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;
    private final ProcessAuditRecordService processAuditRecordService;
    private final NeedsRequestSummaryConfigMapper needsRequestSummaryConfigMapper;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;
    private final NeedsRequestService needsRequestService;
    private final OperationBatchMapper operationBatchMapper;
    private final EvaluationReviewRecordMapper evaluationReviewRecordMapper;
    private final EvaluationBatchMemberMapper evaluationBatchMemberMapper;
    private final NeedsRequestMdgAttrMapper needsRequestMdgAttrMapper;
    private final AuditReferencePriceMapper auditReferencePriceMapper;
    private final RemoteUserService remoteUserService;
    private final RemoteCategoryService remoteCategoryService;
    private final UserRoleService userRoleService;
    private final TrusteeRecordMapper trusteeRecordMapper;
    private final DictService dictService;
    private final NeedsRequestPendingMdgRecordService needsRequestPendingMdgRecordService;
    private final CategoryReviewTeamMdgCatMapper categoryReviewTeamMdgCatMapper;
    private final EvaluationReviewRecordService evaluationReviewRecordService;
    private final EvaluationBatchMemberService evaluationBatchMemberService;
    private final OperationBatchService operationBatchService;
    private static final String MSG_DATA_EXPIRE = "数据不是最新，请刷新后重试!";
    private static final String EXCEL_SUFFIX = ".xlsx";
    private static final String APPLICATION_FORM = "采购申请表";


    @Override
    public Page<OperationProductGroupVO> getOperationProductGroupPage(Page<OperationProductGroupVO> page, OperationProductQuery query) {
        //设置全局配置项目
        setSummaryConfig(query);
        //设置审核查询条件
        String[] status = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode()};
        query.setEqStatuses(Arrays.asList(status));
        //设置合并查询条件
        Integer[] mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode()};
        query.setMergeLevels(Arrays.asList(mergerLevels));
        query.setQueryMerge(WhetherEnum.YES.getCode());
        return operationAuditMapper.getOperationProductGroupPage(page, query);
    }

    /**
     * 设置全局配置项
     *
     * @param query
     */
    public void setSummaryConfig(OperationProductQuery query) {
        LambdaQueryWrapper<NeedsRequestSummaryConfig> querySummaryConfig = Wrappers.lambdaQuery();
        querySummaryConfig.eq(NeedsRequestSummaryConfig::getStatus, WhetherEnum.YES.getCode())
                .orderByAsc(NeedsRequestSummaryConfig::getId);
        List<NeedsRequestSummaryConfig> configs = needsRequestSummaryConfigMapper.selectList(querySummaryConfig);
        if (configs.isEmpty()) {
            throw new ValidateCodeException("请管理员配置商品汇总信息！");
        }
        //设置汇总项
        query.setFieldList(configs.stream().map(NeedsRequestSummaryConfig::getField).collect(Collectors.toList()));
    }

    public List<String> getUserMdmCode(Integer userId) {
        List<MdmCatVO> mdmCatVOList = remoteUserMdmMapService.getListByUserId(userId, SecurityConstants.FROM_IN).getData();
        if (null == mdmCatVOList || mdmCatVOList.isEmpty()) {
            throw new ValidateCodeException("该用户没有配置mdm分类");
        }
        return mdmCatVOList.stream().map(MdmCatVO::getCatCode).collect(Collectors.toList());
    }

    public List<String> getUserMdmCode() {
        return getUserMdmCode(SecurityUtils.getUser().getId());
    }

    /**
     * 校验用户权限
     *
     * @param query
     */
    public void userCheck(OperationProductQuery query) {
        List<String> roleCodes = userRoleService.getRoleCodes();
        //电商运营管理员  组长单位 管理小组 物装管理部
        if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_MANAGER)
                || roleCodes.contains(StandardCommodityConstant.ROLE_LEADER_UNIT)
                || roleCodes.contains(StandardCommodityConstant.ROLE_MANAGEMENT_TEAM)
                || roleCodes.contains(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)
        ) {
            log.info("高级角色人员访问。{}", roleCodes);
        } else if (roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_CLERK)) {
            //电商运营专员
            query.setUndertakerId(SecurityUtils.getUser().getId());
        } else {
            throw new ValidateCodeException("权限不足!");
        }
    }

    @Override
    public IPage<NeedsRequestListVO> getNeedsRequestPage(Page<NeedsRequestListVO> page, OperationProductQuery query) {
        //审核时间模糊搜索
        if (ObjectUtil.isNotEmpty(query.getProcessStartTime()) && ObjectUtil.isNotEmpty(query.getProcessEndTime())) {
            NeedRequestAuditEnum enterpriseStatePass = NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS;
            query.setAuditStatus(enterpriseStatePass.getCode());
        }
        //如果不为null,则查询审核组下对应信息
        List<String> catCodes;
        if (ObjectUtil.isNotEmpty(query.getCategoryReviewTeamIdList())) {
            List<CategoryReviewTeamMdgCat> categoryReviewTeamMdgCats = categoryReviewTeamMdgCatMapper.selectTeamNameMapByTeamId(query);
            if (ObjectUtil.isNotEmpty(categoryReviewTeamMdgCats)) {
                catCodes = categoryReviewTeamMdgCats.stream().map(CategoryReviewTeamMdgCat::getCatCode).collect(Collectors.toList());
                query.setMdgTopCatCodes(catCodes);
            }
        }

        Page<NeedsRequestListVO> requestPage = getNeedsRequest(page, query);



        Map<String, EvaluationReviewRecordVO> recordMap;
        //查询采购申请表
        if (ObjectUtil.isNotEmpty(requestPage.getRecords())) {
            //关联查询
            List<EvaluationReviewRecordVO> evaluationReviewRecordVOS = needsRequestService.selectArmedForcesReviewRecord(query);
            if (ObjectUtil.isNotEmpty(evaluationReviewRecordVOS)) {
                // 步骤1：按提报单号分组，归集同一单号的所有记录
                //过滤出来管理小组的信息
                Map<String, List<EvaluationReviewRecordVO>> groupByPurchaseRecord = evaluationReviewRecordVOS.stream()
                        .filter(e -> ObjectUtil.isNotEmpty(e.getMemberType()) && "1".equals(e.getMemberType()))
                        .collect(Collectors.groupingBy(EvaluationReviewRecordVO::getPurchaseRecord));

                // 步骤2：对每组记录筛选优先级最高的那条（存疑>通过>驳回），确保不返回null
                recordMap = groupByPurchaseRecord.entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey, // Key：提报单号
                                entry -> {
                                    List<EvaluationReviewRecordVO> sameRecordList = entry.getValue();
                                    // 排序规则：String类型auditState，优先级 2(存疑) > 1(通过) > -1(驳回)
                                    // 核心修复：改用findFirst().get()，因为分组后的list必然非空
                                    // 先把String转成整数，方便对比（做非空/异常兜底，避免空指针）
                                    // 自定义优先级排序：存疑(2) > 通过(1) > 驳回(-1)，降序排列
                                    // 存疑排前面
                                    // 通过排驳回前面
                                    // 同状态保持原序
                                    return sameRecordList.stream().min((r1, r2) -> {
                                                // 先把String转成整数，方便对比（做非空/异常兜底，避免空指针）
                                                int state1 = convertAuditState(r1.getAuditState());
                                                int state2 = convertAuditState(r2.getAuditState());

                                                // 自定义优先级排序：存疑(2) > 通过(1) > 驳回(-1)，降序排列
                                                if (state1 == 2 && state2 != 2) return -1; // 存疑排前面
                                                if (state1 != 2 && state2 == 2) return 1;
                                                if (state1 == 1 && state2 != 1) return -1; // 通过排驳回前面
                                                if (state1 != 1 && state2 == 1) return 1;
                                                return 0; // 同状态保持原序
                                            })
                                            .get(); // 替换orElse(null)为get()，分组后list非空，不会抛NoSuchElementException
                                },
                                (first, second) -> first // 理论上不会触发，Key唯一
                        ));
            } else {
                recordMap = null;
            }
        } else {
            recordMap = null;
        }

        // 查询品类组信息
        Map<String, Map<String, Object>> rawMap = categoryReviewTeamMdgCatMapper.selectTeamNameMapByCatCode(query);
        Map<String, String> categoryTeamNameMap = rawMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> (String) entry.getValue().get("team_name")
                ));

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
        Map<Long, List<EvaluationReviewRecord>> reviewRecordMap = new HashMap<>();
        //存疑数据单独处理
        if (!reqIds.isEmpty() && "32".equals(query.getPageType())) {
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
            //审核组名称
            if (ObjectUtil.isNotEmpty(categoryTeamNameMap) && ObjectUtil.isNotEmpty(categoryTeamNameMap.get(e.getMdgCatCodeTop()))) {
                e.setTeamName(categoryTeamNameMap.get(e.getMdgCatCodeTop()));
            }
            //设置管理小组评审状态
            if (ObjectUtil.isNotEmpty(recordMap) && ObjectUtil.isNotEmpty(recordMap.get(e.getPurchaseRecord()))) {
                EvaluationReviewRecordVO evaluationReviewRecordVO = recordMap.get(e.getPurchaseRecord());
                e.setGroupEvaluationState(EvaluationReviewRecordStatusEnum.fromCode(evaluationReviewRecordVO.getAuditState()).getDesc());
                e.setGroupEvaluationRemark(evaluationReviewRecordVO.getEvaluationRemark());
            } else {
                e.setGroupEvaluationState("通过");
            }
            return e;
        });
    }

    // 新增：auditState字符串转整数的工具方法（处理空值/非数值异常）
    private int convertAuditState(String auditState) {
        try {
            // 空值默认按驳回(-1)处理，也可根据业务调整
            return auditState == null ? -1 : Integer.parseInt(auditState);
        } catch (NumberFormatException e) {
            // 非数值格式（如空字符串、乱码），按驳回处理
            return -1;
        }
    }

    @Override
    public IPage<NeedsRequestListVO> getDoubtfulNeedsRequestPage(Page page, OperationProductQuery query) {
        query.setCurrentUsername(SecurityUtils.getUser().getUsername());

        //如果不为null,则查询审核组下对应信息
        List<String> catCodes;
        if (ObjectUtil.isNotEmpty(query.getCategoryReviewTeamIdList())) {
            List<CategoryReviewTeamMdgCat> categoryReviewTeamMdgCats = categoryReviewTeamMdgCatMapper.selectTeamNameMapByTeamId(query);
            if (ObjectUtil.isNotEmpty(categoryReviewTeamMdgCats)) {
                catCodes = categoryReviewTeamMdgCats.stream().map(CategoryReviewTeamMdgCat::getCatCode).collect(Collectors.toList());
                query.setMdgTopCatCodes(catCodes);
            }
        }


        Page<NeedsRequestListVO> requestPage = operationAuditMapper.getDoubtfulNeedsRequestPage(page, query);
        //非空校验
        if (ObjectUtil.isEmpty(requestPage.getRecords())) {
            return new Page<>();
        }
        // 查询品类组信息
        Map<String, Map<String, Object>> rawMap = categoryReviewTeamMdgCatMapper.selectTeamNameMapByCatCode(query);
        Map<String, String> categoryTeamNameMap = rawMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> (String) entry.getValue().get("team_name")
                ));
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
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        //处理
        return requestPage.convert(e -> {
            if (productMap.get(e.getId()) != null) {
                //设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            //审核组名称
            if (ObjectUtil.isNotEmpty(categoryTeamNameMap) && ObjectUtil.isNotEmpty(categoryTeamNameMap.get(e.getMdgCatCodeTop()))) {
                e.setTeamName(categoryTeamNameMap.get(e.getMdgCatCodeTop()));
            }
            //存疑记录
            if (CharSequenceUtil.isNotBlank(e.getEvaluationRemark())) {
                String evaluationRemark = "标记存疑\n（" + e.getEvaluationUserFullName() + "）存疑原因：" + e.getEvaluationRemark();
                e.setEvaluationRemark(evaluationRemark);
            }
            return e;
        });
    }

    @Override
    public Page<NeedsRequestListVO> getNeedsRequest(Page<NeedsRequestListVO> page, OperationProductQuery query) {
        Page<NeedsRequestListVO> requestPage = null;
        Integer[] mergerLevels = null;
        String[] auditState = null;
        //去除合并数据
        query.setQueryMerge(WhetherEnum.YES.getCode());
        //查询【电商运营专员初次】合并数量
        Integer mergeLevel = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode();
        switch (query.getPageType()) {
            case "0":
                // 未审核(电商采购管理员已提交)
                //设置审核状态
                String[] status = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode()};
                query.setEqStatuses(Arrays.asList(status));
                setSummaryConfig(query);
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode()};
                query.setMergeLevels(Arrays.asList(mergerLevels));
                requestPage = operationAuditMapper.getUnauditedNeedsRequestPage(page, query);
                break;
            case "1":
                // 审核通过(电商运营专员已通过)
                userCheck(query);
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode()
                };
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "2":
                // 审核拒绝(电商运营专员拒绝)
                userCheck(query);
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
                query.setAuditState(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REJECT.getCode());
                break;
            case "3":
                // 审核驳回(电商运营专员驳回)
                userCheck(query);
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode()};
                query.setAuditState(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN.getCode());
                break;
            case "4":
                // 待确认(运营专员待确认)
                userCheck(query);
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode()
                };
                query.setEqStatuses(Arrays.asList(auditState));
                query.setMdgCategoryAttributiveJson(StandardCommodityConstant.MDG_OTHER_STATUS_INDICATORS);
                break;
            case "6":
                // 复审驳回
                userCheck(query);
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode()};
                query.setEqStatuses(Arrays.asList(auditState));
                break;
//            case "7":
//                // 组长单位驳回
//                userCheck(query);
//                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
//                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()
//                };
//                auditState = new String[]{NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode()};
//                query.setEqStatuses(Arrays.asList(auditState));
//                break;
//            case "8":
//                // 已委托
//                List<TrusteeRecord> requestIds = trusteeRecordMapper.selectNeedsRequestIds(SecurityUtils.getUser().getUsername());
//                if (requestIds.isEmpty()) {
//                    return page;
//                }
//                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode()};
//                query.setRequestIds(requestIds.stream().map(TrusteeRecord::getNeedsRequestId).collect(Collectors.toList()));
//                break;
            case "9":
                //特性值停用
                userCheck(query);
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
//                query.setRequestIds(needsRequestMdgAttrList.stream().map(NeedsRequestMdgAttr::getNeedsRequestId).collect(Collectors.toList()));
                break;
            case "10":
                //无A码
                userCheck(query);
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(),
                        NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode()
                };
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "20":
                // 待复审
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()
                };
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode()};
                query.setEqStatuses(Arrays.asList(auditState));
                query.setSortColumn("req.reporter_submit_date asc,req.purchase_record asc");
                break;
            case "21":
                // 复审通过
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()
                };
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode()
                };
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "22":
                // 复审驳回
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()
                };
                auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE.getCode()};
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "32":
                // 组长单位和管理小组评审
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode(),
                };
                mergeLevel = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode();
                // 使用评审序号排序
                query.setReviewNoSort("1");
                //组长单位公示
                if (StrUtil.isNotBlank(query.getPublicityState())) {
                    query.setAuditState(query.getPublicityState());
                }
                break;
            case "32_1":
                // 发布批次需求提报商品列表
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode(),
                };
                mergeLevel = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode();
                // 使用评审序号排序
                query.setReviewNoSort("1");
                if (WhetherEnum.NO.getCode().equals(query.getPublicBatchRequestType())) {
                    auditState = new String[]{NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_FAILED.getCode(),
                            NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),};
                } else {
                    auditState = new String[]{NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),};
                }
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "33":
                // 组长单位审核通过
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode(),
                };
                mergeLevel = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode();
                auditState = new String[]{
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_FAILED.getCode(),
                };
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            case "36":
                // 组长单位未审核
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
                mergeLevel = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode();
                //运营专员复审通过
                query.setAuditState(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode());
                break;
            case "35":
                // 组长单位审核驳回
                mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                        MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode(),
                };
                mergeLevel = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode();
                auditState = new String[]{
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode(),
                        NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),
                        NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode(),
                };
                query.setEqStatuses(Arrays.asList(auditState));
                break;
            default:
                throw new ValidateCodeException("分页类型参数不能为空！");
        }
        if (null == requestPage) {
            query.setMergeLevels(Arrays.asList(mergerLevels));
            query.setMergeLevel(mergeLevel);
//            if (WhetherEnum.YES.getCode().equals(query.getOnlyQueryId())) {
//                if (CollectionUtils.isEmpty(query.getRequestIds())) {
//                    return new Page<>();
//                }
//                //计算开始页
//                int size = Integer.parseInt(String.valueOf(page.getSize()));
//                int current = Integer.parseInt(String.valueOf(page.getCurrent()));
//                int start = size * (current - 1);
//                //全量
//                int all = query.getRequestIds().size();
//                List<Long> ids = query.getRequestIds().subList(start, Math.min(start + size, query.getRequestIds().size()));
//                query.setRequestIds(ids);
//                //不查询总数
//                page.setSearchCount(false);
//                page.setSize(-1);
//                requestPage = operationAuditMapper.getNeedsRequestPage(page, query);
//                requestPage.setTotal(all);
//            } else
//                if (query.getRequestIds() != null && query.getRequestIds().size() > 1000) {
//                //计算开始页
//                int size = 1000;
//                List<NeedsRequestListVO> listVOS = new ArrayList<>();
//                List<Long> allRequestIds = query.getRequestIds();
//                for (int i = 0; i < query.getRequestIds().size() / 1000; i++) {
//                    int start = size * i;
//                    List<Long> ids = allRequestIds.subList(start, Math.min(start + size, query.getRequestIds().size()));
//                    query.setRequestIds(ids);
//                    //不查询总数
//                    page.setSearchCount(false);
//                    page.setSize(-1);
//                    requestPage = operationAuditMapper.getNeedsRequestPage(page, query);
//                    listVOS.addAll(requestPage.getRecords());
//                }
//                if (requestPage != null) {
//                    requestPage.setRecords(listVOS);
//                    requestPage.setTotal(allRequestIds.size());
//                }
//            } else {
//                requestPage = operationAuditMapper.getNeedsRequestPage(page, query);
//            }
            requestPage = operationAuditMapper.getNeedsRequestPage(page, query);
        }
        updateState(requestPage.getRecords());
        return requestPage;
    }

    public void updateState(List<NeedsRequestListVO> needsRequests) {
        for (NeedsRequestListVO needsRequest : needsRequests) {
            if (StringUtils.isNotBlank(needsRequest.getRecordAuditState()) && !needsRequest.getRecordAuditState().equals(needsRequest.getSubmitState())) {
                needsRequest.setSubmitState(needsRequest.getRecordAuditState());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<List<ProductInMdmInfoVO>> approveRequest(OperationApproveDTO operationApproveDTO) {
        String[] auditStatus = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode()};
        //采购管理员提交、复审驳回
        List<NeedsRequest> requestsUnAudit = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
                .in(NeedsRequest::getId, operationApproveDTO.getNeedsRequestIds())
                .in(NeedsRequest::getSubmitState, Arrays.asList(auditStatus))
        );
        if (requestsUnAudit.isEmpty() || operationApproveDTO.getNeedsRequestIds().size() != requestsUnAudit.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        if (requestsUnAudit.stream().map(NeedsRequest::getSubmitState).collect(Collectors.toSet()).size() > 1) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //校验商品在商品库、限制库存在
        R<List<ProductInMdmInfoVO>> result = cnpcProductService.checkNeedsRequestHaveAudit(requestsUnAudit);
        if (CommonConstants.SUCCESS != result.getCode()) {
            return result;
        }
        checkProdInfoGoodsType(requestsUnAudit);
        needsRequestService.checkDataIntegrity(requestsUnAudit);
        needsRequestService.checkDataMoney(requestsUnAudit);
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        List<ProcessAuditRecord> recordList = new ArrayList<>();
        NeedRequestAuditEnum defaultPassStatus = NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS;
        for (NeedsRequest needsRequest : requestsUnAudit) {
            //保存审核记录
            ProcessAuditRecord auditRecord = processAuditRecordService.buildAuditRecord(needsRequest.getId(), NeedsRequestEditUserType.ROLE_OPERATION_CLERK.getDesc(),
                    ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), operationApproveDTO.getAuditRemark(),
                    defaultPassStatus.getCode(), defaultPassStatus.getDesc());
            recordList.add(auditRecord);
        }
        List<Long> updateIds = new ArrayList<>(operationApproveDTO.getNeedsRequestIds());
        //查询合并数据
        addUpdate(NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS, updateIds, recordList, operationApproveDTO.getAuditRemark());
        //通过
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, defaultPassStatus.getCode())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .in(NeedsRequest::getSubmitState, Arrays.asList(auditStatus))
                .in(NeedsRequest::getId, updateIds)
        );
        if (num != updateIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //更新审核人
        operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                .set(OperationAudit::getAuditRemark, operationApproveDTO.getAuditRemark())
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getUndertakerId, shopUser.getId())
                .set(OperationAudit::getUndertakerName, shopUser.getUsername())
                .set(OperationAudit::getUndertakerFullName, shopUser.getFullname())
                .set(OperationAudit::getUndertakerTime, LocalDateTime.now())
                .in(OperationAudit::getNeedsRequestId, updateIds)
        );
        //插入待申请特性值记录
        needsRequestPendingMdgRecordService.addBatchByRequest(requestsUnAudit);
        //插入审核记录
        processAuditRecordService.saveBatch(recordList);
        return R.ok();
    }


    /**
     * 校验物资分类是否合规
     *
     * @param needsRequests
     */
    public void checkProdInfoGoodsType(List<NeedsRequest> needsRequests) {
        //获取dict数据
        Map<String, String> dictMap = dictService.getDictMap(StandardCommodityConstant.DICT_PROD_INFO_GOODS_TYPE);
        List<String> list = new ArrayList<>();
        for (NeedsRequest needsRequest : needsRequests) {
            if (!dictMap.containsValue(needsRequest.getProdInfoGoodsType())) {
                list.add(needsRequest.getPurchaseRecord());
            }
        }
        if (!list.isEmpty()) {
            throw new ValidateCodeException("物资分类名称有误:" + CollUtil.join(list, ","));
        }
    }


    public void addUpdate(NeedRequestAuditEnum needRequestAuditEnum, List<Long> ids, List<ProcessAuditRecord> recordList, String remark) {
        List<NeedsRequestMerge> mergeRequests = getMergeRequest(ids, MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST);
        for (NeedsRequestMerge merge : mergeRequests) {
            //保存审核记录
            ProcessAuditRecord mergeAuditRecord = processAuditRecordService.buildAuditRecord(merge.getMergedNeedRequestId(), NeedsRequestEditUserType.ROLE_OPERATION_CLERK.getDesc(),
                    ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), remark,
                    needRequestAuditEnum.getCode(), needRequestAuditEnum.getDesc());
            recordList.add(mergeAuditRecord);
        }
        ids.addAll(mergeRequests.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean rejectRequest(OperationApproveDTO operationApproveDTO) {
        String[] auditStatus = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode()};
        NeedRequestAuditEnum updateStateEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REJECT;

        //校验商品是否进入评审批次
        getIntoEvaluation(operationApproveDTO.getNeedsRequestIds(), "拒绝");
        //组装所有被更新数据
        List<Long> allRequestIds = new ArrayList<>(operationApproveDTO.getNeedsRequestIds());
        allRequestIds.addAll(getMergeRequestIds(operationApproveDTO.getNeedsRequestIds(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY));
        //更新所有的数据（包括被合并的） //审核状态【电商管理员已提交、运营复审驳回、组长单位初审已驳回】
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, updateStateEnum.getCode())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .in(NeedsRequest::getId, allRequestIds)
                .in(NeedsRequest::getSubmitState, Arrays.asList(auditStatus))
        );
        if (num < allRequestIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        //更新所有的数据（包括被合并的）
        operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                .set(OperationAudit::getAuditRemark, operationApproveDTO.getAuditRemark())
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getUndertakerId, shopUser.getId())
                .set(OperationAudit::getUndertakerName, shopUser.getUsername())
                .set(OperationAudit::getUndertakerFullName, shopUser.getFullname())
                .set(OperationAudit::getUndertakerTime, LocalDateTime.now())
                .in(OperationAudit::getNeedsRequestId, allRequestIds)
        );
        //设置审核记录
        processAuditRecordService.insertAuditRecordList(allRequestIds, NeedsRequestEditUserType.ROLE_OPERATION_CLERK.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), operationApproveDTO.getAuditRemark(),
                updateStateEnum.getCode(), updateStateEnum.getDesc());
        //查询拒绝的所有数据
        List<RejectedProduct> rejectedProductList = new ArrayList<>();
        List<NeedsRequest> needsRequests = needsRequestMapper.selectBatchIds(operationApproveDTO.getNeedsRequestIds());
        needsRequests.forEach(n ->
                //继续组装
                rejectedProductList.add(buildSingleRejectProduct(n, operationApproveDTO))
        );
        //进入拒绝池
        esRejectedProductMapper.insertBatch(rejectedProductList);
        return true;

    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean sendBackRequest(OperationSendBackDTO operationSendBackDTO) {
        String[] auditStatus = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode(), NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK.getCode()};
        NeedRequestAuditEnum updateStateEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_RETURN;
        //组装所有被更新数据
        List<Long> allRequestIds = new ArrayList<>(operationSendBackDTO.getNeedsRequestIds());
        //校验商品是否进入评审批次
        getIntoEvaluation(operationSendBackDTO.getNeedsRequestIds(), "驳回");
        MergeLevelEnum mergeLevelEnum = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY;
        allRequestIds.addAll(getMergeRequestIds(operationSendBackDTO.getNeedsRequestIds(), mergeLevelEnum));
        //驳回（【电商采购管理员已提交】、【运营复审驳回】、【组长单位初审已驳回】）
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, updateStateEnum.getCode())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .set(NeedsRequest::getOperationFirstMergedUnitName, null)
                .set(NeedsRequest::getOperationSecondMergedUnitName, null)
                .in(NeedsRequest::getId, allRequestIds)
                .in(NeedsRequest::getSubmitState, Arrays.asList(auditStatus))
        );
        if (num < allRequestIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        //更新拓展表
        operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                .set(OperationAudit::getAuditRemark, operationSendBackDTO.getAuditRemark())
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getUndertakerId, shopUser.getId())
                .set(OperationAudit::getUndertakerName, shopUser.getUsername())
                .set(OperationAudit::getUndertakerFullName, shopUser.getFullname())
                .set(OperationAudit::getUndertakerTime, LocalDateTime.now())
                //匹配条件
                .in(OperationAudit::getNeedsRequestId, allRequestIds)
        );
        //设置审核记录
        processAuditRecordService.insertAuditRecordList(allRequestIds, NeedsRequestEditUserType.ROLE_OPERATION_CLERK.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), operationSendBackDTO.getAuditRemark(),
                updateStateEnum.getCode(), updateStateEnum.getDesc());
        return true;
    }

    /**
     * 获取进入评审批次的商品
     *
     * @param ids
     */
    public void getIntoEvaluation(List<Long> ids, String mark) {
        List<NeedsRequest> needsRequests = needsRequestMapper.selectBatchIds(ids);
        if (needsRequests.isEmpty() || needsRequests.size() != ids.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        List<String> noCanBack = new ArrayList<>();
        for (NeedsRequest needsRequest : needsRequests) {
            if (NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode().equals(needsRequest.getSubmitState())) {
                noCanBack.add(needsRequest.getPurchaseRecord());
            }
        }
        if (!noCanBack.isEmpty()) {
            throw new ValidateCodeException("进入评审批次的商品不可" + mark + "，提报单号为:" + String.join(",", noCanBack));
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reviewPassRequest(OperationReviewDTO dto) {
        NeedRequestAuditEnum requestAuditEnum = NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS;
        OperationAudit audit = operationAuditMapper.selectOne(Wrappers.<OperationAudit>lambdaQuery()
                .eq(OperationAudit::getNeedsRequestId, dto.getNeedsRequestId())
        );
        if (null == audit) {
            throw new ValidateCodeException("商品不存在！");
        }
        //组装所有被更新数据
        List<Long> allRequestIds = new ArrayList<>(Collections.singletonList(dto.getNeedsRequestId()));
        //查询合并数据
        MergeLevelEnum mergeLevelEnum = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST;
        allRequestIds.addAll(getMergeRequestIds(allRequestIds, mergeLevelEnum));
        //更新状态
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                //运营专员复审通过
                .set(NeedsRequest::getSubmitState, requestAuditEnum.getCode())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .set(NeedsRequest::getUpdatedBy, SecurityUtils.getUser().getUsername())
                .in(NeedsRequest::getId, allRequestIds)
                //审核状态【运营专员已通过】
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode())
        );
        if (num < allRequestIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }

        List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.<OperationAudit>lambdaQuery()
                .in(OperationAudit::getNeedsRequestId, allRequestIds)
        );
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        //更新复审人员信息
        baseMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getReviewTime, LocalDateTime.now())
                .set(OperationAudit::getReviewUserName, shopUser.getUsername())
                .set(OperationAudit::getReviewUserFullName, shopUser.getFullname())
                .in(OperationAudit::getId, auditList.stream().map(OperationAudit::getId).collect(Collectors.toList()))
        );
        //设置审核记录
        processAuditRecordService.insertAuditRecordList(allRequestIds, NeedsRequestEditUserType.ROLE_OPERATION_CLERK_REVIEW.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                requestAuditEnum.getCode(), requestAuditEnum.getDesc());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reviewBackRequest(OperationReviewDTO dto) {
        reviewBackRequestProcess(dto, NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reviewBackRequestPre(OperationReviewDTO dto) {
        reviewBackRequestProcess(dto, NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE);
        return true;
    }


    public void reviewBackRequestProcess(OperationReviewDTO dto, NeedRequestAuditEnum requestAuditEnum) {
        //组装所有被更新数据
        List<Long> allRequestIds = new ArrayList<>(Collections.singletonList(dto.getNeedsRequestId()));
        //查询合并数据
        MergeLevelEnum mergeLevelEnum = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY;
        allRequestIds.addAll(getMergeRequestIds(allRequestIds, mergeLevelEnum));
        //更新状态
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                //运营专员复审驳回
                .set(NeedsRequest::getSubmitState, requestAuditEnum.getCode())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .in(NeedsRequest::getId, allRequestIds)
                //审核状态【运营专员已通过】
                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode())
        );

        if (num < allRequestIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        //更新拓展表(复审人员相关)
        operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getReviewUserName, shopUser.getUsername())
                .set(OperationAudit::getReviewUserFullName, shopUser.getFullname())
                .set(OperationAudit::getReviewTime, LocalDateTime.now())
                //匹配条件
                .in(OperationAudit::getNeedsRequestId, allRequestIds)
        );
        //设置审核记录
        processAuditRecordService.insertAuditRecordList(allRequestIds, NeedsRequestEditUserType.ROLE_OPERATION_CLERK_REVIEW.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getAuditRemark(),
                requestAuditEnum.getCode(), requestAuditEnum.getDesc());
    }

    public void operationClerkUnAudit(OperationProductQuery query) {
        if ("0".equals(query.getPageType()) && StringUtils.isNotBlank(query.getPurchaseRecord())) {
            Page<OperationProductGroupVO> page = this.getOperationProductGroupPage(new Page<>(), query);
            if (!page.getRecords().isEmpty()) {
                List<String> ids = page.getRecords().stream().map(OperationProductGroupVO::getRequestIds).collect(Collectors.toList());

                List<Long> requestIds = new ArrayList<>();
                ids.forEach(id -> {
                    String[] idList = id.split(",");
                    List<Long> idLongList = Arrays.stream(idList).map(Long::parseLong).collect(Collectors.toList());
                    requestIds.addAll(idLongList);
                });
                query.setRequestIds(requestIds);
            }
        }
    }

    @Override
    public void export(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        Page<NeedsRequestListVO> queryPage = new Page<>(-1, -1);
        try {
            //运营专员未审核单独处理
            operationClerkUnAudit(query);
            //导出
            query.setIsExported(WhetherEnum.YES.getCode());
            Page<NeedsRequestListVO> listPage = getNeedsRequest(queryPage, query);
            List<Long> requestIds = listPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
            //获取选中的基准价商品
            Map<Long, AuditReferencePrice> priceMap = getPrice(requestIds);
            if ("32".equals(query.getPageType())) {
                List<EvaluationInfoExportVO> exports = new ArrayList<>();
                //初始化文件下载
                for (NeedsRequestListVO needsRequestVO : listPage.getRecords()) {
                    EvaluationInfoExportVO exportVO = new EvaluationInfoExportVO();
                    BeanUtil.copyProperties(needsRequestVO, exportVO);
                    //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
                    String materialDescription = getDescription(needsRequestVO);
                    // 合并的单位
                    exportVO.setMergedUnit(getMergedUnit(needsRequestVO));
                    //审核状态
                    exportVO.setProdInfoDescription(materialDescription);
                    exportVO.setReferenceGoodsLink(needsRequestVO.getLink());
                    //审核状态
                    exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
                    AuditReferencePrice referencePrice = priceMap.get(needsRequestVO.getId());
                    //如果组长单位选择基准价商品，则在导出时加上
                    if (referencePrice != null) {
                        exportVO.setPricingUrl(referencePrice.getPricingUrl());
                        exportVO.setSuggestBasePrice(ObjectUtil.isNotNull(referencePrice.getProductPrice()) ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
                    }
                    exportVO.setBasePrice(ObjectUtil.isNotNull(needsRequestVO.getBasePrice()) ? needsRequestVO.getBasePrice().setScale(2, RoundingMode.HALF_UP) : null);
                    exports.add(exportVO);
                }
                OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);
                //导出到excel
                Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams(APPLICATION_FORM, "数据"),
                        EvaluationInfoExportVO.class, exports);
                //写入信息
                workbook.write(outputStream);
            }
            //组长单位审核通过导出
            else if ("33".equals(query.getPageType())) {
                groupLeaderPassExport(listPage, req, resp, priceMap);
            }
            //组长单位未审核
            else if ("36".equals(query.getPageType())) {
                groupLeaderUnAuditExport(listPage, req, resp, priceMap);
            } else {
                List<NeedsRequestAuditExportVO> exports = new ArrayList<>();
                //初始化文件下载
                for (NeedsRequestListVO needsRequestVO : listPage.getRecords()) {
                    NeedsRequestAuditExportVO exportVO = new NeedsRequestAuditExportVO();
                    BeanUtil.copyProperties(needsRequestVO, exportVO);
                    //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
                    String materialDescription = getDescription(needsRequestVO);
                    // 合并的单位
                    exportVO.setMergedUnit(getMergedUnit(needsRequestVO));
                    //审核状态
                    exportVO.setProdInfoDescription(materialDescription);
                    exportVO.setReferenceGoodsLink(needsRequestVO.getLink());
                    exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
                    AuditReferencePrice referencePrice = priceMap.get(needsRequestVO.getId());
                    //如果组长单位选择基准价商品，则在导出时加上
                    if (referencePrice != null) {
                        exportVO.setPricingUrl(referencePrice.getPricingUrl());
                        exportVO.setSuggestBasePrice(referencePrice.getProductPrice() != null ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
                    }
                    exportVO.setBasePrice(ObjectUtil.isNotNull(needsRequestVO.getBasePrice()) ? needsRequestVO.getBasePrice().setScale(2, RoundingMode.HALF_UP) : null);
                    exports.add(exportVO);
                }
                OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);
                //导出到excel
                Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams(APPLICATION_FORM, "数据"),
                        NeedsRequestAuditExportVO.class, exports);
                //写入信息
                workbook.write(outputStream);
            }
        } catch (Exception e) {
            log.error("导出报错！", e);
        }
    }

    public Map<Long, AuditReferencePrice> getPrice(List<Long> needRequestIds) {
        Map<Long, AuditReferencePrice> priceMap = new HashMap<>();
        if (needRequestIds != null && !needRequestIds.isEmpty()) {
            List<AuditReferencePrice> auditReferencePrices = auditReferencePriceMapper.selectList(Wrappers.lambdaQuery(AuditReferencePrice.class)
                    .in(AuditReferencePrice::getNeedRequestId, needRequestIds)
                    .eq(AuditReferencePrice::getTeamLeaderSelected, WhetherEnum.YES.getCode())
            );
            priceMap = auditReferencePrices.stream().collect(Collectors.toMap(AuditReferencePrice::getNeedRequestId, Function.identity()
                    , (exist, replace) -> exist));
        }
        return priceMap;
    }

    public String getMergedUnit(NeedsRequestListVO needsRequestVO) {
        String mergedUnit = needsRequestVO.getOperationSecondMergedUnitName();
        if (StringUtils.isNotBlank(mergedUnit)) {
            return mergedUnit;
        }
        mergedUnit = needsRequestVO.getOperationFirstMergedUnitName();
        if (StringUtils.isNotBlank(mergedUnit)) {
            return mergedUnit;
        }
        mergedUnit = needsRequestVO.getCreateUserDeptName();
        if (StringUtils.isNotBlank(mergedUnit)) {
            return mergedUnit.split("-")[0];
        }
        return "";
    }


    public void groupLeaderPassExport(Page<NeedsRequestListVO> listPage, HttpServletRequest req, HttpServletResponse resp, Map<Long, AuditReferencePrice> priceMap) throws IOException {
        List<GroupLeaderPassExportVO> exports = new ArrayList<>();
        List<NeedsRequestListVO> records = listPage.getRecords();
        Map<Long, List<EvaluationReviewRecord>> evaluationReviewRecordMap = new HashMap<>();
        if (!records.isEmpty()) {
            List<Long> reqIds = records.stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
            List<EvaluationReviewRecord> evaluationReviewRecords = evaluationReviewRecordMapper.selectList(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                    .in(EvaluationReviewRecord::getNeedRequestId, reqIds));
            evaluationReviewRecordMap = evaluationReviewRecords.stream().collect(Collectors.groupingBy(EvaluationReviewRecord::getNeedRequestId));
        }
        //初始化文件下载
        for (NeedsRequestListVO needsRequestVO : listPage.getRecords()) {
            GroupLeaderPassExportVO exportVO = new GroupLeaderPassExportVO();
            BeanUtil.copyProperties(needsRequestVO, exportVO);
            //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
            String materialDescription = getDescription(needsRequestVO);
            // 合并的单位
            exportVO.setMergedUnit(getMergedUnit(needsRequestVO));
            //评审信息
            List<EvaluationReviewRecord> recordList = evaluationReviewRecordMap.get(needsRequestVO.getId());
            if (recordList != null) {
                String result = recordList.stream()
                        .filter(person -> person.getEvaluationBatchCode().equals(needsRequestVO.getEvaluationBatchCode()))
                        .map(person -> person.getUserFullName() + " " + person.getEvaluationRemark())
                        .collect(Collectors.joining("; "));
                exportVO.setEvaluationRemark(result);
            }
            exportVO.setProdInfoDescription(materialDescription);
            exportVO.setReferenceGoodsLink(needsRequestVO.getLink());
            //如果选择基准价商品，则在导出时加上
            AuditReferencePrice referencePrice = priceMap.get(needsRequestVO.getId());
            if (referencePrice != null) {
                exportVO.setPricingUrl(referencePrice.getPricingUrl());
                exportVO.setSuggestBasePrice(ObjectUtil.isNotNull(referencePrice.getProductPrice()) ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
            }
            exportVO.setBasePrice(ObjectUtil.isNotNull(needsRequestVO.getBasePrice()) ? needsRequestVO.getBasePrice().setScale(2, RoundingMode.HALF_UP) : null);
            //审核状态
            exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
            exports.add(exportVO);
        }
        OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams(APPLICATION_FORM, "数据"),
                GroupLeaderPassExportVO.class, exports);
        //写入信息
        workbook.write(outputStream);
    }

    public void groupLeaderUnAuditExport(Page<NeedsRequestListVO> listPage, HttpServletRequest req, HttpServletResponse resp, Map<Long, AuditReferencePrice> priceMap) {
        List<GroupLeaderUnAuditExportVO> exports = new ArrayList<>();
        List<NeedsRequestListVO> records = listPage.getRecords();
        for (NeedsRequestListVO needsRequestVO : records) {
            GroupLeaderUnAuditExportVO exportVO = new GroupLeaderUnAuditExportVO();
            BeanUtil.copyProperties(needsRequestVO, exportVO);
            //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
            String materialDescription = getDescription(needsRequestVO);
            // 合并的单位
            exportVO.setMergedUnit(getMergedUnit(needsRequestVO));
            exportVO.setProdInfoDescription(materialDescription);
            exportVO.setReferenceGoodsLink(needsRequestVO.getLink());
            //审核状态
            exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
            //如果选择基准价商品，则在导出时加上
            AuditReferencePrice referencePrice = priceMap.get(needsRequestVO.getId());
            if (referencePrice != null) {
                exportVO.setPricingUrl(referencePrice.getPricingUrl());
                exportVO.setSuggestBasePrice(ObjectUtil.isNotNull(referencePrice.getProductPrice()) ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
            }
            exportVO.setBasePrice(ObjectUtil.isNotNull(needsRequestVO.getBasePrice()) ? needsRequestVO.getBasePrice().setScale(2, RoundingMode.HALF_UP) : null);
            exports.add(exportVO);
        }
        groupLeaderUnAuditExportDown(exports, req, resp);
    }


    public void groupLeaderUnAuditExportDown(List<GroupLeaderUnAuditExportVO> exports, HttpServletRequest req, HttpServletResponse resp) {
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);) {
            ExportDataValidationHandler exportDataValidationHandler = new ExportDataValidationHandler();
            List<ListProperty> listProperties = new ArrayList<>();
            ListProperty lp = new ListProperty();
            lp.setDataCol(35);
            lp.setDataRow(exports.size());
            lp.setTitle("审核结果");
            lp.setDataValidationDescList(Arrays.asList(TeamLeaderAuditResultEnum.PASS.getDesc(), TeamLeaderAuditResultEnum.RETURN_ON_SHELF.getDesc()));
            listProperties.add(lp);

            exportDataValidationHandler.setListProperties(listProperties);
            EasyExcelFactory.write(outputStream, GroupLeaderUnAuditExportVO.class)
                    .registerWriteHandler(exportDataValidationHandler)
                    .excelType(ExcelTypeEnum.XLSX).sheet("sheet")
                    .doWrite(exports);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }


    public String getDescription(NeedsRequestListVO needsRequestVO) {
        NeedsRequest needsRequest = new NeedsRequest();
        BeanUtil.copyProperties(needsRequestVO, needsRequest);
        return ProdInfoUtils.getProdInfoDescription(needsRequest);
    }

    @Override
    public void noAlphaCodeExport(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {

        Page page = new Page<>(-1, -1);
        query.setPageType("10");
        query.setAlphaCodeHave(WhetherEnum.NO.getCode());
        IPage<NeedsRequestListVO> resultPage = getNeedsRequestPage(page, query);
        List<Long> ids = resultPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
        int num = getMaxAttrNum(ids);

        List<List<String>> heads = new ArrayList<>();
        heads.add(Collections.singletonList("序号"));
        heads.add(Collections.singletonList("商品名称"));
        heads.add(Collections.singletonList("所属品牌"));
        heads.add(Collections.singletonList("型号"));
        heads.add(Collections.singletonList("产品规格"));
        heads.add(Collections.singletonList("计量单位"));
        heads.add(Collections.singletonList("包装规格"));
        heads.add(Collections.singletonList("颜色"));
        heads.add(Collections.singletonList("其他要求"));
        heads.add(Collections.singletonList("短描述"));
        heads.add(Collections.singletonList("链接价格"));
        heads.add(Collections.singletonList("社会主流电商链接（包1京东、天猫，包2京东工业品、震坤行、西域）"));
        heads.add(Collections.singletonList("需求单位"));
        heads.add(Collections.singletonList("26码"));
        heads.add(Collections.singletonList("品类编码（旧）"));
        heads.add(Collections.singletonList("品类名称（旧）"));
        heads.add(Collections.singletonList("品类编码"));
        heads.add(Collections.singletonList("品名名称"));
        for (int i = 1; i < num + 1; i++) {
            heads.add(Collections.singletonList("特性" + i));
        }
        heads.add(Collections.singletonList("物料短描述"));

        //正文样式
        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        contentWriteCellStyle.setBorderLeft(BorderStyle.THIN);
        contentWriteCellStyle.setBorderTop(BorderStyle.THIN);
        contentWriteCellStyle.setBorderRight(BorderStyle.THIN);
        contentWriteCellStyle.setBorderBottom(BorderStyle.THIN);
        contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);

        //标题样式
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        headWriteCellStyle.setBorderLeft(BorderStyle.THIN);
        headWriteCellStyle.setBorderTop(BorderStyle.THIN);
        headWriteCellStyle.setBorderRight(BorderStyle.THIN);
        headWriteCellStyle.setBorderBottom(BorderStyle.THIN);
        //设置头部标题居中
        headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);

        // 这个策略是 头是头的样式 内容是内容的样式 其他的策略可以自己实现
        HorizontalCellStyleStrategy horizontalCellStyleStrategy = new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);
        //行高
        SimpleRowHeightStyleStrategy heightStyle = new SimpleRowHeightStyleStrategy(new Short("18"), new Short("18"));
        //列宽
        SimpleColumnWidthStyleStrategy widthStyle = new SimpleColumnWidthStyleStrategy(18);


        List<NeedsRequestMdgAttr> attrs = needsRequestMdgAttrMapper.selectList(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                .in(NeedsRequestMdgAttr::getNeedsRequestId, ids));
        Map<Long, List<NeedsRequestMdgAttr>> attrMap = attrs.stream().collect(Collectors.groupingBy(NeedsRequestMdgAttr::getNeedsRequestId));

        List<Object> list = new ArrayList<>();
        for (int xh = 0; xh < resultPage.getRecords().size(); xh++) {
            NeedsRequestListVO record = resultPage.getRecords().get(xh);
            List<Object> list1 = new ArrayList<>();
            list1.add(xh + 1);
            list1.add(record.getProdInfoName());
            list1.add(record.getProdInfoBrand());
            list1.add(record.getProdInfoModel());
            list1.add(record.getProdInfoSpecifications());
            list1.add(record.getProdInfoUnit());
            list1.add(record.getProdInfoPackingSize());
            list1.add(record.getProdInfoColor());
            list1.add(record.getProdInfoOtherRequirements());
            list1.add(getDescription(record));
            list1.add(record.getBasePrice());
            list1.add(record.getLink());
            list1.add(record.getCreateUserDeptName().split("-")[0]);
            //26码
            list1.add("");
            //品类编码（旧）/MDM编码
            list1.add(record.getMdmCatCode());
            //品类名称（旧）/MDM名称
            list1.add(record.getMdmCatName());
            //品类编码/MDG编码
            list1.add(record.getMdgCatCode());
            //品类名称/MDG名称
            list1.add(record.getMdgCatName());
            List<NeedsRequestMdgAttr> attrList = attrMap.get(record.getId());
            if (attrList != null) {
                for (int i = 0; i < num; i++) {
                    if (i < attrList.size()) {
                        NeedsRequestMdgAttr attr = attrList.get(i);
                        list1.add(attr.getAttrValueDescriptionZh());
                    } else {
                        list1.add("");
                    }
                }
            } else {
                for (int i = 0; i < num; i++) {
                    list1.add("");
                }
            }
            //物料短描述
            list1.add(record.getMdgShortDescription());
            list.add(list1);
        }

        OutputStream outputStream = FileUtils.initDownload(req, resp, "无A码" + EXCEL_SUFFIX);
        EasyExcelFactory.write(outputStream)
                .head(heads)
                .sheet("无A码")
                .registerWriteHandler(horizontalCellStyleStrategy)
                .registerWriteHandler(heightStyle)
                .registerWriteHandler(widthStyle)
                .doWrite(list);

    }

    public int getMaxAttrNum(List<Long> ids) {
        Integer num = needsRequestMdgAttrMapper.getMaxAttrNum(ids);
        return num;
    }


    @Override
    public void exportDoubtful(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        query.setCurrentUsername(SecurityUtils.getUser().getUsername());
        List<NeedsRequestBatchInExportVO> list = operationAuditMapper.exportDoubtfulNeedsRequests(query);
        Map<String, NeedsRequest> needsRequestMap;

        //查询批次状态
        EvaluationBatchMember ebm = evaluationBatchMemberMapper.selectOne(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .eq(EvaluationBatchMember::getEvaluationBatchCode, query.getEvaluationBatchCode())
                .eq(EvaluationBatchMember::getUserName, SecurityUtils.getUser().getUsername())
                .last(" limit 1 ")
        );
        boolean batchComplete = false;
        if (ObjectUtil.isNotEmpty(ebm) && "1".equals(ebm.getReviewStatus())) {
            batchComplete = true;
        }
        Map<String, EvaluationReviewRecordVO> recordMap = null;
        //查询采购申请表
        if (ObjectUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(ebm)) {
            query.setMemberId(ebm.getId());
            //关联查询
            List<EvaluationReviewRecordVO> evaluationReviewRecordVOS = needsRequestService.selectReviewRecord(query);
            if (ObjectUtil.isNotEmpty(evaluationReviewRecordVOS)) {
                recordMap = evaluationReviewRecordVOS.stream()
                        .collect(Collectors.toMap(
                                EvaluationReviewRecordVO::getPurchaseRecord,
                                Function.identity(),
                                (first, second) -> first
                        ));
            }
        }

        try {
            List<NeedsRequestBatchInExportVO> exports = new ArrayList<>();
            //获取选中的基准价商品
            Map<Long, AuditReferencePrice> priceMap = getPrice(list.stream().map(NeedsRequestBatchInExportVO::getId).collect(Collectors.toList()));
            //初始化文件下载
            for (NeedsRequestBatchInExportVO needsRequestVO : list) {
                NeedsRequestBatchInExportVO exportVO = new NeedsRequestBatchInExportVO();
                BeanUtil.copyProperties(needsRequestVO, exportVO);
                //物料描述为商品名称+品牌+型号+产品规格+计量单位+颜色+包装规格
                NeedsRequest needsRequest = new NeedsRequest();
                BeanUtil.copyProperties(needsRequestVO, needsRequest);
                String materialDescription = ProdInfoUtils.getProdInfoDescription(needsRequest);
                //审核状态
                exportVO.setProdInfoDescription(materialDescription);
                exportVO.setOperationAuditRemark(
                        StringUtils.isNotBlank(needsRequestVO.getUndertakerFullName())
                                ? (needsRequestVO.getUndertakerFullName() + " ")
                                : (" " + (StringUtils.isNotBlank(needsRequestVO.getOperationAuditRemark()) ? needsRequestVO.getOperationAuditRemark() : ""))
                );
                exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
                //如果选择基准价商品，则在导出时加上
                AuditReferencePrice referencePrice = priceMap.get(needsRequestVO.getId());
                if (referencePrice != null) {
                    exportVO.setPricingUrl(referencePrice.getPricingUrl());
                    exportVO.setSuggestBasePrice(ObjectUtil.isNotNull(referencePrice.getProductPrice()) ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
                }
                exportVO.setBasePrice(ObjectUtil.isNotNull(needsRequestVO.getBasePrice()) ? needsRequestVO.getBasePrice().setScale(2, RoundingMode.HALF_UP) : null);
                //评审状态
                if (ObjectUtil.isNotEmpty(recordMap) && ObjectUtil.isNotEmpty(recordMap.get(needsRequestVO.getPurchaseRecord()))) {
                    EvaluationReviewRecordVO evaluationReviewRecordVO = recordMap.get(needsRequestVO.getPurchaseRecord());
                    exportVO.setEvaluationState(EvaluationReviewRecordStatusEnum.fromCode(evaluationReviewRecordVO.getAuditState()).getDesc());
                    exportVO.setEvaluationRemark(evaluationReviewRecordVO.getEvaluationRemark());
                }
                exports.add(exportVO);
            }

            OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);
            //导出到excel
            Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("管理小组评审商品信息列表", "数据"),
                    NeedsRequestBatchInExportVO.class, exports);

            // ========== 修复后：给「评审状态」列添加下拉框 ==========
            // 仅处理xlsx格式（主流）
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个sheet（数据sheet）
            // 1. 找到「评审状态」列的索引（EasyPOI导出结构：0行=大标题，1行=字段表头）
            int evaluationStateColIndex = -1;
            Row headerRow = sheet.getRow(1); // 取第1行（字段表头行）
            if (headerRow != null) {
                for (Cell cell : headerRow) {
                    String cellValue = cell.getStringCellValue().trim();
                    if ("评审状态".equals(cellValue)) { // 匹配表头名称
                        evaluationStateColIndex = cell.getColumnIndex();
                        break;
                    }
                }
            }

            // 2. 若找到评审状态列，添加下拉框
            if (evaluationStateColIndex != -1) {
                // 下拉框选项
                String[] dropDownValues = {"通过", "存疑"};
                // 设置下拉框作用范围：从第2行（数据行）到最后一行
                int lastRowNum = sheet.getLastRowNum();
                int startRow = 2; // 数据行起始行（跳过0行大标题+1行表头）
                int endRow = lastRowNum >= startRow ? lastRowNum : startRow; // 至少覆盖1行

                CellRangeAddressList addressList = new CellRangeAddressList(
                        startRow, // 起始行（数据行）
                        endRow,   // 结束行
                        evaluationStateColIndex, // 起始列
                        evaluationStateColIndex  // 结束列
                );

                // 创建数据验证约束
                DataValidationHelper validationHelper = sheet.getDataValidationHelper();
                DataValidationConstraint constraint = validationHelper.createExplicitListConstraint(dropDownValues);
                DataValidation dataValidation = validationHelper.createValidation(constraint, addressList);

                // 设置下拉框样式（显示箭头）
                if (dataValidation instanceof XSSFDataValidation) {
                    dataValidation.setSuppressDropDownArrow(false); // false=显示下拉箭头（核心修复）
                }
                dataValidation.setShowErrorBox(true); // 输入非法值时显示错误提示
                dataValidation.createErrorBox("输入错误", "只能选择「通过」或「存疑」"); // 错误提示内容

                // 添加到sheet
                sheet.addValidationData(dataValidation);
            }


            //写入信息
            workbook.write(outputStream);
            outputStream.flush();
            outputStream.close(); // 关闭流，防止内存泄漏
        } catch (Exception e) {
            log.error("导出报错！", e);
        }
    }

    @Override
    public void exportMdgNotConfirmed(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        userCheck(query);
        String[] auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode()
        };
        query.setEqStatuses(Arrays.asList(auditState));
        query.setMdgCategoryAttributiveJson(StandardCommodityConstant.MDG_OTHER_STATUS_INDICATORS);

        List<NeedsRequest> resultList = new ArrayList<>();
        if (query.getRequestIds() != null && query.getRequestIds().size() > 1000) {
            //计算开始页
            int size = 1000;
            List<Long> allRequestIds = query.getRequestIds();
            for (int i = 0; i < query.getRequestIds().size() / 1000; i++) {
                int start = size * i;
                List<Long> ids = allRequestIds.subList(start, Math.min(start + size, query.getRequestIds().size()));
                query.setRequestIds(ids);
                List<NeedsRequest> needsRequestList = needsRequestMapper.selectNotConfirmedProductList(query);
                resultList.addAll(needsRequestList);
            }
        } else {
            resultList = needsRequestMapper.selectNotConfirmedProductList(query);
        }
        if (ObjectUtil.isEmpty(resultList)) {
            throw new ValidateCodeException("导出的内容为空");
        }
        Map<String, List<NeedsRequest>> needsRequestMap = resultList.stream().collect(Collectors.groupingBy(NeedsRequest::getMdgCatCode));
        Map<String, CategoryVO> categoryMap = remoteCategoryService.getDetailBatchRemote(new ArrayList<>(needsRequestMap.keySet()), SecurityConstants.FROM_IN).getData();
        exportMdgBatch(resp, categoryMap, needsRequestMap, "待确认商品.zip");
    }

    @Override
    public void exportMdgAnnouncement(OperationBatchDetailQuery query, HttpServletRequest req, HttpServletResponse resp) {
        List<NeedsRequest> resultList = new ArrayList<>();
        if (query.getIds() != null && query.getIds().size() > 1000) {
            //计算开始页
            int size = 1000;
            List<Long> allRequestIds = query.getIds();
            for (int i = 0; i < query.getIds().size() / 1000; i++) {
                int start = size * i;
                List<Long> ids = allRequestIds.subList(start, Math.min(start + size, query.getIds().size()));
                query.setIds(ids);
                List<NeedsRequest> needsRequestList = needsRequestMapper.selectAnnouncementProductList(query);
                resultList.addAll(needsRequestList);
            }
        } else {
            resultList = needsRequestMapper.selectAnnouncementProductList(query);
        }
        if (ObjectUtil.isEmpty(resultList)) {
            throw new ValidateCodeException("导出的内容为空");
        }

        Map<String, List<NeedsRequest>> needsRequestMap = resultList.stream().collect(Collectors.groupingBy(NeedsRequest::getMdgCatCode));
        Map<String, CategoryVO> categoryMap = remoteCategoryService.getDetailBatchRemote(new ArrayList<>(needsRequestMap.keySet()), SecurityConstants.FROM_IN).getData();

        exportMdgBatch(resp, categoryMap, needsRequestMap, "公示商品.zip");
    }

    @Override
    public Boolean preExportMdgNotConfirmed(OperationProductQuery query) {
        userCheck(query);
        String[] auditState = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS.getCode(),
                NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_REVIEW_PASS.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_RETURN.getCode()
        };
        query.setEqStatuses(Arrays.asList(auditState));
        query.setMdgCategoryAttributiveJson(StandardCommodityConstant.MDG_OTHER_STATUS_INDICATORS);

        List<NeedsRequest> resultList = new ArrayList<>();
        if (query.getRequestIds() != null && query.getRequestIds().size() > 1000) {
            //计算开始页
            int size = 1000;
            List<Long> allRequestIds = query.getRequestIds();
            for (int i = 0; i < query.getRequestIds().size() / 1000; i++) {
                int start = size * i;
                List<Long> ids = allRequestIds.subList(start, Math.min(start + size, query.getRequestIds().size()));
                query.setRequestIds(ids);
                List<NeedsRequest> needsRequestList = needsRequestMapper.selectNotConfirmedProductList(query);
                if (ObjectUtil.isNotEmpty(needsRequestList)) {
                    return true;
                }
            }
        } else {
            resultList = needsRequestMapper.selectNotConfirmedProductList(query);
        }
        if (ObjectUtil.isEmpty(resultList)) {
            throw new ValidateCodeException("导出的内容为空");
        }
        return true;
    }

    @Override
    public Boolean preExportMdgAnnouncement(OperationBatchDetailQuery query) {
        List<NeedsRequest> resultList = new ArrayList<>();
        if (query.getIds() != null && query.getIds().size() > 1000) {
            //计算开始页
            int size = 1000;
            List<Long> allRequestIds = query.getIds();
            for (int i = 0; i < query.getIds().size() / 1000; i++) {
                int start = size * i;
                List<Long> ids = allRequestIds.subList(start, Math.min(start + size, query.getIds().size()));
                query.setIds(ids);
                List<NeedsRequest> needsRequestList = needsRequestMapper.selectAnnouncementProductList(query);
                if (needsRequestList != null && !needsRequestList.isEmpty()) {
                    return true;
                }
            }
        } else {
            resultList = needsRequestMapper.selectAnnouncementProductList(query);
        }
        if (ObjectUtil.isEmpty(resultList)) {
            throw new ValidateCodeException("导出的内容为空");
        }

        return true;
    }

    @Override
    public List<Long> queryAllRequestId(OperationProductQuery query) {
        //去除合并数据
        query.setQueryMerge(WhetherEnum.YES.getCode());
        //查询【电商运营专员初次】合并数量
        // 组长单位审核通过
        Integer[] mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode(),
        };
        Integer mergeLevel = MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode();
        String[] auditState = new String[]{
                NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_REVIEW_FAILED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_FAILED.getCode(),
                NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode()
        };
        query.setEqStatuses(Arrays.asList(auditState));
        query.setMergeLevels(Arrays.asList(mergerLevels));
        query.setMergeLevel(mergeLevel);
        return operationAuditMapper.queryAllRequestId(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportNeedsRequestResultVO excelImport(ExcelImportResult<NeedsRequestBatchInExportDTO> result) {
        ImportNeedsRequestResultVO importNeedsRequestResultVO = new ImportNeedsRequestResultVO();
        //获得成功数
        List<NeedsRequestBatchInExportDTO> list = result.getList();
        //创建失败数据集合
        List<NeedsRequestBatchInExportDTO> failList = new ArrayList<>();
        //添加失败集合
        if (ObjectUtil.isNotEmpty(result.getFailList())) {
            //设置失败数据
            failList.addAll(result.getFailList());
        }
        //空excel
        if (ObjectUtil.isEmpty(list) && ObjectUtil.isEmpty(result.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (ObjectUtil.isEmpty(result.getList())) {
            importNeedsRequestResultVO.setFailSize(failList.size());
            //设置失败数据
            importNeedsRequestResultVO.setErrorList(failList);
            //设置成功条数
            importNeedsRequestResultVO.setSuccessSize(0);
            //设置成功数据
            importNeedsRequestResultVO.setSuccessList(null);
            //返回
            return importNeedsRequestResultVO;
        }
        //根据提报单号查询本次导入的数据
        //根据流程id查询本次导入的数据
        List<String> purchaseRecords = list.stream().map(NeedsRequestBatchInExportDTO::getPurchaseRecord).filter(CharSequenceUtil::isNotBlank).collect(Collectors.toList());
        //循环拿到List
        List<NeedsRequest> needsRequestList = null;
        Map<String, NeedsRequest> needsRequestMap = null;
        List<BusinessDataVO> businessDataVO = null;
        if (ObjectUtil.isNotEmpty(purchaseRecords)) {
            businessDataVO = queryBusinessDataOnPurchaseRecords(purchaseRecords);
            List<String> purchaseRecord = businessDataVO.stream().map(BusinessDataVO::getPurchaseRecord).collect(Collectors.toList());

            if (ObjectUtil.isNotEmpty(purchaseRecord)) {
                needsRequestMap = getNeedsRequestMap(purchaseRecord);
            }

        }
        //开始处理数据，根据esID和调价批次号转Map 后的处理，查询是否在数据库已存在
        buildSuccessList(businessDataVO, needsRequestMap, result.getList(), failList);

        // 成功数据 = 原始成功列表 - 业务校验失败列表
        List<NeedsRequestBatchInExportDTO> successList = new ArrayList<>();
        for (NeedsRequestBatchInExportDTO dto : list) {
            if (!failList.contains(dto)) {
                successList.add(dto);
            }
        }
        //设置成功数据
        importNeedsRequestResultVO.setSuccessSize(successList.size());
        //设置成功数量
        importNeedsRequestResultVO.setSuccessList(successList);
        //设置失败数据
        importNeedsRequestResultVO.setErrorList(failList);
        //设置失败数量
        importNeedsRequestResultVO.setFailSize(failList.size());
        return importNeedsRequestResultVO;
    }

    @Override
    public List<OperationAudit> queryEvaluationData(String batchCode, String submitState) {
        return baseMapper.queryEvaluationData(batchCode, submitState);
    }

    @Override
    public void exportArmedForcesDoubtful(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        query.setCurrentUsername(SecurityUtils.getUser().getUsername());
        List<NeedsArmedUnitRequestBatchInExportVO> list = operationAuditMapper.exportArmedForcesDoubtfulNeedsRequests(query);
        Map<String, NeedsRequest> needsRequestMap;

        //管理小组Map
        Map<String, EvaluationReviewRecordVO> groupRecordMap = null;
        //武装部Map
        Map<String, EvaluationReviewRecordVO> recordMap = null;
        //查询采购申请表
        if (ObjectUtil.isNotEmpty(list)) {

            //关联查询
            List<EvaluationReviewRecordVO> evaluationReviewRecordVOS = needsRequestService.selectArmedForcesReviewRecord(query);
            if (ObjectUtil.isNotEmpty(evaluationReviewRecordVOS)) {
                // 步骤1：按提报单号分组，归集同一单号的所有记录
                Map<String, List<EvaluationReviewRecordVO>> groupByPurchaseRecord = evaluationReviewRecordVOS.stream()
                        .filter(e -> ObjectUtil.isNotEmpty(e.getMemberType()) && "1".equals(e.getMemberType()))
                        .collect(Collectors.groupingBy(EvaluationReviewRecordVO::getPurchaseRecord));
                //武装部
                recordMap = evaluationReviewRecordVOS.stream()
                        .filter(e -> ObjectUtil.isNotEmpty(e.getMemberType()) && "0".equals(e.getMemberType()))
                        .collect(Collectors.toMap(
                                EvaluationReviewRecordVO::getPurchaseRecord,
                                Function.identity(),
                                (first, second) -> first
                        ));
                //管理小组
                // 步骤2：对每组记录筛选优先级最高的那条（存疑>通过>驳回），确保不返回null
                groupRecordMap = groupByPurchaseRecord.entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey, // Key：提报单号
                                entry -> {
                                    List<EvaluationReviewRecordVO> sameRecordList = entry.getValue();
                                    // 排序规则：String类型auditState，优先级 2(存疑) > 1(通过) > -1(驳回)
                                    // 核心修复：改用findFirst().get()，因为分组后的list必然非空
                                    // 先把String转成整数，方便对比（做非空/异常兜底，避免空指针）
                                    // 自定义优先级排序：存疑(2) > 通过(1) > 驳回(-1)，降序排列
                                    // 存疑排前面
                                    // 通过排驳回前面
                                    // 同状态保持原序
                                    return sameRecordList.stream().min((r1, r2) -> {
                                                // 先把String转成整数，方便对比（做非空/异常兜底，避免空指针）
                                                int state1 = convertAuditState(r1.getAuditState());
                                                int state2 = convertAuditState(r2.getAuditState());

                                                // 自定义优先级排序：存疑(2) > 通过(1) > 驳回(-1)，降序排列
                                                if (state1 == 2 && state2 != 2) return -1; // 存疑排前面
                                                if (state1 != 2 && state2 == 2) return 1;
                                                if (state1 == 1 && state2 != 1) return -1; // 通过排驳回前面
                                                if (state1 != 1 && state2 == 1) return 1;
                                                return 0; // 同状态保持原序
                                            })
                                            .get(); // 替换orElse(null)为get()，分组后list非空，不会抛NoSuchElementException
                                },
                                (first, second) -> first // 理论上不会触发，Key唯一
                        ));
            } else {
                groupRecordMap = null;
            }
        } else {
            groupRecordMap = null;
        }

        try {
            List<NeedsArmedUnitRequestBatchInExportVO> exports = new ArrayList<>();
            //获取选中的基准价商品
            Map<Long, AuditReferencePrice> priceMap = getPrice(list.stream().map(NeedsArmedUnitRequestBatchInExportVO::getId).collect(Collectors.toList()));
            //初始化文件下载
            for (NeedsArmedUnitRequestBatchInExportVO needsRequestVO : list) {
                NeedsArmedUnitRequestBatchInExportVO exportVO = new NeedsArmedUnitRequestBatchInExportVO();
                BeanUtil.copyProperties(needsRequestVO, exportVO);
                //物料描述为商品名称+品牌+型号+产品规格+计量单位+颜色+包装规格
                NeedsRequest needsRequest = new NeedsRequest();
                BeanUtil.copyProperties(needsRequestVO, needsRequest);
                String materialDescription = ProdInfoUtils.getProdInfoDescription(needsRequest);
                //审核状态
                exportVO.setProdInfoDescription(materialDescription);
                exportVO.setOperationAuditRemark(
                        StringUtils.isNotBlank(needsRequestVO.getUndertakerFullName())
                                ? (needsRequestVO.getUndertakerFullName() + " ")
                                : (" " + (StringUtils.isNotBlank(needsRequestVO.getOperationAuditRemark()) ? needsRequestVO.getOperationAuditRemark() : ""))
                );
                exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
                //如果选择基准价商品，则在导出时加上
                AuditReferencePrice referencePrice = priceMap.get(needsRequestVO.getId());
                if (referencePrice != null) {
                    exportVO.setPricingUrl(referencePrice.getPricingUrl());
                    exportVO.setSuggestBasePrice(ObjectUtil.isNotNull(referencePrice.getProductPrice()) ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
                }
                exportVO.setBasePrice(ObjectUtil.isNotNull(needsRequestVO.getBasePrice()) ? needsRequestVO.getBasePrice().setScale(2, RoundingMode.HALF_UP) : null);
                //管理小组评审状态
                if (ObjectUtil.isNotEmpty(groupRecordMap) && ObjectUtil.isNotEmpty(groupRecordMap.get(needsRequestVO.getPurchaseRecord()))) {
                    EvaluationReviewRecordVO evaluationReviewRecordVO = groupRecordMap.get(needsRequestVO.getPurchaseRecord());
                    exportVO.setGroupEvaluationState(EvaluationReviewRecordStatusEnum.fromCode(evaluationReviewRecordVO.getAuditState()).getDesc());
                } else {
                    exportVO.setGroupEvaluationState("通过");
                }
                //武装部评审状态
                if (ObjectUtil.isNotEmpty(recordMap) && ObjectUtil.isNotEmpty(recordMap.get(needsRequestVO.getPurchaseRecord()))) {
                    EvaluationReviewRecordVO evaluationReviewRecordVO = recordMap.get(needsRequestVO.getPurchaseRecord());
                    exportVO.setEvaluationState(EvaluationReviewRecordStatusEnum.fromCode(evaluationReviewRecordVO.getAuditState()).getDesc());
                    exportVO.setEvaluationRemark(evaluationReviewRecordVO.getEvaluationRemark());
                } else {
                    exportVO.setEvaluationState("通过");
                }
                exports.add(exportVO);
            }

            OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);
            //导出到excel
            Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("工程和物装管理部评审商品信息列表", "数据"),
                    NeedsArmedUnitRequestBatchInExportVO.class, exports);

            // ========== 修复后：给「评审状态」列添加下拉框 ==========
            // 仅处理xlsx格式（主流）
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个sheet（数据sheet）
            // 1. 找到「评审状态」列的索引（EasyPOI导出结构：0行=大标题，1行=字段表头）
            int evaluationStateColIndex = -1;
            Row headerRow = sheet.getRow(1); // 取第1行（字段表头行）
            if (headerRow != null) {
                for (Cell cell : headerRow) {
                    String cellValue = cell.getStringCellValue().trim();
                    if ("评审状态".equals(cellValue)) { // 匹配表头名称
                        evaluationStateColIndex = cell.getColumnIndex();
                        break;
                    }
                }
            }

            // 2. 若找到评审状态列，添加下拉框
            if (evaluationStateColIndex != -1) {
                // 下拉框选项
                String[] dropDownValues = {"通过", "存疑"};
                // 设置下拉框作用范围：从第2行（数据行）到最后一行
                int lastRowNum = sheet.getLastRowNum();
                int startRow = 2; // 数据行起始行（跳过0行大标题+1行表头）
                int endRow = lastRowNum >= startRow ? lastRowNum : startRow; // 至少覆盖1行

                CellRangeAddressList addressList = new CellRangeAddressList(
                        startRow, // 起始行（数据行）
                        endRow,   // 结束行
                        evaluationStateColIndex, // 起始列
                        evaluationStateColIndex  // 结束列
                );

                // 创建数据验证约束
                DataValidationHelper validationHelper = sheet.getDataValidationHelper();
                DataValidationConstraint constraint = validationHelper.createExplicitListConstraint(dropDownValues);
                DataValidation dataValidation = validationHelper.createValidation(constraint, addressList);

                // 设置下拉框样式（显示箭头）
                if (dataValidation instanceof XSSFDataValidation) {
                    dataValidation.setSuppressDropDownArrow(false); // false=显示下拉箭头（核心修复）
                }
                dataValidation.setShowErrorBox(true); // 输入非法值时显示错误提示
                dataValidation.createErrorBox("输入错误", "只能选择「通过」或「存疑」"); // 错误提示内容

                // 添加到sheet
                sheet.addValidationData(dataValidation);
            }


            //写入信息
            workbook.write(outputStream);
            outputStream.flush();
            outputStream.close(); // 关闭流，防止内存泄漏
        } catch (Exception e) {
            log.error("导出报错！", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportArmedUnitNeedsRequestResultVO needsArmedForcesImportExcel(ExcelImportResult<NeedsArmedUnitRequestBatchInExportDTO> result) {
        ImportArmedUnitNeedsRequestResultVO importNeedsRequestResultVO = new ImportArmedUnitNeedsRequestResultVO();
        //获得成功数
        List<NeedsArmedUnitRequestBatchInExportDTO> list = result.getList();
        //创建失败数据集合
        List<NeedsArmedUnitRequestBatchInExportDTO> failList = new ArrayList<>();
        //添加失败集合
        if (ObjectUtil.isNotEmpty(result.getFailList())) {
            //设置失败数据
            failList.addAll(result.getFailList());
        }
        //空excel
        if (ObjectUtil.isEmpty(list) && ObjectUtil.isEmpty(result.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (ObjectUtil.isEmpty(result.getList())) {
            importNeedsRequestResultVO.setFailSize(failList.size());
            //设置失败数据
            importNeedsRequestResultVO.setErrorList(failList);
            //设置成功条数
            importNeedsRequestResultVO.setSuccessSize(0);
            //设置成功数据
            importNeedsRequestResultVO.setSuccessList(null);
            //返回
            return importNeedsRequestResultVO;
        }
        //根据提报单号查询本次导入的数据
        //根据流程id查询本次导入的数据
        List<String> purchaseRecords = list.stream().map(NeedsArmedUnitRequestBatchInExportDTO::getPurchaseRecord).filter(CharSequenceUtil::isNotBlank).collect(Collectors.toList());
        //循环拿到List
        List<NeedsRequest> needsRequestList = null;
        Map<String, NeedsRequest> needsRequestMap = null;
        List<BusinessDataVO> businessDataVO = null;
        if (ObjectUtil.isNotEmpty(purchaseRecords)) {
            businessDataVO = queryBusinessDataOnPurchaseRecords(purchaseRecords);
            List<String> purchaseRecord = businessDataVO.stream().map(BusinessDataVO::getPurchaseRecord).collect(Collectors.toList());

            if (ObjectUtil.isNotEmpty(purchaseRecord)) {
                needsRequestMap = getNeedsRequestMap(purchaseRecord);
            }

        }
        //开始处理数据，根据esID和调价批次号转Map 后的处理，查询是否在数据库已存在
        buildArmedUnitSuccessList(businessDataVO, needsRequestMap, result.getList(), failList);

        // 成功数据 = 原始成功列表 - 业务校验失败列表
        List<NeedsArmedUnitRequestBatchInExportDTO> successList = new ArrayList<>();
        for (NeedsArmedUnitRequestBatchInExportDTO dto : list) {
            if (!failList.contains(dto)) {
                successList.add(dto);
            }
        }
        //设置成功数据
        importNeedsRequestResultVO.setSuccessSize(successList.size());
        //设置成功数量
        importNeedsRequestResultVO.setSuccessList(successList);
        //设置失败数据
        importNeedsRequestResultVO.setErrorList(failList);
        //设置失败数量
        importNeedsRequestResultVO.setFailSize(failList.size());
        return importNeedsRequestResultVO;
    }

    private void buildArmedUnitSuccessList(List<BusinessDataVO> businessDataVO, Map<String, NeedsRequest> needsRequestMap, List<NeedsArmedUnitRequestBatchInExportDTO> list, List<NeedsArmedUnitRequestBatchInExportDTO> failList) {
        if (CollectionUtils.isEmpty(businessDataVO)) {
            throw new ValidateCodeException("业务数据存在异常！");
        }

        List<OperationAudit> updateOperationAudit = new ArrayList<>();
        List<EvaluationReviewRecord> insertReviewRecords = new ArrayList<>();
        List<EvaluationReviewRecord> evaluationReviewRecords;
        List<Long> needsRequests;
        ShopUser user = SecurityUtils.getUser();
        List<String> evaluationBatchCodes = new ArrayList<>();
        // 先收集评审批次号（避免后续遍历中list被修改导致的问题）
        for (int i = 0; i < list.size(); i++) {
            evaluationBatchCodes.add(list.get(i).getEvaluationBatchCode());
        }

     /*   // 查询管理小组成员列表
        List<EvaluationBatchMember> members = evaluationBatchMemberService.list(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .in(EvaluationBatchMember::getEvaluationBatchCode, evaluationBatchCodes)
        );
        // 校验当前用户属于管理小组成员
        List<EvaluationBatchMember> memberList = members.stream()
                .filter(o -> Objects.equals(user.getId(), o.getUserId()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(memberList)) {
            throw new ValidateCodeException("您不属于当前评审批次的管理小组成员，无操作权限！");
        }
        EvaluationBatchMember member = memberList.get(0);
        if ("1".equals(member.getReviewStatus())) {
            throw new ValidateCodeException("您已完成评审，不可进行操作！");
        }

        // 转换为 Map<String, List<EvaluationBatchMember>>
        Map<String, List<EvaluationBatchMember>> memberMap;
        if (CollectionUtils.isEmpty(members)) {
            memberMap = Collections.emptyMap();
        } else {
            memberMap = members.stream()
                    .filter(memberentity -> StringUtils.isNotBlank(memberentity.getEvaluationBatchCode()))
                    .collect(Collectors.groupingBy(
                            EvaluationBatchMember::getEvaluationBatchCode,
                            Collectors.toList()
                    ));
        }*/

        // 获取评审信息
        needsRequests = businessDataVO.stream()
                .map(BusinessDataVO::getNeedsRequestId)
                .collect(Collectors.toList());
        evaluationReviewRecords = evaluationReviewRecordService.list(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                .in(EvaluationReviewRecord::getEvaluationBatchCode, evaluationBatchCodes)
                .in(EvaluationReviewRecord::getNeedRequestId, needsRequests)
                .eq(EvaluationReviewRecord::getUserName, SecurityUtils.getUser().getUsername())
                .eq(EvaluationReviewRecord::getMemberType, "0")
        );
        Map<Long, EvaluationReviewRecord> needsKeyMap = evaluationReviewRecords.stream()
                .collect(Collectors.toMap(
                        EvaluationReviewRecord::getNeedRequestId,
                        o -> o,
                        (existing, replacement) -> existing)
                );

/*        // 查询批次下排除当前用户，其他人是否都是不存疑的
        Map<Long, Set<String>> stateMap = evaluationReviewRecords.stream()
                .filter(o -> !member.getUserName().equals(o.getUserName()))
                .collect(Collectors.groupingBy(
                        EvaluationReviewRecord::getNeedRequestId,
                        Collectors.mapping(EvaluationReviewRecord::getAuditState, Collectors.toSet())
                ));*/
        // 3. 校验批次状态（仅取消存疑/通过需校验）
        String batchState = getBatchState(evaluationBatchCodes.isEmpty() ? "" : evaluationBatchCodes.get(0));

        // ========== 核心修改：用for(int i=0)遍历，直接删除失败项 ==========
        for (int i = 0; i < list.size(); i++) {
            NeedsArmedUnitRequestBatchInExportDTO dto = list.get(i); // 获取当前索引的DTO
            try {
                // 1. 基础校验：评审批次、提报单号、审核状态不能为空
                if (StrUtil.isBlank(dto.getEvaluationBatchCode())) {
                    throw new ValidateCodeException("评审批次号不能为空");
                }
                if (StrUtil.isBlank(dto.getPurchaseRecord())) {
                    throw new ValidateCodeException("提报单号不能为空");
                }
                if (StrUtil.isBlank(dto.getSubmitState())) {
                    throw new ValidateCodeException("审核状态（通过/存疑）不能为空");
                }

                // ========== 核心：存疑状态下备注必填校验 ==========
                if ("存疑".equals(dto.getEvaluationState())) {
                    if (StrUtil.isBlank(dto.getEvaluationRemark())) {
                        throw new ValidateCodeException("存疑状态下评审意见（备注）不能为空");
                    }
                }

                // 2. 关联业务数据：通过提报单号匹配BusinessDataVO
                BusinessDataVO targetBusinessData = businessDataVO.stream()
                        .filter(bd -> dto.getPurchaseRecord().equals(bd.getPurchaseRecord()))
                        .findFirst()
                        .orElseThrow(() -> new ValidateCodeException("未匹配到提报单号[" + dto.getPurchaseRecord() + "]的业务数据"));
                Long needRequestId = targetBusinessData.getNeedsRequestId();
                //设置状态
                String targetStateCode = EvaluationStateEnumImport.getDbCodeByChineseName(dto.getEvaluationState());
            /*if (EvaluationStateEnumImport.PASS.getDbCode().equals(targetStateCode) && !"0".equals(batchState)) {
                throw new ValidateCodeException("提报单号[" + dto.getPurchaseRecord() + "]评审批次状态不是进行中，不能操作");
            }*/

                // 4. 校验重复操作
/*                if (needsKeyMap.containsKey(needRequestId)) {
                    EvaluationReviewRecord existRecord = needsKeyMap.get(needRequestId);
                    // 已存疑不能重复存疑
                    if (EvaluationStateEnumImport.QUESTION.getDbCode().equals(targetStateCode)
                            && EvaluationStateEnumImport.QUESTION.getDbCode().equals(existRecord.getAuditState())) {
                        throw new ValidateCodeException("提报单号[" + dto.getPurchaseRecord() + "]已设置存疑，不能重复操作");
                    }
                    // 已通过不能重复通过
                    if (EvaluationStateEnumImport.PASS.getDbCode().equals(targetStateCode)
                            && EvaluationStateEnumImport.PASS.getDbCode().equals(existRecord.getAuditState())) {
                        throw new ValidateCodeException("提报单号[" + dto.getPurchaseRecord() + "]已设置通过，不能重复操作");
                    }
                }*/

                // 5. 构建OperationAudit（更新评审状态）
                OperationAudit operationAudit = new OperationAudit();
                operationAudit.setId(targetBusinessData.getId());
                operationAudit.setEvaluationState(targetStateCode);
           /*     // 判断最终状态：是否有其他人存疑
                if (stateMap.containsKey(needRequestId) && stateMap.get(needRequestId).contains(EvaluationStateEnumImport.QUESTION.getDbCode())) {
                    operationAudit.setEvaluationState(EvaluationStateEnum.QUESTION.getCode());
                } else {
                    operationAudit.setEvaluationState(EvaluationStateEnum.UNDERWAY.getCode());
                }*/
                updateOperationAudit.add(operationAudit);

                // 6. 构建EvaluationReviewRecord（新增/更新）
                EvaluationReviewRecord reviewRecord = new EvaluationReviewRecord();
                if (needsKeyMap.containsKey(needRequestId)) {
                    // 已有记录：更新状态
                    reviewRecord.setId(needsKeyMap.get(needRequestId).getId());
                    LambdaUpdateWrapper<EvaluationReviewRecord> updateWrapper = Wrappers.<EvaluationReviewRecord>lambdaUpdate()
                            .set(EvaluationReviewRecord::getAuditState, targetStateCode)
                            .set(EvaluationReviewRecord::getOperationTime, LocalDateTime.now())
                            .set(EvaluationReviewRecord::getEvaluationRemark, dto.getEvaluationRemark())
                            .eq(EvaluationReviewRecord::getId, reviewRecord.getId());
                    evaluationReviewRecordService.update(null, updateWrapper);
                } else {
                    // 无记录：新增
                    reviewRecord.setEvaluationBatchCode(dto.getEvaluationBatchCode());
                    reviewRecord.setNeedRequestId(needRequestId);
                    reviewRecord.setAuditState(targetStateCode);
                    reviewRecord.setOperationTime(LocalDateTime.now());
                    reviewRecord.setEvaluationRemark(dto.getEvaluationRemark());
                    reviewRecord.setUserId(user.getId());
                    reviewRecord.setUserName(user.getUsername());
                    reviewRecord.setUserFullName(user.getFullname());
                    reviewRecord.setMemberUserNumber(user.getUsernumber());
                    reviewRecord.setMemberType("0");
                    insertReviewRecords.add(reviewRecord);
                }

            } catch (Exception e) {
                // ========== 核心：失败时直接删除+添加到失败List ==========
                dto.setErrorMsg(e.getMessage()); // 标记失败原因（前端展示）
                failList.add(dto); // 新增到失败List
                list.remove(i); // 从原List删除当前失败项
                i--; // 关键：删除后索引回退，避免跳过下一个元素
            }
        }

        // 7. 批量保存/更新（仅处理成功的数据，原list已过滤失败项）
        if (CollectionUtil.isNotEmpty(updateOperationAudit)) {
            this.updateBatchById(updateOperationAudit);
        }
        if (CollectionUtil.isNotEmpty(insertReviewRecords)) {
            evaluationReviewRecordService.saveBatch(insertReviewRecords);
        }
    }

    private void buildSuccessList(List<BusinessDataVO> businessDataVO, Map<String, NeedsRequest> needsRequestMap,
                                  List<NeedsRequestBatchInExportDTO> list, List<NeedsRequestBatchInExportDTO> failList) {
        if (CollectionUtils.isEmpty(businessDataVO)) {
            throw new ValidateCodeException("业务数据存在异常！");
        }

        List<OperationAudit> updateOperationAudit = new ArrayList<>();
        List<EvaluationReviewRecord> insertReviewRecords = new ArrayList<>();
        List<EvaluationReviewRecord> evaluationReviewRecords;
        List<Long> needsRequests;
        ShopUser user = SecurityUtils.getUser();
        List<String> evaluationBatchCodes = new ArrayList<>();
        // 先收集评审批次号（避免后续遍历中list被修改导致的问题）
        for (int i = 0; i < list.size(); i++) {
            evaluationBatchCodes.add(list.get(i).getEvaluationBatchCode());
        }

        // 查询管理小组成员列表
        List<EvaluationBatchMember> members = evaluationBatchMemberService.list(Wrappers.<EvaluationBatchMember>lambdaQuery()
                .in(EvaluationBatchMember::getEvaluationBatchCode, evaluationBatchCodes)
        );
        // 校验当前用户属于管理小组成员
        List<EvaluationBatchMember> memberList = members.stream()
                .filter(o -> Objects.equals(user.getId(), o.getUserId()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(memberList)) {
            throw new ValidateCodeException("您不属于当前评审批次的管理小组成员，无操作权限！");
        }
        EvaluationBatchMember member = memberList.get(0);
        if ("1".equals(member.getReviewStatus())) {
            throw new ValidateCodeException("您已完成评审，不可进行操作！");
        }

        // 转换为 Map<String, List<EvaluationBatchMember>>
        Map<String, List<EvaluationBatchMember>> memberMap;
        if (CollectionUtils.isEmpty(members)) {
            memberMap = Collections.emptyMap();
        } else {
            memberMap = members.stream()
                    .filter(memberentity -> StringUtils.isNotBlank(memberentity.getEvaluationBatchCode()))
                    .collect(Collectors.groupingBy(
                            EvaluationBatchMember::getEvaluationBatchCode,
                            Collectors.toList()
                    ));
        }

        // 获取评审信息
        needsRequests = businessDataVO.stream()
                .map(BusinessDataVO::getNeedsRequestId)
                .collect(Collectors.toList());
        evaluationReviewRecords = evaluationReviewRecordService.list(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                .in(EvaluationReviewRecord::getEvaluationBatchCode, evaluationBatchCodes)
                .in(EvaluationReviewRecord::getNeedRequestId, needsRequests)
                .eq(EvaluationReviewRecord::getMemberId, member.getId())
                .eq(EvaluationReviewRecord::getUserName, SecurityUtils.getUser().getUsername())
                .eq(EvaluationReviewRecord::getMemberType, "1")
        );
        Map<Long, EvaluationReviewRecord> needsKeyMap = evaluationReviewRecords.stream()
                .filter(o -> member.getUserName().equals(o.getUserName()))
                .collect(Collectors.toMap(
                        EvaluationReviewRecord::getNeedRequestId,
                        o -> o,
                        (existing, replacement) -> existing)
                );

        // 查询批次下排除当前用户，其他人是否都是不存疑的
        Map<Long, Set<String>> stateMap = evaluationReviewRecords.stream()
                .filter(o -> !member.getUserName().equals(o.getUserName()))
                .collect(Collectors.groupingBy(
                        EvaluationReviewRecord::getNeedRequestId,
                        Collectors.mapping(EvaluationReviewRecord::getAuditState, Collectors.toSet())
                ));
        // 3. 校验批次状态（仅取消存疑/通过需校验）
        String batchState = getBatchState(evaluationBatchCodes.isEmpty() ? "" : evaluationBatchCodes.get(0));

        // ========== 核心修改：用for(int i=0)遍历，直接删除失败项 ==========
        for (int i = 0; i < list.size(); i++) {
            NeedsRequestBatchInExportDTO dto = list.get(i); // 获取当前索引的DTO
            try {
                // 1. 基础校验：评审批次、提报单号、审核状态不能为空
                if (StrUtil.isBlank(dto.getEvaluationBatchCode())) {
                    throw new ValidateCodeException("评审批次号不能为空");
                }
                if (StrUtil.isBlank(dto.getPurchaseRecord())) {
                    throw new ValidateCodeException("提报单号不能为空");
                }
                if (StrUtil.isBlank(dto.getSubmitState())) {
                    throw new ValidateCodeException("审核状态（通过/存疑）不能为空");
                }

                // ========== 核心：存疑状态下备注必填校验 ==========
                if ("存疑".equals(dto.getEvaluationState())) {
                    if (StrUtil.isBlank(dto.getEvaluationRemark())) {
                        throw new ValidateCodeException("存疑状态下评审意见（备注）不能为空");
                    }
                }

                // 2. 关联业务数据：通过提报单号匹配BusinessDataVO
                BusinessDataVO targetBusinessData = businessDataVO.stream()
                        .filter(bd -> dto.getPurchaseRecord().equals(bd.getPurchaseRecord()))
                        .findFirst()
                        .orElseThrow(() -> new ValidateCodeException("未匹配到提报单号[" + dto.getPurchaseRecord() + "]的业务数据"));
                Long needRequestId = targetBusinessData.getNeedsRequestId();

                String targetStateCode = EvaluationStateEnumImport.getDbCodeByChineseName(dto.getEvaluationState());
            /*if (EvaluationStateEnumImport.PASS.getDbCode().equals(targetStateCode) && !"0".equals(batchState)) {
                throw new ValidateCodeException("提报单号[" + dto.getPurchaseRecord() + "]评审批次状态不是进行中，不能操作");
            }*/

                // 4. 校验重复操作
/*                if (needsKeyMap.containsKey(needRequestId)) {
                    EvaluationReviewRecord existRecord = needsKeyMap.get(needRequestId);
                    // 已存疑不能重复存疑
                    if (EvaluationStateEnumImport.QUESTION.getDbCode().equals(targetStateCode)
                            && EvaluationStateEnumImport.QUESTION.getDbCode().equals(existRecord.getAuditState())) {
                        throw new ValidateCodeException("提报单号[" + dto.getPurchaseRecord() + "]已设置存疑，不能重复操作");
                    }
                    // 已通过不能重复通过
                    if (EvaluationStateEnumImport.PASS.getDbCode().equals(targetStateCode)
                            && EvaluationStateEnumImport.PASS.getDbCode().equals(existRecord.getAuditState())) {
                        throw new ValidateCodeException("提报单号[" + dto.getPurchaseRecord() + "]已设置通过，不能重复操作");
                    }
                }*/

                // 5. 构建OperationAudit（更新评审状态）
                OperationAudit operationAudit = new OperationAudit();
                operationAudit.setId(targetBusinessData.getId());
                // 判断最终状态：是否有其他人存疑
                if (stateMap.containsKey(needRequestId) && stateMap.get(needRequestId).contains(EvaluationStateEnumImport.QUESTION.getDbCode())) {
                    operationAudit.setEvaluationState(EvaluationStateEnum.QUESTION.getCode());
                } else {
                    operationAudit.setEvaluationState(EvaluationStateEnum.UNDERWAY.getCode());
                }
                updateOperationAudit.add(operationAudit);

                // 6. 构建EvaluationReviewRecord（新增/更新）
                EvaluationReviewRecord reviewRecord = new EvaluationReviewRecord();
                if (needsKeyMap.containsKey(needRequestId)) {
                    // 已有记录：更新状态
                    reviewRecord.setId(needsKeyMap.get(needRequestId).getId());
                    LambdaUpdateWrapper<EvaluationReviewRecord> updateWrapper = Wrappers.<EvaluationReviewRecord>lambdaUpdate()
                            .set(EvaluationReviewRecord::getAuditState, targetStateCode)
                            .set(EvaluationReviewRecord::getOperationTime, LocalDateTime.now())
                            .set(EvaluationReviewRecord::getEvaluationRemark, dto.getEvaluationRemark())
                            .eq(EvaluationReviewRecord::getId, reviewRecord.getId());
                    evaluationReviewRecordService.update(null, updateWrapper);
                } else {
                    // 无记录：新增
                    reviewRecord.setEvaluationBatchCode(dto.getEvaluationBatchCode());
                    reviewRecord.setNeedRequestId(needRequestId);
                    reviewRecord.setAuditState(targetStateCode);
                    reviewRecord.setOperationTime(LocalDateTime.now());
                    reviewRecord.setEvaluationRemark(dto.getEvaluationRemark());
                    reviewRecord.setUserId(user.getId());
                    reviewRecord.setUserName(user.getUsername());
                    reviewRecord.setUserFullName(user.getFullname());
                    reviewRecord.setMemberUserNumber(user.getUsernumber());
                    reviewRecord.setMemberId(member.getId());
                    reviewRecord.setMemberType("1");
                    insertReviewRecords.add(reviewRecord);
                }

            } catch (Exception e) {
                // ========== 核心：失败时直接删除+添加到失败List ==========
                dto.setErrorMsg(e.getMessage()); // 标记失败原因（前端展示）
                failList.add(dto); // 新增到失败List
                list.remove(i); // 从原List删除当前失败项
                i--; // 关键：删除后索引回退，避免跳过下一个元素
            }
        }

        // 7. 批量保存/更新（仅处理成功的数据，原list已过滤失败项）
        if (CollectionUtil.isNotEmpty(updateOperationAudit)) {
            this.updateBatchById(updateOperationAudit);
        }
        if (CollectionUtil.isNotEmpty(insertReviewRecords)) {
            evaluationReviewRecordService.saveBatch(insertReviewRecords);
        }
    }

    private String getBatchState(String evaluationBatchCode) {
        // 评审批次状态
        OperationBatch one = operationBatchService.getOne(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getType, "20")
                .eq(OperationBatch::getBatchCode, evaluationBatchCode)
                .select(OperationBatch::getState)
        );
        return one.getState();
    }

    /**
     * 根据提报单号获取需求提报记录Map
     *
     * @param purchaseRecords 提报单号列表
     * @return Map<提报单号, 需求提报记录>，重复时取最早创建的一条
     */
    public Map<String, NeedsRequest> getNeedsRequestMap(List<String> purchaseRecords) {
        // 1. 参数校验
        if (CollectionUtils.isEmpty(purchaseRecords)) {
            return Collections.emptyMap();
        }

        // 2. 查询（按创建时间排序，确保"第一条"的确定性）
        List<NeedsRequest> requests = needsRequestMapper.selectList(
                Wrappers.<NeedsRequest>lambdaQuery()
                        .in(NeedsRequest::getPurchaseRecord, purchaseRecords)
        );

        // 3. 转换为Map并处理重复
        return requests.stream()
                .filter(req -> StringUtils.isNotBlank(req.getPurchaseRecord()))
                .collect(Collectors.toMap(
                        NeedsRequest::getPurchaseRecord,
                        Function.identity(),
                        (first, second) -> {
                            // 记录业务异常，但不中断流程
                            logDuplicateWarning(first, second);
                            return first; // 保留先创建的记录
                        },
                        LinkedHashMap::new // 保持插入顺序
                ));
    }

    private void logDuplicateWarning(NeedsRequest first, NeedsRequest second) {
        log.warn("发现重复的提报单号: {}, 已保留ID为 {} 的记录, 忽略ID为 {} 的记录）",
                first.getPurchaseRecord(),
                first.getId(),
                second.getId());
    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public R<List<ProductInMdmInfoVO>> mandateAudit(MandateAuditDTO mandateAuditDTO) {
//        //委托商品前，校验商品是否被委托过
//        List<NeedsRequest> needsRequests = checkMandateAuditPre(mandateAuditDTO);
//
//        //校验选择的运营人员是否拥有被委托商品的分类，有的话就提示用户
//        List<String> userMdmCodes = getUserMdmCode(mandateAuditDTO.getTrusteeUserId());
//        Set<String> productMdmCodes = needsRequests.stream().map(NeedsRequest::getMdmCatCode).collect(Collectors.toSet());
//        //移除用户已有的分类
//        productMdmCodes.retainAll(userMdmCodes);
//        if (!productMdmCodes.isEmpty()) {
//            List<ProductInMdmInfoVO> purchaseRecords = needsRequests.stream()
//                    .filter(needsRequest -> productMdmCodes.contains(needsRequest.getMdmCatCode()))
//                    .map(needsRequest -> {
//                                ProductInMdmInfoVO productInMdmInfoVO = new ProductInMdmInfoVO();
//                                productInMdmInfoVO.setPurchaseRecord(needsRequest.getPurchaseRecord());
//                                return productInMdmInfoVO;
//                            }
//                    ).collect(Collectors.toList());
//            return R.ok(purchaseRecords);
//        }
//        //更新数据库
//        int num = operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
//                //最终被委托人username
//                .set(OperationAudit::getFinalTrusteeUserName, mandateAuditDTO.getTrusteeUserName())
//                //最终被委托人姓名
//                .set(OperationAudit::getFinalTrusteeFullName, mandateAuditDTO.getTrusteeFullName())
//                //委托时间
//                .set(OperationAudit::getTrusteeTime, LocalDateTime.now())
//                .in(OperationAudit::getNeedsRequestId, mandateAuditDTO.getNeedsRequestIds())
//                //当前委托人是自己，或者为空
//                .and(w ->
//                        w.isNull(OperationAudit::getFinalTrusteeUserName)
//                                .or()
//                                .eq(OperationAudit::getFinalTrusteeUserName, SecurityUtils.getUser().getUsername())
//                )
//        );
//        if (num != mandateAuditDTO.getNeedsRequestIds().size()) {
//            throw new ValidateCodeException(MSG_DATA_EXPIRE);
//        }
//        List<TrusteeRecord> trusteeRecords = new ArrayList<>();
//        for (NeedsRequest needsRequest : needsRequests) {
//            TrusteeRecord trusteeRecord = new TrusteeRecord();
//            trusteeRecord.setNeedsRequestId(needsRequest.getId());
//            trusteeRecord.setPurchaseRecord(needsRequest.getPurchaseRecord());
//            trusteeRecord.setMandateUserName(SecurityUtils.getUser().getUsername());
//            trusteeRecord.setMandateFullName(SecurityUtils.getUser().getFullname());
//            trusteeRecord.setTrusteeUserName(mandateAuditDTO.getTrusteeUserName());
//            trusteeRecord.setTrusteeFullName(mandateAuditDTO.getTrusteeFullName());
//            trusteeRecord.setTrusteeTime(LocalDateTime.now());
//            trusteeRecord.setRevision(0);
//            trusteeRecord.setDelFlag(0);
//            trusteeRecord.setWhetherFinal(WhetherEnum.YES.getCode());
//            trusteeRecords.add(trusteeRecord);
//        }
//        trusteeRecordMapper.update(null, Wrappers.<TrusteeRecord>lambdaUpdate()
//                .set(TrusteeRecord::getWhetherFinal, WhetherEnum.NO.getCode())
//                .eq(TrusteeRecord::getWhetherFinal, WhetherEnum.YES.getCode())
//                .in(TrusteeRecord::getNeedsRequestId, mandateAuditDTO.getNeedsRequestIds())
//        );
//        trusteeRecordMapper.insertBatchSomeColumn(trusteeRecords);
//        return R.ok();
//    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public R<List<ProductInMdmInfoVO>> toPageApprove(PageApproveDTO dto) {
//        needsRequestService.updateNeedsRequestById(dto);
//
//        OperationApproveDTO operationApproveDTO = new OperationApproveDTO();
//        operationApproveDTO.setNeedsRequestIds(Collections.singletonList(dto.getId()));
//        operationApproveDTO.setAuditRemark(dto.getAuditRemark());
//        return this.approveRequest(operationApproveDTO);
//    }
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public R<List<ProductInMdmInfoVO>> toPageReturnApprove(PageApproveDTO dto) {
//        needsRequestService.updateNeedsRequestById(dto);
//
//        OperationApproveDTO operationApproveDTO = new OperationApproveDTO();
//        operationApproveDTO.setNeedsRequestIds(Collections.singletonList(dto.getId()));
//        operationApproveDTO.setAuditRemark(dto.getAuditRemark());
//        return this.toReturnApprove(operationApproveDTO);
//    }

//    public List<NeedsRequest> checkMandateAuditPre(MandateAuditDTO mandateAuditDTO) {
//        List<String> roleCodes = remoteUserService.getRoleCodeListByUserId(mandateAuditDTO.getTrusteeUserId().toString(), SecurityConstants.FROM_IN).getData();
//        //运营人员校验
//        if (!roleCodes.contains(StandardCommodityConstant.ROLE_OPERATION_CLERK)) {
//            throw new ValidateCodeException("请选择运营人员");
//        }
//        //非自己校验
//        if (SecurityUtils.getUser().getUsername().equals(mandateAuditDTO.getTrusteeUserName())) {
//            throw new ValidateCodeException("请选择非自己的运营人员");
//        }
//        //校验商品当前的状态
//        List<NeedsRequest> needsRequests = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
//                .in(NeedsRequest::getId, mandateAuditDTO.getNeedsRequestIds())
//                .eq(NeedsRequest::getSubmitState, NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode())
//        );
//        if (needsRequests.size() != mandateAuditDTO.getNeedsRequestIds().size()) {
//            throw new ValidateCodeException(MSG_DATA_EXPIRE);
//        }
//        return needsRequests;
//    }


    private void exportMdgBatch(HttpServletResponse resp, Map<String, CategoryVO> categoryMap, Map<String, List<NeedsRequest>> needsRequestMap, String fileName) {
        // 禁用 try-with-resources，手动管理流
        ZipOutputStream zipOut = null;
        try {
            // 设置响应头
            String encodedFilename = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replace("+", "%20");
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFilename + "\"; filename*=UTF-8''" + encodedFilename);
            resp.setContentType("application/zip");

            // 手动创建 ZIP 流（不要自动关闭）
            zipOut = new ZipOutputStream(resp.getOutputStream());
            zipOut.setMethod(ZipOutputStream.DEFLATED);

            for (Map.Entry<String, CategoryVO> entry : categoryMap.entrySet()) {
                CategoryVO categoryVO = entry.getValue();
                if (ObjectUtil.isEmpty(categoryVO)) {
                    continue;
                }

                List<NeedsRequest> needsRequestList = needsRequestMap.get(categoryVO.getCatCode());
                if (ObjectUtil.isEmpty(needsRequestList)) {
                    continue;
                }

                // 构建 Excel 数据
                List<String> heads = buildHeads(categoryVO);
                List<List<String>> data = new ArrayList<>();
                data.add(heads);
                data.addAll(buildData(needsRequestList, heads));

                String excelFileName = categoryVO.getCatCode() + categoryVO.getCatName() + EXCEL_SUFFIX;
                ZipEntry zipEntry = new ZipEntry(excelFileName);
                // 开始新条目
                zipOut.putNextEntry(zipEntry);

                // 使用 try-with-resources 包裹 ExcelWriter（不影响外层 ZIP 流）
                try (ExcelWriter excelWrite = EasyExcelFactory.write(zipOut).autoCloseStream(false).build()) {
                    WriteSheet writeSheet = EasyExcelFactory.writerSheet("商品列表").build();
                    excelWrite.write(data, writeSheet);
                    excelWrite.finish();
                } catch (Exception e) {
                    log.error("Excel 写入异常: {}", excelFileName, e);
                    zipOut.closeEntry();
                    throw new RuntimeException("导出失败: " + excelFileName, e);
                }
                zipOut.closeEntry();
            }
        } catch (IOException e) {
            log.error("ZIP 导出异常", e);
            throw new RuntimeException("导出失败", e);
        } finally {
            if (zipOut != null) {
                try {
                    zipOut.close(); // 最终关闭 ZIP 流
                } catch (IOException e) {
                    log.error("关闭 ZIP 流异常", e);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<List<ProductInMdmInfoVO>> toMergeApprove(MergeAuditDTO dto) {
        //当前审核状态
        String[] auditStatus = new String[]{NeedRequestAuditEnum.ONLINE_RETAILERS_PRE_PASS.getCode()};
        //通过后状态
        NeedRequestAuditEnum defaultPassStatus = NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS;

        List<Long> allRequestIds = new ArrayList<>(dto.getNeedsRequestIds());
        allRequestIds.add(dto.getMainNeedsRequestId());
        //修改主数据信息
        needsRequestService.updateNeedsRequestById(dto.getNeedsUpdateDTO());
        //校验商品当前状态是否可以审批
        List<NeedsRequest> requestsUnAudit = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
                .in(NeedsRequest::getId, allRequestIds)
                .in(NeedsRequest::getSubmitState, Arrays.asList(auditStatus))
        );
        if (requestsUnAudit.isEmpty() || allRequestIds.size() != requestsUnAudit.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }
        //合并
        Map<Long, NeedsRequest> map = requestsUnAudit.stream().collect(Collectors.toMap(NeedsRequest::getId, Function.identity()));
        NeedsRequest mainNeedsRequest = map.get(dto.getMainNeedsRequestId());
        //校验商品在商品库、限制库存在
        R<List<ProductInMdmInfoVO>> result = cnpcProductService.checkNeedsRequestHaveAudit(mainNeedsRequest);
        if (CommonConstants.SUCCESS != result.getCode()) {
            return result;
        }
        //校验物资分类
        checkProdInfoGoodsType(Collections.singletonList(mainNeedsRequest));
        //校验必填项
        needsRequestService.checkDataIntegrity(mainNeedsRequest);
        //校验基准价
        needsRequestService.checkDataMoney(Collections.singletonList(mainNeedsRequest));
        //查询以前局级单位合并的所有数据
        allRequestIds.addAll(getMergeRequestIds(allRequestIds, MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE));
        //当前登陆人
        ShopUser shopUser = SecurityUtils.getUser();
        //通过
        int num = needsRequestMapper.update(null, Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getSubmitState, defaultPassStatus.getCode())
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .set(NeedsRequest::getUpdatedBy, shopUser.getUsername())
                .in(NeedsRequest::getId, allRequestIds)
                //审核状态【电商管理员已提交】
                .in(NeedsRequest::getSubmitState, Arrays.asList(auditStatus))
        );
        if (num < allRequestIds.size()) {
            throw new ValidateCodeException(MSG_DATA_EXPIRE);
        }

        //插入合并记录表
        List<NeedsRequestMerge> mergeInsert = new ArrayList<>();
        for (int i = 0; i < dto.getNeedsRequestIds().size(); i++) {
            NeedsRequestMerge needsRequestMerge = new NeedsRequestMerge();
            //设置被合并id
            needsRequestMerge.setMergedNeedRequestId(dto.getNeedsRequestIds().get(i));
            //设置提报主数据id
            needsRequestMerge.setMainNeedRequestId(dto.getMainNeedsRequestId());
            //合并级别
            needsRequestMerge.setMergeLevel(MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode());
            needsRequestMerge.setRevision(0);
            needsRequestMerge.setDelFlag(0);
            mergeInsert.add(needsRequestMerge);
        }
        needsRequestMergeMapper.insertBatchSomeColumn(mergeInsert);
        // 更新合并主数据中，运营机构第一次合并的单位名称(只存储局级单位名称)字段
        Set<String> deptNames = new HashSet<>();
        for (NeedsRequest needsRequest : requestsUnAudit) {
            // 将被合并的单位名称取出
            String createUserDeptName = needsRequest.getCreateUserDeptName();
            if (StringUtils.isNotBlank(createUserDeptName)) {
                String[] strings = createUserDeptName.split("-");
                if (strings.length > 0) {
                    // 获取切分后的第一部分
                    deptNames.add(strings[0]);
                }
            }
        }
        String deptName = String.join(",", deptNames);
        needsRequestService.update(Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getOperationFirstMergedUnitName, deptName)
                .set(NeedsRequest::getUpdatedTime, LocalDateTime.now())
                .eq(NeedsRequest::getId, dto.getMainNeedsRequestId())
        );
        //更新附属表信息
        operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                .set(OperationAudit::getAuditRemark, dto.getNeedsUpdateDTO().getAuditRemark())
                .set(OperationAudit::getAuditTime, LocalDateTime.now())
                .set(OperationAudit::getUndertakerId, shopUser.getId())
                .set(OperationAudit::getUndertakerName, shopUser.getUsername())
                .set(OperationAudit::getUndertakerFullName, shopUser.getFullname())
                .set(OperationAudit::getUndertakerTime, LocalDateTime.now())
                .in(OperationAudit::getNeedsRequestId, allRequestIds)
        );
        //插入待申请特性值记录
        needsRequestPendingMdgRecordService.addBatchByRequest(Collections.singletonList(mainNeedsRequest));
        //设置审核记录
        processAuditRecordService.insertAuditRecordList(allRequestIds, NeedsRequestEditUserType.ROLE_OPERATION_CLERK.getDesc(),
                ProcessAuditRecordTableEnum.TABLE_NEEDS_REQUEST.getCode(), dto.getNeedsUpdateDTO().getAuditRemark(),
                defaultPassStatus.getCode(), defaultPassStatus.getDesc());
        return R.ok();
    }

    @Override
    public List<BusinessDataVO> queryBusinessDataOnNeedsIds(List<Long> needsRequestIds) {
        if (CollectionUtils.isEmpty(needsRequestIds)) {
            return Collections.emptyList();
        }
        return getBaseMapper().queryBusinessDataOnNeedsIds(needsRequestIds);
    }

    @Override
    public List<BusinessDataVO> queryBusinessDataOnPurchaseRecords(List<String> purchaseRecords) {
        if (CollectionUtils.isEmpty(purchaseRecords)) {
            return Collections.emptyList();
        }
        return getBaseMapper().queryBusinessDataOnPurchaseRecords(purchaseRecords);
    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public R<List<ProductInMdmInfoVO>> toReturnApprove(OperationApproveDTO dto) {
//        //当前登陆人
//        ShopUser shopUser = SecurityUtils.getUser();
//        //查询所有的数据
//        List<NeedsRequest> requestsUnAudit = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
//                .in(NeedsRequest::getId, dto.getNeedsRequestIds())
//                .in(NeedsRequest::getSubmitState, NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode(), NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode())
//        );
//        if (requestsUnAudit.isEmpty() || dto.getNeedsRequestIds().size() != requestsUnAudit.size()) {
//            throw new ValidateCodeException(MSG_DATA_EXPIRE);
//        }
//        //校验商品在商品库、限制库存在
//        R<List<ProductInMdmInfoVO>> result = cnpcProductService.checkNeedsRequestHaveAudit(requestsUnAudit);
//        if (CommonConstants.SUCCESS != result.getCode()) {
//            return result;
//        }
//        checkProdInfoGoodsType(requestsUnAudit);
//        needsRequestService.checkDataIntegrity(requestsUnAudit);
//        needsRequestService.checkDataMoney(requestsUnAudit);
//        //组长单位初审已驳回
//        List<NeedsRequest> firstReturnList = requestsUnAudit.stream().filter(
//                n -> NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode().equals(n.getSubmitState())).collect(Collectors.toList());
//        List<ProcessAuditRecord> recordList = new ArrayList<>();
//        List<Long> updateFirstReturnList = new ArrayList<>();
//        if (!firstReturnList.isEmpty()) {
//            NeedRequestAuditEnum updateState = NeedRequestAuditEnum.ONLINE_RETAILERS_STATE_PASS;
//            //查询所有的合并数据
//            List<Long> ids = firstReturnList.stream().map(NeedsRequest::getId).collect(Collectors.toList());
//            List<NeedsRequestMerge> mergeRequests = getMergeRequest(ids, MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY);
//            //创建更新数据实体
//            updateCreate(firstReturnList, mergeRequests, dto.getAuditRemark(), updateState, recordList);
//            //更新数据
//            updateFirstReturnList.addAll(ids);
//            updateFirstReturnList.addAll(mergeRequests.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList()));
//            int num = needsRequestMapper.updateRequestState(updateState.getCode(), shopUser.getUsername(),
//                    updateFirstReturnList, NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_RETURN.getCode());
//            if (num < updateFirstReturnList.size()) {
//                throw new ValidateCodeException(MSG_DATA_EXPIRE);
//            }
//        }
//
//        List<Long> updateReviewReturnList = new ArrayList<>();
//        //组长单位会审驳回
//        List<NeedsRequest> reviewReturnList = requestsUnAudit.stream().filter(
//                n -> NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode().equals(n.getSubmitState())).collect(Collectors.toList());
//        if (!reviewReturnList.isEmpty()) {
//            List<Long> ids = reviewReturnList.stream().map(NeedsRequest::getId).collect(Collectors.toList());
//            List<OperationAudit> auditList = operationAuditMapper.selectList(Wrappers.<OperationAudit>lambdaUpdate().in(OperationAudit::getNeedsRequestId, ids));
//            Set<String> batchSet = auditList.stream().map(OperationAudit::getEvaluationBatchCode).collect(Collectors.toSet());
//            //查询已提交的评审批次(不是【进行中、已驳回】)
//            List<OperationBatch> commitedBatchList = operationBatchMapper.selectList(Wrappers.<OperationBatch>lambdaQuery()
//                    .in(OperationBatch::getBatchCode, batchSet)
//                    .in(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_SUBMITTED.getCode(), OperateBatchStateEnum.BATCH_STATE_COMPLETED.getCode())
//                    .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
//            );
//            //校验有没有 已提交的批次
//            if (!commitedBatchList.isEmpty()) {
//                throw new ValidateCodeException("以下评审批次已提交：" + commitedBatchList.stream().map(OperationBatch::getBatchCode).collect(Collectors.joining(",")));
//            }
//            List<NeedsRequestMerge> mergeRequests = getMergeRequest(ids, MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY);
//            NeedRequestAuditEnum updateState = NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS;
//            //创建更新数据实体
//            updateCreate(reviewReturnList, mergeRequests, dto.getAuditRemark(), updateState, recordList);
//            //更新数据
//            updateReviewReturnList.addAll(ids);
//            updateReviewReturnList.addAll(mergeRequests.stream().map(NeedsRequestMerge::getMergedNeedRequestId).collect(Collectors.toList()));
//            int num = needsRequestMapper.updateRequestState(updateState.getCode(), shopUser.getUsername(),
//                    updateReviewReturnList, NeedRequestAuditEnum.GROUP_LEADER_STATE_JOINT_REVIEW_RETURN.getCode());
//            if (num < updateReviewReturnList.size()) {
//                throw new ValidateCodeException(MSG_DATA_EXPIRE);
//            }
//            //如果当前商品在评审批次中，则将评审状态改为【驳回后再次提交待处理】
//            operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
//                    .set(OperationAudit::getEvaluationState, EvaluationStateEnum.PENDING.getCode())
//                    .in(OperationAudit::getNeedsRequestId, ids)
//            );
//        }
//        //更新附属表信息
//        operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
//                .set(OperationAudit::getAuditRemark, dto.getAuditRemark())
//                .set(OperationAudit::getAuditTime, LocalDateTime.now())
//                .set(OperationAudit::getUndertakerId, shopUser.getId())
//                .set(OperationAudit::getUndertakerName, shopUser.getUsername())
//                .set(OperationAudit::getUndertakerFullName, shopUser.getFullname())
//                .set(OperationAudit::getUndertakerTime, LocalDateTime.now())
//                .in(OperationAudit::getNeedsRequestId, dto.getNeedsRequestIds())
//        );
//        //插入待申请特性值记录
//        needsRequestPendingMdgRecordService.addBatchByRequest(requestsUnAudit);
//        //设置审核记录
//        processAuditRecordService.saveBatch(recordList);
//        return R.ok();
//    }

    @Override
    public List<String> getCurrentRoleCodes() {
        return userRoleService.getRoleCodes();
    }



    /**
     * 分页查询公告商品
     *
     * @param page  页面参数
     * @param query 自定义参数
     * @return
     */
    @Override
    public IPage<OperationBatchDetailVO> getAnnouncementProduct(Page<NeedsRequest> page, OperationBatchDetailQuery query) {
        IPage<OperationBatchDetailVO> result = needsRequestMapper.selectAnnouncementProduct(page, query);
        //查询商品信息
        List<Long> reqIds = result.getRecords().stream().map(OperationBatchDetailVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>();
        List<OperationBatchDetailVO> depNames;
        //存疑记录map
        Map<Long, List<EvaluationReviewRecord>> recordMap = new HashMap<>();
        if (CollectionUtils.isEmpty(reqIds)) {
            return new Page<>();
        }
        List<NeedsRequestThirdProduct> products = needsRequestThirdProductMapper.selectList(Wrappers.<NeedsRequestThirdProduct>lambdaQuery()
                .in(NeedsRequestThirdProduct::getNeedsRequestId, reqIds));
        if (!products.isEmpty()) {
            map = products.stream().collect(Collectors.toMap(NeedsRequestThirdProduct::getNeedsRequestId, Function.identity()));
        }
        depNames = needsRequestMergeMapper.selectMergaeRequestDeptName(reqIds);
        //查询存疑原因
        List<EvaluationReviewRecord> reviewRecords = evaluationReviewRecordMapper.selectList(Wrappers.<EvaluationReviewRecord>lambdaQuery()
                .in(EvaluationReviewRecord::getNeedRequestId, reqIds)
                .eq(EvaluationReviewRecord::getAuditState, ReviewRecordStateEnum.STATE_DOUBT.getCode())
        );
        if (CollUtil.isNotEmpty(reviewRecords)) {
            //查询员工编号
            String s = reviewRecords.stream().map(EvaluationReviewRecord::getUserName).collect(Collectors.joining(StrUtil.COMMA));
            Map<String, SysUser> userMap = remoteUserService.getUserByUsernames(s, "1", SecurityConstants.FROM_IN).getData();
            if (CollUtil.isNotEmpty(userMap)) {
                reviewRecords.forEach(r -> {
                    SysUser user = userMap.get(r.getUserName());
                    if (ObjectUtil.isNotNull(user)) {
                        r.setMemberUserNumber(user.getUsernumber());
                    }
                });
            }
            recordMap = reviewRecords.stream().collect(Collectors.groupingBy(EvaluationReviewRecord::getNeedRequestId));
        }
        Map<Long, NeedsRequestThirdProduct> productMap = map;
        //处理
        List<OperationBatchDetailVO> finalDepNames = depNames;
        Map<Long, List<EvaluationReviewRecord>> finalRecordMap = recordMap;
        return result.convert(e -> {
            if (productMap.get(e.getId()) != null) {//设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            Optional<OperationBatchDetailVO> deptName = finalDepNames.stream().filter(d -> d.getId().equals(e.getId())).findFirst();
            e.setQueryMerge(WhetherEnum.NO.getCode());
            if (CharSequenceUtil.isEmpty(e.getEvaluationUserFullName())) {
                e.setEvaluationUserFullName(e.getUndertakerFullName());
            }
            if (ObjectUtil.isNull(e.getEvaluationTime())) {
                e.setEvaluationTime(e.getUndertakerTime());
            }
            deptName.ifPresent(d -> {
                String sb = e.getCreateUserDeptName() +
                        "," +
                        d.getCreateUserDeptName();
                e.setCreateUserDeptName(sb);
                e.setQueryMerge(WhetherEnum.YES.getCode()
                );
            });
            //设置存疑原因
            e.setDoubtfulReviewRecordList(finalRecordMap.get(e.getId()));
            return e;
        });
    }

    /**
     * 商品信息导出
     *
     * @param query 查询条件
     * @param req
     * @param resp
     */
    @Override
    public void announcementProductExport(OperationBatchDetailQuery query, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Page<NeedsRequest> page = new Page<>(1L, 2000L);
        IPage<CnpcMdmProductExcelVO> result = needsRequestMapper.selectExportInfo(page, query);
        List<CnpcMdmProductExcelVO> supplierList = new ArrayList<>();
        if (result.getPages() > 0) {
            for (int i = 0; i < result.getPages(); i++) {
                page = new Page<>((i + 1L), 2000L);
                result = needsRequestMapper.selectExportInfo(page, query);
                supplierList.addAll(result.getRecords());
            }
        }
        FileUtils.writeExcel(req, resp, supplierList, "公示结果信息.xlsx", "sheet", CnpcMdmProductExcelVO.class);
    }

//    public List<NeedsRequestListVO> exportData(OperationProductQuery query, String auditState) {
//        List<NeedsRequestListVO> requestListVOS;
//        List<Long> requestIds = query.getRequestIds();
//        //查询要赋予批次号的商品
//        Page<NeedsRequestListVO> page = new Page<>(-1, -1);
//        if (null == requestIds || requestIds.isEmpty()) {
//            query.setAuditState(auditState);
//            Integer[] mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(), MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode()};
//            query.setMergeLevels(Arrays.asList(mergerLevels));
//            //过滤合并数据
//            query.setQueryMerge(WhetherEnum.YES.getCode());
//            query.setMergeLevel(MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode());
//            Page<NeedsRequestListVO> requestPage = operationAuditMapper.getNeedsRequestPage(page, query);
//            if (requestPage.getRecords().isEmpty()) {
//                throw new ValidateCodeException("没有商品可导出！");
//            } else {
//                requestListVOS = requestPage.getRecords();
//            }
//        } else {
//            query = new OperationProductQuery();
//            query.setRequestIds(requestIds);
//            query.setAuditState(auditState);
//            query.setMergeLevel(MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode());
//            Page<NeedsRequestListVO> requestPage = operationAuditMapper.getNeedsRequestPage(page, query);
//            if (requestPage.getRecords().isEmpty()) {
//                throw new ValidateCodeException("没有商品可导出！");
//            } else {
//                requestListVOS = requestPage.getRecords();
//            }
//        }
//        return requestListVOS;
//    }


//    public void exportExcel(List<NeedsRequestListVO> requestListVOS, String approvalBatchCode, HttpServletRequest req, HttpServletResponse resp) {
//        try {
//            List<NeedsRequestExportVO> exportVOS = new ArrayList<>();
//            //初始化文件下载
//            for (NeedsRequestListVO needsRequestVO : requestListVOS) {
//                NeedsRequestExportVO exportVO = new NeedsRequestExportVO();
//                BeanUtil.copyProperties(needsRequestVO, exportVO);
//                exportVO.setApprovalBatchCode(approvalBatchCode);
//                //审核状态
//                exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
//                exportVOS.add(exportVO);
//            }
//            OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);
//            //导出到excel
//            Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams(APPLICATION_FORM, "数据"),
//                    NeedsRequestExportVO.class, exportVOS);
//            //写入信息
//            workbook.write(outputStream);
//        } catch (Exception e) {
//            log.error("导出报错！", e);
//        }
//    }


    /**
     * 组装拒绝商品信息
     *
     * @param n 需求
     * @return rp 拒绝商品
     */
    private RejectedProduct buildSingleRejectProduct(NeedsRequest n, OperationApproveDTO operationApproveDTO) {
        RejectedProduct rejectedProduct = new RejectedProduct();
        BeanUtil.copyProperties(n, rejectedProduct, "id");
        //创建时间
        rejectedProduct.setCreatedTime(LocalDateTime.now());
        rejectedProduct.setUpdatedTime(LocalDateTime.now());
        rejectedProduct.setBusinessKey(n.getId());
        //【电商运营人员】审核人信息
        rejectedProduct.setUndertakerFullName(SecurityUtils.getUser().getFullname());
        rejectedProduct.setUndertakerTime(LocalDateTime.now());
        rejectedProduct.setOperationAuditRemark(operationApproveDTO.getAuditRemark());
        //拒绝信息
        rejectedProduct.setRefusalCause(operationApproveDTO.getAuditRemark());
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

    private List<String> buildHeads(CategoryVO category) {
        List<Attributive> attributiveList = category.getAttributiveList();
        attributiveList.sort(Comparator.comparing(Attributive::getAttrLevel));
        List<String> heads = new ArrayList<>();
        heads.add("序号");
        heads.add("商品流水号");
        heads.add("商品短描述");
        heads.add("商品链接");
        heads.add("分类编码(MDG)");
        heads.add("分类名称(MDG)");
        for (Attributive attributive : attributiveList) {
            heads.add(attributive.getAttrCode() + "-" + attributive.getAttrName());
        }
        return heads;
    }

    private List<List<String>> buildData(List<NeedsRequest> needsRequestList, List<String> heads) {
        List<List<String>> data = new ArrayList<>();
        int num = 1;
        for (NeedsRequest needsRequest : needsRequestList) {
            List<String> row = new ArrayList<>(Collections.nCopies(heads.size(), ""));
            //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
            String materialDescription = ProdInfoUtils.getProdInfoDescription(needsRequest);
            //序号
            row.set(0, String.valueOf(num));
            num++;
            //商品流水号
            row.set(1, needsRequest.getPurchaseRecord());
            //商品短描述
            row.set(2, materialDescription);
            //商品链接
            row.set(3, needsRequest.getReferenceGoodsLink());
            //分类编码
            row.set(4, needsRequest.getMdgCatCode());
            //分类名称
            row.set(5, needsRequest.getMdgCatName());

            JSONArray attributeJson = JSON.parseArray(needsRequest.getMdgCategoryAttributiveJson());
            for (JSONObject attribute : attributeJson.toJavaList(JSONObject.class)) {
                int attrLevel = attribute.getInteger("attrLevel");
                int rowCount = 5 + attrLevel;
                String value = attribute.getString("attrValue");
                String name = attribute.getString("attrValueDescriptionZh");
                if (value == null || value.isEmpty()) {
                    row.set(rowCount, value);
                } else {
                    if (value.contains(StandardCommodityConstant.MDG_OTHER_STATUS_INDICATORS)) {
                        row.set(rowCount, name + '(' + value + ')');
                    } else {
                        row.set(rowCount, name);
                    }
                }
            }
            data.add(row);
        }
        return data;
    }
}
