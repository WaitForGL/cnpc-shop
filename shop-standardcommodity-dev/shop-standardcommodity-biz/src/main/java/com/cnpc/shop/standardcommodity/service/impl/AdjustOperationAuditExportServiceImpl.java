package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.mdgcode.api.feign.mapping.RemoteUserMdmMapService;
import com.cnpc.shop.mdgcode.vo.mapping.MdmCatVO;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.adjustevaluationreview.AdjustManagemenGoodsDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.enums.WhetherEnum;
import com.cnpc.shop.standardcommodity.mapper.AdjustAuditReferencePriceMapper;
import com.cnpc.shop.standardcommodity.mapper.AdjustNeedsRequestMapper;
import com.cnpc.shop.standardcommodity.mapper.AdjustOperationAuditMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestSummaryConfigMapper;
import com.cnpc.shop.standardcommodity.query.adjust.AdjustOperationProductQuery;
import com.cnpc.shop.standardcommodity.service.AdjustEvaluationReviewRecordService;
import com.cnpc.shop.standardcommodity.service.AdjustOperationAuditExportService;
import com.cnpc.shop.standardcommodity.service.UserRoleService;
import com.cnpc.shop.standardcommodity.util.FileUtils;
import com.cnpc.shop.standardcommodity.util.ProdInfoUtils;
import com.cnpc.shop.standardcommodity.vo.ExportAdjustNeedsRequestVO;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustNeedsRequestListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdjustOperationAuditExportServiceImpl extends ServiceImpl<AdjustOperationAuditMapper, AdjustOperationAudit> implements AdjustOperationAuditExportService {

    private final AdjustNeedsRequestMapper adjustNeedsRequestMapper;
    private final UserRoleService userRoleService;
    private final AdjustEvaluationReviewRecordService adjustEvaluationReviewRecordService;

    private final NeedsRequestSummaryConfigMapper needsRequestSummaryConfigMapper;

    private final RemoteUserMdmMapService remoteUserMdmMapService;
    private final RemoteDictService remoteDictService;
    private final AdjustAuditReferencePriceMapper adjustAuditReferencePriceMapper;


    @Override
    public void export(AdjustOperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        //导出列表商品调价信息
        List<ExportAdjustNeedsRequestVO> exportAdjustNeedsRequestVOS = new ArrayList<>();

        Page<AdjustNeedsRequest> queryPage = new Page<>(-1, -1);

        IPage<AdjustNeedsRequestListVO> requestPage = getNeedsRequest(queryPage, query);
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "评审商品上下架列表" + ".xlsx");
        //数据转换
        if (ObjectUtil.isNotEmpty(requestPage.getRecords())) {
            //查询关联价格链接
            List<AdjustAuditReferencePrice> priceList = adjustAuditReferencePriceMapper.selectList(Wrappers.<AdjustAuditReferencePrice>lambdaQuery()
                    .eq(AdjustAuditReferencePrice::getTeamLeaderSelected,StandardCommodityConstant.TEAM_LEADER_SELECTED_YES)
                    .in(AdjustAuditReferencePrice::getNeedRequestId, requestPage.getRecords().stream().map(AdjustNeedsRequestListVO::getId).collect(Collectors.toList()))
            );
            Map<Long, AdjustAuditReferencePrice> priceMap = new HashMap<>(priceList.size());
            if(CollUtil.isNotEmpty(priceList)){
                priceMap = priceList.stream().collect(Collectors.toMap(AdjustAuditReferencePrice::getNeedRequestId, Function.identity(), (o1, o2) -> o1));
            }
            Map<Long, AdjustAuditReferencePrice> finalPriceMap = priceMap;
            requestPage.getRecords().forEach(e -> {
                ExportAdjustNeedsRequestVO exportAdjustNeedsRequestVO = new ExportAdjustNeedsRequestVO();
                BeanUtil.copyProperties(e, exportAdjustNeedsRequestVO);
                //组装数据
                buildExportAdjustNeedsRequestVO(e, exportAdjustNeedsRequestVO);
                AdjustAuditReferencePrice price = finalPriceMap.get(e.getId());
                if (ObjectUtil.isNotNull(price)) {
                    exportAdjustNeedsRequestVO.setReferenceGoodsLink(price.getPricingUrl());
                }
                exportAdjustNeedsRequestVOS.add(exportAdjustNeedsRequestVO);
            });
        }

        // 标题以及表头占用行数
        int titleRowCount = 2;
        // 数据行数
        int size = exportAdjustNeedsRequestVOS.size();
        // 导出配置
        ExportParams exportParams = new ExportParams("评审商品上下架列表", "数据");
        exportParams.setType(ExcelType.XSSF);
        // 输出到文件
        try (OutputStream fos = outputStream) {
            // 生成Excel
            Workbook workbook = ExcelExportUtil.exportExcel(exportParams, ExportAdjustNeedsRequestVO.class, exportAdjustNeedsRequestVOS);
            Sheet sheet = workbook.getSheetAt(0);
            DataValidationHelper helper = sheet.getDataValidationHelper();

            //上下架 下拉列表生成
            String[] dropDownList = new String[]{"上架","下架"};
            //指定下拉列数
            int colNum = 35;
            generateDropDownList(helper, dropDownList, titleRowCount, size, colNum, sheet);
            //下架原因 下拉列表生成
            String[] dropDownListReason = new String[]{"价格存在问题","商品出现异议","商品链接失效且未找到其他有效链接","商品已停产无法销售","其他"};
            //指定下拉列数
            int colNum2 = 36;
            generateDropDownList(helper, dropDownListReason, titleRowCount, size, colNum2, sheet);
            workbook.write(fos);
        }
    }

    /**
     * excel增加下拉列表
     * @param helper h
     * @param dropDownList d 下拉列表数组
     * @param titleRowCount t 标题以及表头占用行数
     * @param size s 数据行数
     * @param colNum c 指定列表数
     * @param sheet s
     */
    private void generateDropDownList(DataValidationHelper helper, String[] dropDownList,int titleRowCount, int size, int colNum, Sheet sheet) {
        DataValidationConstraint shelfOffReasonConstraint = helper.createExplicitListConstraint(dropDownList);
        //在指定列绑定下拉列表 2是表头以及标题占用行数
        CellRangeAddressList shelfOffReasonRange = new CellRangeAddressList(titleRowCount, titleRowCount + size, colNum, colNum);
        DataValidation genderValidation = helper.createValidation(shelfOffReasonConstraint, shelfOffReasonRange);
        genderValidation.setShowErrorBox(true);
        genderValidation.setShowPromptBox(true);
        genderValidation.createErrorBox("输入错误", "请从下拉列表中选择");
        genderValidation.createPromptBox("请选择", "请从下拉列表中选择");
        sheet.addValidationData(genderValidation);
    }

    public IPage<AdjustNeedsRequestListVO> getNeedsRequest(Page<AdjustNeedsRequest> page, AdjustOperationProductQuery query) {
        Page<AdjustNeedsRequest> requestPage = null;
        //初始化查询条件
        LambdaQueryWrapper<AdjustNeedsRequest> queryWrapper = initNeedsRequestWrapper(query);
        // 查看评审批次下的商品
        if (StringUtils.isBlank(query.getEvaluationBatchCode())) {
            throw new ValidateCodeException("评审批次号不能为空！");
        }
        List<String> roleCodes = userRoleService.getRoleCodes();
        //查询下架原因字典
        List<SysDictItem> dictItems = remoteDictService.getDictByTypeFromIn("delisting_remark", SecurityConstants.FROM_IN).getData();
        Map<String, String> dictMap = dictItems.stream().collect(Collectors.toMap(SysDictItem::getValue, SysDictItem::getLabel));
        // 如果是管理小组，则显示当前用户的评审信息
        if (roleCodes.contains(StandardCommodityConstant.ROLE_MANAGEMENT_TEAM)) {
            List<AdjustManagemenGoodsDTO> adjustEvaluationAuditDTOS = adjustEvaluationReviewRecordService.queryManagemenGoods(query.getEvaluationBatchCode(), query.getEvaluationState(), SecurityUtils.getUser().getUsername());
            if (CollectionUtils.isNotEmpty(adjustEvaluationAuditDTOS)) {
                List<Long> ids = adjustEvaluationAuditDTOS.stream().map(AdjustManagemenGoodsDTO::getId).distinct().collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(ids)) {
                    Map<Long, AdjustManagemenGoodsDTO> managemenGoodsDTOMap = adjustEvaluationAuditDTOS.stream().collect(Collectors.toMap(AdjustManagemenGoodsDTO::getId, o -> o));
                    requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                            .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                            .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode())
                            .in(AdjustNeedsRequest::getId, ids)
                            .eq(AdjustNeedsRequest::getEvaluationBatchCode, query.getEvaluationBatchCode())
                    );
                    requestPage.getRecords().forEach(r -> {
                        if (managemenGoodsDTOMap.containsKey(r.getId())) {
                            AdjustManagemenGoodsDTO dto = managemenGoodsDTOMap.get(r.getId());
                            r.setEvaluationState(dto.getEvaluationState());
                            r.setEvaluationRemark(dto.getEvaluationRemark());
                            r.setEvaluationDelistingRemark(dto.getEvaluationDelistingRemark());
                            if(CharSequenceUtil.isNotBlank(dto.getEvaluationDelistingRemark())) {
                                r.setEvaluationDelistingRemark(dictMap.get(dto.getEvaluationDelistingRemark()));
                            }
                            r.setEvaluationTime(dto.getEvaluationTime());
                        }
                    });
                }
            }
        } else {
            requestPage = adjustNeedsRequestMapper.selectPage(page, queryWrapper
                    .eq(CharSequenceUtil.isNotBlank(query.getOperationShelfState()), AdjustNeedsRequest::getOperationShelfState, query.getOperationShelfState())
                    .eq(CharSequenceUtil.isNotBlank(query.getAdjustBatchCode()), AdjustNeedsRequest::getAdjustBatchCode, query.getAdjustBatchCode())
                    .eq(AdjustNeedsRequest::getEvaluationBatchCode, query.getEvaluationBatchCode())
            );
        }
        if (null == requestPage) {
            requestPage = new Page<>();
        }
        return requestPage.convert(r -> {
            AdjustNeedsRequestListVO needsRequestListVO = new AdjustNeedsRequestListVO();
            BeanUtil.copyProperties(r, needsRequestListVO);
            return needsRequestListVO;
        });
    }

    private LambdaQueryWrapper<AdjustNeedsRequest> initNeedsRequestWrapper(AdjustOperationProductQuery query) {
        LambdaQueryWrapper<AdjustNeedsRequest> wrapper = new LambdaQueryWrapper<>();
        List<String> mdgCodes = new ArrayList<>();
        if (CharSequenceUtil.isNotBlank(query.getMdmCodes())) {
            mdgCodes = new ArrayList<>(Arrays.asList(query.getMdmCodes().split(StrUtil.COMMA)));
        }
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseRecord()), AdjustNeedsRequest::getSubmitState, query.getPurchaseRecord())
                .eq(ObjectUtil.isNotNull(query.getDeptId()), AdjustNeedsRequest::getDeptId, query.getDeptId())
                .ge(ObjectUtil.isNotNull(query.getReporterSubmitDateStart()), AdjustNeedsRequest::getReporterSubmitDate, query.getReporterSubmitDateStart())
                .le(ObjectUtil.isNotNull(query.getReporterSubmitDateEnd()), AdjustNeedsRequest::getReporterSubmitDate, query.getReporterSubmitDateEnd())
                .ge(ObjectUtil.isNotNull(query.getUndertakerTimeStart()), AdjustNeedsRequest::getUndertakerTime, query.getUndertakerTimeStart())
                .le(ObjectUtil.isNotNull(query.getUndertakerTimeEnd()), AdjustNeedsRequest::getUndertakerTime, query.getUndertakerTimeEnd())
                .eq(CharSequenceUtil.isNotBlank(query.getAuditState()), AdjustNeedsRequest::getSubmitState, query.getAuditState())
                .eq(ObjectUtil.isNotNull(query.getUndertakerId()), AdjustNeedsRequest::getUndertakerId, query.getUndertakerId())
                .in(CollUtil.isNotEmpty(query.getRequestIds()), AdjustNeedsRequest::getId, query.getRequestIds())
                .eq(CharSequenceUtil.isNotBlank(query.getEvaluationState()), AdjustNeedsRequest::getEvaluationState, query.getEvaluationState())
                .in(CollUtil.isNotEmpty(mdgCodes), AdjustNeedsRequest::getMdgCatCode, mdgCodes)
                //基本属性
                .like(CharSequenceUtil.isNotBlank(query.getThirdPartyProductBrand()), AdjustNeedsRequest::getThirdPartyProductBrand, query.getThirdPartyProductBrand())
                .eq(CharSequenceUtil.isNotBlank(query.getThirdPartyProductSource()), AdjustNeedsRequest::getThirdPartyProductSource, query.getThirdPartyProductSource())
                .eq(CharSequenceUtil.isNotBlank(query.getReferenceGoodsPlatform()), AdjustNeedsRequest::getReferenceGoodsPlatform, query.getReferenceGoodsPlatform())
                .eq(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsType()), AdjustNeedsRequest::getProdInfoGoodsType, query.getProdInfoGoodsType())
                .eq(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsTypeCode()), AdjustNeedsRequest::getProdInfoGoodsTypeCode, query.getProdInfoGoodsTypeCode())
                .eq(CharSequenceUtil.isNotBlank(query.getProdInfoGoodsTypeName()), AdjustNeedsRequest::getProdInfoGoodsTypeName, query.getProdInfoGoodsTypeName())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoBarCode()), AdjustNeedsRequest::getProdInfoBarCode, query.getProdInfoBarCode())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoName()), AdjustNeedsRequest::getProdInfoName, query.getProdInfoName())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoBrand()), AdjustNeedsRequest::getProdInfoBrand, query.getProdInfoBrand())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoModel()), AdjustNeedsRequest::getProdInfoModel, query.getProdInfoModel())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoSpecifications()), AdjustNeedsRequest::getProdInfoSpecifications, query.getProdInfoSpecifications())
                .eq(CharSequenceUtil.isNotBlank(query.getProdInfoUnit()), AdjustNeedsRequest::getProdInfoUnit, query.getProdInfoUnit())
                //商品属性
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoPackingSize()), AdjustNeedsRequest::getProdInfoPackingSize, query.getProdInfoPackingSize())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoColor()), AdjustNeedsRequest::getProdInfoColor, query.getProdInfoColor())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoWeight()), AdjustNeedsRequest::getProdInfoWeight, query.getProdInfoWeight())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoMaterial()), AdjustNeedsRequest::getProdInfoMaterial, query.getProdInfoMaterial())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoPower()), AdjustNeedsRequest::getProdInfoPower, query.getProdInfoPower())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoVoltage()), AdjustNeedsRequest::getProdInfoVoltage, query.getProdInfoVoltage())
                .like(CharSequenceUtil.isNotBlank(query.getMdgCategoryAttributiveJson()), AdjustNeedsRequest::getMdgCategoryAttributiveJson, query.getMdgCategoryAttributiveJson())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoCapacity()), AdjustNeedsRequest::getProdInfoCapacity, query.getProdInfoCapacity())
                .like(CharSequenceUtil.isNotBlank(query.getProdInfoOtherRequirements()), AdjustNeedsRequest::getProdInfoOtherRequirements, query.getProdInfoOtherRequirements())
                .orderByDesc(AdjustNeedsRequest::getCreatedTime)

        ;
        return wrapper;
    }


    /**
     * 设置全局配置项
     *
     * @param query
     */
    public void setSummaryConfig(AdjustOperationProductQuery query) {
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

    public List<String> getUserMdmCode() {
        return getUserMdmCode(SecurityUtils.getUser().getId());
    }

    public List<String> getUserMdmCode(Integer userId) {
        List<MdmCatVO> mdmCatVOList = remoteUserMdmMapService.getListByUserId(userId, SecurityConstants.FROM_IN).getData();
        if (null == mdmCatVOList || mdmCatVOList.isEmpty()) {
            throw new ValidateCodeException("该用户没有配置mdm分类");
        }
        return mdmCatVOList.stream().map(MdmCatVO::getCatCode).collect(Collectors.toList());
    }

    /**
     * 校验用户权限
     *
     * @param query
     */
    public void userCheckMdmCodes(AdjustOperationProductQuery query) {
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
            query.setOwnMdmCodes(getUserMdmCode());
            //设置最终被委托人是自己
            query.setFinalTrusteeUserName(SecurityUtils.getUser().getUsername());
        } else {
            throw new ValidateCodeException("权限不足!");
        }
    }

    private void buildExportAdjustNeedsRequestVO(AdjustNeedsRequestListVO adjustNeedsRequest, ExportAdjustNeedsRequestVO exportAdjustNeedsRequestVO) {
        //上下架状态转换
        if (ObjectUtil.isNotEmpty(adjustNeedsRequest.getOperationShelfState()) && "0".equals(adjustNeedsRequest.getOperationShelfState())) {
            exportAdjustNeedsRequestVO.setOperationShelfState("下架");
        } else if (ObjectUtil.isNotEmpty(adjustNeedsRequest.getOperationShelfState()) && "1".equals(adjustNeedsRequest.getOperationShelfState())) {
            exportAdjustNeedsRequestVO.setOperationShelfState("上架");
        }
        List<SysDictItem> dictItems = remoteDictService.getDictByTypeFromIn("delisting_remark", SecurityConstants.FROM_IN).getData();
        Map<String, String> dictMap = dictItems.stream().collect(Collectors.toMap(SysDictItem::getValue, SysDictItem::getLabel));
        if (ObjectUtil.isNotEmpty(adjustNeedsRequest.getRemoveRemark()) && dictMap.containsKey(adjustNeedsRequest.getRemoveRemark())) {
            exportAdjustNeedsRequestVO.setRemoveRemark(dictMap.get(adjustNeedsRequest.getRemoveRemark()));
        }
        if (ObjectUtil.isNotEmpty(adjustNeedsRequest.getEvaluationDelistingRemark()) && dictMap.containsKey(adjustNeedsRequest.getEvaluationDelistingRemark())) {
            exportAdjustNeedsRequestVO.setEvaluationDelistingRemark(dictMap.get(adjustNeedsRequest.getEvaluationDelistingRemark()));
        }
        if (ObjectUtil.isNotEmpty(adjustNeedsRequest.getEvaluationState()) && "0".equals(adjustNeedsRequest.getEvaluationState())) {
            exportAdjustNeedsRequestVO.setEvaluationState("下架");
        } else if (ObjectUtil.isNotEmpty(adjustNeedsRequest.getEvaluationState()) && "1".equals(adjustNeedsRequest.getEvaluationState())) {
            exportAdjustNeedsRequestVO.setEvaluationState("上架");
        }

        //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
        String materialDescription = getDescription(adjustNeedsRequest);
        //审核状态
        exportAdjustNeedsRequestVO.setProdInfoDescription(materialDescription);
        exportAdjustNeedsRequestVO.setReferenceGoodsLink(adjustNeedsRequest.getReferenceGoodsLink());
        //审核状态
        exportAdjustNeedsRequestVO.setSubmitState(NeedRequestAuditEnum.fromCode(adjustNeedsRequest.getSubmitState()).getDesc());
    }

    public String getDescription(AdjustNeedsRequestListVO adjustNeedsRequest) {
        NeedsRequest needsRequest = new NeedsRequest();
        BeanUtil.copyProperties(adjustNeedsRequest, needsRequest);
        return ProdInfoUtils.getProdInfoDescription(needsRequest);
    }

}
