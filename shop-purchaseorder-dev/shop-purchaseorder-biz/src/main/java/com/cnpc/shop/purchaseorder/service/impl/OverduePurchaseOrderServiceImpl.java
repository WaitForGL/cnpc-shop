package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.purchaseorder.biz.ShopSAPageInfo;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.dto.ReconciliationPackageParamDTO;
import com.cnpc.shop.purchaseorder.dto.esoverdueorder.EsOverdueOrderReasonDTO;
import com.cnpc.shop.purchaseorder.dto.overdueorder.OverdueOrderErrorExport;
import com.cnpc.shop.purchaseorder.dto.overdueorder.OverdueOrderExport;
import com.cnpc.shop.purchaseorder.dto.overdueorder.OverdueOrderImport;
import com.cnpc.shop.purchaseorder.dto.overdueorder.OverdueOrderImportResult;
import com.cnpc.shop.purchaseorder.entity.EsOverduePurchaseOrder;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.entity.OverduePurchaseEditLog;
import com.cnpc.shop.purchaseorder.enums.OverDueReasonEnum;
import com.cnpc.shop.purchaseorder.enums.WhetherEnum;
import com.cnpc.shop.purchaseorder.handler.DataValidationHandler;
import com.cnpc.shop.purchaseorder.listener.ExcelBatchReadListener;
import com.cnpc.shop.purchaseorder.mapper.OverduePurchaseEditLogMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsOverduePurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.query.overdueorder.NewOverdueOrderPageQuery;
import com.cnpc.shop.purchaseorder.query.overdueorder.OverdueOrderPageQuery;
import com.cnpc.shop.purchaseorder.service.OverduePurchaseEditLogService;
import com.cnpc.shop.purchaseorder.service.OverduePurchaseOrderService;
import com.cnpc.shop.purchaseorder.util.DateFormatUtils;
import com.cnpc.shop.purchaseorder.util.OrderUtils;
import com.cnpc.shop.purchaseorder.vo.SupplierOrderQuantityResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.dromara.easyes.core.biz.SAPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.dromara.easyes.core.kernel.EsWrappers;
import org.elasticsearch.action.admin.indices.refresh.RefreshRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.ScriptQueryBuilder;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.elasticsearch.search.aggregations.Aggregation;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 超时采购订单表
 *
 * @author yangmingquan
 * @date 2025-07-09 14:28:45
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OverduePurchaseOrderServiceImpl implements OverduePurchaseOrderService {
    private final EsOverduePurchaseOrderMapper esOverduePurchaseOrderMapper;
    private final OverduePurchaseEditLogMapper overduePurchaseEditLogMapper;
    private final OverduePurchaseEditLogService overduePurchaseEditLogService;
    private final RestHighLevelClient restHighLevelClient;
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final RemoteDictService remoteDictService;


    @Override
    public ShopSAPageInfo<EsOverduePurchaseOrder> getEsOverdueOrderPage(OverdueOrderPageQuery query) {
        ShopSAPageInfo<EsOverduePurchaseOrder> sapPageInfo = new ShopSAPageInfo<>();
        SAPageInfo<EsOverduePurchaseOrder> saPage = new SAPageInfo<>();
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        // 首页
        if ("0".equals(query.getNxtPage())) {
            wrapper = lambdaEsOverdueBuildWrapper(query, query.getSize(), sapPageInfo);
            saPage = esOverduePurchaseOrderMapper.searchAfterPage(wrapper, null, query.getSize());
        } else if ("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())) {
            int size = "-1".equals(query.getNxtPage()) ? query.getSize() + 1 : query.getSize();
            wrapper = lambdaEsOverdueBuildWrapper(query, query.getSize(), sapPageInfo);
            saPage = esOverduePurchaseOrderMapper.searchAfterPage(wrapper, query.getNextSearchAfter(), size);
            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage())) {
                if (saPage.getList().size() < size) {
                    // 设置当前页（只获取顶层数据）
                    query.setNxtPage("0");
                    wrapper = lambdaEsOverdueBuildWrapper(query, query.getSize(), sapPageInfo);
                    saPage = esOverduePurchaseOrderMapper.searchAfterPage(wrapper, null, query.getSize());
                } else if (saPage.getList().size() == size) {
                    Collections.reverse(saPage.getList());
                    List<Object> preNextList = new ArrayList<>();
                    List<Object> nextList = new ArrayList<>();
                    JSONObject preNextJson = JSON.parseObject(JSON.toJSONString(saPage.getList().get(0)));
                    JSONObject nextJson = JSON.parseObject(JSON.toJSONString(saPage.getList().get(saPage.getList().size() - 1)));
                    for (int i = 0; i < sapPageInfo.getSortParam().size(); i++) {
                        String type = sapPageInfo.getSortParam().get(i);
                        preNextList.add(preNextJson.getString(type));
                        nextList.add(nextJson.getString(type));
                    }
                    saPage.getList().remove(0);
                    saPage.setSearchAfter(preNextList);
                    saPage.setNextSearchAfter(nextList);
                }
            }
        }
        saPage.getList().forEach(this::processTimeoutDays);
        BeanUtil.copyProperties(saPage, sapPageInfo);

        if (ObjectUtil.isNotEmpty((sapPageInfo.getSearchAfter()))) {
            for (int i = 0; i < sapPageInfo.getSortParamType().size(); i++) {
                String type = sapPageInfo.getSortParamType().get(i);
                Object searchAfter = sapPageInfo.getSearchAfter().get(i);
                if ("DATE".equals(type) && NumberUtil.isNumber(searchAfter.toString())) {
                    long value = (long) searchAfter;
                    // 1. 将时间戳转换为Instant（UTC时间线上的瞬间）
                    Instant instant = Instant.ofEpochMilli(value);
                    // 2. 转换为LocalDate（需指定时区，这里以系统默认时区为例，也可指定如"Asia/Shanghai"）
                    LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
                    sapPageInfo.getSearchAfter().set(i, localDate);
                }
            }
        }
        if (ObjectUtil.isNotEmpty(sapPageInfo.getNextSearchAfter())) {
            for (int i = 0; i < sapPageInfo.getSortParamType().size(); i++) {
                String type = sapPageInfo.getSortParamType().get(i);
                Object nextSearchAfter = sapPageInfo.getNextSearchAfter().get(i);
                if ("DATE".equals(type) && NumberUtil.isNumber(nextSearchAfter.toString())) {
                    long value = (long) nextSearchAfter;
                    // 1. 将时间戳转换为Instant（UTC时间线上的瞬间）
                    Instant instant = Instant.ofEpochMilli(value);
                    // 2. 转换为LocalDate（需指定时区，这里以系统默认时区为例，也可指定如"Asia/Shanghai"）
                    LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
                    sapPageInfo.getNextSearchAfter().set(i, localDate);
                }
            }
        }
        if (!"0".equals(query.getNxtPage())) {
            EsOverduePurchaseOrder esOverduePurchaseOrder = sapPageInfo.getList().get(0);
            List<Object> pre = new ArrayList<>();
            for (int i = 0; i < sapPageInfo.getSortParam().size(); i++) {
                String type = sapPageInfo.getSortParam().get(i);
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(esOverduePurchaseOrder));
                pre.add(jsonObject.getString(type));
            }
            sapPageInfo.setPreSearchAfter(pre);
        }
        sapPageInfo.setOrderTotalSize(getOrderTotalNum(wrapper));
        return sapPageInfo;
    }

    @Override
    public Integer getEsOverdueOrderCount(OverdueOrderPageQuery query) {
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //指定排序规则
        if ("1".equals(query.getPageType())) {
            wrapper.eq(EsOverduePurchaseOrder::getRegionCompanyName, "中国石油天然气集团公司");
        } else {
            wrapper.not().eq(EsOverduePurchaseOrder::getRegionCompanyName, "中国石油天然气集团公司");
        }
        //移除不需要的订单状态
        wrapper.not().in(EsOverduePurchaseOrder::getPurchaseOrderStatus, "已终止", "终止待审核");
        //模糊
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsOverduePurchaseOrder::getPurchaseOrderNo, query.getPurchaseOrderNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierName()), EsOverduePurchaseOrder::getSupplierName, query.getSupplierName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCode()), EsOverduePurchaseOrder::getMaterialCode, query.getMaterialCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialDescription()), EsOverduePurchaseOrder::getMaterialDescription, query.getMaterialDescription());
        //订单确认日期
        if (StringUtils.isBlank(query.getOrderConfirmationDateStart())) {
            query.setOrderConfirmationDateStart(OverdueStatisticConstant.VALID_ORDER_CONFIRMATION_DATE_START);
        }
        wrapper.ge(EsOverduePurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart());
        wrapper.le(StringUtils.isNotBlank(query.getOrderConfirmationDateEnd()), EsOverduePurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateEnd());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInternalOrganizationName()), EsOverduePurchaseOrder::getInternalOrganizationName, query.getInternalOrganizationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getCreator()), EsOverduePurchaseOrder::getCreator, query.getCreator());
        //---------------------------------------------------------超时相关字段--------------------------------------------------------
        //超时发现时间
        wrapper.ge(null != query.getOrderTimeoutDateStart(), EsOverduePurchaseOrder::getOrderTimeoutDate, query.getOrderTimeoutDateStart());
        wrapper.le(null != query.getOrderTimeoutDateEnd(), EsOverduePurchaseOrder::getOrderTimeoutDate, query.getOrderTimeoutDateEnd());
        //预计发货时间
        wrapper.ge(null != query.getExpectDeliveryTimeStart(), EsOverduePurchaseOrder::getExpectDeliveryTime, query.getExpectDeliveryTimeStart());
        wrapper.le(null != query.getExpectDeliveryTimeEnd(), EsOverduePurchaseOrder::getExpectDeliveryTime, query.getExpectDeliveryTimeEnd());
        //超时原因
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getTimeoutReason()), EsOverduePurchaseOrder::getTimeoutReason, query.getTimeoutReason());
        //有超时标记的
        wrapper.eq(EsOverduePurchaseOrder::getOrderTimeoutFlag, WhetherEnum.YES.getCode());
        if (query.getOverdueDays() != null) {
            //超时已发货
            if (OverDueReasonEnum.EXPIRED_SHIPPED.getCode().equals(query.getTimeoutReason())) {
                // 构建脚本查询
                String scriptSource = "def dateFormat = DateTimeFormatter.ofPattern('yyyy-MM-dd');" +
                        "def dateA = doc['orderTimeoutDate'].value.format(dateFormat);" +
                        "def dateB = doc['handledTime'].value.toLocalDate().format(dateFormat);" +

                        // 为两个 LocalDate 添加北京时区（Asia/Shanghai）
                        "def daysDiff = java.time.LocalDate.parse(dateB, dateFormat).until(java.time.LocalDate.parse(dateA, dateFormat), java.time.temporal.ChronoUnit.DAYS);" +
                        "return Math.abs(daysDiff) == " + query.getOverdueDays() + ";";
                Script script = new Script(ScriptType.INLINE, "painless", scriptSource, new HashMap<>());
                ScriptQueryBuilder queryBuilder = QueryBuilders.scriptQuery(script);
                wrapper.mix(queryBuilder);
            }
            //待处理、处理中、商品寻源、商品停产、其他原因
            else {
                LocalDate time = LocalDate.now().plusDays(-query.getOverdueDays());
                wrapper.eq(EsOverduePurchaseOrder::getOrderTimeoutDate, time);
            }
        }
        //分组计数
        wrapper.size(200000);
        wrapper.select(EsOverduePurchaseOrder::getPurchaseOrderNo);
        wrapper.groupBy(EsOverduePurchaseOrder::getPurchaseOrderNo);
        SearchResponse searchResponse = esOverduePurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        return buckets.size();
    }

    public void processTimeoutDays(EsOverduePurchaseOrder esOverduePurchaseOrder) {
        if (null == esOverduePurchaseOrder.getOrderTimeoutDate()) {
            return;
        }
        LocalDate orderTimeoutDate = esOverduePurchaseOrder.getOrderTimeoutDate();
        //超时已发货
        if (OverDueReasonEnum.EXPIRED_SHIPPED.getCode().equals(esOverduePurchaseOrder.getTimeoutReason())) {
            LocalDate handledTime = esOverduePurchaseOrder.getHandledTime().toLocalDate();
            if (handledTime != null) {
                int day = (int) ChronoUnit.DAYS.between(orderTimeoutDate, handledTime);
                //设置超时天数
                esOverduePurchaseOrder.setOverdueDays(day);
            }
        }
        //待处理 处理中
        else {
            int day = (int) ChronoUnit.DAYS.between(orderTimeoutDate, LocalDate.now());
            //设置超时天数
            esOverduePurchaseOrder.setOverdueDays(day);
        }
    }


    private LambdaEsQueryWrapper<EsOverduePurchaseOrder> lambdaEsOverdueBuildWrapper(OverdueOrderPageQuery query, Integer size, ShopSAPageInfo<EsOverduePurchaseOrder> sapPageInfo) {
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //指定排序规则
        processSort(wrapper, query, sapPageInfo);
        if ("1".equals(query.getPageType())) {
            wrapper.eq(EsOverduePurchaseOrder::getRegionCompanyName, "中国石油天然气集团公司");
        } else {
            wrapper.not().eq(EsOverduePurchaseOrder::getRegionCompanyName, "中国石油天然气集团公司");
        }
        //移除不需要的订单状态
        wrapper.not().in(EsOverduePurchaseOrder::getPurchaseOrderStatus, "已终止", "终止待审核");
        //模糊
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsOverduePurchaseOrder::getPurchaseOrderNo, query.getPurchaseOrderNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierName()), EsOverduePurchaseOrder::getSupplierName, query.getSupplierName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCode()), EsOverduePurchaseOrder::getMaterialCode, query.getMaterialCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialDescription()), EsOverduePurchaseOrder::getMaterialDescription, query.getMaterialDescription());
        //订单确认日期
        if (StringUtils.isBlank(query.getOrderConfirmationDateStart())) {
            query.setOrderConfirmationDateStart(OverdueStatisticConstant.VALID_ORDER_CONFIRMATION_DATE_START);
        }
        wrapper.ge(EsOverduePurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart());
        wrapper.le(StringUtils.isNotBlank(query.getOrderConfirmationDateEnd()), EsOverduePurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateEnd());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInternalOrganizationName()), EsOverduePurchaseOrder::getInternalOrganizationName, query.getInternalOrganizationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getCreator()), EsOverduePurchaseOrder::getCreator, query.getCreator());
        //---------------------------------------------------------超时相关字段--------------------------------------------------------
        //超时发现时间
        wrapper.ge(null != query.getOrderTimeoutDateStart(), EsOverduePurchaseOrder::getOrderTimeoutDate, query.getOrderTimeoutDateStart());
        wrapper.le(null != query.getOrderTimeoutDateEnd(), EsOverduePurchaseOrder::getOrderTimeoutDate, query.getOrderTimeoutDateEnd());
        //预计发货时间
        wrapper.ge(null != query.getExpectDeliveryTimeStart(), EsOverduePurchaseOrder::getExpectDeliveryTime, query.getExpectDeliveryTimeStart());
        wrapper.le(null != query.getExpectDeliveryTimeEnd(), EsOverduePurchaseOrder::getExpectDeliveryTime, query.getExpectDeliveryTimeEnd());
        //超时原因
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getTimeoutReason()), EsOverduePurchaseOrder::getTimeoutReason, query.getTimeoutReason());
        //有超时标记的
        wrapper.eq(EsOverduePurchaseOrder::getOrderTimeoutFlag, WhetherEnum.YES.getCode());
        if (query.getOverdueDays() != null) {
            //超时已发货
            if (OverDueReasonEnum.EXPIRED_SHIPPED.getCode().equals(query.getTimeoutReason())) {
                // 构建脚本查询
                String scriptSource = "def dateFormat = DateTimeFormatter.ofPattern('yyyy-MM-dd');" +
                        "def dateA = doc['orderTimeoutDate'].value.format(dateFormat);" +
                        "def dateB = doc['handledTime'].value.toLocalDate().format(dateFormat);" +

                        // 为两个 LocalDate 添加北京时区（Asia/Shanghai）
                        "def daysDiff = java.time.LocalDate.parse(dateB, dateFormat).until(java.time.LocalDate.parse(dateA, dateFormat), java.time.temporal.ChronoUnit.DAYS);" +
                        "return Math.abs(daysDiff) == " + query.getOverdueDays() + ";";
                Script script = new Script(ScriptType.INLINE, "painless", scriptSource, new HashMap<>());
                ScriptQueryBuilder queryBuilder = QueryBuilders.scriptQuery(script);
                wrapper.mix(queryBuilder);
            }
            //待处理、处理中、商品寻源、商品停产、其他原因
            else {
                LocalDate time = LocalDate.now().plusDays(-query.getOverdueDays());
                wrapper.eq(EsOverduePurchaseOrder::getOrderTimeoutDate, time);
            }
        }
        return wrapper;
    }

    private void processSort(LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper, OverdueOrderPageQuery query, ShopSAPageInfo<EsOverduePurchaseOrder> sapPageInfo) {
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙
        List<String> sortType = new ArrayList<>();
        List<String> sortParam = new ArrayList<>();
        if ("-1".equals(query.getNxtPage())) {
            if (OverDueReasonEnum.PRODUCT_SOURCING.getCode().equals(query.getTimeoutReason())) {
                wrapper.orderByAsc(EsOverduePurchaseOrder::getExpectDeliveryTime);
                sortType.add("DATE");
                sortParam.add("expectDeliveryTime");
            }

            wrapper.orderByAsc(EsOverduePurchaseOrder::getId);
            sortType.add("STRING");
            sortParam.add("id");
        } else {
            if (OverDueReasonEnum.PRODUCT_SOURCING.getCode().equals(query.getTimeoutReason())) {
                wrapper.orderByDesc(EsOverduePurchaseOrder::getExpectDeliveryTime);
                sortType.add("DATE");
                sortParam.add("expectDeliveryTime");

            }
            wrapper.orderByDesc(EsOverduePurchaseOrder::getId);
            sortType.add("STRING");
            sortParam.add("id");
        }
        if (null != sapPageInfo) {
            sapPageInfo.setSortParamType(sortType);
            sapPageInfo.setSortParam(sortParam);
        }
    }

    public Integer getOrderTotalNum(LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper) {
        //依据订单分组
        wrapper.size(9999999).groupBy(EsOverduePurchaseOrder::getPurchaseOrderNo);
        //查询es
        SearchResponse searchResponse2 = esOverduePurchaseOrderMapper.search(wrapper);

        Aggregation filteredData2 = searchResponse2.getAggregations().get("purchaseOrderNo" + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        return buckets.size();
    }


    @Override
    public void export(HttpServletRequest req, HttpServletResponse resp, OverdueOrderPageQuery query) throws Exception {

        LambdaEsQueryWrapper<EsOverduePurchaseOrder> queryWrapper = new LambdaEsQueryWrapper<>();
        if (null != query.getEsIds() && !query.getEsIds().isEmpty()) {
            queryWrapper = EsWrappers.lambdaQuery(EsOverduePurchaseOrder.class)
                    .in(EsOverduePurchaseOrder::getId, query.getEsIds());
        } else {
            queryWrapper = lambdaEsOverdueBuildWrapper(query, null, null);
        }
        //获取列表
        List<EsOverduePurchaseOrder> orders = esOverduePurchaseOrderMapper.selectList(queryWrapper);
        List<OverdueOrderExport> result = new ArrayList<>();
        int i = 1;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (EsOverduePurchaseOrder order : orders) {
            processTimeoutDays(order);
            OverdueOrderExport overdueOrderImport = new OverdueOrderExport();
            BeanUtil.copyProperties(order, overdueOrderImport);
            overdueOrderImport.setSort(i);
            //超时原因
            if (StringUtils.isNotBlank(order.getTimeoutReason())) {
                overdueOrderImport.setTimeoutReason(OverDueReasonEnum.getDescByCode(order.getTimeoutReason()));
            }
            //超时发现时间
            if (null != order.getOrderTimeoutDate()) {
                overdueOrderImport.setOrderTimeoutDateStr(formatter.format(order.getOrderTimeoutDate()));
            }
            //预计发货时间
            if (null != order.getExpectDeliveryTime()) {
                overdueOrderImport.setExpectDeliveryTimeStr(formatter.format(order.getExpectDeliveryTime()));
            }
            result.add(overdueOrderImport);
            i++;
        }
        //文件下载
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, "超时订单列表.xlsx")) {
            EasyExcelFactory.write(outputStream, OverdueOrderExport.class)
                    .sheet("超时订单列表")
                    .registerWriteHandler(new DataValidationHandler(i, 19))
                    .doWrite(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @Override
    public void errorExport(HttpServletRequest req, HttpServletResponse resp, List<OverdueOrderImport> errorList) throws Exception {
        List<OverdueOrderErrorExport> result = new ArrayList<>();
        for (OverdueOrderImport orderImport : errorList) {
            OverdueOrderErrorExport errorExport = new OverdueOrderErrorExport();
            BeanUtil.copyProperties(orderImport, errorExport);
            result.add(errorExport);
        }
        //文件下载
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, "超时订单列表.xlsx")) {
            EasyExcelFactory.write(outputStream, OverdueOrderErrorExport.class)
                    .sheet("超时订单列表")
                    .registerWriteHandler(new DataValidationHandler(errorList.size(), 20))
                    .doWrite(result);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @Override
    public Boolean handleReason(EsOverdueOrderReasonDTO dto) throws IOException {
        //设置json对象
        String supportingDocuments = null;
        if (!dto.getSupportingDocumentList().isEmpty()) {
            supportingDocuments = JSON.toJSONString(dto.getSupportingDocumentList());
        }
        List<EsOverduePurchaseOrder> list = esOverduePurchaseOrderMapper.selectBatchIds(dto.getEsOrderIds());
        for (EsOverduePurchaseOrder order : list) {
            if (OverDueReasonEnum.EXPIRED_SHIPPED.getCode().equals(order.getTimeoutReason())) {
                throw new ValidateCodeException("部分商品处于超时已发货，请确认后修改。");
            }
        }
        //校验部分超时原因的必填选项
        checkReasonInfo(dto.getTimeoutReason(), dto.getReasonRemark(), dto.getExpectDeliveryTime());
        //校验通过后处理数据
        EsOverduePurchaseOrder update = new EsOverduePurchaseOrder();
        BeanUtil.copyProperties(dto, update);
        //设置处理人
        update.setHandledBy(SecurityUtils.getUser().getUsername());
        update.setHandledTime(LocalDateTime.now());
        update.setHandledByFullName(SecurityUtils.getUser().getFullname());
        update.setSupportingDocuments(supportingDocuments);
        esOverduePurchaseOrderMapper.update(update, EsWrappers.lambdaUpdate(EsOverduePurchaseOrder.class)
                .in(EsOverduePurchaseOrder::getId, dto.getEsOrderIds())
        );
        // 所有更新完成后，手动刷新索引
        RefreshRequest refreshRequest = new RefreshRequest(OverdueStatisticConstant.OVERDUE_ORDER_ES_NAME);
        restHighLevelClient.indices().refresh(refreshRequest, RequestOptions.DEFAULT);
        //保存超时原因修改记录
        overduePurchaseEditLogMapper.update(null, Wrappers.<OverduePurchaseEditLog>lambdaUpdate()
                .set(OverduePurchaseEditLog::getLatest, WhetherEnum.NO.getCode())
                .in(OverduePurchaseEditLog::getOrderEsId, dto.getEsOrderIds())
        );
        //保存超时原因修改记录
        List<OverduePurchaseEditLog> logs = new ArrayList<>();
        for (EsOverduePurchaseOrder esOverduePurchaseOrder : list) {
            OverduePurchaseEditLog overduePurchaseEditLog = new OverduePurchaseEditLog();
            BeanUtil.copyProperties(update, overduePurchaseEditLog, "id");
            overduePurchaseEditLog.setOrderEsId(esOverduePurchaseOrder.getId());
            overduePurchaseEditLog.setPurchaseOrderNo(esOverduePurchaseOrder.getPurchaseOrderNo());
            overduePurchaseEditLog.setLineItemNo(esOverduePurchaseOrder.getLineItemNo());
            overduePurchaseEditLog.setRevision(0);
            overduePurchaseEditLog.setDelFlag(0);
            overduePurchaseEditLog.setLatest(WhetherEnum.YES.getCode());
            logs.add(overduePurchaseEditLog);
        }
        overduePurchaseEditLogMapper.insertBatchSomeColumn(logs);
        return Boolean.TRUE;
    }


    public void checkReasonInfo(String timeoutReason, String reasonRemark, LocalDate expectDeliveryTime) {
        if (OverDueReasonEnum.PRODUCT_SOURCING.getCode().equals(timeoutReason) && expectDeliveryTime == null) {
            throw new ValidateCodeException("当超时原因选择商品寻源时，预计发货时间不能为空！");
        }
    }

    @Override
    public OverdueOrderImportResult importReason(MultipartFile file) throws Exception {
        OverdueOrderImportResult importResult = new OverdueOrderImportResult();
        List<OverdueOrderImport> failList = new ArrayList<>();
        // 使用EasyExcel进行读取，注册分页读取监听器
        List<Integer> successList = new ArrayList<>();
        EasyExcelFactory.read(file.getInputStream(), OverdueOrderImport.class, new ExcelBatchReadListener<OverdueOrderImport>(dataList -> {
            for (int i = dataList.size() - 1; i >= 0; i--) {
                OverdueOrderImport overdueOrderImport = dataList.get(i);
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
            //处理数据
            List<OverduePurchaseEditLog> logs = new ArrayList<>();
            Set<String> esIds = dataList.stream().map(overdueOrderImport -> {
                return OrderUtils.getOrderEsId(overdueOrderImport.getPurchaseOrderNo(), overdueOrderImport.getLineItemNo());
            }).collect(Collectors.toSet());
            List<EsOverduePurchaseOrder> overdueOrders = esOverduePurchaseOrderMapper.selectBatchIds(esIds);
            //处理超时数据
            List<EsOverduePurchaseOrder> updateOverdueList = processData(dataList, overdueOrders, failList, logs);
            //更新数据
            if (!updateOverdueList.isEmpty()) {
                successList.add(esOverduePurchaseOrderMapper.updateBatchByIds(updateOverdueList));
            }

            //更新数据
            if (!logs.isEmpty()) {
                overduePurchaseEditLogService.update(null, Wrappers.<OverduePurchaseEditLog>lambdaUpdate()
                        .set(OverduePurchaseEditLog::getLatest, WhetherEnum.NO.getCode())
                        .eq(OverduePurchaseEditLog::getLatest, WhetherEnum.YES.getCode())
                        .in(OverduePurchaseEditLog::getOrderEsId, logs.stream().map(OverduePurchaseEditLog::getOrderEsId).collect(Collectors.toList()))
                );
                overduePurchaseEditLogService.saveBatch(logs);
            }
        })).sheet().doRead();
        importResult.setSuccessSize(successList.isEmpty() ? 0 : successList.stream().mapToInt(Integer::intValue).sum());
        importResult.setFailSize(failList.size());
        importResult.setErrorList(failList);
        return importResult;
    }

    private void newProcessSort(LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper, NewOverdueOrderPageQuery query, ShopSAPageInfo<EsOverduePurchaseOrder> sapPageInfo) {
        // 必须指定一种排序规则,且排序字段值必须唯一 此处我选择用id进行排序 实际可根据业务场景自由指定,不推荐用创建时间,因为可能会相同
        // 如果选择上一页，则排序方式为倒叙
        List<String> sortType = new ArrayList<>();
        List<String> sortParam = new ArrayList<>();
        if ("-1".equals(query.getNxtPage())) {
            if (OverDueReasonEnum.PRODUCT_SOURCING.getCode().equals(query.getTimeoutReason())) {
                wrapper.orderByAsc(EsOverduePurchaseOrder::getExpectDeliveryTime);
                sortType.add("DATE");
                sortParam.add("expectDeliveryTime");
            }

            wrapper.orderByAsc(EsOverduePurchaseOrder::getId);
            sortType.add("STRING");
            sortParam.add("id");
        } else {
            if (OverDueReasonEnum.PRODUCT_SOURCING.getCode().equals(query.getTimeoutReason())) {
                wrapper.orderByDesc(EsOverduePurchaseOrder::getExpectDeliveryTime);
                sortType.add("DATE");
                sortParam.add("expectDeliveryTime");

            }
            wrapper.orderByDesc(EsOverduePurchaseOrder::getId);
            sortType.add("STRING");
            sortParam.add("id");
        }
        if (null != sapPageInfo) {
            sapPageInfo.setSortParamType(sortType);
            sapPageInfo.setSortParam(sortParam);
        }
    }

    private LambdaEsQueryWrapper<EsOverduePurchaseOrder> newLambdaEsOverdueBuildWrapper(NewOverdueOrderPageQuery query, Integer size, ShopSAPageInfo<EsOverduePurchaseOrder> sapPageInfo) {
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //指定排序规则
        newProcessSort(wrapper, query, sapPageInfo);
//        if ("1".equals(query.getPageType())) {
//            wrapper.eq(EsOverduePurchaseOrder::getRegionCompanyName, "中国石油天然气集团公司");
//        } else {
//            wrapper.not().eq(EsOverduePurchaseOrder::getRegionCompanyName, "中国石油天然气集团公司");
//        }
        //状态多选查询
        if (CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus())) {
            List<String> statusList = Arrays.asList(query.getPurchaseOrderStatus().split(StrUtil.COMMA));
            wrapper.in(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus()), EsOverduePurchaseOrder::getPurchaseOrderStatus, statusList);
        }
        // 只查询 状态是 待收货、待发货、交易完成、待结算 的订单
        wrapper.in(EsOverduePurchaseOrder::getPurchaseOrderStatus, "待收货", "待发货", "待结算", "交易完成");
        //订单数据来源，比如物采2.0与云梦泽
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getDataSource()), EsOverduePurchaseOrder::getDataSource, query.getDataSource());
        //时间查询
        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCreationDateStart()), EsOverduePurchaseOrder::getOrderCreationDate, query.getOrderCreationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCreationDateEnd()), EsOverduePurchaseOrder::getOrderCreationDate, query.getOrderCreationDateEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderConfirmationDateStart()), EsOverduePurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderConfirmationDateEnd()), EsOverduePurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getOrderCancellationDateStart()), EsOverduePurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getOrderCancellationDateEnd()), EsOverduePurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateEnd());

        wrapper.ge(CharSequenceUtil.isNotBlank(query.getDraftTimeStart()), EsOverduePurchaseOrder::getDraftTime, query.getDraftTimeStart());
        wrapper.le(CharSequenceUtil.isNotBlank(query.getDraftTimeEnd()), EsOverduePurchaseOrder::getDraftTime, query.getDraftTimeEnd());

        //模糊
        wrapper.like(CharSequenceUtil.isNotBlank(query.getPurchaseOrderNo()), EsOverduePurchaseOrder::getPurchaseOrderNo, query.getPurchaseOrderNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getLineItemNo()), EsOverduePurchaseOrder::getLineItemNo, query.getLineItemNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierCode()), EsOverduePurchaseOrder::getSupplierCode, query.getSupplierCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getSupplierName()), EsOverduePurchaseOrder::getSupplierName, query.getSupplierName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementResultNumber()), EsOverduePurchaseOrder::getProcurementResultNumber, query.getProcurementResultNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementSchemeNumber()), EsOverduePurchaseOrder::getProcurementSchemeNumber, query.getProcurementSchemeNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getTrusteeUnitName()), EsOverduePurchaseOrder::getTrusteeUnitName, query.getTrusteeUnitName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getEntrustingUnitName()), EsOverduePurchaseOrder::getEntrustingUnitName, query.getEntrustingUnitName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInternalOrganizationName()), EsOverduePurchaseOrder::getInternalOrganizationName, query.getInternalOrganizationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getCreator()), EsOverduePurchaseOrder::getCreator, query.getCreator());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementPlanNumber()), EsOverduePurchaseOrder::getProcurementPlanNumber, query.getProcurementPlanNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementPlanLineItemNumber()), EsOverduePurchaseOrder::getProcurementPlanLineItemNumber, query.getProcurementPlanLineItemNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFrameworkAgreementNumber()), EsOverduePurchaseOrder::getFrameworkAgreementNumber, query.getFrameworkAgreementNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFrameworkAgreementLineItemNumber()), EsOverduePurchaseOrder::getFrameworkAgreementLineItemNumber, query.getFrameworkAgreementLineItemNumber());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCategoryName()), EsOverduePurchaseOrder::getMaterialCategoryName, query.getMaterialCategoryName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialDescription()), EsOverduePurchaseOrder::getMaterialDescription, query.getMaterialDescription());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getManufacturerCode()), EsOverduePurchaseOrder::getManufacturerCode, query.getManufacturerCode());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getManufacturerName()), EsOverduePurchaseOrder::getManufacturerName, query.getManufacturerName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getFactoryName()), EsOverduePurchaseOrder::getFactoryName, query.getFactoryName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getInventoryLocationName()), EsOverduePurchaseOrder::getInventoryLocationName, query.getInventoryLocationName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getProcurementResultName()), EsOverduePurchaseOrder::getProcurementResultName, query.getProcurementResultName());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getContractNo()), EsOverduePurchaseOrder::getContractNo, query.getContractNo());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getRemark()), EsOverduePurchaseOrder::getRemark, query.getRemark());
        wrapper.like(CharSequenceUtil.isNotBlank(query.getMaterialCode()), EsOverduePurchaseOrder::getMaterialCode, query.getMaterialCode());
        //精确
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderSource()), EsOverduePurchaseOrder::getPurchaseOrderSource, query.getPurchaseOrderSource());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getDomesticOrImported()), EsOverduePurchaseOrder::getDomesticOrImported, query.getDomesticOrImported());
//        wrapper.eq(CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus()), EsPurchaseOrder::getPurchaseOrderStatus, query.getPurchaseOrderStatus());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementResultType()), EsOverduePurchaseOrder::getProcurementResultType, query.getProcurementResultType());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementMethod()), EsOverduePurchaseOrder::getProcurementMethod, query.getProcurementMethod());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementCategory()), EsOverduePurchaseOrder::getProcurementCategory, query.getProcurementCategory());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementSource()), EsOverduePurchaseOrder::getProcurementSource, query.getProcurementSource());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getSourcingMethod()), EsOverduePurchaseOrder::getSourcingMethod, query.getSourcingMethod());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getProcurementMode()), EsOverduePurchaseOrder::getProcurementMode, query.getProcurementMode());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getWorkOrderType()), EsOverduePurchaseOrder::getWorkOrderType, query.getWorkOrderType());
        //是否内部供应商与是否第三方订单是对立关系吗
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getIsInternalSupplier()), EsOverduePurchaseOrder::getIsInternalSupplier, query.getIsInternalSupplier());
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getMaterialLevel()), EsOverduePurchaseOrder::getMaterialLevel, query.getMaterialLevel());

        return wrapper;
    }


    @Override
    public ShopSAPageInfo<EsOverduePurchaseOrder> ordersWithoutReconciliationPage(NewOverdueOrderPageQuery query) {
        if (CollectionUtils.isEmpty(query.getSupplierCodes())) {
            throw new ValidateCodeException("供应商编码不能为空！");
        }
        ShopSAPageInfo<EsOverduePurchaseOrder> sapPageInfo = new ShopSAPageInfo<>();
        SAPageInfo<EsOverduePurchaseOrder> saPage = new SAPageInfo<>();
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = newLambdaEsOverdueBuildWrapper(query, query.getSize(), sapPageInfo);
        // 对账单批次编号为空
        wrapper.not().exists(EsOverduePurchaseOrder::getReconciliationBatchCode);
//        wrapper.eq(EsOverduePurchaseOrder::getSupplierCode, query.getSupplierCode());
        wrapper.in(EsOverduePurchaseOrder::getSupplierCode, query.getSupplierCodes());
        // 首页
        if ("0".equals(query.getNxtPage())) {
            saPage = esOverduePurchaseOrderMapper.searchAfterPage(wrapper, null, query.getSize());
        } else if ("1".equals(query.getNxtPage()) || "-1".equals(query.getNxtPage())) {
            int size = "-1".equals(query.getNxtPage()) ? query.getSize() + 1 : query.getSize();
            saPage = esOverduePurchaseOrderMapper.searchAfterPage(wrapper, query.getNextSearchAfter(), size);
            // 如果是获取上一页数据 且 es查询到的数据<size大小，则获取顶层数据
            if ("-1".equals(query.getNxtPage())) {
                if (saPage.getList().size() < size) {
                    // 设置当前页（只获取顶层数据）
                    query.setNxtPage("0");
                    saPage = esOverduePurchaseOrderMapper.searchAfterPage(wrapper, null, query.getSize());
                } else if (saPage.getList().size() == size) {
                    Collections.reverse(saPage.getList());
                    List<Object> preNextList = new ArrayList<>();
                    List<Object> nextList = new ArrayList<>();
                    JSONObject preNextJson = JSON.parseObject(JSON.toJSONString(saPage.getList().get(0)));
                    JSONObject nextJson = JSON.parseObject(JSON.toJSONString(saPage.getList().get(saPage.getList().size() - 1)));
                    for (int i = 0; i < sapPageInfo.getSortParam().size(); i++) {
                        String type = sapPageInfo.getSortParam().get(i);
                        preNextList.add(preNextJson.getString(type));
                        nextList.add(nextJson.getString(type));
                    }
                    saPage.getList().remove(0);
                    saPage.setSearchAfter(preNextList);
                    saPage.setNextSearchAfter(nextList);
                }
            }
        }
        saPage.getList().forEach(this::processTimeoutDays);
        BeanUtil.copyProperties(saPage, sapPageInfo);

        if (ObjectUtil.isNotEmpty((sapPageInfo.getSearchAfter()))) {
            for (int i = 0; i < sapPageInfo.getSortParamType().size(); i++) {
                String type = sapPageInfo.getSortParamType().get(i);
                Object searchAfter = sapPageInfo.getSearchAfter().get(i);
                if ("DATE".equals(type) && NumberUtil.isNumber(searchAfter.toString())) {
                    long value = (long) searchAfter;
                    // 1. 将时间戳转换为Instant（UTC时间线上的瞬间）
                    Instant instant = Instant.ofEpochMilli(value);
                    // 2. 转换为LocalDate（需指定时区，这里以系统默认时区为例，也可指定如"Asia/Shanghai"）
                    LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
                    sapPageInfo.getSearchAfter().set(i, localDate);
                }
            }
        }
        if (ObjectUtil.isNotEmpty(sapPageInfo.getNextSearchAfter())) {
            for (int i = 0; i < sapPageInfo.getSortParamType().size(); i++) {
                String type = sapPageInfo.getSortParamType().get(i);
                Object nextSearchAfter = sapPageInfo.getNextSearchAfter().get(i);
                if ("DATE".equals(type) && NumberUtil.isNumber(nextSearchAfter.toString())) {
                    long value = (long) nextSearchAfter;
                    // 1. 将时间戳转换为Instant（UTC时间线上的瞬间）
                    Instant instant = Instant.ofEpochMilli(value);
                    // 2. 转换为LocalDate（需指定时区，这里以系统默认时区为例，也可指定如"Asia/Shanghai"）
                    LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
                    sapPageInfo.getNextSearchAfter().set(i, localDate);
                }
            }
        }
        if (!"0".equals(query.getNxtPage())) {
            if (CollectionUtils.isEmpty(sapPageInfo.getList())) {
                return new ShopSAPageInfo<>();
            }
            EsOverduePurchaseOrder esOverduePurchaseOrder = sapPageInfo.getList().get(0);
            List<Object> pre = new ArrayList<>();
            for (int i = 0; i < sapPageInfo.getSortParam().size(); i++) {
                String type = sapPageInfo.getSortParam().get(i);
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(esOverduePurchaseOrder));
                pre.add(jsonObject.getString(type));
            }
            sapPageInfo.setPreSearchAfter(pre);
        }
        return sapPageInfo;
    }

    @Override
    public List<SupplierOrderQuantityResult> queryUnbalancedOrderNumber(ReconciliationPackageParamDTO query) {
        Map<String, String> dictSupplierMap = getDictSupplierMap();
        if (CollectionUtils.isEmpty(dictSupplierMap)) {
            throw new ValidateCodeException("无法查询到供应商！");
        }
        List<SupplierOrderQuantityResult> result = new ArrayList<SupplierOrderQuantityResult>() {{
            query.getSupplierCodes().forEach(code -> {
                if (dictSupplierMap.containsKey(code)) {
                    SupplierOrderQuantityResult quantityResult = new SupplierOrderQuantityResult();
                    quantityResult.setSupplierCode(code);
                    quantityResult.setSupplierName(dictSupplierMap.get(code));
                    quantityResult.setQuantity(0);
                    add(quantityResult);
                }
            });
        }};
        List<String> supplierCodes = query.getSupplierCodes();
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        // 供应商
        wrapper.in(EsOverduePurchaseOrder::getSupplierCode, supplierCodes);
        // 对账批次号为空
        wrapper.not().exists(EsOverduePurchaseOrder::getReconciliationBatchCode);
        // 状态是 待收货、待发货、交易完成、待结算 的订单
        wrapper.in(EsOverduePurchaseOrder::getPurchaseOrderStatus, "待收货", "待发货", "待结算", "交易完成");
        // 订单确认日期
        if (ObjectUtils.isNotEmpty(query.getOrderConfirmationDateStart()) && ObjectUtils.isNotEmpty(query.getOrderConfirmationDateEnd())) {
            String startDateTime = query.getOrderConfirmationDateStart().atStartOfDay().format(dateTimeFormatter);
            String endDateTime = query.getOrderConfirmationDateEnd().atTime(23, 59, 59).format(dateTimeFormatter);
            wrapper.between(EsOverduePurchaseOrder::getOrderConfirmationDate, startDateTime, endDateTime);
        }
        wrapper.groupBy("supplierCode.keyword");
        wrapper.size(supplierCodes.size());
        SearchResponse response = esOverduePurchaseOrderMapper.search(wrapper);
        ParsedStringTerms customAggName = response.getAggregations().get("supplierCode.keywordTerms");
        if (customAggName != null) {
            for (Terms.Bucket bucket : customAggName.getBuckets()) {
                String supplierCode = bucket.getKeyAsString();
                long count = bucket.getDocCount();
                if (StringUtils.isNotBlank(supplierCode)) {
                    for (SupplierOrderQuantityResult quantityResult : result) {
                        if (quantityResult.getSupplierCode().equals(supplierCode)) {
                            quantityResult.setQuantity(Integer.valueOf(String.valueOf(count)));
                        }
                    }
                }
            }
        }
        return result;
    }

    /**
     * 字典map
     *
     * @return map
     */
    private Map<String, String> getDictSupplierMap() {
        List<SysDictItem> supplierDictItem = remoteDictService.getDictByTypeFromIn(OverdueStatisticConstant.SUPPLIER_DICT, SecurityConstants.FROM_IN).getData();
        if (CollUtil.isEmpty(supplierDictItem)) {
            return new HashMap<>(4);
        }
        //转字典map
        return supplierDictItem.stream().filter(d -> CharSequenceUtil.isNotBlank(d.getValue())).collect(Collectors.toMap(SysDictItem::getValue, SysDictItem::getLabel));
    }

    public String checkRequireColumn(OverdueOrderImport overdueOrderImport) {
        String errorMsg = "";
        if (StringUtils.isBlank(overdueOrderImport.getPurchaseOrderNo())) {
            errorMsg += "采购订单编号不能为空!";
        }
        if (StringUtils.isBlank(overdueOrderImport.getLineItemNo())) {
            errorMsg += "行项目号不能为空!";
        }
        if (StringUtils.isBlank(overdueOrderImport.getTimeoutReason()) || StringUtils.isBlank(OverDueReasonEnum.getCodeByDesc(overdueOrderImport.getTimeoutReason()))) {
            errorMsg += "超时原因不能为空或者超时原因类型不符合要求!";
        } else if (OverDueReasonEnum.PRODUCT_SOURCING.getDesc().equals(overdueOrderImport.getTimeoutReason()) && StringUtils.isBlank(overdueOrderImport.getExpectDeliveryTimeStr())) {
            errorMsg += "当超时原因是商品寻源时，预计发货时间不能为空!";
        }
        if (null != overdueOrderImport.getExpectDeliveryTimeStr()) {
            LocalDate expectDeliveryTime = DateFormatUtils.getDate(overdueOrderImport.getExpectDeliveryTimeStr());
            if (null == expectDeliveryTime) {
                errorMsg += "预计发货时间格式不正确，标准格式样例：2025-03-01。";
            } else if (expectDeliveryTime.isBefore(LocalDate.now())) {
                errorMsg += "预计发货时间早于当前日期。";
            }
        }
        return errorMsg;
    }


    public List<EsOverduePurchaseOrder> processData(List<OverdueOrderImport> successlist, List<EsOverduePurchaseOrder> overdueOrders, List<OverdueOrderImport> failList,
                                                    List<OverduePurchaseEditLog> logs) {
        //处理数据
        List<EsOverduePurchaseOrder> list = new ArrayList<>();
        if (!overdueOrders.isEmpty() && !successlist.isEmpty()) {
            Map<String, List<EsOverduePurchaseOrder>> overdueOrderMap = overdueOrders.stream().collect(Collectors.groupingBy(EsOverduePurchaseOrder::getPurchaseOrderNo));
            Map<String, List<OverdueOrderImport>> reasonMap = successlist.stream().collect(Collectors.groupingBy(OverdueOrderImport::getPurchaseOrderNo));
            reasonMap.forEach((purchaseOrderNo, reasonList) -> {
                List<EsOverduePurchaseOrder> overdueOrderGroup = overdueOrderMap.get(purchaseOrderNo);
                if (overdueOrderGroup == null) {
                    return;
                }
                for (OverdueOrderImport orderImport : reasonList) {
                    // 获取符合条件的行项目
                    Optional<EsOverduePurchaseOrder> firstOverdueOrder = overdueOrderGroup.stream()
                            .filter(esOverduePurchaseOrder ->
                                    orderImport.getPurchaseOrderNo().equals(esOverduePurchaseOrder.getPurchaseOrderNo()) &&
                                            orderImport.getLineItemNo().equals(esOverduePurchaseOrder.getLineItemNo())
                                            && WhetherEnum.YES.getCode().equals(esOverduePurchaseOrder.getOrderTimeoutFlag())
                            )
                            .findFirst();

                    // 处理结果
                    if (firstOverdueOrder.isPresent()) {
                        EsOverduePurchaseOrder order = firstOverdueOrder.get();
                        //只有不是【超时已发货】的数据可以修改原因
                        if (!OverDueReasonEnum.EXPIRED_SHIPPED.getCode().equals(order.getTimeoutReason())) {
                            EsOverduePurchaseOrder esOverduePurchaseOrder = new EsOverduePurchaseOrder();
                            //设置主键
                            esOverduePurchaseOrder.setId(order.getId());
                            //超时原因备注
                            esOverduePurchaseOrder.setReasonRemark(orderImport.getReasonRemark());
                            //预计发货时间
                            esOverduePurchaseOrder.setExpectDeliveryTime(DateFormatUtils.getDate(orderImport.getExpectDeliveryTimeStr()));
                            //超时原因
                            esOverduePurchaseOrder.setTimeoutReason(OverDueReasonEnum.getCodeByDesc(orderImport.getTimeoutReason()));
                            esOverduePurchaseOrder.setHandledBy(SecurityUtils.getUser().getUsername());
                            esOverduePurchaseOrder.setHandledTime(LocalDateTime.now());
                            esOverduePurchaseOrder.setHandledByFullName(SecurityUtils.getUser().getFullname());
                            list.add(esOverduePurchaseOrder);

                            //记录处理记录
                            OverduePurchaseEditLog overduePurchaseEditLog = new OverduePurchaseEditLog();
                            BeanUtil.copyProperties(esOverduePurchaseOrder, overduePurchaseEditLog, "id");
                            overduePurchaseEditLog.setOrderEsId(order.getId());
                            overduePurchaseEditLog.setPurchaseOrderNo(order.getPurchaseOrderNo());
                            overduePurchaseEditLog.setLineItemNo(order.getLineItemNo());
                            overduePurchaseEditLog.setRevision(0);
                            overduePurchaseEditLog.setDelFlag(0);
                            overduePurchaseEditLog.setLatest(WhetherEnum.YES.getCode());
                            logs.add(overduePurchaseEditLog);
                        } else {
                            orderImport.setErrorMsg("该订单处于【超时已发货】，不可修改！");
                            failList.add(orderImport);
                        }
                    } else {
                        orderImport.setErrorMsg("该订单不存在或不是超时数据！");
                        failList.add(orderImport);
                    }
                }
            });
        }
        return list;
    }
}
