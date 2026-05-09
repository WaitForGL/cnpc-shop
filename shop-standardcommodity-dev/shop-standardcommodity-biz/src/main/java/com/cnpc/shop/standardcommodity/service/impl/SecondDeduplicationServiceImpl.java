package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.admin.api.vo.UserVO;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.mapping.RemoteUserMdmMapService;
import com.cnpc.shop.mdgcode.constant.CategoryConstant;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCatVO;
import com.cnpc.shop.standardcommodity.common.FileUtils;
import com.cnpc.shop.standardcommodity.constant.OperationBatchConstant;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.SecondDeduplicationEndDTO;
import com.cnpc.shop.standardcommodity.dto.SecondDeduplicationMergeDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.MergeLevelEnum;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.enums.OperateBatchStateEnum;
import com.cnpc.shop.standardcommodity.enums.WhetherEnum;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.query.OperationProductQuery;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.util.ProdInfoUtils;
import com.cnpc.shop.standardcommodity.util.SendMqUtil;
import com.cnpc.shop.standardcommodity.vo.NeedsRequestAllInfo;
import com.cnpc.shop.standardcommodity.vo.OperationProductGroupVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestAuditExportVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author gongzhenhuan
 * @date 2025-02-21
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SecondDeduplicationServiceImpl implements SecondDeduplicationService {


    private final RemoteUserMdmMapService remoteUserMdmMapService;
    private final NeedsRequestSummaryConfigMapper needsRequestSummaryConfigMapper;
    private final OperationAuditMapper operationAuditMapper;
    private final NeedsRequestThirdProductMapper needsRequestThirdProductMapper;
    private final NeedsRequestMergeMapper needsRequestMergeMapper;
    private final OperationBatchMapper operationBatchMapper;
    private final RemoteUserService remoteUserService;
    private static final String EXCEL_SUFFIX = ".xlsx";
    private static final String APPLICATION_FORM = "采购申请表";
    private final NeedsRequestService needsRequestService;
    private final AuditReferencePriceMapper auditReferencePriceMapper;



    @Override
    public Page<OperationProductGroupVO> getOperationProductGroupPage(Page<OperationProductGroupVO> page, OperationProductQuery query) {
        if (ObjectUtil.isNull(query.getEvaluationBatchCode())) {
            throw new ValidateCodeException("请选择要查询的评审批次");
        }
        //设置全局配置项目
        setSummaryConfig(query);
        //设置审核查询条件
        query.setAuditState(NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode());
        query.setQueryMerge(WhetherEnum.YES.getCode());
        Integer[] mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()
        };
        query.setMergeLevels(Arrays.asList(mergerLevels));
        return operationAuditMapper.getOperationProductGroupPage(page, query);
    }

    /**
     * 电商运营专员二次排重分页查询
     *
     * @param page  分页参数
     * @param query 查询条件
     * @return 按排重规则分组分页
     */
    @Override
    public Page<OperationProductGroupVO> getOperationProductGroup(Page<OperationProductGroupVO> page, OperationProductQuery query) {
        if (ObjectUtil.isNull(query.getEvaluationBatchCode())) {
            throw new ValidateCodeException("请选择要查询的评审批次");
        }
        //设置全局配置项目
        setSummaryConfig(query);
        //设置审核查询条件
        query.setQueryMerge(WhetherEnum.YES.getCode());
        Integer[] mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()
        };
        query.setMergeLevels(Arrays.asList(mergerLevels));
        String[] eqStatuses = new String[]{NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode(),NeedRequestAuditEnum.HEADQUARTERS_STATE_JOINT_REVIEW_PASS.getCode(),NeedRequestAuditEnum.HEADQUARTERS_STATE_CONFIRM.getCode(),
                NeedRequestAuditEnum.GROUP_LEADER_STATE_COMMITED.getCode(), NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED.getCode(),NeedRequestAuditEnum.HEADQUARTERS_STATE_PUBLICLY_APPROVED.getCode()
        };
        query.setEqStatuses(Arrays.asList(eqStatuses));
        return operationAuditMapper.getOperationProductGroup(page, query);
    }

    @Override
    public IPage<NeedsRequestListVO> getNeedsRequestPage(Page<NeedsRequestListVO> page, OperationProductQuery query) {

        Page<NeedsRequestListVO> requestPage = getNeedsRequest(page, query);
        //查询商品信息
        List<Long> reqIds = requestPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());
        Map<Long, NeedsRequestThirdProduct> map = new HashMap<>(16);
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
            if (productMap.get(e.getId()) != null) {//设置商品属性
                NeedsRequestThirdProductListVO productListVO = new NeedsRequestThirdProductListVO();
                BeanUtil.copyProperties(productMap.get(e.getId()), productListVO);
                e.setNeedsRequestThirdProductListVO(productListVO);
            }
            return e;
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> toMergeApprove(SecondDeduplicationMergeDTO dto) {
        Page<NeedsRequestListVO> queryPage = new Page<>(-1, -1);
        List<NeedsRequestListVO> requestList = getNeedsRequest(queryPage, dto.getOperationProductQuery()).getRecords();
        List<Long> allRequestIds = requestList.stream().map(NeedsRequestListVO::getId).collect(Collectors.toList());

        if (ObjectUtil.isEmpty(dto.getMainNeedsRequestId()) || !allRequestIds.contains(dto.getMainNeedsRequestId())) {
            throw new ValidateCodeException("主数据未选择或不存在，请刷新后重试");
        }
        if (ObjectUtil.isEmpty(requestList)) {
            throw new ValidateCodeException("该分类下没有数据");
        }
        //如果列表中只有一项，说明已经是不重复的数据
        if (allRequestIds.size() == 1) {
            throw new ValidateCodeException("数据有错，请刷新重试");
        }

        //获取被合并数据的id列表
        List<Long> requestIdList = allRequestIds.stream().filter(id -> !dto.getMainNeedsRequestId().equals(id)).collect(Collectors.toList());
        //将被合并的数据的批次code置为空
        int num = operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                .set(OperationAudit::getEvaluationBatchCode, null)
                .in(OperationAudit::getNeedsRequestId, requestIdList)
                .isNotNull(OperationAudit::getEvaluationBatchCode)
        );
        if (num != requestIdList.size()) {
            throw new ValidateCodeException("商品提报信息已过期，请刷新后重试！");
        }
        //插入合并记录表
        List<NeedsRequestMerge> mergeInsert = new ArrayList<>();
        for (int i = 0; i < requestIdList.size(); i++) {
            NeedsRequestMerge needsRequestMerge = new NeedsRequestMerge();
            //设置被合并id
            needsRequestMerge.setMergedNeedRequestId(requestIdList.get(i));
            //设置提报主数据id
            needsRequestMerge.setMainNeedRequestId(dto.getMainNeedsRequestId());
            //合并级别
            needsRequestMerge.setMergeLevel(MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode());
            needsRequestMerge.setRevision(0);
            needsRequestMerge.setDelFlag(0);
            mergeInsert.add(needsRequestMerge);
        }
        needsRequestMergeMapper.insertBatchSomeColumn(mergeInsert);
        // 更新合并主数据中，运营机构第二次合并的单位名称(只存储局级单位名称)字段
        Set<String> deptNames = new HashSet<>();
        List<NeedsRequest> needsRequests = needsRequestService.listByIds(allRequestIds);
        for (NeedsRequest needsRequest : needsRequests) {
            // 将合并的单位名称取出
            String createUserDeptName = needsRequest.getCreateUserDeptName();
            if (StringUtils.isNotBlank(createUserDeptName)) {
                String[] strings = createUserDeptName.split("-");
                if (strings.length > 0) {
                    // 获取切分后的第一部分
                    deptNames.add(strings[0]);
                }
            }
            // 添加第一次合并的单位名称
            String operationFirstMergedUnitName = needsRequest.getOperationFirstMergedUnitName();
            if (StringUtils.isNotBlank(operationFirstMergedUnitName)) {
                deptNames.addAll(Arrays.asList(operationFirstMergedUnitName.split(",")));
            }
        }
        String deptName = String.join(",", deptNames);
        needsRequestService.update(Wrappers.<NeedsRequest>lambdaUpdate()
                .set(NeedsRequest::getOperationSecondMergedUnitName, deptName)
                .eq(NeedsRequest::getId, dto.getMainNeedsRequestId())
        );
        return R.ok(Boolean.TRUE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean endDeduplication(SecondDeduplicationEndDTO dto) {
        int count = operationBatchMapper.selectCount(Wrappers.<OperationBatch>lambdaQuery()
                .eq(OperationBatch::getBatchCode, dto.getEvaluationBatchCode())
                .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
        );
        if (count == 0) {
            throw new ValidateCodeException("批次不存在，请刷新后重试!");
        }
        OperationProductQuery query = new OperationProductQuery();
        //设置分组项目
        setSummaryConfig(query);
        //设置批次号
        query.setEvaluationBatchCode(dto.getEvaluationBatchCode());
//        //设置当前负责分类
//        List<String> ownMdmCodes = getUserMdmCode();
//        //设置当前用户的mdm分类
//        query.setOwnMdmCodes(ownMdmCodes);
        //查询是否有大于1的分组商品
        List<OperationProductGroupVO> list = operationAuditMapper.checkBatchDuplicate(query);
        if (!list.isEmpty()) {
            throw new ValidateCodeException("您在批次内有重复商品，请去重后再操作！");
        }
        //查询当前批次负责分类的提报信息
        List<Long> needsRequestIds = operationAuditMapper.selectCompleteReqId(query);
        if (needsRequestIds.isEmpty()) {
            throw new ValidateCodeException("没有要确认的数据，请刷新后重试!");
        }
        operationAuditMapper.update(null, Wrappers.<OperationAudit>lambdaUpdate()
                .set(OperationAudit::getDeduplicationCompleted, WhetherEnum.YES.getCode())
                .eq(OperationAudit::getDeduplicationCompleted, WhetherEnum.NO.getCode())
                .eq(OperationAudit::getEvaluationBatchCode, dto.getEvaluationBatchCode())
                .in(OperationAudit::getNeedsRequestId, needsRequestIds)
        );
        //修改批次状态
        getAllProduct(dto.getEvaluationBatchCode());
        return Boolean.TRUE;
    }

    @Override
    public void export(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        Page<NeedsRequestListVO> queryPage = new Page<>(-1, -1);
        Page<NeedsRequestListVO> listPage = getNeedsRequest(queryPage, query);
        try {
            List<NeedsRequestAuditExportVO> exports = new ArrayList<>();
            //初始化文件下载
            for (NeedsRequestListVO needsRequestVO : listPage.getRecords()) {
                NeedsRequestAuditExportVO exportVO = new NeedsRequestAuditExportVO();
                BeanUtil.copyProperties(needsRequestVO, exportVO);
                //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
                String materialDescription = getDescription(needsRequestVO);
                //审核状态
                exportVO.setProdInfoDescription(materialDescription);
                exportVO.setReferenceGoodsLink(needsRequestVO.getLink());
                exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
                exports.add(exportVO);
            }
            OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);
            //导出到excel
            Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams(APPLICATION_FORM, "数据"),
                    NeedsRequestAuditExportVO.class, exports);
            //写入信息
            workbook.write(outputStream);
        } catch (Exception e) {
            log.error("导出报错！", e);
        }
    }

    /**
     * 二次排重导出 基础信息加特性值
     *
     * @param query 查询参数
     * @param req
     * @param resp
     */
    @Override
    public void exportData(OperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) {
        Assert.isTrue(CollectionUtil.isNotEmpty(query.getEvaluationBatchCodeList()), "请选择批次!");
        List<OperationBatch> operationBatchList = operationBatchMapper.selectList(Wrappers.<OperationBatch>lambdaQuery()
                .in(OperationBatch::getBatchCode, query.getEvaluationBatchCodeList())
                .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_MERGING.getCode()));
        Assert.isTrue(CollectionUtil.isEmpty(operationBatchList), "存在排重中批次，不允许导出");
        Page<NeedsRequestListVO> queryPage = new Page<>(-1, -1);
        query.setPageType("0");
        setSummaryConfig(query);
        query.setQueryMerge(WhetherEnum.YES.getCode());
        Integer[] mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()
        };
        query.setMergeLevels(Arrays.asList(mergerLevels));
        Page<NeedsRequestListVO> listPage =  operationAuditMapper.getUnauditedNeedsRequestPage(queryPage, query);
        //查询关联价格链接
        List<AuditReferencePrice> priceList = auditReferencePriceMapper.selectList(Wrappers.<AuditReferencePrice>lambdaQuery()
                .eq(AuditReferencePrice::getTeamLeaderSelected, StandardCommodityConstant.TEAM_LEADER_SELECTED_YES)
                .in(AuditReferencePrice::getNeedRequestId, listPage.getRecords().stream().map(NeedsRequestListVO::getId).collect(Collectors.toList()))
        );
        Map<Long, AuditReferencePrice> priceMap = new HashMap<>(priceList.size());
        if (CollUtil.isNotEmpty(priceList)) {
            priceMap = priceList.stream().collect(Collectors.toMap(AuditReferencePrice::getNeedRequestId, Function.identity(), (o1, o2) -> o1));
        }
        List<NeedsRequestMdgAttr> mdgAttrList = operationAuditMapper.selectNeedsRequestMdgAttr(query);
        Map<Long, List<NeedsRequestMdgAttr>> mdgAttrMap = new HashMap<>();
        if(CollectionUtil.isNotEmpty(mdgAttrList)){
            mdgAttrMap = mdgAttrList.stream()
                    .collect(Collectors.groupingBy(NeedsRequestMdgAttr::getNeedsRequestId));
        }
        try {
            List<NeedsRequestAllInfo> exports = new ArrayList<>();
            //初始化文件下载
            for (NeedsRequestListVO needsRequestVO : listPage.getRecords()) {
                NeedsRequestAllInfo exportVO = new NeedsRequestAllInfo();
                BeanUtil.copyProperties(needsRequestVO, exportVO);
                //特性值处理
                List<NeedsRequestMdgAttr> attrs = mdgAttrMap.getOrDefault(needsRequestVO.getId(), new ArrayList<>());
                for(NeedsRequestMdgAttr attr : attrs){
                    setCharacteristicValue(exportVO, String.valueOf(attr.getAttrLevel()), attr.getAttrValueDescriptionZh(), attr.getAttrValue(), attr.getMdgOperationRemark());
                }
                //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
                String materialDescription = getDescription(needsRequestVO);
                AuditReferencePrice referencePrice = priceMap.get(needsRequestVO.getId());
                if (referencePrice != null) {
                    exportVO.setPricingUrl(referencePrice.getPricingUrl());
                    exportVO.setSuggestBasePrice(ObjectUtil.isNotNull(referencePrice.getProductPrice()) ? referencePrice.getProductPrice().setScale(2, RoundingMode.HALF_UP) : null);
                }
                //审核状态
                exportVO.setProdInfoDescription(materialDescription);
                exportVO.setReferenceGoodsLink(needsRequestVO.getLink());
                exportVO.setSubmitState(NeedRequestAuditEnum.fromCode(needsRequestVO.getSubmitState()).getDesc());
                exports.add(exportVO);
            }
            OutputStream outputStream = FileUtils.initDownload(req, resp, APPLICATION_FORM + EXCEL_SUFFIX);
            //导出到excel
            Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams(APPLICATION_FORM, "数据"),
                    NeedsRequestAllInfo.class, exports);
            //设置特性值“其他”背景黄色高亮
            dealFillForegroundColor(workbook);
            //写入信息
            workbook.write(outputStream);
        } catch (Exception e) {
            log.error("导出报错！", e);
        }
    }

    /**
     * 设置特性值“其他”背景黄色高亮
     * @param workbook wb
     */
    private static void dealFillForegroundColor(Workbook workbook) {
        // 创建高亮样式
        CellStyle highlightStyle = workbook.createCellStyle();
        highlightStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        highlightStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // 获取第一个工作表
        Sheet sheet = workbook.getSheetAt(0);
        // 获取"特性"列的索引（假设是第28列，索引从0开始）,从特性1 到特性20
        int featureColumnIndex = 27;
        List<Integer> columnIndexes = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            columnIndexes.add(featureColumnIndex);
            featureColumnIndex++;
        }
        // 遍历数据行（跳过标题行和表头行）
        for (int i = 2; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                columnIndexes.forEach(columnIndex -> {
                    Cell cell = row.getCell(columnIndex);
                    if (cell != null && cell.getStringCellValue() != null &&
//                            cell.getStringCellValue().contains(CategoryConstant.MDG_OTHER_STATUS_INDICATORS)) {
                            cell.getStringCellValue().contains("其他（")) {
                        // 设置高亮样式
                        cell.setCellStyle(highlightStyle);
                    }
                });
            }
        }
    }

    private void setCharacteristicValue(NeedsRequestAllInfo exportVO, String attLevel, String attrValueDescriptionZh, String attrValue, String mdgOperationRemark) {
        try {
            // 获取特性字段名称（如"特性1" -> "characteristic1"）
            String fieldName = "characteristic" + attLevel;

            // 使用反射获取字段并设置值
            Field field = NeedsRequestAllInfo.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(exportVO, attrValueDescriptionZh.replaceAll("&amp;", "&"));
            if(attrValue.contains(CategoryConstant.MDG_OTHER_STATUS_INDICATORS)){
                if(CharSequenceUtil.isBlank(mdgOperationRemark)){
                    mdgOperationRemark = StrUtil.EMPTY;
                }
                field.set(exportVO, String.format("其他（%s）",mdgOperationRemark));
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.warn("设置特性值失败，特性名称: {}, 特性值: {}", attLevel, attrValueDescriptionZh, e);
        }
    }

    public void getAllProduct(String evaluationBatchCode) {
        int count = operationAuditMapper.selectCount(Wrappers.<OperationAudit>lambdaQuery()
                .eq(OperationAudit::getEvaluationBatchCode, evaluationBatchCode)
                .eq(OperationAudit::getDeduplicationCompleted, WhetherEnum.NO.getCode())
        );
        if (count == 0) {
            operationBatchMapper.update(null, Wrappers.<OperationBatch>lambdaUpdate()
                    .set(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_NOT_STARTED.getCode())
                    .eq(OperationBatch::getBatchCode, evaluationBatchCode)
                    .eq(OperationBatch::getType, OperationBatchConstant.EVALUATION_INSTANCE)
                    .eq(OperationBatch::getState, OperateBatchStateEnum.BATCH_STATE_MERGING.getCode())
            );
            //查询组长单位角色所有的用户
            List<UserVO> userVOList = remoteUserService.userByRoleCodes(new ArrayList<>(Collections.singletonList(StandardCommodityConstant.ROLE_EQUIPMENT_MANAGEMENT)), SecurityConstants.FROM_IN).getData();
            if (!userVOList.isEmpty()) {
                SendMqUtil.sendNotifyMessage(userVOList, evaluationBatchCode);
            }
        }
    }

//    /**
//     * 校验用户权限
//     *
//     * @param query 查询条件
//     */
//    public void userCheck(OperationProductQuery query) {
//        query.setOwnMdmCodes(getUserMdmCode());
//    }
//
//    private List<String> getUserMdmCode() {
//        List<MdmCatVO> mdmCatVOList = remoteUserMdmMapService.getListByUserId(SecurityUtils.getUser().getId(), SecurityConstants.FROM_IN).getData();
//        if (null == mdmCatVOList || mdmCatVOList.isEmpty()) {
//            throw new ValidateCodeException("该用户没有配置mdm分类");
//        }
//        return mdmCatVOList.stream().map(MdmCatVO::getCatCode).collect(Collectors.toList());
//    }

    public void setSummaryConfig(OperationProductQuery query) {
        LambdaQueryWrapper<NeedsRequestSummaryConfig> querySummaryConfig = Wrappers.lambdaQuery();
        //有效
        querySummaryConfig.eq(NeedsRequestSummaryConfig::getStatus, WhetherEnum.YES.getCode())
                .orderByAsc(NeedsRequestSummaryConfig::getId);
        List<NeedsRequestSummaryConfig> configs = needsRequestSummaryConfigMapper.selectList(querySummaryConfig);
        if (configs.isEmpty()) {
            throw new ValidateCodeException("请管理员配置商品汇总信息！");
        }
        //设置汇总项
        query.setFieldList(configs.stream().map(NeedsRequestSummaryConfig::getField).collect(Collectors.toList()));
    }

    private Page<NeedsRequestListVO> getNeedsRequest(Page<NeedsRequestListVO> page, OperationProductQuery query) {
        query.setPageType("0");
        setSummaryConfig(query);
        query.setQueryMerge(WhetherEnum.YES.getCode());
        Integer[] mergerLevels = new Integer[]{MergeLevelEnum.PURCHASE_MANAGER_MERGE_STATE.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_FIRST.getCode(),
                MergeLevelEnum.ONLINE_RETAILERS_MERGE_STATE_APPLY.getCode()
        };
        query.setMergeLevels(Arrays.asList(mergerLevels));
        if(StrUtil.isBlank(query.getRepeatedFlag()) || !query.getRepeatedFlag().equals("1")){
            query.setAuditState(NeedRequestAuditEnum.GROUP_LEADER_STATE_FIRST_PASS.getCode());
        }
        return operationAuditMapper.getUnauditedNeedsRequestPage(page, query);
    }

    public String getDescription(NeedsRequestListVO needsRequestVO) {
        NeedsRequest needsRequest = new NeedsRequest();
        BeanUtil.copyProperties(needsRequestVO, needsRequest);
        return ProdInfoUtils.getProdInfoDescription(needsRequest);
    }
}
