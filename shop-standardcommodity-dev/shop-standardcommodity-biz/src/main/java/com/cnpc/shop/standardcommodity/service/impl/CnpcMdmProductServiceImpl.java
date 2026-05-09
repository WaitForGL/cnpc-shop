package com.cnpc.shop.standardcommodity.service.impl;

import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.api.feign.RemoteDepartmentMapService;
import com.cnpc.shop.purchaseorder.entity.DepartmentMap;
import com.cnpc.shop.standardcommodity.constant.StandardCommodityConstant;
import com.cnpc.shop.standardcommodity.dto.CnpcMdmProductDTO;
import com.cnpc.shop.standardcommodity.dto.CnpcMdmProductUpdateDTO;
import com.cnpc.shop.standardcommodity.dto.mdmproduct.CnpcMdmProductImport;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAddDTO;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestEsCheckDTO;
import com.cnpc.shop.standardcommodity.entity.*;
import com.cnpc.shop.standardcommodity.entity.es.CnpcMdmProduct;
import com.cnpc.shop.standardcommodity.entity.es.MdmProductImportErrorMsg;
import com.cnpc.shop.standardcommodity.enums.ShelfStateEnum;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustBatchStateEnum;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustNeedRequestEnum;
import com.cnpc.shop.standardcommodity.enums.adjust.AdjustProcessStateEnum;
import com.cnpc.shop.standardcommodity.listener.ExcelBatchReadListener;
import com.cnpc.shop.standardcommodity.mapper.*;
import com.cnpc.shop.standardcommodity.mapper.es.EsCnpcMdmProductMapper;
import com.cnpc.shop.standardcommodity.mapper.es.EsMdmProductImportErrorMsgMapper;
import com.cnpc.shop.standardcommodity.query.AdjustProcessStateQuery;
import com.cnpc.shop.standardcommodity.query.MdmProductEsQuery;
import com.cnpc.shop.standardcommodity.service.*;
import com.cnpc.shop.standardcommodity.util.ShopUserAsyncUtil;
import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import com.cnpc.shop.standardcommodity.vo.CnpcMdmProductErrorImportVO;
import com.cnpc.shop.standardcommodity.vo.CnpcMdmProductExcelVO;
import com.cnpc.shop.standardcommodity.vo.MdmProductImportResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.dromara.easyes.common.params.SFunction;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Created by liu2Yuan
 * @description 中石油mdm商品库业务实现
 * @date Created in 2024/12/26 15:18
 * @modified by ***
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CnpcMdmProductServiceImpl implements CnpcMdmProductService {

    private final EsCnpcMdmProductMapper esCnpcMdmProductMapper;
    private final ProductImportBatchMapper productImportBatchMapper;
    private final EsMdmProductImportErrorMsgMapper esMdmProductImportErrorMsgMapper;
    private final Executor customThreadPool;
    private final EsCommonQueryService esCommonQueryService;
    private final RestHighLevelClient restHighLevelClient;
    private final UserOperationLogMapper userOperationLogMapper;
    private final AdjustNeedsRequestMapper adjustNeedsRequestMapper;
    private final DictService dictService;
    private final ProductImportPublishBatchService productImportPublishBatchService;
    private final ProductImportPublishBatchMapService productImportPublishBatchMapService;
    private final NeedsRequestMapper needsRequestMapper;
    private final NeedsRequestMdgAttrMapper needsRequestMdgAttrMapper;
    private final RemoteDepartmentMapService remoteDepartmentMapService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean saveMdmProduct(CnpcMdmProductDTO cnpcMdmProduct) {
        CnpcMdmProduct mdmProduct = new CnpcMdmProduct();
        //处理mdg特性json
        setJson(cnpcMdmProduct);
        BeanUtil.copyProperties(cnpcMdmProduct, mdmProduct);
        //更新关联需求审核
        dealMdgInfo(cnpcMdmProduct, mdmProduct);
        esCnpcMdmProductMapper.insert(mdmProduct);
        return true;
    }

    public void setJson(CnpcMdmProductDTO dto) {
        //拼装MDG属性json
        if (ObjectUtil.isNotEmpty(dto.getMdgAttributiveValueMemberList())) {
            List<AttributiveValueMember> mdgAttributiveValueMemberList = dto.getMdgAttributiveValueMemberList();
            //保留数据完整的json
            mdgAttributiveValueMemberList = mdgAttributiveValueMemberList.stream().filter(member ->
                    !(org.apache.commons.lang3.StringUtils.isBlank(member.getAttrCode()) || null == member.getAttrLevel() || org.apache.commons.lang3.StringUtils.isBlank(member.getAttrValue()))
            ).collect(Collectors.toList());
            dto.setMdgAttributiveValueMemberList(mdgAttributiveValueMemberList);
            com.alibaba.fastjson.JSONArray jsonArrayMdg = (com.alibaba.fastjson.JSONArray) JSON.toJSON(mdgAttributiveValueMemberList);
            dto.setMdgCategoryAttributiveJson(jsonArrayMdg.toJSONString());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean editMdmProduct(CnpcMdmProductDTO cnpcMdmProduct) {
        CnpcMdmProduct mdmProduct = new CnpcMdmProduct();
        //处理mdg特性json
        setJson(cnpcMdmProduct);
        BeanUtil.copyProperties(cnpcMdmProduct, mdmProduct);
        if (ObjectUtil.isNotEmpty(mdmProduct.getState()) && "1".equals(mdmProduct.getState())) {
            mdmProduct.setRemoveRemark("");
        }
        //更新关联需求提报业务表
        dealMdgInfo(cnpcMdmProduct, mdmProduct);
        esCnpcMdmProductMapper.updateById(mdmProduct);
        return true;
    }

    private void dealMdgInfo(CnpcMdmProductDTO cnpcMdmProduct, CnpcMdmProduct mdmProduct) {
        //更新关联需求提报业务表
        if(CharSequenceUtil.isNotBlank(mdmProduct.getPurchaseRecordCode())&&CharSequenceUtil.isNotBlank(mdmProduct.getMdgSku())
        &&CollUtil.isNotEmpty(cnpcMdmProduct.getMdgAttributiveValueMemberList())){
            NeedsRequest needsRequest = needsRequestMapper.selectOne(Wrappers.<NeedsRequest>lambdaQuery()
                    .eq(NeedsRequest::getPurchaseRecord, cnpcMdmProduct.getPurchaseRecordCode())
                    .last("limit 1")
            );
            if(ObjectUtil.isEmpty(needsRequest)){
                return;
            }
            needsRequest.setAlphaCode(cnpcMdmProduct.getMdgSku());
            if(CharSequenceUtil.isBlank(cnpcMdmProduct.getMdgCategoryId())){
                throw new ValidateCodeException("缺少mdg分类信息！");
            }
            needsRequest.setProdInfoGoodsType(cnpcMdmProduct.getMaterialClass());
            needsRequest.setMdgCategoryId(Long.valueOf(cnpcMdmProduct.getMdgCategoryId()));
            needsRequest.setMdgCatName(cnpcMdmProduct.getMdgCatName());
            needsRequest.setMdgCatCode(cnpcMdmProduct.getMdgCatCode());
            needsRequest.setMdgUnit(cnpcMdmProduct.getMdgUnit());
            needsRequest.setMdgUnitCode(cnpcMdmProduct.getMdgUnitCode());
            needsRequest.setMdgCategoryAttributiveJson(cnpcMdmProduct.getMdgCategoryAttributiveJson());
            needsRequestMapper.updateById(needsRequest);
            //删除已经保存mdg信息
            needsRequestMdgAttrMapper.delete(Wrappers.<NeedsRequestMdgAttr>lambdaQuery()
                    .eq(NeedsRequestMdgAttr::getNeedsRequestId, needsRequest.getId())
            );
            //保存mdg信息到新表
            if (ObjectUtil.isNotEmpty(cnpcMdmProduct.getMdgAttributiveValueMemberList())) {
                List<NeedsRequestMdgAttr> attrs = new ArrayList<>();
                for (AttributiveValueMember member : cnpcMdmProduct.getMdgAttributiveValueMemberList()) {
                    NeedsRequestMdgAttr attr = new NeedsRequestMdgAttr();
                    BeanUtil.copyProperties(member, attr);
                    attr.setRevision(0);
                    attr.setDelFlag(0);
                    attr.setEnable(needsRequest.getId());
                    attr.setNeedsRequestId(needsRequest.getId());
                    attr.setCatCode(mdmProduct.getMdgCatCode());
                    attrs.add(attr);
                }
                needsRequestMdgAttrMapper.insertBatchSomeColumn(attrs);
            }
        }
    }

    @Override
    public Boolean removeMdmProduct(String id) {
        esCnpcMdmProductMapper.deleteById(id);
        return true;
    }

    @Override
    public SAPageInfo<CnpcMdmProduct> getCnpcMdmProductPage(MdmProductEsQuery query) {
        SAPageInfo<CnpcMdmProduct> saPage = null;
        // 首页
        if ("0".equals(query.getNxtPage())) {
            saPage = esCnpcMdmProductMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            //鉴空
            if (CollectionUtils.isEmpty(saPage.getList())) {
                return new SAPageInfo<>();
            }
        } else if ("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())) {
            saPage = esCnpcMdmProductMapper.searchAfterPage(lambdaEsBuildWrapper(query), query.getNextSearchAfter(), query.getSize());
            if (CollUtil.isEmpty(saPage.getList())) {
                return saPage;
            }
            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage()) && saPage.getList().size() < query.getSize()) {
                // 设置当前页（只获取顶层数据）
                query.setNxtPage("0");
                saPage = esCnpcMdmProductMapper.searchAfterPage(lambdaEsBuildWrapper(query), null, query.getSize());
            }
        }
        if (null != saPage) {
            getList(saPage);
        }
        return saPage;
    }


    public void getList(SAPageInfo<CnpcMdmProduct> saPage) {
        if (!saPage.getList().isEmpty()) {
            List<CnpcMdmProduct> productList = saPage.getList();
            List<String> esIdList = productList.stream().map(CnpcMdmProduct::getId).collect(Collectors.toList());
            AdjustProcessStateQuery query = new AdjustProcessStateQuery();
            query.setMdmEsIds(esIdList);
            query.setNeAdjustBatchState(AdjustBatchStateEnum.STATE_FINISH.getCode());
            List<AdjustNeedsRequest> list = adjustNeedsRequestMapper.selectAdjustProcessState(query);
            Map<String, List<AdjustNeedsRequest>> map = list.stream().collect(Collectors.groupingBy(AdjustNeedsRequest::getMdmEsId));
            for (CnpcMdmProduct product : productList) {
                getMdgJson(product);
                List<AdjustNeedsRequest> requests = map.get(product.getId());
                if (CollectionUtils.isNotEmpty(requests)) {
                    AdjustNeedsRequest next = requests.get(0);
                    if (AdjustNeedRequestEnum.STATE_UNCOMMITTED.getCode().equals(next.getSubmitState())) {
                        product.setAdjustProcessState(AdjustProcessStateEnum.NOT_ADJUST.getCode());
                    } else {
                        product.setAdjustProcessState(AdjustProcessStateEnum.ADJUST.getCode());
                    }
                }
            }
        }
    }

    /**
     * 处理mdg特性展示
     * @param product p
     */
    private void getMdgJson(CnpcMdmProduct product){
        if(CharSequenceUtil.isBlank(product.getMdgCategoryAttributiveJson())){
            return;
        }
        String jsonStr = product.getMdgCategoryAttributiveJson();
        JSONArray jsonArray = JSON.parseArray(jsonStr);
        if(CollUtil.isEmpty(jsonArray)){
            return;
        }
        List<AttributiveValueMember> members = new ArrayList<>();
        for (Object o : jsonArray) {
            JSONObject jsonObject = (JSONObject) o;
            AttributiveValueMember attrValueMember = new AttributiveValueMember();
            BeanUtil.copyProperties(jsonObject, attrValueMember);
            members.add(attrValueMember);
        }
        product.setMdgAttributiveValueMemberList(members);
    }

    @Override
    public List<CnpcMdmProductExcelVO> exportExcelList(MdmProductEsQuery query) {
        LambdaEsQueryWrapper<CnpcMdmProduct> wrapper = lambdaEsBuildWrapper(query);
        //编码 分类编码名称模糊查询
        wrapper.size(4000);
        wrapper.orderByDesc(CnpcMdmProduct::getCreatedTime);
        SAPageInfo<CnpcMdmProduct> saPage = null;
        saPage = esCnpcMdmProductMapper.searchAfterPage(wrapper, null, 4000);
        //获取dict数据
        Map<String, String> dictMap = dictService.getDictMap(StandardCommodityConstant.DELISTING_REMARK);
        //遍历组装
        List<CnpcMdmProductExcelVO> excelVoList = new ArrayList<>();
        int sort = 1;
        if (CollectionUtils.isEmpty(saPage.getList())) {
            return new ArrayList<>();
        } else {
            for (CnpcMdmProduct productPrice : saPage.getList()) {
                CnpcMdmProductExcelVO ev = new CnpcMdmProductExcelVO();
                BeanUtil.copyProperties(productPrice, ev);
                setShelfProperty(dictMap, ev);
                ev.setSort(sort);
                //冻结标识
                if(CharSequenceUtil.isNotBlank(ev.getAlphaWhetherFreeze())){
                    if("1".equals(ev.getAlphaWhetherFreeze())){
                        ev.setAlphaWhetherFreeze("是");
                    }
                    if("0".equals(ev.getAlphaWhetherFreeze())){
                        ev.setAlphaWhetherFreeze("否");
                    }
                }
                excelVoList.add(ev);
                sort++;
            }
        }
        for (int i = 1; i < saPage.getPages(); i++) {
            saPage = esCnpcMdmProductMapper.searchAfterPage(wrapper, saPage.getNextSearchAfter(), 4000);
            for (CnpcMdmProduct productPrice : saPage.getList()) {
                CnpcMdmProductExcelVO ev = new CnpcMdmProductExcelVO();
                BeanUtil.copyProperties(productPrice, ev);
                setShelfProperty(dictMap, ev);
                ev.setSort(sort);
                //冻结标识
                if(CharSequenceUtil.isNotBlank(ev.getAlphaWhetherFreeze())){
                    if("1".equals(ev.getAlphaWhetherFreeze())){
                        ev.setAlphaWhetherFreeze("是");
                    }
                    if("0".equals(ev.getAlphaWhetherFreeze())){
                        ev.setAlphaWhetherFreeze("否");
                    }
                }
                excelVoList.add(ev);
                sort++;
            }
        }
        return excelVoList;
    }

    /**
     * 商品属性中上下架字段数字转中文
     *
     * @param excelVo 商品
     */
    public void setShelfProperty(Map<String, String> dictMap, CnpcMdmProductExcelVO excelVo) {
        excelVo.setState(ShelfStateEnum.getDescByCode(excelVo.getState()));
        if (StringUtils.isNotBlank(excelVo.getRemoveRemark())) {
            excelVo.setRemoveRemark(dictMap.get(excelVo.getRemoveRemark()));
        }
    }

    @Override
    public MdmProductImportResult importMdmProduct(String importBatchCode, String importBatchName, String fileUrl, String fileName, ExcelImportResult<CnpcMdmProductImport> result) {
        //校验
        int count = productImportBatchMapper.selectCount(Wrappers.<ProductImportBatch>lambdaQuery()
                .eq(ProductImportBatch::getImportBatchCode, importBatchCode)
                .or()
                .eq(ProductImportBatch::getImportBatchName, importBatchName)
        );
        if (count > 0) {
            throw new ValidateCodeException("导入批次号和名称与现有记录重复");
        }

        //导入结果
        MdmProductImportResult importResult = new MdmProductImportResult();
        //获取项目信息
        List<CnpcMdmProductImport> list = result.getList();
        //校验失败记录
        List<CnpcMdmProductImport> failList = result.getFailList();
        //错误信息
        List<CnpcMdmProductImport> finalFailList = new ArrayList<>(failList);
        if (ObjectUtil.isEmpty(list)) {
            importResult.setSuccessSize(list.size());
            importResult.setSuccessList(list);
            //设置失败记录数
            importResult.setFailSize(finalFailList.size());
            //失败集合
            importResult.setErrorList(finalFailList);
            //处理错误数据
            ProductImportBatch productImportBatch = new ProductImportBatch();
            productImportBatch.setImportBatchCode(importBatchCode);
            productImportBatch.setImportBatchName(importBatchName);
            productImportBatch.setFileUrl(fileUrl);
            productImportBatch.setFileName(fileName);
            productImportBatch.setStatus("1");
            productImportBatch.setSuccessSize(0);
            productImportBatch.setFailSize(finalFailList.size());
            productImportBatchMapper.insert(productImportBatch);
            insertErrorMsg(importBatchCode, finalFailList);
            return importResult;
        }

        //查询关联数据
        List<CnpcMdmProduct> productExistList = esCnpcMdmProductMapper.selectList(EsWrappers.lambdaQuery(CnpcMdmProduct.class)
                //cnpcProductCode码与名称
                .and(wq -> wq.in(CnpcMdmProduct::getCnpcProductCode, list.stream().map(CnpcMdmProductImport::getCnpcProductCode).collect(Collectors.toList()))
                        .or().in(CnpcMdmProduct::getProdInfoName, list.stream().map(CnpcMdmProductImport::getProdInfoName).collect(Collectors.toList()))
                )
        );
        //初始化条件
        List<String> cnpcCodes = new ArrayList<>();
        List<String> prodInfoNames = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(productExistList)) {
            cnpcCodes = productExistList.stream().map(CnpcMdmProduct::getCnpcProductCode).collect(Collectors.toList());
            prodInfoNames = productExistList.stream().map(this::buildDescription).collect(Collectors.toList());
        }
        //分组并统计重复次数
        Map<String, Long> cnpcCountMap = list.stream().collect(Collectors.groupingBy(CnpcMdmProductImport::getCnpcProductCode, Collectors.counting()));
        Map<String, Long> nameCountMap = list.stream().collect(Collectors.groupingBy(this::buildDescriptionImport, Collectors.counting()));
        //遍历校验是否与现有数据冲突
        for (CnpcMdmProductImport ev : list) {
            //校验
            dealErrorMsg(ev, cnpcCodes, prodInfoNames, cnpcCountMap, nameCountMap);
        }
        //成功数据
        importResult.setSuccessSize(0);
        List<CnpcMdmProductImport> successList = list.stream().filter(l -> CharSequenceUtil.isBlank(l.getErrorMsg())).collect(Collectors.toList());
        importResult.setSuccessList(successList);
        if (ObjectUtil.isNotEmpty(successList)) {
            dealSuccessList(importResult, successList);
        }

        //过滤有问题的数据
        finalFailList.addAll(list.stream().filter(l -> CharSequenceUtil.isNotBlank(l.getErrorMsg())).collect(Collectors.toList()));
        //校验是否存在校验失败数据
        if (CollUtil.isNotEmpty(finalFailList)) {
            //遍历查询推送,获取失败记录
            List<CnpcMdmProductImport> queryFailList = finalFailList.stream()
                    .filter(s -> StringUtils.isNotBlank(s.getErrorMsg())).collect(Collectors.toList());
            //按序号排序
            queryFailList = queryFailList.stream().sorted(Comparator.comparing(CnpcMdmProductImport::getRowNum)).collect(Collectors.toList());
            //设置失败记录数
            importResult.setFailSize(finalFailList.size());
            //失败集合
            importResult.setErrorList(queryFailList);
            //处理错误数据
            ProductImportBatch productImportBatch = new ProductImportBatch();
            productImportBatch.setImportBatchCode(importBatchCode);
            productImportBatch.setImportBatchName(importBatchName);
            productImportBatch.setFileUrl(fileUrl);
            productImportBatch.setFileName(fileName);
            productImportBatch.setSuccessSize(successList.size());
            productImportBatch.setFailSize(finalFailList.size());
            productImportBatchMapper.insert(productImportBatch);
            insertErrorMsg(importBatchCode, finalFailList);
        }
        return importResult;
    }

    @Override
    public void importMdmProductAsync(MultipartFile upload, String importBatchCode, String importBatchName, String fileUrl, String fileName) {
        String username = SecurityUtils.getUser().getUsername();

        // 1. 整体校验
        validateImportBatch(importBatchCode, importBatchName);

        // 2. 插入导入记录
        ProductImportBatch productImportBatch = createImportBatchRecord(importBatchCode, importBatchName, fileUrl, fileName);
        // 获取访问令牌 - 使用更通用的方式
        SecurityContext securityContext = SecurityContextHolder.getContext();
        String accessToken = ShopUserAsyncUtil.getAccessTokenFromContext(securityContext);
        // 3. 开启异步线程导入数据
        CompletableFuture.runAsync(() -> {
            log.info("子线程【{}】开始执行导入mdm标准商品库的【{}】文件", Thread.currentThread().getName(), fileName);
            ShopUserAsyncUtil.setThreadAuth(securityContext, accessToken);
            Long importBatchId = productImportBatch.getId();
            String batchCode = productImportBatch.getImportBatchCode();
            LocalDateTime createdTime = productImportBatch.getCreatedTime();

            try (InputStream inputStream = upload.getInputStream()) {
                // 使用EasyExcel进行读取，注册分页读取监听器
                EasyExcelFactory.read(inputStream, CnpcMdmProductImport.class, new ExcelBatchReadListener<CnpcMdmProductImport>(dataList -> {
                    ThreadUtil.sleep(1000);
                    List<CnpcMdmProduct> successDataList = new ArrayList<>();
                    List<MdmProductImportErrorMsg> errorDataList = new ArrayList<>();

                    // 数据校验与分类处理
                    processData(dataList, successDataList, errorDataList, batchCode, createdTime, username);

                    // 数据存储
                    saveData(successDataList, errorDataList, importBatchId);
                })).sheet().doRead();
            } catch (IOException e) {
                log.error("读取Excel文件出现异常", e);
                throw new ValidateCodeException("读取Excel文件出现异常: " + e.getMessage());
            } finally {
                // 更新导入记录信息表状态为已结束
                updateImportBatchStatus(importBatchId);
            }
        }, customThreadPool);
    }

    private void validateImportBatch(String importBatchCode, String importBatchName) {
        int count = productImportBatchMapper.selectCount(Wrappers.<ProductImportBatch>lambdaQuery()
                .eq(ProductImportBatch::getImportBatchCode, importBatchCode)
                .or()
                .eq(ProductImportBatch::getImportBatchName, importBatchName)
        );
        if (count > 0) {
            throw new ValidateCodeException("导入批次号和名称与现有记录重复");
        }
    }

    private ProductImportBatch createImportBatchRecord(String importBatchCode, String importBatchName, String fileUrl, String fileName) {
        ProductImportBatch productImportBatch = new ProductImportBatch();
        productImportBatch.setImportBatchCode(importBatchCode);
        productImportBatch.setImportBatchName(importBatchName);
        productImportBatch.setFileUrl(fileUrl);
        productImportBatch.setFileName(fileName);
        productImportBatch.setStatus("0");
        productImportBatch.setSuccessSize(0);
        productImportBatch.setFailSize(0);
        productImportBatchMapper.insert(productImportBatch);
        return productImportBatch;
    }

    private void processData(List<CnpcMdmProductImport> dataList, List<CnpcMdmProduct> successDataList, List<MdmProductImportErrorMsg> errorDataList, String batchCode, LocalDateTime createdTime, String username) {
        // 需要删除的行号标识
        Set<Integer> dataListRemoveSet = new HashSet<>();

        // 1-1 必填项校验
        performRequiredFieldCheck(dataList, dataListRemoveSet, errorDataList, batchCode, createdTime, username);

        // 过滤出校验不通过的数据，剩余的继续下一步校验
        if (CollectionUtils.isNotEmpty(dataListRemoveSet)) {
            dataList = dataList.stream().filter(o -> !dataListRemoveSet.contains(o.getRowNum())).collect(Collectors.toList());
        }

        // 1-2 其他校验
        mdmProductDataFilteringHandler(dataList, successDataList, errorDataList, batchCode, createdTime, username);

        //校验提报单位信息
        validSubmitUnit(successDataList, errorDataList, batchCode, createdTime, username);
    }

    private void performRequiredFieldCheck(List<CnpcMdmProductImport> dataList, Set<Integer> dataListRemoveSet, List<MdmProductImportErrorMsg> errorDataList, String batchCode, LocalDateTime createdTime, String username) {
        for (int i = 0; i < dataList.size(); i++) {
            // 设置唯一标识(行号)，校验时使用确认数据唯一性
            dataList.get(i).setRowNum(i + 1);
            // 将商品属性中null的值设置为""，不能出现null的情况，否则es聚合查询无效
            productAttrNullSetEmptyStr(dataList.get(i));

            StringBuilder errorMsg = new StringBuilder();
            // 导入必填校验
            nonnullCheck(dataList.get(i), errorMsg);
            if (errorMsg.length() > 0) {
                // 校验不通过
                MdmProductImportErrorMsg importErrorMsg = new MdmProductImportErrorMsg();
                BeanUtil.copyProperties(dataList.get(i), importErrorMsg);
                importErrorMsg.setImportBatchCode(batchCode);
                importErrorMsg.setImportErrorMsg(errorMsg.toString());
                importErrorMsg.setCreatedBy(username);
                importErrorMsg.setCreatedTime(createdTime);
                errorDataList.add(importErrorMsg);
                dataListRemoveSet.add(i + 1);
            }
        }
    }

    private void saveData(List<CnpcMdmProduct> successDataList, List<MdmProductImportErrorMsg> errorDataList, Long importBatchId) {
        if (CollectionUtils.isNotEmpty(successDataList)) {
            // 20250222修改成根据26码(mdmCode)为依据，不存在则新增，如果存在则更新所有信息(包含a码和商品信息)
            Map<String, String> productMap = getProductMap(successDataList);
            List<CnpcMdmProduct> inserts = new ArrayList<>();
            List<CnpcMdmProduct> updates = new ArrayList<>();
            classifyData(successDataList, productMap, inserts, updates);

            // 保存成功数据
            saveSuccessData(inserts, updates);
            // 保存发布批次(导入的发布批次)
            addProductImportPublishBatch(inserts, updates);
            // 更新导入成功数量
            updateSuccessSize(importBatchId, successDataList.size());
        }
        if (CollectionUtils.isNotEmpty(errorDataList)) {
            // 保存失败数据
            esMdmProductImportErrorMsgMapper.insertBatch(errorDataList);
            // 更新导入失败数量
            updateFailSize(importBatchId, errorDataList.size());
        }
    }

    private Map<String, String> getProductMap(List<CnpcMdmProduct> successDataList) {
        List<CnpcMdmProduct> cnpcMdmProducts = new ArrayList<>();
        List<String> cnpcCodes = successDataList.stream().map(CnpcMdmProduct::getCnpcProductCode).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(cnpcCodes)) {
            cnpcMdmProducts = esCnpcMdmProductMapper.selectList(
                    EsWrappers.lambdaQuery(CnpcMdmProduct.class)
                            .in(CnpcMdmProduct::getCnpcProductCode, cnpcCodes)
            );
        }
        return cnpcMdmProducts.stream()
                .collect(Collectors.toMap(
                        CnpcMdmProduct::getCnpcProductCode,
                        CnpcMdmProduct::getId,
                        (existing, replacement) -> existing, // 处理键冲突的策略
                        HashMap::new // 指定 Map 的具体实现类
                ));
    }

    private void classifyData(List<CnpcMdmProduct> successDataList, Map<String, String> productMap, List<CnpcMdmProduct> inserts, List<CnpcMdmProduct> updates) {
        successDataList.forEach(o -> {
            if (productMap.containsKey(o.getCnpcProductCode())) {
                o.setUpdatedTime(LocalDateTime.now());
                o.setId(productMap.get(o.getCnpcProductCode()));
                updates.add(o);
            } else {
                o.setCreatedTime(LocalDateTime.now());
                inserts.add(o);
            }
        });
    }

    private void saveSuccessData(List<CnpcMdmProduct> inserts, List<CnpcMdmProduct> updates) {
        if (CollectionUtils.isNotEmpty(inserts)) {
            esCnpcMdmProductMapper.insertBatch(inserts);
        }
        if (CollectionUtils.isNotEmpty(updates)) {
            esCnpcMdmProductMapper.updateBatchByIds(updates);
        }
    }

    private void addProductImportPublishBatch(List<CnpcMdmProduct> inserts, List<CnpcMdmProduct> updates) {
        List<CnpcMdmProduct> allProducts = new ArrayList<>();
        allProducts.addAll(inserts);
        allProducts.addAll(updates);
        if (CollectionUtils.isEmpty(allProducts)) {
            return;
        }
        //对导入数据按发布code进行分组，并保存发布批次
        Map<String, List<CnpcMdmProduct>> publishBatchIdMap = allProducts.stream().collect(Collectors.groupingBy(CnpcMdmProduct::getPublishBatchCode));
        Map<String, String> publishBatchCodeAndNameMap = new HashMap<>();
        publishBatchIdMap.forEach((publishBatchCode, importMdmList) -> {
            if (!publishBatchCodeAndNameMap.containsKey(publishBatchCode)) {
                for (CnpcMdmProduct cnpcMdmProduct : importMdmList) {
                    if (StringUtils.isNotBlank(cnpcMdmProduct.getPublishBatchName())) {
                        publishBatchCodeAndNameMap.put(publishBatchCode, cnpcMdmProduct.getPublishBatchName());
                        break;
                    }
                }
            }
        });
        //1.插入发布批次信息
        insertImportPublishBatch(publishBatchIdMap, publishBatchCodeAndNameMap);
        //2.查询发布批次现有的商品信息
        insertImportPublishBatchProductMap(publishBatchIdMap, publishBatchCodeAndNameMap);
    }

    public void insertImportPublishBatch(Map<String, List<CnpcMdmProduct>> publishBatchIdMap, Map<String, String> publishBatchCodeAndNameMap) {
        Set<String> importPublishBatchCodes = new HashSet<>(publishBatchIdMap.keySet());
        //查询现有的发布批次
        List<ProductImportPublishBatch> currentImportPublishBatches = productImportPublishBatchService.list(Wrappers.<ProductImportPublishBatch>lambdaQuery()
                .in(ProductImportPublishBatch::getImportPublishBatchCode, importPublishBatchCodes)
        );
        Set<String> currentPublishBatchCodes = currentImportPublishBatches.stream().map(ProductImportPublishBatch::getImportPublishBatchCode).collect(Collectors.toSet());
        //导入批次删除已存在的发布批次
        importPublishBatchCodes.removeAll(currentPublishBatchCodes);
        List<ProductImportPublishBatch> insertImportPublishBatches = new ArrayList<>();
        for (String importPublishBatchCode : importPublishBatchCodes) {
            ProductImportPublishBatch insert = new ProductImportPublishBatch();
            insert.setImportPublishBatchCode(importPublishBatchCode);
            insert.setImportPublishBatchName(publishBatchCodeAndNameMap.get(importPublishBatchCode));
            insert.setCreatedByFullName(SecurityUtils.getUser().getFullname());
            insertImportPublishBatches.add(insert);
        }
        //插入发布批次
        if (CollectionUtils.isNotEmpty(insertImportPublishBatches)) {
            productImportPublishBatchService.saveBatch(insertImportPublishBatches);
        }
    }

    public void insertImportPublishBatchProductMap(Map<String, List<CnpcMdmProduct>> publishBatchIdMap,Map<String, String> publishBatchCodeAndNameMap){
        List<ProductImportPublishBatchMap> currentMapList = productImportPublishBatchMapService.list(Wrappers.<ProductImportPublishBatchMap>lambdaQuery()
                .in(ProductImportPublishBatchMap::getImportPublishBatchCode, publishBatchIdMap.keySet())
        );
        //对现有的商品信息进行分组
        Map<String, Set<String>> currentBatchCodeIdSet = currentMapList.stream().collect(Collectors.groupingBy(
                ProductImportPublishBatchMap::getImportPublishBatchCode,
                Collectors.mapping(
                        ProductImportPublishBatchMap::getMdmEsId,
                        Collectors.toSet()
                )
        ));
        List<ProductImportPublishBatchMap> insertMapList = new ArrayList<>();
        //对导入的数据移除
        publishBatchIdMap.forEach((publishBatchCode, importMdmEsIdList) -> {
            Set<String> currentMdmEsIdSet = currentBatchCodeIdSet.get(publishBatchCode);
            Set<String> importMdmEsIdSet = importMdmEsIdList.stream().map(CnpcMdmProduct::getId).collect(Collectors.toSet());
            if (currentMdmEsIdSet != null) {
                importMdmEsIdSet.removeAll(currentMdmEsIdSet);
            }
            if (CollectionUtils.isEmpty(importMdmEsIdSet)) {
                return;
            }
            for (String importMdmEsId : importMdmEsIdSet) {
                ProductImportPublishBatchMap insert = new ProductImportPublishBatchMap();
                insert.setImportPublishBatchCode(publishBatchCode);
                insert.setImportPublishBatchName(publishBatchCodeAndNameMap.get(publishBatchCode));
                insert.setMdmEsId(importMdmEsId);
                insert.setDelFlag(0);
                insert.setRevision(0);
                insert.setCreatedByFullName(SecurityUtils.getUser().getFullname());
                insertMapList.add(insert);
            }
        });
        if (CollectionUtils.isNotEmpty(insertMapList)) {
            productImportPublishBatchMapService.saveBatch(insertMapList);
        }
    }


    private void updateSuccessSize(Long importBatchId, int size) {
        LambdaUpdateWrapper<ProductImportBatch> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ProductImportBatch::getId, importBatchId);
        updateWrapper.setSql("success_size = success_size + " + size);
        productImportBatchMapper.update(null, updateWrapper);
    }

    private void updateFailSize(Long importBatchId, int size) {
        LambdaUpdateWrapper<ProductImportBatch> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ProductImportBatch::getId, importBatchId);
        updateWrapper.setSql("fail_size = fail_size + " + size);
        productImportBatchMapper.update(null, updateWrapper);
    }

    private void updateImportBatchStatus(Long importBatchId) {
        LambdaUpdateWrapper<ProductImportBatch> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ProductImportBatch::getId, importBatchId);
        updateWrapper.set(ProductImportBatch::getStatus, "1");
        updateWrapper.set(ProductImportBatch::getImportEndTime, LocalDateTime.now());
        productImportBatchMapper.update(null, updateWrapper);
    }

    /**
     * 商品属性null设置为""
     *
     * @param cnpcMdmProductImport
     */
    private void productAttrNullSetEmptyStr(CnpcMdmProductImport cnpcMdmProductImport) {
        Class<?> clazz = cnpcMdmProductImport.getClass();
        // 获取类的所有方法
        Method[] methods = clazz.getMethods();
        for (Method method : methods) {
            // 检查是否为getter方法
            if (method.getName().startsWith("get") && method.getParameterCount() == 0) {
                try {
                    // 调用getter方法获取属性值
                    Object value = method.invoke(cnpcMdmProductImport);
                    if (value == null) {
                        // 构建对应的setter方法名
                        String setterName = "set" + method.getName().substring(3);
                        // 获取setter方法
                        Method setter = clazz.getMethod(setterName, String.class);
                        // 调用setter方法设置为空字符串
                        setter.invoke(cnpcMdmProductImport, "");
                    }
                } catch (Exception e) {
                    log.error("productAttrNullSetEmptyStr is error", e);
                }
            }
        }
    }

    /**
     * mdm标准商品导入时过滤
     *
     * @param dataList        待处理数据
     * @param successDataList 成功待插入数据
     * @param errorDataList   错误数据
     * @param importBatchCode 导入批次编号
     * @param importDate      导入日期
     * @param username        创建人
     */
    private void mdmProductDataFilteringHandler(List<CnpcMdmProductImport> dataList, List<CnpcMdmProduct> successDataList, List<MdmProductImportErrorMsg> errorDataList, String importBatchCode, LocalDateTime importDate, String username) {
        // 提取重复数据检测逻辑
        Set<String> duplicateCnpcCodeSet = findDuplicates(dataList, CnpcMdmProductImport::getCnpcProductCode);
        Set<String> duplicateRecordCodeSet = findDuplicates(dataList, CnpcMdmProductImport::getPurchaseRecordCode);

        // 提取已存在数据查询逻辑
//        //提报单号
//        Set<String> duplicateExistingRecordCodeSet = findExistingData(dataList, CnpcMdmProductImport::getPurchaseRecordCode, CnpcMdmProduct::getPurchaseRecordCode);
//        //cnpc商品编码
//        Set<String> duplicateExistingCnpcCodeSet = findExistingDataCnpcCode(dataList, CnpcMdmProductImport::getCnpcProductCode, CnpcMdmProduct::getCnpcProductCode);

        //获取下架原因dict数据
        Map<String, String> dictMap = dictService.getDictLabelMap(StandardCommodityConstant.DELISTING_REMARK);

        for (CnpcMdmProductImport data : dataList) {
            StringBuilder errorMsg = new StringBuilder();

            // 检查重复数据
            checkDuplicate(data.getCnpcProductCode(), duplicateCnpcCodeSet, errorMsg, "商品编码（CNPC）与导入数据存在重复；");
            if (CharSequenceUtil.isNotBlank(data.getPurchaseRecordCode())) {
                checkDuplicate(data.getPurchaseRecordCode(), duplicateRecordCodeSet, errorMsg, "商品提报单号与导入数据存在重复；");
//                // 检查已存在数据
//                checkDuplicate(data.getPurchaseRecordCode(), duplicateExistingRecordCodeSet, errorMsg, "商品提报单号与现有商品提报单号重复；");
//                // 检查已存在cnpc商品编码数据
//                checkDuplicate(data.getCnpcProductCode(), duplicateExistingCnpcCodeSet, errorMsg, "商品编码（cnpc）与现有商品编码重复；");
            }

            if (errorMsg.length() > 0) {
                // 校验不通过
                MdmProductImportErrorMsg importErrorMsg = new MdmProductImportErrorMsg();
                BeanUtil.copyProperties(data, importErrorMsg);
                importErrorMsg.setImportBatchCode(importBatchCode);
                importErrorMsg.setImportErrorMsg(errorMsg.toString());
                importErrorMsg.setCreatedBy(username);
                importErrorMsg.setCreatedTime(importDate);
                errorDataList.add(importErrorMsg);
            } else {
                // 校验通过
                CnpcMdmProduct cnpcMdmProduct = new CnpcMdmProduct();
                BeanUtil.copyProperties(data, cnpcMdmProduct);
                String standardPrice = data.getStandardPrice();
                try {
                    standardPrice = standardPrice.replace(",", "").replace("，", "");
                    cnpcMdmProduct.setStandardPrice(new BigDecimal(standardPrice));
                    descConvertCode(dictMap, cnpcMdmProduct);
                    cnpcMdmProduct.setCreatedTime(LocalDateTime.now());
                    cnpcMdmProduct.setUpdatedTime(LocalDateTime.now());
                    successDataList.add(cnpcMdmProduct);
                } catch (NumberFormatException e) {
                    log.error("基准价格式错误，类型转换失败", e);
                    // 校验不通过
                    MdmProductImportErrorMsg importErrorMsg = new MdmProductImportErrorMsg();
                    BeanUtil.copyProperties(data, importErrorMsg);
                    importErrorMsg.setImportBatchCode(importBatchCode);
                    importErrorMsg.setImportErrorMsg("基准价格式错误，类型转换失败；");
                    importErrorMsg.setCreatedBy(username);
                    importErrorMsg.setCreatedTime(importDate);
                    errorDataList.add(importErrorMsg);
                }
            }
        }
    }

    /**
     * 导入数据中的中文转换为code
     */
    public void descConvertCode(Map<String, String> dictMap, CnpcMdmProduct cnpcMdmProduct) {
        cnpcMdmProduct.setState(ShelfStateEnum.getCodeByDesc(cnpcMdmProduct.getState()));
        if (StringUtils.isNotBlank(cnpcMdmProduct.getRemoveRemark())) {
            cnpcMdmProduct.setRemoveRemark(dictMap.get(cnpcMdmProduct.getRemoveRemark()));
        }

    }

    private Set<String> findDuplicates(List<CnpcMdmProductImport> dataList, Function<CnpcMdmProductImport, String> keyExtractor) {
        Map<String, Long> countMap = dataList.stream()
                .map(keyExtractor)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return countMap.entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }

    private Set<String> findExistingData(List<CnpcMdmProductImport> dataList, Function<CnpcMdmProductImport, String> importKeyExtractor, SFunction<CnpcMdmProduct, String> existingKeyExtractor) {
        List<String> keys = dataList.stream()
                .map(importKeyExtractor)
                .distinct()
                .collect(Collectors.toList());
        List<CnpcMdmProduct> existingDataList = esCnpcMdmProductMapper.selectList(
                EsWrappers.lambdaQuery(CnpcMdmProduct.class)
                        .in(existingKeyExtractor, keys)
        );
        return existingDataList.stream()
                .map(CnpcMdmProduct::getPurchaseRecordCode) // 根据实际情况修改
                .collect(Collectors.toSet());
    }

    private Set<String> findExistingDataCnpcCode(List<CnpcMdmProductImport> dataList, Function<CnpcMdmProductImport, String> importKeyExtractor, SFunction<CnpcMdmProduct, String> existingKeyExtractor) {
        List<String> keys = dataList.stream()
                .map(importKeyExtractor)
                .distinct()
                .collect(Collectors.toList());
        List<CnpcMdmProduct> existingDataList = esCnpcMdmProductMapper.selectList(
                EsWrappers.lambdaQuery(CnpcMdmProduct.class)
                        .in(existingKeyExtractor, keys)
        );
        return existingDataList.stream()
                .map(CnpcMdmProduct::getCnpcProductCode) // 根据实际情况修改
                .collect(Collectors.toSet());
    }

    private void checkDuplicate(String value, Set<String> duplicateSet, StringBuilder errorMsg, String errorMessage) {
        if (CollectionUtils.isNotEmpty(duplicateSet) && duplicateSet.contains(value)) {
            errorMsg.append(errorMessage);
        }
    }

    /**
     * 非空校验
     *
     * @param data
     * @param errorMsg
     */
    private void nonnullCheck(CnpcMdmProductImport data, StringBuilder errorMsg) {
        // 物资分类
        if (StringUtils.isBlank(data.getMaterialClass())) {
            errorMsg.append("物资分类不能为空;");
        }
//        // 分类编码
//        if (StringUtils.isBlank(data.getMdmCatCode())) {
//            errorMsg.append("分类编码不能为空;");
//        }
//        // 分类名称
//        if (StringUtils.isBlank(data.getMdmCatName())) {
//            errorMsg.append("分类名称不能为空;");
//        }
        // 商品名称
        if (StringUtils.isBlank(data.getProdInfoName())) {
            errorMsg.append("商品名称不能为空;");
        }
        // 所属品牌
        if (StringUtils.isBlank(data.getProdInfoBrand())) {
            errorMsg.append("所属品牌不能为空;");
        }
        // 计量单位
        if (StringUtils.isBlank(data.getProdInfoUnit())) {
            errorMsg.append("计量单位不能为空;");
        }
        // 物料编码
        if (StringUtils.isBlank(data.getCnpcProductCode())) {
            errorMsg.append("商品编码（CNPC）不能为空;");
        }
        // A码物料编码
        if (StringUtils.isBlank(data.getMdgSku())) {
            errorMsg.append("A码不能为空;");
        }
        // 提报单号
//        if (StringUtils.isBlank(data.getPurchaseRecordCode())) {
//            errorMsg.append("提报单号不能为空;");
//        }
        // 提报单号
//        if (StringUtils.isBlank(data.getEvaluationBatchCode())) {
//            errorMsg.append("评审批次号不能为空;");
//        }
        //发布批次code
        if (StringUtils.isBlank(data.getPublishBatchCode())) {
            errorMsg.append("发布批次code不能为空;");
        }
        //发布批次名称
        if (StringUtils.isBlank(data.getPublishBatchName())) {
            errorMsg.append("发布批次名称不能为空;");
        }
    }

    @Override
    public List<CnpcMdmProductErrorImportVO> getErrorImportByBatchCode(String importBatchCode) {
        SearchSourceBuilder builder = new SearchSourceBuilder();
        builder.query(QueryBuilders.termQuery("importBatchCode.keyword", importBatchCode));
        List<SearchHit> searchHits;
        try {
            searchHits = esCommonQueryService.scrollQuery(StandardCommodityConstant.ES_INDEX_IMPORT_ERROR_MSG, builder, 3, 5000);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题导出失败，请重试！");
        }

        if (ObjectUtil.isEmpty(searchHits)) {
            return new ArrayList<>();
        }
        List<CnpcMdmProductErrorImportVO> importVoList = new ArrayList<>();
        int sort = 1;
        for (SearchHit searchHit : searchHits) {
            Object errorMsg = searchHit.getSourceAsMap().get("importErrorMsg");
            String sourceAsString = searchHit.getSourceAsString();
            CnpcMdmProductErrorImportVO iv = JSON.parseObject(sourceAsString, CnpcMdmProductErrorImportVO.class);
            if (ObjectUtils.isNotEmpty(errorMsg)) {
                iv.setErrorMsg(errorMsg.toString());
            }
            iv.setRowNum(sort);
            importVoList.add(iv);
            sort++;
        }
        return importVoList;
    }

    /**
     * 根据商品属性查询mdm标准商品库中匹配的商品数据，并以提报单号（purchaseRecord）进行分组后返回
     *
     * @param needsRequestEsCheckDTOS 商品属性
     * @return key:提报单号，value:mdm标准商品库中商品信息
     */
    @Override
    public Map<String, List<CnpcMdmProduct>> queryMatchedDataByProperty(List<NeedsRequestEsCheckDTO> needsRequestEsCheckDTOS) {
        // 创建搜索请求对象
        SearchRequest searchRequest = new SearchRequest(StandardCommodityConstant.ES_INDEX_MDM_PRODUCT);

        // 构建查询源
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        // 构建 bool 查询
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 添加 should 子句，遍历多条创建多个or关系
        for (NeedsRequestEsCheckDTO checkDTO : needsRequestEsCheckDTOS) {
            // 构建es查询条件
            BoolQueryBuilder boolQueryBuilder = buildQueryBuilder(checkDTO);
            boolQuery.should(boolQueryBuilder);
        }
        searchSourceBuilder.size(5000);
        searchSourceBuilder.query(boolQuery);

        // 设置搜索请求的源
        searchRequest.source(searchSourceBuilder);

        // 执行搜索请求
        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.error("连接es网络请求失败！", e);
            throw new ValidateCodeException("连接es网络请求失败！");
        }

        // 处理响应结果
        return handleResponse(searchResponse, needsRequestEsCheckDTOS);

    }

    @Override
    public Boolean batchCnpcMdmProduct(CnpcMdmProductUpdateDTO cnpcMdmProductUpdateDTO) {
        //定义更新对象
        List<CnpcMdmProduct> cnpcMdmProducts = new ArrayList<>();
        //批量更新状态 下架0  上架1
        if (ObjectUtil.isNotEmpty(cnpcMdmProductUpdateDTO) && ObjectUtil.isNotEmpty(cnpcMdmProductUpdateDTO.getUpdateIds())) {
            //循环处理
            cnpcMdmProductUpdateDTO.getUpdateIds().forEach(e -> {
                CnpcMdmProduct cnpcMdmProduct = new CnpcMdmProduct();
                //设置ID
                cnpcMdmProduct.setId(e);
                //设置状态 0 下架 1
                cnpcMdmProduct.setState(cnpcMdmProductUpdateDTO.getState());
                //设置备注
                cnpcMdmProduct.setShelfStatusNotes(cnpcMdmProductUpdateDTO.getShelfStatusNotes() == null ? "" : cnpcMdmProductUpdateDTO.getShelfStatusNotes());
                //设置下架原因
                cnpcMdmProduct.setRemoveRemark(cnpcMdmProductUpdateDTO.getRemoveRemark() == null ? "" : cnpcMdmProductUpdateDTO.getRemoveRemark());
                cnpcMdmProducts.add(cnpcMdmProduct);
            });
            esCnpcMdmProductMapper.updateBatchByIds(cnpcMdmProducts);
        }
        UserOperationLog userOperationLog = new UserOperationLog();
        //构建操作对象
        buildUserOperationLog(userOperationLog, cnpcMdmProductUpdateDTO);
        //记录本次更新操作人
        userOperationLogMapper.insert(userOperationLog);
        return true;
    }

    private void buildUserOperationLog(UserOperationLog userOperationLog, CnpcMdmProductUpdateDTO cnpcMdmProductUpdateDTO) {
        //设置userID
        userOperationLog.setUserId(SecurityUtils.getUser().getId());
        //设置username
        userOperationLog.setUsername(SecurityUtils.getUser().getUsername());
        //设置状态
        userOperationLog.setStatus(cnpcMdmProductUpdateDTO.getState());
        //操作类型
        userOperationLog.setOperationType("更新");
        //操作表
        userOperationLog.setObjectType("商品标准库表");
        List<String> updateIds = cnpcMdmProductUpdateDTO.getUpdateIds();
        String updateIdsJson = JSONArray.toJSONString(updateIds);
        //操作的对象
        userOperationLog.setAfterData(updateIdsJson);
        //设置操作时间
        userOperationLog.setOperationTime(LocalDateTime.now());
    }

    private BoolQueryBuilder buildQueryBuilder(NeedsRequestEsCheckDTO checkDTO) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        // 物资分类
        addQueryCondition(boolQueryBuilder, "materialClass", checkDTO.getProdInfoGoodsType());
        // 分类编码
        addQueryCondition(boolQueryBuilder, "mdmCatCode", checkDTO.getProdInfoGoodsTypeCode());
        // 分类名称
        addQueryCondition(boolQueryBuilder, "mdmCatName", checkDTO.getProdInfoGoodsTypeName());
        // 商品名称
        addQueryCondition(boolQueryBuilder, "prodInfoName", checkDTO.getProdInfoName());
        // 品牌
        addQueryCondition(boolQueryBuilder, "prodInfoBrand", checkDTO.getProdInfoBrand());
        // 型号
        addQueryCondition(boolQueryBuilder, "prodInfoModel", checkDTO.getProdInfoModel());
        // 产品规格
        addQueryCondition(boolQueryBuilder, "prodInfoSpecifications", checkDTO.getProdInfoSpecifications());
        // 计量单位
        addQueryCondition(boolQueryBuilder, "prodInfoUnit", checkDTO.getProdInfoUnit());
        // 包装规格
        addQueryCondition(boolQueryBuilder, "prodInfoPackingSize", checkDTO.getProdInfoPackingSize());
        // 颜色
        addQueryCondition(boolQueryBuilder, "prodInfoColor", checkDTO.getProdInfoColor());
        // 可以继续添加其他属性的查询条件
        return boolQueryBuilder;
    }

    private void addQueryCondition(BoolQueryBuilder boolQueryBuilder, String field, Object value) {
        if (value != null) {
            boolQueryBuilder.must(QueryBuilders.termQuery(field + ".keyword", value));
        } else {
            boolQueryBuilder.must(QueryBuilders.boolQuery().mustNot(QueryBuilders.existsQuery(field)));
        }
    }

    private Map<String, List<CnpcMdmProduct>> handleResponse(SearchResponse searchResponse, List<NeedsRequestEsCheckDTO> needsRequestEsCheckDTOS) {
        // 商品属性与提报单号的映射
        // key: 商品属性拼接，value：List<需求提报单号>
        Map<String, List<String>> map = needsRequestEsCheckDTOS.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getProdInfoGoodsType() + o.getProdInfoGoodsTypeCode() + o.getProdInfoGoodsTypeName() + o.getProdInfoName() + o.getProdInfoBrand() + o.getProdInfoUnit(),
                        Collectors.mapping(NeedsRequestEsCheckDTO::getPurchaseRecord, Collectors.toList())
                ));

        Map<String, List<CnpcMdmProduct>> resultMap = new HashMap<>();
        SearchHit[] hits = searchResponse.getHits().getHits();
        if (null == hits) {
            // 无数据
            return resultMap;
        }
        for (SearchHit hit : hits) {
            String sourceAsString = hit.getSourceAsString();
            CnpcMdmProduct cnpcMdmProduct = JSON.parseObject(sourceAsString, CnpcMdmProduct.class);
            String prodAttr = cnpcMdmProduct.getMaterialClass() + cnpcMdmProduct.getMdmCatCode() + cnpcMdmProduct.getMdmCatName() + cnpcMdmProduct.getProdInfoName() + cnpcMdmProduct.getProdInfoBrand() + cnpcMdmProduct.getProdInfoUnit();
            if (map.containsKey(prodAttr)) {
                List<String> purchaseRecords = map.get(prodAttr);
                for (String purchaseRecord : purchaseRecords) {
                    resultMap.computeIfAbsent(purchaseRecord, k -> new ArrayList<>()).add(cnpcMdmProduct);
                }
            }
        }
        return resultMap;
    }

    private void insertErrorMsg(String importBatchCode, List<CnpcMdmProductImport> finalFailList) {
        LocalDateTime now = LocalDateTime.now();
        String username = SecurityUtils.getUser().getUsername();
        //异步执行
        CompletableFuture.runAsync(() -> {
            try {
                List<MdmProductImportErrorMsg> msgList = new ArrayList<>();
                //遍历
                finalFailList.forEach(f -> {
                    MdmProductImportErrorMsg errorMsg = new MdmProductImportErrorMsg();
                    BeanUtil.copyProperties(f, errorMsg);
                    errorMsg.setImportBatchCode(importBatchCode);
                    errorMsg.setImportErrorMsg(f.getErrorMsg());
                    errorMsg.setCreatedBy(username);
                    errorMsg.setCreatedTime(now);
                    msgList.add(errorMsg);
                });
                esMdmProductImportErrorMsgMapper.insertBatch(msgList);
                //更新结束时间
                productImportBatchMapper.update(null, Wrappers.<ProductImportBatch>lambdaUpdate()
                        .set(ProductImportBatch::getImportEndTime, LocalDateTime.now())
                        //状态已结束
                        .set(ProductImportBatch::getStatus, "1")
                        .eq(ProductImportBatch::getImportBatchCode, importBatchCode)
                );
            } catch (Exception e) {
                log.error("approveAuto runAsync - error:", e);
            }
        });
    }

    private String buildDescription(CnpcMdmProduct mpi) {
        StringBuilder sb = new StringBuilder();
        appendStr(sb, mpi.getMaterialClass());
        appendStr(sb, mpi.getMdmCatCode());
        appendStr(sb, mpi.getMdmCatName());
        appendStr(sb, mpi.getProdInfoName());
        appendStr(sb, mpi.getProdInfoBrand());
        appendStr(sb, mpi.getProdInfoModel());
        appendStr(sb, mpi.getProdInfoSpecifications());
        appendStr(sb, mpi.getProdInfoUnit());
        appendStr(sb, mpi.getProdInfoPackingSize());
        appendStr(sb, mpi.getProdInfoColor());
        appendStr(sb, mpi.getProdInfoWeight());
        appendStr(sb, mpi.getProdInfoMaterial());
        appendStr(sb, mpi.getProdInfoPower());
        appendStr(sb, mpi.getProdInfoVoltage());
        appendStr(sb, mpi.getProdInfoCapacity());
        appendStr(sb, mpi.getProdInfoOtherRequirements());
        return sb.toString();
    }

    private String buildDescriptionImport(CnpcMdmProductImport mpi) {
        StringBuilder sb = new StringBuilder();
        appendStr(sb, mpi.getMaterialClass());
        appendStr(sb, mpi.getMdmCatCode());
        appendStr(sb, mpi.getMdmCatName());
        appendStr(sb, mpi.getProdInfoName());
        appendStr(sb, mpi.getProdInfoBrand());
        appendStr(sb, mpi.getProdInfoModel());
        appendStr(sb, mpi.getProdInfoSpecifications());
        appendStr(sb, mpi.getProdInfoUnit());
        appendStr(sb, mpi.getProdInfoPackingSize());
        appendStr(sb, mpi.getProdInfoColor());
        appendStr(sb, mpi.getProdInfoWeight());
        appendStr(sb, mpi.getProdInfoMaterial());
        appendStr(sb, mpi.getProdInfoPower());
        appendStr(sb, mpi.getProdInfoVoltage());
        appendStr(sb, mpi.getProdInfoCapacity());
        appendStr(sb, mpi.getProdInfoOtherRequirements());
        return sb.toString();
    }

    private StringBuilder appendStr(StringBuilder sb, String str) {
        if (CharSequenceUtil.isNotBlank(str)) {
            sb.append(str);
        }
        sb.append(StrUtil.COMMA);
        return sb;
    }

    /**
     * 处理成功导入记录
     *
     * @param importResult 导入结果
     * @param successList  成功列表
     */
    private void dealSuccessList(MdmProductImportResult importResult, List<CnpcMdmProductImport> successList) {
        importResult.setSuccessSize(successList.size());
        //遍历组装
        List<CnpcMdmProduct> productList = new ArrayList<>();
        successList.forEach(s -> {
            CnpcMdmProduct cnpcMdmProduct = new CnpcMdmProduct();
            BeanUtil.copyProperties(s, cnpcMdmProduct);
            cnpcMdmProduct.setStandardPrice(new BigDecimal(s.getStandardPrice()));
            productList.add(cnpcMdmProduct);
        });
        esCnpcMdmProductMapper.insertBatch(productList);
    }

    /**
     * 处理错误信息
     *
     * @param ev          单条导入记录
     * @param mdmCodes    mdm列表
     * @param cnpcCountMap mdm重复计数
     * @param nameCountMap 名称重复计数
     */
    private void dealErrorMsg(CnpcMdmProductImport ev, List<String> mdmCodes, List<String> prodInfoNames, Map<String, Long> cnpcCountMap, Map<String, Long> nameCountMap) {
        //初始化错误描述
        StringBuilder errorMsg = new StringBuilder();
        String cnpcProductCode = ev.getCnpcProductCode();
        String prodInfoName = ev.getProdInfoName();
        //code和name都不能重复，且都不存在数据库
        if (mdmCodes.contains(cnpcProductCode)) {
            //设置错误信息
            errorMsg.append("当前商品cnpc商品编码与现有编码重复；");
        }
        if (prodInfoNames.contains(prodInfoName)) {
            //设置错误信息
            errorMsg.append("当前商品属性与现有商品属性重复；");
        }
        Long gCount = nameCountMap.get(prodInfoName);
        if (ObjectUtil.isNotNull(gCount) && gCount > 1) {
            errorMsg.append("与当前导入数据的商品属性重复；");
        }
        Long cnpcCount = cnpcCountMap.get(cnpcProductCode);
        if (ObjectUtil.isNotNull(cnpcCount) && cnpcCount > 1) {
            errorMsg.append("与当前导入数据的cnpc商品编码重复；");
        }
        ev.setErrorMsg(errorMsg.toString());
    }

    public LambdaEsQueryWrapper<CnpcMdmProduct> lambdaEsBuildWrapper(MdmProductEsQuery query) {
        LambdaEsQueryWrapper<CnpcMdmProduct> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.size(20);
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙
        if ("-1".equals(query.getNxtPage())) {
            wrapper.orderByAsc(CnpcMdmProduct::getId);
        } else {
            wrapper.orderByDesc(CnpcMdmProduct::getId);
        }
        if(CollUtil.isNotEmpty(query.getIds())){
            wrapper.in(CnpcMdmProduct::getId, query.getIds());
            return wrapper;
        }
        //编码 分类编码名称模糊查询
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPackageName()), CnpcMdmProduct::getPackageName, query.getPackageName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialClass()), CnpcMdmProduct::getMaterialClass, query.getMaterialClass());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getMdmCatCode()), CnpcMdmProduct::getMdmCatCode, query.getMdmCatCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdmCatName()), CnpcMdmProduct::getMdmCatName, query.getMdmCatName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoName()), CnpcMdmProduct::getProdInfoName, query.getProdInfoName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoBrand()), CnpcMdmProduct::getProdInfoBrand, query.getProdInfoBrand());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoModel()), CnpcMdmProduct::getProdInfoModel, query.getProdInfoModel());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoSpecifications()), CnpcMdmProduct::getProdInfoSpecifications, query.getProdInfoSpecifications());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoUnit()), CnpcMdmProduct::getProdInfoUnit, query.getProdInfoUnit());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoPackingSize()), CnpcMdmProduct::getProdInfoPackingSize, query.getProdInfoPackingSize());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoColor()), CnpcMdmProduct::getProdInfoColor, query.getProdInfoColor());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoWeight()), CnpcMdmProduct::getProdInfoWeight, query.getProdInfoWeight());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoMaterial()), CnpcMdmProduct::getProdInfoMaterial, query.getProdInfoMaterial());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoPower()), CnpcMdmProduct::getProdInfoPower, query.getProdInfoPower());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoVoltage()), CnpcMdmProduct::getProdInfoVoltage, query.getProdInfoVoltage());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoCapacity()), CnpcMdmProduct::getProdInfoCapacity, query.getProdInfoCapacity());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoOtherRequirements()), CnpcMdmProduct::getProdInfoOtherRequirements, query.getProdInfoOtherRequirements());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdInfoDescription()), CnpcMdmProduct::getProdInfoDescription, query.getProdInfoDescription());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getStandardPrice()), CnpcMdmProduct::getStandardPrice, query.getStandardPrice());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getState()), CnpcMdmProduct::getState, query.getState());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getMdmCode()), CnpcMdmProduct::getMdmCode, query.getMdmCode());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getBatchCode()), CnpcMdmProduct::getBatchCode, query.getBatchCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProdRemark()), CnpcMdmProduct::getProdRemark, query.getProdRemark());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPurchaseRecord()), CnpcMdmProduct::getPurchaseRecordCode, query.getPurchaseRecord());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getEvaluationBatchCode()), CnpcMdmProduct::getEvaluationBatchCode, query.getEvaluationBatchCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMdgSku()), CnpcMdmProduct::getMdgSku, query.getMdgSku());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getAlphaWhetherFreeze()), CnpcMdmProduct::getAlphaWhetherFreeze, query.getAlphaWhetherFreeze());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getCnpcProductCode()), CnpcMdmProduct::getCnpcProductCode, query.getCnpcProductCode());
        //发布批次号与发布批次名称
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPublishBatchCode()), CnpcMdmProduct::getPublishBatchCode, query.getPublishBatchCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPublishBatchName()), CnpcMdmProduct::getPublishBatchName, query.getPublishBatchName());
        //定价时间
        return wrapper;
    }

    /**
     * 校验提报单位
     * @param successDataList
     * @param errorDataList
     * @param importBatchCode
     * @param importDate
     * @param username
     */
    private void validSubmitUnit(List<CnpcMdmProduct> successDataList, List<MdmProductImportErrorMsg> errorDataList, String importBatchCode, LocalDateTime importDate, String username) {
        List<DepartmentMap> departmentMapList = remoteDepartmentMapService.getDepartmentMapList(new ArrayList<>(), SecurityConstants.FROM_IN).getData();
        List<CnpcMdmProduct> successDataListNew = new ArrayList<>(successDataList);
        successDataList.clear();
        for (CnpcMdmProduct cnpcMdmProduct : successDataListNew) {
            //校验提报单位信息
            if(StrUtil.isNotEmpty(cnpcMdmProduct.getSubmitUnitCode())){
                String[] submitUnitCodeArray = cnpcMdmProduct.getSubmitUnitCode().split("\\|");
                //校验提报单位是否存在
                List<DepartmentMap> departmentList = getDepartmentList(submitUnitCodeArray, departmentMapList);
                if(submitUnitCodeArray.length == departmentList.size()){
                    String relatedCode = departmentList.stream().map(DepartmentMap::getRelatedCode).collect(Collectors.joining("|"));
                    String deptAbbreviationName = departmentList.stream().map(DepartmentMap::getDeptAbbreviationName).collect(Collectors.joining("|"));
                    cnpcMdmProduct.setSubmitUnitCode(relatedCode);
                    cnpcMdmProduct.setSubmitUnitName(deptAbbreviationName);
                    successDataList.add(cnpcMdmProduct);
                }else{
                    MdmProductImportErrorMsg importErrorMsg = new MdmProductImportErrorMsg();
                    BeanUtil.copyProperties(cnpcMdmProduct, importErrorMsg);
                    importErrorMsg.setImportBatchCode(importBatchCode);
                    importErrorMsg.setImportErrorMsg("提报单位填写信息有误，请检查编码是否正确");
                    importErrorMsg.setCreatedBy(username);
                    importErrorMsg.setCreatedTime(importDate);
                    errorDataList.add(importErrorMsg);
                }
            }
        }
    }

    public List<DepartmentMap> getDepartmentList(String[] submitUnitCodeArray, List<DepartmentMap> departmentMapList){
        Set<String> codeSet = new HashSet<>(Arrays.asList(submitUnitCodeArray));
        return departmentMapList.stream()
                .filter(dept -> codeSet.contains(dept.getRelatedCode()))
                .collect(Collectors.toList());
    }
}
