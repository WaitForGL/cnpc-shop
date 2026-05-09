package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.ReportDataDTO;
import com.cnpc.shop.standardcommodity.dto.adjustneedrequest.AdjustExcelDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustNeedsRequest;
import com.cnpc.shop.standardcommodity.entity.NeedsRequest;
import com.cnpc.shop.standardcommodity.enums.NeedRequestAuditEnum;
import com.cnpc.shop.standardcommodity.mapper.AdjustNeedsRequestMapper;
import com.cnpc.shop.standardcommodity.mapper.NeedsRequestMapper;
import com.cnpc.shop.standardcommodity.query.adjust.AdjustOperationProductQuery;
import com.cnpc.shop.standardcommodity.service.AdjustNeedsRequestExcelService;
import com.cnpc.shop.standardcommodity.service.AdjustNeedsRequestService;
import com.cnpc.shop.standardcommodity.service.NeedsRequestService;
import com.cnpc.shop.standardcommodity.util.FileUtils;
import com.cnpc.shop.standardcommodity.util.ProdInfoUtils;
import com.cnpc.shop.standardcommodity.vo.ImportReportDataVO;
import com.cnpc.shop.standardcommodity.vo.adjust.AdjustNeedsRequestListVO;
import com.cnpc.shop.standardcommodity.vo.adjust.ExportAdjustNeedsExcelVO;
import com.cnpc.shop.standardcommodity.vo.adjust.ExportNeedsExcelVO;
import com.cnpc.shop.standardcommodity.vo.adjust.ImportAdjustResultVO;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liu2Yuan
 * @date 2025/8/15 18:36
 * @description: 调价excel操作业务实现
 */
@Service
@RequiredArgsConstructor
public class AdjustNeedsRequestExcelServiceImpl implements AdjustNeedsRequestExcelService {

