package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.dto.OnTimeDeliveryRateStatisticsListDTO;
import com.cnpc.shop.purchaseorder.entity.EsOverduePurchaseOrder;
import com.cnpc.shop.purchaseorder.entity.EsOverduePurchaseOrderBak;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.enums.OverDueReasonEnum;
import com.cnpc.shop.purchaseorder.enums.WhetherEnum;
import com.cnpc.shop.purchaseorder.mapper.es.EsOverduePurchaseOrderBakMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsOverduePurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsPurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.query.overdueorder.OverduePokExcelVO;
import com.cnpc.shop.purchaseorder.query.overdueorder.OverdueStatisticQuery;
import com.cnpc.shop.purchaseorder.query.overdueorder.TimelyDeliveryQuery;
import com.cnpc.shop.purchaseorder.service.OnTimeDeliveryRateStatisticsService;
import com.cnpc.shop.purchaseorder.service.OverdueOrderStatisticService;
import com.cnpc.shop.purchaseorder.util.DateTransformUtils;
import com.cnpc.shop.purchaseorder.vo.statistic.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.search.aggregations.Aggregation;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static java.lang.String.format;

/**
 * @author liu2Yuan
 * @date 2025/7/23 15:33
 * @description: 超时订单看板
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OverdueOrderStatisticServiceImpl implements OverdueOrderStatisticService {

    private final EsOverduePurchaseOrderBakMapper esOverduePurchaseOrderBakMapper;
    private final EsOverduePurchaseOrderMapper esOverduePurchaseOrderMapper;
    private final EsPurchaseOrderMapper esPurchaseOrderMapper;
    private final RemoteDictService remoteDictService;
    private final OnTimeDeliveryRateStatisticsService onTimeDeliveryRateStatisticsService;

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

    @Override
    public List<OverdueTimeScopeProportionVO> getOverdueOrderCount(OverdueStatisticQuery query) {
        //日期处理
        query.setStartDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getStartDate()));
        query.setEndDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getEndDate()));
        OverdueOrderCountVO countVo = new OverdueOrderCountVO();
        //新增超时订单计数
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //超时
        wrapper.eq(EsOverduePurchaseOrder::getOrderTimeoutFlag, WhetherEnum.YES.getCode());
        //订单确认日期筛选
        dealWrapperFormat(query, wrapper);
        //查询es
        SearchResponse searchResponse = esOverduePurchaseOrderMapper.search(wrapper);
        Aggregation filteredData = searchResponse.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData).getBuckets();
        countVo.setAddOverdueCount(buckets.size());

        //超时已发货订单计数
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapperShipped = new LambdaEsQueryWrapper<>();
        //超时
        wrapperShipped.eq(EsOverduePurchaseOrder::getOrderTimeoutFlag, WhetherEnum.YES.getCode());
        //发货日期不为空
        wrapperShipped.isNotNull(EsOverduePurchaseOrder::getDeliveryDate);
        //订单确认日期筛选
        dealWrapperFormatShipped(query, wrapperShipped);
        //查询es
        SearchResponse searchResponse2 = esOverduePurchaseOrderMapper.search(wrapperShipped);
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets2 = ((ParsedStringTerms) filteredData2).getBuckets();
        countVo.setShippedOverdueCount(buckets2.size());

        //待跟进超时订单计数
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapperFollow = new LambdaEsQueryWrapper<>();
        //超时日期不为空
        wrapperFollow.eq(EsOverduePurchaseOrder::getOrderTimeoutFlag, WhetherEnum.YES.getCode());
        //超时待跟进超时订单：此项数据包含超时状态为待处理、处理中、商品寻源、商品停产、其他的所有订单数量
        wrapperFollow.in(EsOverduePurchaseOrder::getTimeoutReason,
                OverDueReasonEnum.PENDING.getCode(), OverDueReasonEnum.PROCESSING.getCode(), OverDueReasonEnum.PRODUCT_SOURCING.getCode(), OverDueReasonEnum.PRODUCT_DISCONTINUATION.getCode(), OverDueReasonEnum.OTHER_REASON.getCode());
        dealWrapperFormatFollow(query, wrapperFollow);
        //查询es
        SearchResponse searchResponse3 = esOverduePurchaseOrderMapper.search(wrapperFollow);
        Aggregation filteredData3 = searchResponse3.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets3 = ((ParsedStringTerms) filteredData3).getBuckets();
        countVo.setFollowOverdueCount(buckets3.size());

        List<OverdueTimeScopeProportionVO> list = new ArrayList<>();
        OverdueTimeScopeProportionVO vo = new OverdueTimeScopeProportionVO();
        OverdueTimeScopeProportionVO voShipped = new OverdueTimeScopeProportionVO();
        OverdueTimeScopeProportionVO voFollow = new OverdueTimeScopeProportionVO();
        vo.setDescription("新增超时订单");
        voShipped.setDescription("超时已发货订单");
        voFollow.setDescription("待跟进超时订单");
        vo.setOrderCount(countVo.getAddOverdueCount());
        voShipped.setOrderCount(countVo.getShippedOverdueCount());
        voFollow.setOrderCount(countVo.getFollowOverdueCount());
        list.add(vo);
        list.add(voShipped);
        list.add(voFollow);
        return list;
    }

    private void dealWrapperFormat(OverdueStatisticQuery query, LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper) {
        //依据订单分组
        wrapper.size(999999)
                .groupBy(EsOverduePurchaseOrder::getPurchaseOrderNo);
        //订单数据范围
        wrapper.ge(EsOverduePurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //采购商、供应商
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrder::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        if (ObjectUtil.isNotNull(query.getStartDate())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartDate()), EsOverduePurchaseOrder::getOrderTimeoutDate,
                    query.getStartDate());
        }
        if (ObjectUtil.isNotNull(query.getEndDate())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndDate()), EsOverduePurchaseOrder::getOrderTimeoutDate,
                    query.getEndDate());
        }
        //超时订单中有状态为“已终止”、“终止待审核”的订单，需剔除
        wrapper.not().in(EsOverduePurchaseOrder::getPurchaseOrderStatus, "已终止","终止待审核");
        //"系统问题"不计入超时订单数量
        wrapper.not().eq(EsOverduePurchaseOrder::getTimeoutReason, OverDueReasonEnum.SYSTEM_REASON.getCode());
    }

    private void dealWrapperFormatShipped(OverdueStatisticQuery query, LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper) {
        //依据订单分组
        wrapper.size(999999)
                .groupBy(EsOverduePurchaseOrder::getPurchaseOrderNo);
        //订单数据范围
        wrapper.ge(EsOverduePurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //采购商、供应商
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrder::getSupplierCode, supplierCodes);
        }
        //发货日期筛选
        if (ObjectUtil.isNotNull(query.getStartDate())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartDate()), EsOverduePurchaseOrder::getDeliveryDate,
                    query.getStartDate());
        }
        if (ObjectUtil.isNotNull(query.getEndDate())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndDate()), EsOverduePurchaseOrder::getDeliveryDate,
                    query.getEndDate());
        }
        //超时订单中有状态为“已终止”、“终止待审核”的订单，需剔除
        wrapper.not().in(EsOverduePurchaseOrder::getPurchaseOrderStatus, "已终止","终止待审核");
        //"系统问题"不计入超时订单数量
        wrapper.not().eq(EsOverduePurchaseOrder::getTimeoutReason, OverDueReasonEnum.SYSTEM_REASON.getCode());
    }

    private void dealWrapperFormatFollow(OverdueStatisticQuery query, LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper) {
        //依据订单分组
        wrapper.size(999999)
                .groupBy(EsOverduePurchaseOrder::getPurchaseOrderNo);
        //订单数据范围
        wrapper.ge(EsOverduePurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //采购商、供应商
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrder::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        if (ObjectUtil.isNotNull(query.getStartDate())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartDate()), EsOverduePurchaseOrder::getOrderTimeoutDate,
                    query.getStartDate());
        }
        if (ObjectUtil.isNotNull(query.getEndDate())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndDate()), EsOverduePurchaseOrder::getOrderTimeoutDate,
                    query.getEndDate());
        }
        //超时订单中有状态为“已终止”、“终止待审核”的订单，需剔除
        wrapper.not().in(EsOverduePurchaseOrder::getPurchaseOrderStatus, "已终止","终止待审核");
        //"系统问题"不计入超时订单数量
        wrapper.not().eq(EsOverduePurchaseOrder::getTimeoutReason, OverDueReasonEnum.SYSTEM_REASON.getCode());
    }

    @Override
    public List<OverdueCountHistoryVO> getOverdueCountHistoryAdd(OverdueStatisticQuery query) {
        //日期处理
        query.setStartDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getStartDate()));
        query.setEndDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getEndDate()));
        //初始化结果
        List<OverdueCountHistoryVO> historyVoList = initHistoryVoList(query.getStartDate(), query.getEndDate());
        //时间范围内每日新增超时订单
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //采购商、供应商
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsPurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        if (ObjectUtil.isNotNull(query.getStartDate())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartDate()), EsPurchaseOrder::getOrderTimeoutDate,
                    query.getStartDate());
        }
        if (ObjectUtil.isNotNull(query.getEndDate())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndDate()), EsPurchaseOrder::getOrderTimeoutDate,
                    query.getEndDate());
        }
        //超时订单中有状态为“已终止”、“终止待审核”的订单，需剔除
        wrapper.not().in(EsPurchaseOrder::getPurchaseOrderStatus, "已终止","终止待审核");
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(99999)
                .groupBy("orderTimeoutDate.keyword", OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("orderTimeoutDate.keywordTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        List<OverdueCountHistoryVO> list = new ArrayList<>();
        for (Terms.Bucket bucket : buckets) {
            OverdueCountHistoryVO vo = new OverdueCountHistoryVO();
            //分组key为外层的超时日期
            vo.setDate(bucket.getKey().toString());
            //订单数量
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            vo.setOrderCount(parsedStringTerms.getBuckets().size());
            list.add(vo);
        }
        //按照日期排序
        if (CollUtil.isNotEmpty(list)) {
            Map<String, Integer> map = list.stream().collect(Collectors.toMap(OverdueCountHistoryVO::getDate, OverdueCountHistoryVO::getOrderCount));
            historyVoList.forEach(h -> {
                Integer count = map.get(h.getDate());
                if (ObjectUtil.isNotNull(count)) {
                    h.setOrderCount(count);
                }
            });
        }
        return historyVoList;
    }

    private List<OverdueCountHistoryVO> initHistoryVoList(String startDateStr, String endDateStr) {
        List<OverdueCountHistoryVO> list = new ArrayList<>();
        // 定义日期时间格式器
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        // 解析字符串为LocalDateTime
        LocalDate date = LocalDate.parse(startDateStr, formatter);
        LocalDate endDate = LocalDate.parse(endDateStr, formatter);
        while (!date.isAfter(endDate)) {
            OverdueCountHistoryVO vo = new OverdueCountHistoryVO();
            vo.setDate(date.toString());
            vo.setOrderCount(0);
            list.add(vo);
            date = date.plusDays(1);
        }
        return list;
    }

    @Override
    public List<OverdueCountHistoryVO> getOverdueCountHistoryShipped(OverdueStatisticQuery query) {
        //日期处理
        query.setStartDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getStartDate()));
        query.setEndDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getEndDate()));
        //初始化结果
        List<OverdueCountHistoryVO> historyVoList = initHistoryVoList(query.getStartDate(), query.getEndDate());
        //时间范围内每日超时已发货订单
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.CUMULATIVE_DUE_START_DATE_STR_CREATED);
        //采购商、供应商
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsPurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierCode, supplierCodes);
        }
        //超时日期不为空
        wrapper.isNotNull(EsPurchaseOrder::getOrderTimeoutDate);
        //超时日期筛选
        if (ObjectUtil.isNotNull(query.getStartDate())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartDate()), EsPurchaseOrder::getOrderTimeoutDate,
                    LocalDate.parse(query.getStartDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).minusDays(11));
            wrapper.ge(ObjectUtil.isNotNull(query.getStartDate()), EsPurchaseOrder::getDeliveryDate,
                    query.getStartDate());
        }
        if (ObjectUtil.isNotNull(query.getEndDate())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndDate()), EsPurchaseOrder::getDeliveryDate,
                    query.getEndDate());
        }
        //超时订单中有状态为“已终止”、“终止待审核”的订单，需剔除
        wrapper.not().in(EsPurchaseOrder::getPurchaseOrderStatus, "已终止","终止待审核");
        //根据发货日期与订单分组
        //依据订单分组
        wrapper.size(99999)
                .groupBy("deliveryDate.keyword", OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("deliveryDate.keywordTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        List<OverdueCountHistoryVO> list = new ArrayList<>();
        for (Terms.Bucket bucket : buckets) {
            OverdueCountHistoryVO vo = new OverdueCountHistoryVO();
            //分组key为外层的超时日期
            vo.setDate(bucket.getKey().toString());
            //订单数量
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            vo.setOrderCount(parsedStringTerms.getBuckets().size());
            list.add(vo);
        }
        //按照日期排序
        if (CollUtil.isNotEmpty(list)) {
            Map<String, Integer> map = list.stream().collect(Collectors.toMap(OverdueCountHistoryVO::getDate, OverdueCountHistoryVO::getOrderCount));
            historyVoList.forEach(h -> {
                Integer count = map.get(h.getDate());
                if (ObjectUtil.isNotNull(count)) {
                    h.setOrderCount(count);
                }
            });
        }
        return historyVoList;
    }

    @Override
    public List<OverdueCountHistoryVO> getOverdueCountHistoryFollow(OverdueStatisticQuery query) {
        //日期处理
        query.setStartDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getStartDate()));
        query.setEndDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getEndDate()));
        //初始化结果
        List<OverdueCountHistoryVO> historyVoList = initHistoryVoList(query.getStartDate(), query.getEndDate());
        //时间范围内待跟进超时订单
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();        //订单数据范围
        wrapper.ge(EsOverduePurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //超时待跟进超时订单：此项数据包含超时状态为待处理、处理中、商品寻源、商品停产、其他的所有订单数量
        wrapper.in(EsOverduePurchaseOrder::getTimeoutReason,
                OverDueReasonEnum.PENDING.getCode(), OverDueReasonEnum.PROCESSING.getCode(), OverDueReasonEnum.PRODUCT_SOURCING.getCode(), OverDueReasonEnum.PRODUCT_DISCONTINUATION.getCode(), OverDueReasonEnum.OTHER_REASON.getCode());
        //采购商、供应商
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrder::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        if (ObjectUtil.isNotNull(query.getStartDate())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartDate()), EsOverduePurchaseOrder::getOrderTimeoutDate,
                    query.getStartDate());
        }
        if (ObjectUtil.isNotNull(query.getEndDate())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndDate()), EsOverduePurchaseOrder::getOrderTimeoutDate,
                    query.getEndDate());
        }
        //超时订单中有状态为“已终止”、“终止待审核”的订单，需剔除
        wrapper.not().in(EsOverduePurchaseOrder::getPurchaseOrderStatus, "已终止","终止待审核");
        //"系统问题"不计入超时订单数量
        wrapper.not().eq(EsOverduePurchaseOrder::getTimeoutReason, OverDueReasonEnum.SYSTEM_REASON.getCode());
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(99999)
                .groupBy("orderTimeoutDate.keyword", OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esOverduePurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("orderTimeoutDate.keywordTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        List<OverdueCountHistoryVO> list = new ArrayList<>();
        for (Terms.Bucket bucket : buckets) {
            OverdueCountHistoryVO vo = new OverdueCountHistoryVO();
            //分组key为外层的超时日期
            vo.setDate(bucket.getKey().toString());
            //订单数量
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            vo.setOrderCount(parsedStringTerms.getBuckets().size());
            list.add(vo);
        }
        //按照日期排序
        if (CollUtil.isNotEmpty(list)) {
            Map<String, Integer> map = list.stream().collect(Collectors.toMap(OverdueCountHistoryVO::getDate, OverdueCountHistoryVO::getOrderCount));
            historyVoList.forEach(h -> {
                Integer count = map.get(h.getDate());
                if (ObjectUtil.isNotNull(count)) {
                    h.setOrderCount(count);
                }
            });
        }
        return historyVoList;
    }

    @Override
    public List<OverduePokExcelVO> exportOverduePok(OverdueStatisticQuery query) {
        String startDate = query.getStartDate().substring(0,10);
        //查询调价
//        query.setStartDate(OverdueStatisticConstant.OVERDUE_START_TIME);
        query.setStartDate(OverdueStatisticConstant.CUMULATIVE_DUE_START_DATE_STR);
        OverdueStatisticQuery queryShipped = new OverdueStatisticQuery();
        BeanUtil.copyProperties(query, queryShipped);
        OverdueStatisticQuery queryFollow = new OverdueStatisticQuery();
        BeanUtil.copyProperties(query, queryFollow);
        //初始化列表
        List<OverduePokExcelVO> excels = new ArrayList<>();
        //新增超时订单数量
        List<OverdueCountHistoryVO> listAdd = getOverdueCountHistoryAdd(query);
        //超时已发货
        List<OverdueCountHistoryVO> listShipped = getOverdueCountHistoryShipped(queryShipped);
//        //待跟进
//        List<OverdueCountHistoryVO> listFollow = getOverdueCountHistoryFollow(queryFollow);
        //遍历组装
        int overCountSum = 0;
        for (int i = 0; i < listAdd.size(); i++) {
            OverduePokExcelVO vo = new OverduePokExcelVO();
            //日期
            vo.setDate(listAdd.get(i).getDate());
            //本期新增
            vo.setAddCount(listAdd.get(i).getOrderCount());
            //超时已发货
            vo.setShippedCount(listShipped.get(i).getOrderCount());
            //上期超时
            vo.setLastOverdueCount(overCountSum);
            //本期超时=上期超时+本期新增-本期超时新增
            overCountSum = overCountSum + listAdd.get(i).getOrderCount()-listShipped.get(i).getOrderCount();
            vo.setOverdueCount(overCountSum);
            //待跟进=本期超时-本期新增
            vo.setFollowCount(overCountSum - listAdd.get(i).getOrderCount());
            excels.add(vo);
        }
        if(CollUtil.isNotEmpty(excels)) {
            //过滤所需时间范围
            excels = excels.stream().filter(x -> x.getDate().compareTo(startDate) >= 0).collect(Collectors.toList());
        }
        return excels;
    }

    @Override
    public List<OverdueTimeScopeProportionVO> getOverdueTimeScopeProportion(OverdueStatisticQuery query) {
        //日期处理
        query.setStartDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getStartDate()));
        query.setEndDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getEndDate()));
        //时间范围内待跟进超时订单
        LambdaEsQueryWrapper<EsOverduePurchaseOrderBak> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsOverduePurchaseOrderBak::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //采购商、供应商
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrderBak::getRegionCompanyName, query.getRegionCompanyName());
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrderBak::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrderBak::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        if (ObjectUtil.isNotNull(query.getStartDate())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartDate()), EsOverduePurchaseOrderBak::getOrderTimeoutDate,
                    query.getStartDate());
        }
        if (ObjectUtil.isNotNull(query.getEndDate())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndDate()), EsOverduePurchaseOrderBak::getOrderTimeoutDate,
                    query.getEndDate());
        }
        //超时订单中有状态为“已终止”、“终止待审核”的订单，需剔除
        wrapper.not().in(EsOverduePurchaseOrderBak::getPurchaseOrderStatus, "已终止","终止待审核");
        //"系统问题"不计入超时订单数量
        wrapper.not().eq(EsOverduePurchaseOrderBak::getTimeoutReason, OverDueReasonEnum.SYSTEM_REASON.getCode());
        //超时天数大于10
        wrapper.in("overdueDays.keyword", 11, 12, 13, 14, 15, 16, 17, 18, 19, 20);
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(25000)
                //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
                .groupBy("overdueDays.keyword", OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esOverduePurchaseOrderBakMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("overdueDays.keyword" + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        List<OverdueTimeScopeProportionVO> list = new ArrayList<>();
        //处理10天及以内的
        for (Terms.Bucket bucket : buckets) {
            OverdueTimeScopeProportionVO vo = new OverdueTimeScopeProportionVO();
            //分组key为外层的超时天数
            Integer key = safeConvert(bucket.getKey());
            if (ObjectUtil.isNull(key)) {
                continue;
            }
            int dateCount = key - 10;
            vo.setKey(Integer.toString(dateCount));
            vo.setDescription(format("超时%d天", dateCount));
            //订单数量
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            vo.setOrderCount(parsedStringTerms.getBuckets().size());
            list.add(vo);
        }
        //处理超时16天及以上的
        //整体-10
        int greaterSum = getGreaterSumCount(query);
        if (greaterSum > 0) {
            OverdueTimeScopeProportionVO voSum = new OverdueTimeScopeProportionVO();
            voSum.setKey("11");
            voSum.setDescription(format("超时%d天以上", 20 - 10));
            voSum.setOrderCount(greaterSum);
            list.add(voSum);
        }
        //计算占比
        if (CollUtil.isNotEmpty(list)) {
            int sumCount = list.stream().mapToInt(OverdueTimeScopeProportionVO::getOrderCount).sum();
            list.forEach(vo -> vo.setPercentage(new BigDecimal(vo.getOrderCount()).multiply(new BigDecimal(100)).divide(new BigDecimal(sumCount), 2, RoundingMode.HALF_UP)));
            list = list.stream().sorted(Comparator.comparing((OverdueTimeScopeProportionVO o) -> Integer.parseInt(o.getKey()))).collect(Collectors.toList());
        }
        return list;
    }

    /**
     * int 类型转换
     *
     * @param obj 对象
     * @return 数字结果
     */
    public Integer safeConvert(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Number) {
            return ((Number) obj).intValue();
        }
        try {
            return Integer.parseInt(obj.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 处理超时16天及以上的
     *
     * @param query 查询参数
     * @return int
     */
    private Integer getGreaterSumCount(OverdueStatisticQuery query) {
        //时间范围内待跟进超时订单
        LambdaEsQueryWrapper<EsOverduePurchaseOrderBak> wrapper = new LambdaEsQueryWrapper<>();
        //采购商、供应商
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrderBak::getRegionCompanyName, query.getRegionCompanyName());
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrderBak::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrderBak::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        if (ObjectUtil.isNotNull(query.getStartDate())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartDate()), EsOverduePurchaseOrderBak::getOrderTimeoutDate,
                    query.getStartDate());
        }
        if (ObjectUtil.isNotNull(query.getEndDate())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndDate()), EsOverduePurchaseOrderBak::getOrderTimeoutDate,
                    query.getEndDate());
        }
        //"系统问题"不计入超时订单数量
        wrapper.not().eq(EsOverduePurchaseOrderBak::getTimeoutReason, OverDueReasonEnum.SYSTEM_REASON.getCode());
        //超时天数大于10
        wrapper.gt(EsOverduePurchaseOrderBak::getOverdueDays, 20);
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(99999)
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esOverduePurchaseOrderBakMapper.search(wrapper);
        //Terms为分组条件标识
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        if (CollUtil.isEmpty(buckets)) {
            return 0;
        }
        return buckets.size();
    }

    @Override
    public List<OverdueTimeScopeProportionVO> getOverdueReasonProportion(OverdueStatisticQuery query) {
        //日期处理
        query.setStartDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getStartDate()));
        query.setEndDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getEndDate()));
        //时间范围内待跟进超时订单
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsOverduePurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //超时订单
        wrapper.isNotNull(EsOverduePurchaseOrder::getOrderTimeoutDate);
        //采购商、供应商
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrder::getRegionCompanyName, query.getRegionCompanyName());
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrder::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        if (ObjectUtil.isNotNull(query.getStartDate())) {
            wrapper.ge(CharSequenceUtil.isNotBlank(query.getStartDate()), EsOverduePurchaseOrder::getOrderTimeoutDate,
                    query.getStartDate());
        }
        if (ObjectUtil.isNotNull(query.getEndDate())) {
            wrapper.le(CharSequenceUtil.isNotBlank(query.getEndDate()), EsOverduePurchaseOrder::getOrderTimeoutDate,
                    query.getEndDate());
        }
        //超时订单中有状态为“已终止”、“终止待审核”的订单，需剔除
        wrapper.not().in(EsOverduePurchaseOrder::getPurchaseOrderStatus, "已终止","终止待审核");
        //"系统问题"不计入超时订单数量
        wrapper.not().eq(EsOverduePurchaseOrder::getTimeoutReason, OverDueReasonEnum.SYSTEM_REASON.getCode());
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(80000)
                //非组合索引字段，不用拼接keyword关键字
                .groupBy("timeoutReason", OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esOverduePurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("timeoutReasonTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        List<OverdueTimeScopeProportionVO> list = new ArrayList<>();
        for (Terms.Bucket bucket : buckets) {
            OverdueTimeScopeProportionVO vo = new OverdueTimeScopeProportionVO();
            //分组key为外层的超时原因
            vo.setKey(bucket.getKey().toString());
            vo.setDescription(OverDueReasonEnum.getDescByCode(vo.getKey()));
            //订单数量
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            vo.setOrderCount(parsedStringTerms.getBuckets().size());
            list.add(vo);
        }
        //计算占比
        if (CollUtil.isNotEmpty(list)) {
            int sumCount = list.stream().mapToInt(OverdueTimeScopeProportionVO::getOrderCount).sum();
            list.forEach(vo -> vo.setPercentage(new BigDecimal(vo.getOrderCount()).multiply(new BigDecimal(100)).divide(new BigDecimal(sumCount), 2, RoundingMode.HALF_UP)));
        }
        return list;
    }

    @Override
    public List<TopItemRankingVO> getTopItemRankingVos(OverdueStatisticQuery query) {
        //日期处理
        query.setStartDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getStartDate()));
        query.setEndDate(DateTransformUtils.dateTimeStrToLocalDateStr(query.getEndDate()));
        //时间范围内超时订单商品
        LambdaEsQueryWrapper<EsOverduePurchaseOrderBak> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsOverduePurchaseOrderBak::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //采购商、供应商
        wrapper.eq(CharSequenceUtil.isNotBlank(query.getRegionCompanyName()), EsOverduePurchaseOrderBak::getRegionCompanyName, query.getRegionCompanyName());
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrderBak::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsOverduePurchaseOrderBak::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        if (ObjectUtil.isNotNull(query.getStartDate())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartDate()), EsOverduePurchaseOrderBak::getOrderTimeoutDate,
                    query.getStartDate());
        }
        if (ObjectUtil.isNotNull(query.getEndDate())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndDate()), EsOverduePurchaseOrderBak::getOrderTimeoutDate,
                    query.getEndDate());
        }
        //超时订单中有状态为“已终止”、“终止待审核”的订单，需剔除
        wrapper.not().in(EsOverduePurchaseOrderBak::getPurchaseOrderStatus, "已终止","终止待审核");
        //"系统问题"不计入超时订单数量
        wrapper.not().eq(EsOverduePurchaseOrderBak::getTimeoutReason, OverDueReasonEnum.SYSTEM_REASON.getCode());
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(2000)
                .groupBy("materialDescription.keyword");
        //查询es
        SearchResponse searchResponse2 = esOverduePurchaseOrderBakMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("materialDescription.keywordTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        List<TopItemRankingVO> list = new ArrayList<>();
        for (Terms.Bucket bucket : buckets) {
            TopItemRankingVO vo = new TopItemRankingVO();
            //分组key为外层的超时日期
            vo.setMaterialDescription(bucket.getKey().toString());
            //订单数量
            vo.setCount((int) bucket.getDocCount());
            list.add(vo);
        }
        //计算占比
        if (CollUtil.isNotEmpty(list)) {
            list = list.stream().sorted(Comparator.comparing(TopItemRankingVO::getCount).reversed()).limit(10).collect(Collectors.toList());
            int sort = 1;
            for (TopItemRankingVO rankingVo : list) {
                rankingVo.setSort(sort);
                sort++;
            }
        }
        return list;
    }

    @Override
    public List<TimelyDeliveryHistoryVO> getTimelyDeliveryHistory(TimelyDeliveryQuery query) {
        //有效订单总数量：系统自动统计处于待发货、待收货、待结算、交易完成状态的所有订单数量。
        //到货及时率 = 1-（（到货超过 10 天的订单数量 + 超过 10 天未到货的订单数量）/ 有效订单总数量）

        //获取到货及时率明细
        List<OnTimeDeliveryRateStatisticsListDTO> result = new ArrayList<>();
        if(OverdueStatisticConstant.DELIVERY_HISTORY_YEAR.equals(query.getType())){
            TimelyDeliveryQuery query1 = new TimelyDeliveryQuery();
            BeanUtil.copyProperties(query, query1);
            query1.setStartYear(query.getStartYear()-1);
            result = onTimeDeliveryRateStatisticsService.supplierStatisticsList(query1);
        } else if (!"4".equals(query.getType())){
            TimelyDeliveryQuery query1 = new TimelyDeliveryQuery();
            BeanUtil.copyProperties(query, query1);
            query1.setMonths("1,2,3,4,5,6,7,8,9,10,11,12");
            query1.setYear(query.getYear()-1);
            result = onTimeDeliveryRateStatisticsService.supplierStatisticsList(query1);
            TimelyDeliveryQuery query2 = new TimelyDeliveryQuery();
            BeanUtil.copyProperties(query, query2);
            query2.setMonths("1,2,3,4,5,6,7,8,9,10,11,12");
            List<OnTimeDeliveryRateStatisticsListDTO> result2 = onTimeDeliveryRateStatisticsService.supplierStatisticsList(query2);
            result.addAll(result2);
        }

        //类型月度
        if (OverdueStatisticConstant.DELIVERY_HISTORY_MONTH.equals(query.getType())) {
            List<TimelyDeliveryHistoryVO> list = new ArrayList<>();
            if (ObjectUtil.isEmpty(query.getYear())) {
                return list;
            }
            list.addAll(generateSlotList(query.getYear()-1));
            list.addAll(generateSlotList(query.getYear()));
            //遍历组装
            List<OnTimeDeliveryRateStatisticsListDTO> finalResult = result;
            list.forEach(l -> {
                l.setQoqValue(BigDecimal.ZERO);
                l.setYoyValue(BigDecimal.ZERO);
                l.setDeliveryRate(new BigDecimal(100));
                //获取关联列表
                List<OnTimeDeliveryRateStatisticsListDTO> relatedList = finalResult.stream().filter(r -> r.getYear().equals(l.getYear())&&r.getMonth().equals(l.getMonth())).collect(Collectors.toList());
                if(CollUtil.isNotEmpty(relatedList)){
                    //合计超时数量
                    Integer sumOverdueCount = relatedList.stream().map(OnTimeDeliveryRateStatisticsListDTO::getOverdueOrderQuantity).reduce(0, Integer::sum);
                    //合计有效订单数量
                    Integer sumValidOrderQuantity = relatedList.stream().map(OnTimeDeliveryRateStatisticsListDTO::getValidOrderQuantity).reduce(0, Integer::sum);
                    l.setCount(sumValidOrderQuantity);
                    l.setOverdueCount(sumOverdueCount);
                    if(sumValidOrderQuantity>0){
                        BigDecimal deliveryRate = new BigDecimal(100).subtract(new BigDecimal(sumOverdueCount*100).divide(new BigDecimal(sumValidOrderQuantity), 2, RoundingMode.HALF_UP));
                        l.setDeliveryRate(deliveryRate);
                    }
                }
            });
            //环比
            for (int i = 1; i < list.size(); i++) {
                BigDecimal deliveryRate = list.get(i).getDeliveryRate();
                BigDecimal preDeliveryRate = list.get(i-1).getDeliveryRate();
                if(ObjectUtil.isNotNull(preDeliveryRate)&&ObjectUtil.isNotNull(deliveryRate)&&preDeliveryRate.multiply(deliveryRate).compareTo(BigDecimal.ZERO)!=0){
                    BigDecimal qoqValue = deliveryRate.subtract(preDeliveryRate).multiply(new BigDecimal(100)).divide(preDeliveryRate, 2, RoundingMode.HALF_UP);
                    list.get(i).setQoqValue(qoqValue);
                }
                if(i>=12){
                    //同比
                    BigDecimal deliveryRateYoy = list.get(i).getDeliveryRate();
                    BigDecimal preDeliveryRateYoy = list.get(i-12).getDeliveryRate();
                    if(ObjectUtil.isNotNull(preDeliveryRateYoy)&&ObjectUtil.isNotNull(deliveryRateYoy)&&preDeliveryRateYoy.multiply(deliveryRateYoy).compareTo(BigDecimal.ZERO)!=0){
                        BigDecimal yoyValue = deliveryRateYoy.subtract(preDeliveryRateYoy).multiply(new BigDecimal(100)).divide(preDeliveryRateYoy, 2, RoundingMode.HALF_UP);
                        list.get(i).setYoyValue(yoyValue);
                    }
                }
            }
            //月份筛选
            if(CharSequenceUtil.isNotBlank(query.getMonths())){
                // 月份多选筛选
                String[] months = query.getMonths().split(StrUtil.COMMA);
                List<Integer> monthList = new ArrayList<>();
                for (int i = 0; i < months.length; i++) {
                    Integer month = Integer.parseInt(months[i]);
                    monthList.add(month);
                }
                list = list.stream().filter(l -> query.getYear().equals(l.getYear())&&monthList.contains(l.getMonth())).collect(Collectors.toList());
            }
            return list;
        }

        //类型季度
        if (OverdueStatisticConstant.DELIVERY_HISTORY_QUARTER.equals(query.getType())) {
            List<TimelyDeliveryHistoryVO> list = new ArrayList<>();
            if (ObjectUtil.isEmpty(query.getYear())) {
                return list;
            }
            list.addAll(generateSlotListQuarter(query.getYear()-1));
            list.addAll(generateSlotListQuarter(query.getYear()));
            //遍历组装
            List<OnTimeDeliveryRateStatisticsListDTO> finalResult1 = result;
            list.forEach(l -> {
                l.setQoqValue(BigDecimal.ZERO);
                l.setYoyValue(BigDecimal.ZERO);
                l.setDeliveryRate(new BigDecimal(100));
                //获取关联列表
                List<OnTimeDeliveryRateStatisticsListDTO> relatedList = finalResult1.stream().filter(r -> r.getYear().equals(l.getYear())&&r.getQuarter().equals(l.getQuarter())).collect(Collectors.toList());
                if(CollUtil.isNotEmpty(relatedList)){
                    //合计超时数量
                    Integer sumOverdueCount = relatedList.stream().map(OnTimeDeliveryRateStatisticsListDTO::getOverdueOrderQuantity).reduce(0, Integer::sum);
                    //合计有效订单数量
                    Integer sumValidOrderQuantity = relatedList.stream().map(OnTimeDeliveryRateStatisticsListDTO::getValidOrderQuantity).reduce(0, Integer::sum);
                    l.setCount(sumValidOrderQuantity);
                    l.setOverdueCount(sumOverdueCount);
                    if(sumValidOrderQuantity>0){
                        BigDecimal deliveryRate = new BigDecimal(100).subtract(new BigDecimal(sumOverdueCount*100).divide(new BigDecimal(sumValidOrderQuantity), 2, RoundingMode.HALF_UP));
                        l.setDeliveryRate(deliveryRate);
                    }
                }
            });
            //环比
            for (int i = 1; i < list.size(); i++) {
                BigDecimal deliveryRate = list.get(i).getDeliveryRate();
                BigDecimal preDeliveryRate = list.get(i-1).getDeliveryRate();
                if(ObjectUtil.isNotNull(preDeliveryRate)&&ObjectUtil.isNotNull(deliveryRate)&&preDeliveryRate.multiply(deliveryRate).compareTo(BigDecimal.ZERO)!=0){
                    BigDecimal qoqValue = deliveryRate.subtract(preDeliveryRate).multiply(new BigDecimal(100)).divide(preDeliveryRate, 2, RoundingMode.HALF_UP);
                    list.get(i).setQoqValue(qoqValue);
                }
                if(i>=4) {
                    //同比
                    BigDecimal deliveryRateYoy = list.get(i).getDeliveryRate();
                    BigDecimal preDeliveryRateYoy = list.get(i - 4).getDeliveryRate();
                    if (ObjectUtil.isNotNull(preDeliveryRateYoy) && ObjectUtil.isNotNull(deliveryRateYoy) && preDeliveryRateYoy.multiply(deliveryRateYoy).compareTo(BigDecimal.ZERO) != 0) {
                        BigDecimal yoyValue = deliveryRateYoy.subtract(preDeliveryRateYoy).multiply(new BigDecimal(100)).divide(preDeliveryRateYoy, 2, RoundingMode.HALF_UP);
                        list.get(i).setYoyValue(yoyValue);
                    }
                }
            }
            list = list.stream().filter(l -> query.getYear().equals(l.getYear())).collect(Collectors.toList());
            return list;
        }

        //类型年度
        if (OverdueStatisticConstant.DELIVERY_HISTORY_YEAR.equals(query.getType())) {
            List<TimelyDeliveryHistoryVO> list = new ArrayList<>();
            if (ObjectUtil.isEmpty(query.getStartYear())||ObjectUtil.isEmpty(query.getEndYear())) {
                return list;
            }
            int yearInit = query.getStartYear()-1;
            while (yearInit <= query.getEndYear()) {
                list.addAll(generateSlotListYear(yearInit));
                yearInit++;
            }
            //遍历组装
            List<OnTimeDeliveryRateStatisticsListDTO> finalResult2 = result;
            list.forEach(l -> {
                l.setQoqValue(BigDecimal.ZERO);
                l.setYoyValue(BigDecimal.ZERO);
                l.setDeliveryRate(new BigDecimal(100));
                //获取关联列表
                List<OnTimeDeliveryRateStatisticsListDTO> relatedList = finalResult2.stream().filter(r -> r.getYear().equals(l.getYear())).collect(Collectors.toList());
                if(CollUtil.isNotEmpty(relatedList)){
                    //合计超时数量
                    Integer sumOverdueCount = relatedList.stream().map(OnTimeDeliveryRateStatisticsListDTO::getOverdueOrderQuantity).reduce(0, Integer::sum);
                    //合计有效订单数量
                    Integer sumValidOrderQuantity = relatedList.stream().map(OnTimeDeliveryRateStatisticsListDTO::getValidOrderQuantity).reduce(0, Integer::sum);
                    l.setCount(sumValidOrderQuantity);
                    l.setOverdueCount(sumOverdueCount);
                    if(sumValidOrderQuantity>0){
                        BigDecimal deliveryRate = new BigDecimal(100).subtract(new BigDecimal(sumOverdueCount*100).divide(new BigDecimal(sumValidOrderQuantity), 2, RoundingMode.HALF_UP));
                        l.setDeliveryRate(deliveryRate);
                    }
                }
            });
            //环比
            for (int i = 1; i < list.size(); i++) {
                BigDecimal deliveryRate = list.get(i).getDeliveryRate();
                BigDecimal preDeliveryRate = list.get(i-1).getDeliveryRate();
                if(ObjectUtil.isNotNull(preDeliveryRate)&&ObjectUtil.isNotNull(deliveryRate)&&preDeliveryRate.multiply(deliveryRate).compareTo(BigDecimal.ZERO)!=0){
                    BigDecimal qoqValue = deliveryRate.subtract(preDeliveryRate).multiply(new BigDecimal(100)).divide(preDeliveryRate, 2, RoundingMode.HALF_UP);
                    list.get(i).setQoqValue(qoqValue);
                    list.get(i).setYoyValue(qoqValue);
                }
            }
            if(CollUtil.isNotEmpty(list)){
                list = list.stream().filter(l -> l.getYear()>=query.getStartYear()).collect(Collectors.toList());
            }
            return list;
        }
        return new ArrayList<>();
    }

    /**
     * 获取LocalDate所属的季度（格式：yyyy第x季度）
     *
     * @param date LocalDate实例
     * @return 季度字符串，例如：2025第1季度
     */
    private String getQuarterString(LocalDate date) {
        if (date == null) {
            return null;
        }
        int year = date.getYear();
        int month = date.getMonthValue(); // 1-12月
        int quarter = (month - 1) / 3 + 1; // 计算季度（1-4）
        return String.format("%d第%d季度", year, quarter);
    }

    /**
     * 获取LocalDate所属的月份（格式：yyyy-MM）
     *
     * @param date LocalDate实例
     * @return 月份字符串，例如：2025-01
     */
    private String getMonthStr(LocalDate date) {
        DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
        if (date == null) {
            return null;
        }
        return date.format(MONTH_FORMATTER);
    }

    /**
     * 获取LocalDate所属的季度（格式：yyyy第x季度）
     *
     * @param date LocalDate实例
     * @return 季度字符串，例如：2025第1季度
     */
    private String getMonthString(LocalDate date) {
        if (date == null) {
            return null;
        }
        int year = date.getYear();
        int month = date.getMonthValue(); // 1-12月
        int quarter = (month - 1) / 3 + 1; // 计算季度（1-4）
        return String.format("%d第%d季度", year, quarter);
    }

    /**
     * 到货及时率同比环比列表-月份查询
     *
     * @param query 查询参数
     * @return list
     */
    private List<TimelyDeliveryHistoryVO> getDeliveryHistoryByMonth(TimelyDeliveryQuery query) {
        List<TimelyDeliveryHistoryVO> list = new ArrayList<>();
        if (ObjectUtil.isEmpty(query.getYear())) {
            return list;
        }
        //初始化
        list.addAll(generateSlotList(query.getYear() - 1));
        list.addAll(generateSlotList(query.getYear()));
        //根据月份进行分组查询
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        wrapper.isNotNull(EsPurchaseOrder::getOrderTimeoutDate);
        //采购商、供应商
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        if (ObjectUtil.isNotNull(query.getYear())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getYear()), EsPurchaseOrder::getOrderTimeoutDate,
                    LocalDate.of(query.getYear() - 1, 1, 1).format(formatter));
        }
        if (ObjectUtil.isNotNull(query.getYear())) {
            wrapper.le(ObjectUtil.isNotNull(query.getYear()), EsPurchaseOrder::getOrderTimeoutDate,
                    LocalDate.of(query.getYear(), 12, 31).format(formatter));
        }
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(99999)
                //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_ORDERCONFIRMATIONMONTH, OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_ORDERCONFIRMATIONMONTH + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息，超时订单数量
        for (Terms.Bucket bucket : buckets) {
            //筛选匹配
            list.stream().filter(l -> l.getTimeSlot().equals(bucket.getKey().toString())).findFirst()
                    .ifPresent(vo -> {
                        //订单数量
                        Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
                        Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
                        ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
                        vo.setOverdueCount(parsedStringTerms.getBuckets().size());
                    });
        }
        //获取订单总数
        dealSumCount(query, list);
        //处理到货及时率
        list.forEach(l -> {
            l.setDeliveryRate(new BigDecimal(100));
            if (l.getCount() > 0) {
                BigDecimal overdueRate = new BigDecimal(l.getOverdueCount()).multiply(new BigDecimal(100)).divide(new BigDecimal(l.getCount()), 2, RoundingMode.HALF_UP);
                l.setDeliveryRate(l.getDeliveryRate().subtract(overdueRate).setScale(2, RoundingMode.HALF_UP));
            }
        });
        //处理同比环比
        for (int i = 0; i < list.size(); i++) {
            //环比
            if (i >= 1) {
                //处理分母为0的情况
                if (list.get(i - 1).getDeliveryRate().compareTo(BigDecimal.ZERO) == 0) {
                    list.get(i).setQoqValue(BigDecimal.ZERO);
                } else {
                    list.get(i).setQoqValue(list.get(i).getDeliveryRate()
                            .subtract(list.get(i - 1).getDeliveryRate()).setScale(6, RoundingMode.HALF_UP)
                            .divide(list.get(i - 1).getDeliveryRate(), 6, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal(100)));
                }
            }
            //同比
            if (i >= 12) {
                //处理分母为0的情况
                if (list.get(i - 12).getDeliveryRate().compareTo(BigDecimal.ZERO) == 0) {
                    list.get(i).setYoyValue(BigDecimal.ZERO);
                } else {
                    list.get(i).setYoyValue(list.get(i).getDeliveryRate()
                            .subtract(list.get(i - 12).getDeliveryRate()).setScale(6, RoundingMode.HALF_UP)
                            .divide(list.get(i - 12).getDeliveryRate(), 6, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal(100)));
                }
            }
        }
        //根据所需时间过滤
        String monthStr = getMonthStr(LocalDate.now());
        list = list.stream().filter(l -> Objects.equals(query.getYear(), l.getYear()) && monthStr.compareTo(l.getTimeSlot()) >= 0).collect(Collectors.toList());
        //月份筛选
        if(CharSequenceUtil.isNotBlank(query.getMonths())){
            // 月份多选筛选
            String[] months = query.getMonths().split(StrUtil.COMMA);
            List<Integer> monthList = new ArrayList<>();
            for (int i = 0; i < months.length; i++) {
                Integer month = Integer.parseInt(months[i]);
                monthList.add(month);
            }
            list = list.stream().filter(l -> monthList.contains(l.getMonth())).collect(Collectors.toList());
        }
        return list;
    }

    private void dealSumCount(TimelyDeliveryQuery query, List<TimelyDeliveryHistoryVO> list) {
        //根据月份进行分组查询
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //采购商、供应商
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierCode, supplierCodes);
        }
        //状态筛选
        wrapper.in(EsPurchaseOrder::getPurchaseOrderStatus, "待发货", "待收货", "待结算", "交易完成");
        //超时日期筛选
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if (ObjectUtil.isNotNull(query.getYear())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getYear()), EsPurchaseOrder::getOrderConfirmationDate,
                    LocalDateTime.of(query.getYear() - 1, 1, 1, 0, 0, 0).format(formatter));
        }
        if (ObjectUtil.isNotNull(query.getYear())) {
            wrapper.le(ObjectUtil.isNotNull(query.getYear()), EsPurchaseOrder::getOrderConfirmationDate,
                    LocalDateTime.of(query.getYear(), 12, 31, 23, 59, 59).format(formatter));
        }
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(100000)
                //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_ORDERCONFIRMATIONMONTH, OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_ORDERCONFIRMATIONMONTH + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        for (Terms.Bucket bucket : buckets) {
            //筛选匹配
            list.stream().filter(l -> l.getTimeSlot().equals(bucket.getKey().toString())).findFirst()
                    .ifPresent(vo -> {
                        //订单数量
                        Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
                        Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
                        ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
                        vo.setCount(parsedStringTerms.getBuckets().size());
                    });
        }
    }

    private void dealSumCountByYear(TimelyDeliveryQuery query, List<TimelyDeliveryHistoryVO> list) {
        //根据月份进行分组查询
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //采购商、供应商
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierCode, supplierCodes);
        }
        //状态筛选
        wrapper.in(EsPurchaseOrder::getPurchaseOrderStatus, "待发货", "待收货", "待结算", "交易完成");
        //超时日期筛选
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if (ObjectUtil.isNotNull(query.getStartYear())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartYear()), EsPurchaseOrder::getOrderConfirmationDate,
                    LocalDateTime.of(query.getStartYear() - 1, 1, 1, 0, 0, 0).format(formatter));
        }
        if (ObjectUtil.isNotNull(query.getEndYear())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndYear()), EsPurchaseOrder::getOrderConfirmationDate,
                    LocalDateTime.of(query.getEndYear(), 12, 31, 23, 59, 59).format(formatter));
        }
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(100000)
                //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_ORDERCONFIRMATIONMONTH, OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_ORDERCONFIRMATIONMONTH + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息
        for (Terms.Bucket bucket : buckets) {
            //筛选匹配
            list.stream().filter(l -> l.getTimeSlot().equals(bucket.getKey().toString())).findFirst()
                    .ifPresent(vo -> {
                        //订单数量
                        Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
                        Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
                        ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
                        vo.setCount(parsedStringTerms.getBuckets().size());
                    });
        }
    }

    /**
     * 月度列表
     *
     * @param year 年
     * @return 到货及时率同比环比VO
     */
    private List<TimelyDeliveryHistoryVO> generateSlotList(int year) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        //初始化
        List<TimelyDeliveryHistoryVO> list = new ArrayList<>();
        // 遍历1-12月
        for (int month = 1; month <= OverdueStatisticConstant.MONTH_COUNT; month++) {
            YearMonth yearMonth = YearMonth.of(year, month);
            TimelyDeliveryHistoryVO vo = new TimelyDeliveryHistoryVO();
            vo.setYear(year);
            vo.setMonth(month);
            vo.setTimeSlot(yearMonth.format(formatter));
            vo.setCount(0);
            vo.setOverdueCount(0);
            list.add(vo);
        }
        return list;
    }

    /**
     * 季度列表
     *
     * @param year 年
     * @return 到货及时率同比环比VO
     */
    private List<TimelyDeliveryHistoryVO> generateSlotListQuarter(int year) {
        // 遍历
        List<TimelyDeliveryHistoryVO> list = new ArrayList<>();
        for (int quarter = 1; quarter <= OverdueStatisticConstant.QUARTER_COUNT; quarter++) {
            TimelyDeliveryHistoryVO vo = new TimelyDeliveryHistoryVO();
            vo.setYear(year);
            vo.setQuarter(quarter);
            vo.setTimeSlot(format(year + "第%d季度", quarter));
            vo.setCount(0);
            vo.setOverdueCount(0);
            list.add(vo);
        }
        return list;
    }

    /**
     * 季度列表
     *
     * @param year 年
     * @return 到货及时率同比环比VO
     */
    private List<TimelyDeliveryHistoryVO> generateSlotListYear(int year) {
        // 遍历
        List<TimelyDeliveryHistoryVO> list = new ArrayList<>();
        TimelyDeliveryHistoryVO vo = new TimelyDeliveryHistoryVO();
        vo.setYear(year);
        vo.setTimeSlot(format("%d年", year));
        vo.setCount(0);
        vo.setOverdueCount(0);
        list.add(vo);
        return list;
    }

    /**
     * 到货及时率同比环比列表-季度查询
     *
     * @param query 查询参数
     * @return list
     */
    private List<TimelyDeliveryHistoryVO> getDeliveryHistoryByQuarter(TimelyDeliveryQuery query) {
        List<TimelyDeliveryHistoryVO> list = new ArrayList<>();
        if (ObjectUtil.isEmpty(query.getYear())) {
            return list;
        }
        //初始化
        list.addAll(generateSlotList(query.getYear() - 1));
        list.addAll(generateSlotList(query.getYear()));
        //根据月份进行分组查询
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        wrapper.isNotNull(EsPurchaseOrder::getOrderTimeoutDate);
        //采购商、供应商
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        if (ObjectUtil.isNotNull(query.getYear())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getYear()), EsPurchaseOrder::getOrderTimeoutDate,
                    LocalDate.of(query.getYear() - 1, 1, 1).format(formatter));
        }
        if (ObjectUtil.isNotNull(query.getYear())) {
            wrapper.le(ObjectUtil.isNotNull(query.getYear()), EsPurchaseOrder::getOrderTimeoutDate,
                    LocalDate.of(query.getYear(), 12, 31).format(formatter));
        }
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(100000)
                //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_ORDERCONFIRMATIONMONTH, OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_ORDERCONFIRMATIONMONTH + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息，超时订单数量
        for (Terms.Bucket bucket : buckets) {
            //筛选匹配
            list.stream().filter(l -> l.getTimeSlot().equals(bucket.getKey().toString())).findFirst()
                    .ifPresent(vo -> {
                        //订单数量
                        Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
                        Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
                        ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
                        vo.setOverdueCount(parsedStringTerms.getBuckets().size());
                    });
        }
        //获取订单总数
        dealSumCount(query, list);
        //初始化季度列表
        List<TimelyDeliveryHistoryVO> listQuarter = new ArrayList<>();
        listQuarter.addAll(generateSlotListQuarter(query.getYear() - 1));
        listQuarter.addAll(generateSlotListQuarter(query.getYear()));
        //遍历匹配汇总数量
        for (TimelyDeliveryHistoryVO quarterHv : listQuarter) {
            //筛选关联月份
            List<TimelyDeliveryHistoryVO> monthList = list.stream().filter(m ->
                    quarterHv.getYear().equals(m.getYear())
                            && (m.getMonth() / 3 + 1) == quarterHv.getQuarter()).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(monthList)) {
                quarterHv.setCount(monthList.stream().mapToInt(TimelyDeliveryHistoryVO::getCount).sum());
                quarterHv.setOverdueCount(monthList.stream().mapToInt(TimelyDeliveryHistoryVO::getOverdueCount).sum());
                //季度汇总计数
                quarterHv.setDeliveryRate(new BigDecimal(100));
                if (quarterHv.getCount() > 0) {
                    BigDecimal overdueRate = new BigDecimal(quarterHv.getOverdueCount()).multiply(new BigDecimal(100)).divide(new BigDecimal(quarterHv.getCount()), 2, RoundingMode.HALF_UP);
                    quarterHv.setDeliveryRate(quarterHv.getDeliveryRate().subtract(overdueRate).setScale(2, RoundingMode.HALF_UP));
                }
            }
        }
        //处理同比环比
        for (int i = 0; i < listQuarter.size(); i++) {
            //环比
            if (i >= 1) {
                //处理分母为0的情况
                if (listQuarter.get(i - 1).getDeliveryRate().compareTo(BigDecimal.ZERO) == 0) {
                    listQuarter.get(i).setQoqValue(BigDecimal.ZERO);
                } else {
                    listQuarter.get(i).setQoqValue(listQuarter.get(i).getDeliveryRate()
                            .subtract(listQuarter.get(i - 1).getDeliveryRate()).setScale(6, RoundingMode.HALF_UP)
                            .divide(listQuarter.get(i - 1).getDeliveryRate(), 6, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal(100)));
                }
            }
            //同比
            if (i >= 4) {
                //处理分母为0的情况
                if (listQuarter.get(i - 4).getDeliveryRate().compareTo(BigDecimal.ZERO) == 0) {
                    listQuarter.get(i).setYoyValue(BigDecimal.ZERO);
                } else {
                    listQuarter.get(i).setYoyValue(listQuarter.get(i).getDeliveryRate()
                            .subtract(listQuarter.get(i - 4).getDeliveryRate()).setScale(6, RoundingMode.HALF_UP)
                            .divide(listQuarter.get(i - 4).getDeliveryRate(), 6, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal(100)));
                }
            }
        }
        //过滤时间范围
        String quarterStr = getQuarterString(LocalDate.now());
        listQuarter = listQuarter.stream().filter(q -> q.getYear().equals(query.getYear()) && quarterStr.compareTo(q.getTimeSlot()) >= 0).collect(Collectors.toList());
        return listQuarter;
    }

    /**
     * 到货及时率同比环比列表-季度查询
     *
     * @param query 查询参数
     * @return list
     */
    private List<TimelyDeliveryHistoryVO> getDeliveryHistoryByYear(TimelyDeliveryQuery query) {
        if (ObjectUtil.isNull(query.getStartYear()) || ObjectUtil.isNull(query.getEndYear())) {
            throw new ValidateCodeException("请选择开始结束年份");
        }
        List<TimelyDeliveryHistoryVO> list = new ArrayList<>();
        //初始化
        int year = query.getStartYear() - 1;
        while (year <= query.getEndYear()) {
            list.addAll(generateSlotList(year));
            year++;
        }
        //根据月份进行分组查询
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        wrapper.isNotNull(EsPurchaseOrder::getOrderTimeoutDate);
        //采购商、供应商
        if (CharSequenceUtil.isNotBlank(query.getSupplierName())) {
            List<String> suppliers = Arrays.asList(query.getSupplierName().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierName, suppliers);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierCode, supplierCodes);
        }
        //超时日期筛选
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        if (ObjectUtil.isNotNull(query.getStartYear())) {
            wrapper.ge(ObjectUtil.isNotNull(query.getStartYear()), EsPurchaseOrder::getOrderTimeoutDate,
                    LocalDate.of(query.getStartYear() - 1, 1, 1).format(formatter));
        }
        if (ObjectUtil.isNotNull(query.getEndYear())) {
            wrapper.le(ObjectUtil.isNotNull(query.getEndYear()), EsPurchaseOrder::getOrderTimeoutDate,
                    LocalDate.of(query.getEndYear(), 12, 31).format(formatter));
        }
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(100000)
                //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_ORDERCONFIRMATIONMONTH, OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        //注意 单keyword类型 分组不需要在字段名称后面拼接keyword
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_ORDERCONFIRMATIONMONTH + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息，超时订单数量
        for (Terms.Bucket bucket : buckets) {
            //筛选匹配
            list.stream().filter(l -> l.getTimeSlot().equals(bucket.getKey().toString())).findFirst()
                    .ifPresent(vo -> {
                        //订单数量
                        Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
                        Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
                        ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
                        vo.setOverdueCount(parsedStringTerms.getBuckets().size());
                    });
        }
        //获取订单总数
        dealSumCountByYear(query, list);
        //初始化季度列表
        List<TimelyDeliveryHistoryVO> listYear = new ArrayList<>();
        int yearInit = query.getStartYear() - 1;
        while (yearInit <= query.getEndYear()) {
            listYear.addAll(generateSlotListYear(yearInit));
            yearInit++;
        }
        //遍历匹配汇总数量
        for (TimelyDeliveryHistoryVO yearHv : listYear) {
            //筛选关联月份
            List<TimelyDeliveryHistoryVO> monthList = list.stream().filter(m ->
                    yearHv.getYear().equals(m.getYear())).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(monthList)) {
                yearHv.setCount(monthList.stream().mapToInt(TimelyDeliveryHistoryVO::getCount).sum());
                yearHv.setOverdueCount(monthList.stream().mapToInt(TimelyDeliveryHistoryVO::getOverdueCount).sum());
                //季度汇总计数
                yearHv.setDeliveryRate(new BigDecimal(100));
                if (yearHv.getCount() > 0) {
                    BigDecimal overdueRate = new BigDecimal(yearHv.getOverdueCount()).multiply(new BigDecimal(100)).divide(new BigDecimal(yearHv.getCount()), 2, RoundingMode.HALF_UP);
                    yearHv.setDeliveryRate(yearHv.getDeliveryRate().subtract(overdueRate).setScale(2, RoundingMode.HALF_UP));
                }
            }
        }
        //处理同比环比
        for (int i = 0; i < listYear.size(); i++) {
            //环比
            if (i >= 1) {
                //处理分母为0的情况
                if (listYear.get(i - 1).getDeliveryRate().compareTo(BigDecimal.ZERO) == 0) {
                    listYear.get(i).setQoqValue(BigDecimal.ZERO);
                } else {
                    listYear.get(i).setQoqValue(listYear.get(i).getDeliveryRate()
                            .subtract(listYear.get(i - 1).getDeliveryRate()).setScale(6, RoundingMode.HALF_UP)
                            .divide(listYear.get(i - 1).getDeliveryRate(), 6, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal(100)));
                }
                //同比一样
                listYear.get(i).setYoyValue(listYear.get(i).getQoqValue());
            }
        }
        listYear = listYear.stream().filter(q -> query.getStartYear() <= q.getYear()
                && query.getEndYear() >= q.getYear()
                && LocalDate.now().getYear() >= q.getYear()).collect(Collectors.toList());
        return listYear;
    }
}