    private final NeedsRequestMapper needsRequestMapper;
    private final NeedsRequestService needsRequestService;
    private final AdjustNeedsRequestMapper adjustNeedsRequestMapper;
    private final AdjustNeedsRequestService adjustNeedsRequestService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportAdjustResultVO excelImport(ExcelImportResult<AdjustExcelDTO> result) {
        //创建返回值vo
        ImportAdjustResultVO importIndicatorResultVO = new ImportAdjustResultVO();
        //获得成功数
        List<AdjustExcelDTO> list = result.getList();
        //创建失败数据集合
        List<AdjustExcelDTO> failList = new ArrayList<>();
        //添加失败集合
        if (!CollectionUtils.isEmpty(result.getFailList())) {
            //设置失败数据
            failList.addAll(result.getFailList());
        }
        //空excel
        if (CollectionUtils.isEmpty(list) && CollectionUtils.isEmpty(result.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (CollectionUtils.isEmpty(list)) {
            importIndicatorResultVO.setFailSize(failList.size());
            //设置失败数据
            importIndicatorResultVO.setErrorList(failList);
            //设置成功条数
            importIndicatorResultVO.setSuccessSize(0);
            //设置成功数据
            importIndicatorResultVO.setSuccessList(null);
            //返回
            return importIndicatorResultVO;
        }
        //根据流程id查询本次导入的数据
        List<String> esIds = list.stream().map(AdjustExcelDTO::getMdmEsId).filter(CharSequenceUtil::isNotBlank).collect(Collectors.toList());
        List<String> adjustBatchCodeList = list.stream().map(AdjustExcelDTO::getAdjustBatchCode).collect(Collectors.toList());
        //循环拿到List
        List<AdjustNeedsRequest> adjustNeedsRequestList = null;
        if(ObjectUtil.isNotEmpty(esIds) && ObjectUtil.isNotEmpty(adjustBatchCodeList)){
            adjustNeedsRequestList = adjustNeedsRequestMapper.selectList(Wrappers.<AdjustNeedsRequest>lambdaQuery()
                    .in(AdjustNeedsRequest::getMdmEsId,esIds)
                    .in(AdjustNeedsRequest::getAdjustBatchCode,adjustBatchCodeList)
            );
        }
        Map<String, AdjustNeedsRequest> resultMap = null;
        if(ObjectUtil.isNotEmpty(adjustNeedsRequestList)){
            //转Map
            resultMap = adjustNeedsRequestList.stream()
                    .collect(Collectors.toMap(
                            // 生成key：拼接mdmEsId和adjustBatchCode，用"-"分隔
                            request -> request.getMdmEsId() + "-" + request.getAdjustBatchCode(),
                            // value直接使用当前对象
                            request -> request,
                            // 遇到重复key时，保留第一个出现的元素
                            (existing, replacement) -> existing
                    ));
        }

        //开始处理数据，根据esID和调价批次号转Map 后的处理，查询是否在数据库已存在
        buildSuccessList(resultMap,result.getList());
        //设置失败数据
        importIndicatorResultVO.setSuccessSize(result.getList().size());
        //设置失败数量
        importIndicatorResultVO.setSuccessList(result.getList());
        //设置失败数据
        importIndicatorResultVO.setErrorList(failList);
        //设置失败数量
        importIndicatorResultVO.setFailSize(failList.size());
        return importIndicatorResultVO;
    }

    private void buildNeedsRequestSuccessList(Map<String, NeedsRequest> resultMap, List<ReportDataDTO> list) {
        //自己重复
        Map<String, Long> groupCount = list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getCnpcProductCode())).collect(Collectors.groupingBy(ReportDataDTO::getCnpcProductCode, Collectors.counting()));
        if(CollUtil.isNotEmpty(groupCount)){
            Optional<Long> op = groupCount.values().stream().filter(l -> l > 1 ).findFirst();
            if(op.isPresent()){
                throw new ValidateCodeException("导入记录存在重复的商品编码！");
            }
        }
        //校验商品编码重复
        List<String> cnpcCodes = list.stream().map(ReportDataDTO::getCnpcProductCode).filter(CharSequenceUtil::isNotBlank).collect(Collectors.toList());
        List<Long> requestIds = resultMap.values().stream().map(NeedsRequest::getId).filter(ObjectUtil::isNotNull).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(cnpcCodes)&&CollUtil.isNotEmpty(requestIds)){
            int count = needsRequestMapper.selectCount(Wrappers.<NeedsRequest>lambdaQuery()
                    .in(NeedsRequest::getCnpcProductCode,cnpcCodes)
                    .notIn(NeedsRequest::getId,requestIds)
            );
            if(count>0){
                throw new ValidateCodeException("导入记录与现有商品编码重复！");
            }
        }
        //组装需要更新的数据
        List<NeedsRequest> adjustNeedsRequests = new ArrayList<>();
        //循环处理
        list.forEach(e ->{
            NeedsRequest needsRequest = new NeedsRequest();
            if(ObjectUtil.isNotEmpty(e.getPurchaseRecordCode()) ){
                if(ObjectUtil.isNotEmpty(resultMap) && ObjectUtil.isNotEmpty(resultMap.get(e.getPurchaseRecordCode()))){
                    NeedsRequest adjustNeeds = resultMap.get(e.getPurchaseRecordCode());
                    //设置ID
                    needsRequest.setId(adjustNeeds.getId());
                    //处理上下架状态 设置下架原因
//                    convertState(e,adjustNeedsRequest);
                    //todo 暂不上架标识；考虑暂不上架状态无法回退
                    if(!"1".equals(adjustNeeds.getTemporarilyNotShelf()) &&CharSequenceUtil.isNotBlank(e.getTemporarilyNotShelf())){
                        if("暂不上架".equals(e.getTemporarilyNotShelf())){
                            needsRequest.setTemporarilyNotShelf("1");
                        }
                        if("正常".equals(e.getTemporarilyNotShelf())){
                            needsRequest.setTemporarilyNotShelf("0");
                        }
                    }
                    needsRequest.setAlphaCode(e.getAlphaCode());
                    needsRequest.setMdmCode(e.getMdmCode());
                    needsRequest.setCnpcProductCode(e.getCnpcProductCode());
                    adjustNeedsRequests.add(needsRequest);
                }
            }
        });
        //批量更新
        needsRequestService.saveOrUpdateBatch(adjustNeedsRequests);
    }

    private void buildSuccessList(Map<String, AdjustNeedsRequest> resultMap, List<AdjustExcelDTO> list) {
        //组装需要更新的数据
        List<AdjustNeedsRequest> adjustNeedsRequests = new ArrayList<>();
        //循环处理
        list.forEach(e ->{
            AdjustNeedsRequest adjustNeedsRequest = new AdjustNeedsRequest();
            if(ObjectUtil.isNotEmpty(e.getMdmEsId()) && ObjectUtil.isNotEmpty(e.getAdjustBatchCode())){
                if(ObjectUtil.isNotEmpty(resultMap) && ObjectUtil.isNotEmpty(resultMap.get(e.getMdmEsId()+"-"+e.getAdjustBatchCode()))){
                    AdjustNeedsRequest adjustNeeds = resultMap.get(e.getMdmEsId() + "-" + e.getAdjustBatchCode());
                    //设置ID
                    adjustNeedsRequest.setId(adjustNeeds.getId());
                    //处理上下架状态 设置下架原因
//                    convertState(e,adjustNeedsRequest);
                    adjustNeedsRequest.setAlphaCode(e.getAlphaCode());
                    adjustNeedsRequest.setMdmCode(e.getMdmCode());
                    adjustNeedsRequests.add(adjustNeedsRequest);
                }
            }
        });
        //批量更新
        adjustNeedsRequestService.saveOrUpdateBatch(adjustNeedsRequests);
    }

    @Override
    public void export(AdjustOperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        //导出列表商品调价信息
        List<ExportAdjustNeedsExcelVO> exportAdjustNeedsRequestVOS = new ArrayList<>();

        Page<AdjustNeedsRequest> queryPage = new Page<>(-1, -1);

        IPage<AdjustNeedsRequestListVO> requestPage = adjustNeedsRequestService.getNeedsRequestPage(queryPage, query);
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "商品信息" + ".xlsx");
        //数据转换
        if (ObjectUtil.isNotEmpty(requestPage.getRecords())) {
            requestPage.getRecords().forEach(e -> {
                ExportAdjustNeedsExcelVO exportAdjustNeedsRequestVO = new ExportAdjustNeedsExcelVO();
                BeanUtil.copyProperties(e, exportAdjustNeedsRequestVO);
                //组装数据
                buildExportProductInformationExcelVO(e, exportAdjustNeedsRequestVO);
                exportAdjustNeedsRequestVOS.add(exportAdjustNeedsRequestVO);
            });
        }
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("商品信息", "数据"),
                ExportAdjustNeedsExcelVO.class, exportAdjustNeedsRequestVOS);
        //写入信息
        workbook.write(outputStream);
    }

    /**
     * 需求提报维护26码导入
     * @param result r
     * @return v
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportReportDataVO import26CodeForReqReport(ExcelImportResult<ReportDataDTO> result) {

        //创建返回值vo
        ImportReportDataVO importIndicatorResultVO = new ImportReportDataVO();
        //获得成功数
        List<ReportDataDTO> list = result.getList();
        //创建失败数据集合
        List<ReportDataDTO> failList = new ArrayList<>();
        //添加失败集合
        if (!CollectionUtils.isEmpty(result.getFailList())) {
            //设置失败数据
            failList.addAll(result.getFailList());
        }
        //空excel
        if (CollectionUtils.isEmpty(list) && CollectionUtils.isEmpty(result.getFailList())) {
            throw new ValidateCodeException("导入数据不可为空!!!");
        }
        //判断成功数据为空
        if (CollectionUtils.isEmpty(list)) {
            importIndicatorResultVO.setFailSize(failList.size());
            //设置失败数据
            importIndicatorResultVO.setErrorList(failList);
            //设置成功条数
            importIndicatorResultVO.setSuccessSize(0);
            //设置成功数据
            importIndicatorResultVO.setSuccessList(null);
            //返回
            return importIndicatorResultVO;
        }
        //根据流程id查询本次导入的数据
        List<String> purchaseRecords = list.stream().map(ReportDataDTO::getPurchaseRecordCode).filter(CharSequenceUtil::isNotBlank).collect(Collectors.toList());
        //循环拿到List
        List<NeedsRequest> needsRequestList = null;
        if(ObjectUtil.isNotEmpty(purchaseRecords)){
            needsRequestList = needsRequestMapper.selectList(Wrappers.<NeedsRequest>lambdaQuery()
                    .in(NeedsRequest::getPurchaseRecord,purchaseRecords)
            );
        }
        Map<String, NeedsRequest> resultMap = null;
        if(ObjectUtil.isNotEmpty(needsRequestList)){
            //转Map
            resultMap = needsRequestList.stream()
                    .collect(Collectors.toMap(
                            // 生成key：拼接mdmEsId和adjustBatchCode，用"-"分隔
                            request -> request.getPurchaseRecord(),
                            // value直接使用当前对象
                            request -> request,
                            // 遇到重复key时，保留第一个出现的元素
                            (existing, replacement) -> existing
                    ));
        }

        //开始处理数据，根据esID和调价批次号转Map 后的处理，查询是否在数据库已存在
        buildNeedsRequestSuccessList(resultMap,result.getList());
        //设置失败数据
        importIndicatorResultVO.setSuccessSize(result.getList().size());
        //设置失败数量
        importIndicatorResultVO.setSuccessList(result.getList());
        //设置失败数据
        importIndicatorResultVO.setErrorList(failList);
        //设置失败数量
        importIndicatorResultVO.setFailSize(failList.size());
        return importIndicatorResultVO;


    }

    /**
     * 需求提报维护26码导出
     * @param query             查询条件
     * @param req               请求
     * @param resp              响应
     * @throws IOException      异常
     */
    @Override
    public void export26CodeForReqReport(AdjustOperationProductQuery query, HttpServletRequest req, HttpServletResponse resp) throws IOException {

        //导出列表商品调价信息
        List<ExportNeedsExcelVO> exportAdjustNeedsRequestVOS = new ArrayList<>();

        Page<AdjustNeedsRequest> queryPage = new Page<>(-1, -1);

        Page<AdjustNeedsRequestListVO> voPage = adjustNeedsRequestMapper.getNeedsRequestEncodingPage(queryPage, query);
        //初始化文件下载
        OutputStream outputStream = FileUtils.initDownload(req, resp, "需求提报评审商品上下架列表" + ".xlsx");
        //数据转换
        if (ObjectUtil.isNotEmpty(voPage.getRecords())) {
            voPage.getRecords().forEach(e -> {
                ExportNeedsExcelVO exportAdjustNeedsRequestVO = new ExportNeedsExcelVO();
                BeanUtil.copyProperties(e, exportAdjustNeedsRequestVO);
                //组装数据
                buildExportNeedsRequestVO(e, exportAdjustNeedsRequestVO);
                exportAdjustNeedsRequestVOS.add(exportAdjustNeedsRequestVO);
            });
        }
        //导出到excel
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams("需求提报评审商品上下架列表", "数据"),
                ExportNeedsExcelVO.class, exportAdjustNeedsRequestVOS);
        //写入信息
        workbook.write(outputStream);
    }

    private void buildExportProductInformationExcelVO(AdjustNeedsRequestListVO adjustNeedsRequest, ExportAdjustNeedsExcelVO exportProductInformationExcelVO) {
        //物料描述为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
        String materialDescription = getDescription(adjustNeedsRequest);
        //审核状态
        exportProductInformationExcelVO.setProdInfoDescription(materialDescription);
        exportProductInformationExcelVO.setReferenceGoodsLink(adjustNeedsRequest.getReferenceGoodsLink());
        //审核状态
        exportProductInformationExcelVO.setSubmitState(NeedRequestAuditEnum.fromCode(adjustNeedsRequest.getSubmitState()).getDesc());
        //冻结标识
        if(CharSequenceUtil.isNotBlank(exportProductInformationExcelVO.getAlphaWhetherFreeze())){
            if("1".equals(exportProductInformationExcelVO.getAlphaWhetherFreeze())){
                exportProductInformationExcelVO.setAlphaWhetherFreeze("是");
            }
            if("0".equals(exportProductInformationExcelVO.getAlphaWhetherFreeze())){
                exportProductInformationExcelVO.setAlphaWhetherFreeze("否");
            }
        }
    }


    private void buildExportAdjustNeedsRequestVO(AdjustNeedsRequestListVO adjustNeedsRequest, ExportAdjustNeedsExcelVO exportAdjustNeedsRequestVO) {
        //上下架状态转换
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

    private void buildExportNeedsRequestVO(AdjustNeedsRequestListVO adjustNeedsRequest, ExportNeedsExcelVO exportAdjustNeedsRequestVO) {
        //上下架状态转换
        if (ObjectUtil.isNotEmpty(adjustNeedsRequest.getEvaluationState()) && "0".equals(adjustNeedsRequest.getEvaluationState())) {
            exportAdjustNeedsRequestVO.setEvaluationState("下架");
        } else if (ObjectUtil.isNotEmpty(adjustNeedsRequest.getEvaluationState()) && "1".equals(adjustNeedsRequest.getEvaluationState())) {
            exportAdjustNeedsRequestVO.setEvaluationState("上架");
        }
        //冻结标识
        if(CharSequenceUtil.isNotBlank(exportAdjustNeedsRequestVO.getAlphaWhetherFreeze())){
            if("1".equals(exportAdjustNeedsRequestVO.getAlphaWhetherFreeze())){
                exportAdjustNeedsRequestVO.setAlphaWhetherFreeze("是");
            }
            if("0".equals(exportAdjustNeedsRequestVO.getAlphaWhetherFreeze())){
                exportAdjustNeedsRequestVO.setAlphaWhetherFreeze("否");
            }
        }
        //暂不上架标识
        if(CharSequenceUtil.isNotBlank(exportAdjustNeedsRequestVO.getTemporarilyNotShelf())){
            if("1".equals(exportAdjustNeedsRequestVO.getTemporarilyNotShelf())){
                exportAdjustNeedsRequestVO.setTemporarilyNotShelf("暂不上架");
            }
            if("0".equals(exportAdjustNeedsRequestVO.getTemporarilyNotShelf())){
                exportAdjustNeedsRequestVO.setTemporarilyNotShelf("正常");
            }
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
        // 2025-12-03新需求，短描述修改为品牌+商品名称+型号+产品规格+计量单位+包装规格+颜色+重量+材质+功率+电压+容量
        // 原先为商品名称+品牌+型号+产品规格+颜色+计量单位+包装规格
        NeedsRequest needsRequest = new NeedsRequest();
        BeanUtil.copyProperties(adjustNeedsRequest, needsRequest);
        return ProdInfoUtils.getProdInfoDescription(needsRequest);
    }

}
