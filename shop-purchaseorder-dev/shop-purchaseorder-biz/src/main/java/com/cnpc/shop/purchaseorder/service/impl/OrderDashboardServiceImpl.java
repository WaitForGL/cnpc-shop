package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.admin.api.entity.SysDept;
import com.cnpc.shop.admin.api.feign.RemoteDeptService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.constant.OrderConstant;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.dto.CnpcSupplierSkuDTO;
import com.cnpc.shop.purchaseorder.dto.MonthRange;
import com.cnpc.shop.purchaseorder.entity.CommodityBidding;
import com.cnpc.shop.purchaseorder.entity.DepartmentMap;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import com.cnpc.shop.purchaseorder.entity.Supplier;
import com.cnpc.shop.purchaseorder.handler.LegacyPetitionTemplateHandler;
import com.cnpc.shop.purchaseorder.mapper.CommodityBiddingMapper;
import com.cnpc.shop.purchaseorder.mapper.DepartmentMapMapper;
import com.cnpc.shop.purchaseorder.mapper.SupplierMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsPurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.query.CommodityTransactionVolumeQuery;
import com.cnpc.shop.purchaseorder.query.accountsddashboard.OrderDashboardQuery;
import com.cnpc.shop.purchaseorder.service.OrderDashboardService;
import com.cnpc.shop.purchaseorder.util.PageUtils;
import com.cnpc.shop.purchaseorder.util.ProdInfoUtils;
import com.cnpc.shop.purchaseorder.vo.accountsddashboard.*;
import com.cnpc.shop.purchaseorder.vo.order.CnpcTransactionVolumeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.aggregations.Aggregation;
import org.elasticsearch.search.aggregations.bucket.MultiBucketsAggregation;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.ParsedSum;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @author liu2Yuan
 * @date 2025/9/18 11:25
 * @description: 订单看板统计
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderDashboardServiceImpl implements OrderDashboardService {

    // 定义输入月份的格式（yyyy-MM）
    private static final DateTimeFormatter INPUT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    // 定义输出时间的格式（yyyy-MM-dd HH:mm:ss）
    private static final DateTimeFormatter OUTPUT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final SupplierMapper supplierMapper;
    private final DepartmentMapMapper departmentMapMapper;
    private final EsPurchaseOrderMapper esPurchaseOrderMapper;
    private final RemoteDeptService remoteDeptService;
    private final CommodityBiddingMapper commodityBiddingMapper;
    private final RestHighLevelClient restHighLevelClient;

    @Override
    public List<OrderAmountStatisticVO> getVendorAnalysis(OrderDashboardQuery query) {
        //初始化查询构造器
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //依据供应商分组
        wrapper.size(999999)
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_SUPPLIER_CODE + ".keyword")
                //合计金额
                .sum(EsPurchaseOrder::getLineItemTotalPrice);
        buildEsWrapper(query, wrapper);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_SUPPLIER_CODE + ".keywordTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //查询供应商
        List<Supplier> suppliers = supplierMapper.selectList(Wrappers.lambdaQuery());
        Map<String, String> map = convertToMap(suppliers);
        //初始化供应商分析统计列表
        List<OrderAmountStatisticVO> statisticVos = new ArrayList<>();
        buckets.forEach(bucket -> {
            OrderAmountStatisticVO orderAmountStatisticVO = new OrderAmountStatisticVO();
            orderAmountStatisticVO.setSupplierCode(bucket.getKeyAsString());
            orderAmountStatisticVO.setSupplierName(map.get(bucket.getKeyAsString()));
            //金额合计
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
            ParsedSum parsedSum = (ParsedSum) aggregation;
            orderAmountStatisticVO.setOrderAmount(BigDecimal.valueOf(parsedSum.getValue()).divide(new BigDecimal(10000), 6, RoundingMode.UP).setScale(2, RoundingMode.HALF_UP));
            statisticVos.add(orderAmountStatisticVO);
        });
        //降序
        if (CollUtil.isNotEmpty(statisticVos)) {
            statisticVos.sort(Comparator.comparing(OrderAmountStatisticVO::getOrderAmount).reversed());
        }
        //获取供应商订单数量
        List<OrderAmountStatisticVO> list = getOrderCountAnalysis(query);
        Map<String, Integer> countMap = list.stream().collect(Collectors.toMap(OrderAmountStatisticVO::getSupplierCode, OrderAmountStatisticVO::getOrderCount));
        //遍历匹配
        statisticVos.forEach(o -> o.setOrderCount(countMap.get(o.getSupplierCode())));
        return statisticVos;
    }

    private List<OrderAmountStatisticVO> getOrderCountAnalysis(OrderDashboardQuery query) {
        //初始化查询构造器
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //依据供应商分组
        wrapper.size(999999)
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_SUPPLIER_CODE + ".keyword", OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO)
                //合计金额
                .sum(EsPurchaseOrder::getLineItemTotalPrice);
        buildEsWrapper(query, wrapper);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_SUPPLIER_CODE + ".keyword" + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //查询供应商
        List<Supplier> suppliers = supplierMapper.selectList(Wrappers.lambdaQuery());
        Map<String, String> map = convertToMap(suppliers);
        //初始化供应商分析统计列表
        List<OrderAmountStatisticVO> statisticVos = new ArrayList<>();
        buckets.forEach(bucket -> {
            OrderAmountStatisticVO orderAmountStatisticVO = new OrderAmountStatisticVO();
            orderAmountStatisticVO.setSupplierCode(bucket.getKeyAsString());
            orderAmountStatisticVO.setSupplierName(map.get(bucket.getKeyAsString()));
            //订单数量
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            orderAmountStatisticVO.setOrderCount(parsedStringTerms.getBuckets().size());
            statisticVos.add(orderAmountStatisticVO);
        });
        //降序
        if (CollUtil.isNotEmpty(statisticVos)) {
            statisticVos.sort(Comparator.comparing(OrderAmountStatisticVO::getOrderCount).reversed());
        }
        return statisticVos;
    }

    private static void buildEsWrapper(OrderDashboardQuery query, LambdaEsQueryWrapper<EsPurchaseOrder> wrapper) {
        //订单数据范围
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        //订单状态
        if (CharSequenceUtil.isNotBlank(query.getPurchaseOrderStatus())) {
            List<String> statusList = Arrays.asList(query.getPurchaseOrderStatus().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getPurchaseOrderStatus, statusList);
        }
        //使用供应商编码查询
        if (CharSequenceUtil.isNotBlank(query.getSupplierCode())) {
            List<String> supplierCodes = Arrays.asList(query.getSupplierCode().split(StrUtil.COMMA));
            wrapper.in(EsPurchaseOrder::getSupplierCode, supplierCodes);
        }
        //时间查询
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if (ObjectUtil.isNotNull(query.getOrderCreationDateStart())) {
            wrapper.ge(EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateStart().atStartOfDay().format(formatter));
        }
        if (ObjectUtil.isNotNull(query.getOrderCreationDateEnd())) {
            wrapper.lt(EsPurchaseOrder::getOrderCreationDate, query.getOrderCreationDateEnd().plusDays(1).atStartOfDay().format(formatter));
        }
        if (ObjectUtil.isNotNull(query.getOrderConfirmationDateStart())) {
            wrapper.ge(EsPurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart().atStartOfDay().format(formatter));
        }
        if (ObjectUtil.isNotNull(query.getOrderConfirmationDateEnd())) {
            wrapper.lt(EsPurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateEnd().plusDays(1).atStartOfDay().format(formatter));
        }
        if (ObjectUtil.isNotNull(query.getOrderCancellationDateStart())) {
            wrapper.ge(EsPurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateStart().atStartOfDay().format(formatter));
        }
        if (ObjectUtil.isNotNull(query.getOrderCancellationDateEnd())) {
            wrapper.lt(EsPurchaseOrder::getOrderCancellationDate, query.getOrderCancellationDateEnd().plusDays(1).atStartOfDay().format(formatter));
        }
    }

    @Override
    public List<OrderUserCountVO> getPurchasingUnitAnalysis(OrderDashboardQuery query) {
        //初始化查询构造器
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //依据供应商分组
        wrapper.size(999999)
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_REGION_COMPANY, OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO);
        buildEsWrapper(query, wrapper);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_REGION_COMPANY + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        List<OrderUserCountVO> statisticVos = new ArrayList<>();
        buckets.forEach(bucket -> {
            OrderUserCountVO orderUserCountVO = new OrderUserCountVO();
            orderUserCountVO.setRegionCompany(bucket.getKeyAsString());
            //订单数量
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get(OverdueStatisticConstant.ORDER_FIELD_PURCHASEORDERNO + OverdueStatisticConstant.ES_TERMS);
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            orderUserCountVO.setOrderCount(parsedStringTerms.getBuckets().size());
            statisticVos.add(orderUserCountVO);
        });
        //查询局级单位关联map
        List<DepartmentMap> departmentMapList = departmentMapMapper.selectList(Wrappers.lambdaQuery());
        Map<String, String> deptRelateMap = departmentMapList.stream().collect(Collectors.toMap(DepartmentMap::getRelatedCode, d -> String.valueOf(d.getDepartmentId()), (e, r) -> r, HashMap::new));
        //遍历组装
        statisticVos.forEach(o -> {
            String departmentId = deptRelateMap.get(o.getRegionCompany());
            if (ObjectUtil.isNotNull(departmentId)) {
                o.setRelatedDeptId(departmentId);
                o.setRegionCompanyName(departmentId);
            } else {
                //没有配置映射关系的设置名称为地区公司编码
                o.setRegionCompanyName(o.getRegionCompany());
            }
        });
        //按局级单位id 分组并且合计
        Map<String, Integer> sumMap = statisticVos.stream().filter(s -> CharSequenceUtil.isNotBlank(s.getRegionCompanyName())).collect(Collectors.groupingBy(OrderUserCountVO::getRegionCompanyName, Collectors.summingInt(OrderUserCountVO::getOrderCount)));
        List<OrderUserCountVO> orderUserCountVos = new ArrayList<>();
        sumMap.forEach((key, value) -> {
            OrderUserCountVO orderUserCountVO = new OrderUserCountVO();
            orderUserCountVO.setRegionCompanyName(key);
            orderUserCountVO.setOrderCount(value);
            orderUserCountVos.add(orderUserCountVO);
        });
        orderUserCountVos.sort(Comparator.comparing(OrderUserCountVO::getOrderCount).reversed());
        //金额赋值
        List<OrderUserCountVO> purchasingUnitAmountList = getPurchasingUnitAmount(query);
        Map<String, BigDecimal> map = purchasingUnitAmountList.stream().collect(Collectors.toMap(OrderUserCountVO::getRegionCompanyName, OrderUserCountVO::getOrderAmount));
        orderUserCountVos.forEach(o -> o.setOrderAmount(map.get(o.getRegionCompanyName())));
        //获取部门信息并赋值
        dealAbbreviationName(departmentMapList, orderUserCountVos);
        return orderUserCountVos;
    }

    /**
     * 获取部门信息并赋值
     *
     * @param departmentMapList 映射部门
     * @param orderUserCountVos 结果列表
     */
    private void dealAbbreviationName(List<DepartmentMap> departmentMapList, List<OrderUserCountVO> orderUserCountVos) {
        if (CollUtil.isEmpty(orderUserCountVos)) {
            return;
        }
        String deptIds = departmentMapList.stream().map(d -> d.getDepartmentId().toString()).collect(Collectors.joining(","));
        List<SysDept> depts = remoteDeptService.getDeptListByDeptIds(deptIds, SecurityConstants.FROM_IN).getData();
        if (CollUtil.isNotEmpty(depts)) {
            Map<String, SysDept> deptMap = depts.stream().collect(Collectors.toMap(d -> d.getDeptId().toString(), d -> d));
            orderUserCountVos.forEach(o -> {
                SysDept sysDept = deptMap.get(o.getRegionCompanyName());
                if (ObjectUtil.isNotNull(sysDept)) {
                    if (CharSequenceUtil.isNotBlank(sysDept.getDeptAbbreviationName())) {
                        o.setRegionCompanyName(sysDept.getDeptAbbreviationName());
                    } else {
                        o.setRegionCompanyName(sysDept.getName());
                    }
                }
            });
        }
    }

    /**
     * 采购用户金额统计
     *
     * @param query q
     * @return list
     */
    private List<OrderUserCountVO> getPurchasingUnitAmount(OrderDashboardQuery query) {
        //初始化查询构造器
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //依据供应商分组
        wrapper.size(999999)
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_REGION_COMPANY)
                .sum(EsPurchaseOrder::getLineItemTotalPrice);
        buildEsWrapper(query, wrapper);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get(OverdueStatisticConstant.ORDER_FIELD_REGION_COMPANY + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        List<OrderUserCountVO> statisticVos = new ArrayList<>();
        buckets.forEach(bucket -> {
            OrderUserCountVO orderUserCountVO = new OrderUserCountVO();
            orderUserCountVO.setRegionCompany(bucket.getKeyAsString());
            //金额合计
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
            ParsedSum parsedSum = (ParsedSum) aggregation;
            orderUserCountVO.setOrderAmount(BigDecimal.valueOf(parsedSum.getValue()).divide(new BigDecimal(10000), 6, RoundingMode.UP).setScale(2, RoundingMode.HALF_UP));
            statisticVos.add(orderUserCountVO);
        });
        //查询局级单位关联map
        List<DepartmentMap> departmentMapList = departmentMapMapper.selectList(Wrappers.lambdaQuery());
        Map<String, String> deptRelateMap = departmentMapList.stream().collect(Collectors.toMap(DepartmentMap::getRelatedCode, d -> String.valueOf(d.getDepartmentId()), (e, r) -> r, HashMap::new));
        //遍历组装
        statisticVos.forEach(o -> {
            String departmentId = deptRelateMap.get(o.getRegionCompany());
            if (ObjectUtil.isNotNull(departmentId)) {
                o.setRelatedDeptId(departmentId);
                o.setRegionCompanyName(departmentId);
            } else {
                //没有配置映射关系的设置名称为地区公司编码
                o.setRegionCompanyName(o.getRegionCompany());
            }
        });
        //按局级单位id 分组并且合计
        Map<String, BigDecimal> sumMap = statisticVos.stream().filter(s -> CharSequenceUtil.isNotBlank(s.getRegionCompanyName())).collect(Collectors.groupingBy(OrderUserCountVO::getRegionCompanyName, Collectors.reducing(BigDecimal.ZERO, OrderUserCountVO::getOrderAmount, BigDecimal::add)));
        List<OrderUserCountVO> orderUserCountVos = new ArrayList<>();
        sumMap.forEach((key, value) -> {
            OrderUserCountVO orderUserCountVO = new OrderUserCountVO();
            orderUserCountVO.setRegionCompanyName(key);
            orderUserCountVO.setOrderAmount(value);
            orderUserCountVos.add(orderUserCountVO);
        });
        return orderUserCountVos;
    }


    @Override
    public List<OrderUserCountVO> getOrderUserCountList(OrderDashboardQuery query) {
        //初始化查询构造器
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //依据供应商分组
        wrapper.size(999999)
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_REGION_COMPANY, "creator.keyword");
        buildEsWrapper(query, wrapper);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("regionCompanyTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        List<OrderUserCountVO> statisticVos = new ArrayList<>();
        buckets.forEach(bucket -> {
            OrderUserCountVO orderUserCountVO = new OrderUserCountVO();
            orderUserCountVO.setRegionCompany(bucket.getKeyAsString());
            //订单数量
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("creator.keyword" + OverdueStatisticConstant.ES_TERMS);
            ParsedStringTerms parsedStringTerms = (ParsedStringTerms) aggregation;
            orderUserCountVO.setUserCount(parsedStringTerms.getBuckets().size());
            statisticVos.add(orderUserCountVO);
        });
        //查询局级单位关联map
        List<DepartmentMap> departmentMapList = departmentMapMapper.selectList(Wrappers.lambdaQuery());
        Map<String, String> deptRelateMap = departmentMapList.stream().collect(Collectors.toMap(DepartmentMap::getRelatedCode, d -> String.valueOf(d.getDepartmentId()), (e, r) -> r, HashMap::new));
        //遍历组装
        statisticVos.forEach(o -> {
            String departmentId = deptRelateMap.get(o.getRegionCompany());
            if (ObjectUtil.isNotNull(departmentId)) {
                o.setRelatedDeptId(departmentId);
                o.setRegionCompanyName(departmentId);
            } else {
                //没有配置映射关系的设置名称为地区公司编码
                o.setRegionCompanyName(o.getRegionCompany());
            }
        });
        //按局级单位id 分组并且合计
        Map<String, Integer> sumMap = statisticVos.stream().filter(s -> CharSequenceUtil.isNotBlank(s.getRegionCompanyName())).collect(Collectors.groupingBy(OrderUserCountVO::getRegionCompanyName, Collectors.summingInt(OrderUserCountVO::getUserCount)));
        List<OrderUserCountVO> orderUserCountVos = new ArrayList<>();
        sumMap.forEach((key, value) -> {
            OrderUserCountVO orderUserCountVO = new OrderUserCountVO();
            orderUserCountVO.setRegionCompanyName(key);
            orderUserCountVO.setUserCount(value);
            orderUserCountVos.add(orderUserCountVO);
        });
        orderUserCountVos.sort(Comparator.comparing(OrderUserCountVO::getUserCount).reversed());
        //获取部门信息并赋值
        dealAbbreviationName(departmentMapList, orderUserCountVos);
        return orderUserCountVos;
    }

    @Override
    public OrderUserAmountSummary getOrderUserAmountList(OrderDashboardQuery query) {
        OrderUserAmountSummary orderUserAmountSummary = new OrderUserAmountSummary();
        //初始化查询构造器
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //依据供应商分组
        wrapper.size(999999)
                .groupBy(OverdueStatisticConstant.ORDER_FIELD_REGION_COMPANY)
                //合计金额
                .sum(EsPurchaseOrder::getLineItemTotalPrice);
        buildEsWrapper(query, wrapper);
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("regionCompanyTerms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        List<OrderUserCountVO> statisticVos = new ArrayList<>();
        buckets.forEach(bucket -> {
            OrderUserCountVO orderUserCountVO = new OrderUserCountVO();
            orderUserCountVO.setRegionCompany(bucket.getKeyAsString());
            //金额合计
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
            ParsedSum parsedSum = (ParsedSum) aggregation;
            orderUserCountVO.setOrderAmount(BigDecimal.valueOf(parsedSum.getValue()).divide(new BigDecimal(10000), 6, RoundingMode.UP).setScale(0, RoundingMode.HALF_UP));
            statisticVos.add(orderUserCountVO);
        });
        //查询局级单位关联map
        List<DepartmentMap> departmentMapList = departmentMapMapper.selectList(Wrappers.lambdaQuery());
        Map<String, String> deptRelateMap = departmentMapList.stream().collect(Collectors.toMap(DepartmentMap::getRelatedCode, d -> String.valueOf(d.getDepartmentId()), (e, r) -> r, HashMap::new));
        //遍历组装
        statisticVos.forEach(o -> {
            String departmentId = deptRelateMap.get(o.getRegionCompany());
            if (ObjectUtil.isNotNull(departmentId)) {
                o.setRelatedDeptId(departmentId);
                o.setRegionCompanyName(departmentId);
            } else {
                //没有配置映射关系的设置名称为地区公司编码
                o.setRegionCompanyName(o.getRegionCompany());
            }
        });
        //按局级单位id 分组并且合计
        Map<String, BigDecimal> sumMap = statisticVos.stream().filter(s -> CharSequenceUtil.isNotBlank(s.getRegionCompanyName())).collect(Collectors.groupingBy(OrderUserCountVO::getRegionCompanyName, Collectors.reducing(BigDecimal.ZERO, OrderUserCountVO::getOrderAmount, BigDecimal::add)));
        List<OrderUserCountVO> orderUserCountVos = new ArrayList<>();
        List<OrderUserCountVO> finalOrderUserCountVos = orderUserCountVos;
        sumMap.forEach((key, value) -> {
            OrderUserCountVO orderUserCountVO = new OrderUserCountVO();
            orderUserCountVO.setRegionCompanyName(key);
            orderUserCountVO.setOrderAmount(value);
            finalOrderUserCountVos.add(orderUserCountVO);
        });

        List<OrderUserCountVO> list = finalOrderUserCountVos.stream().sorted(Comparator.comparing(OrderUserCountVO::getOrderAmount).reversed()).limit(10).collect(Collectors.toList());
        //获取部门信息并赋值
        dealAbbreviationName(departmentMapList, list);
        orderUserAmountSummary.setOrderUserCountList(list);
        //汇总描述
        StringBuilder sb = new StringBuilder();
        for (OrderUserCountVO vo : list) {
            sb.append(vo.getRegionCompanyName()).append("（").append(vo.getOrderAmount()).append("万元），");
        }
        if (CharSequenceUtil.isNotBlank(sb.toString())) {
            sb.deleteCharAt(sb.length() - 1);
            orderUserAmountSummary.setSummaryDesc(sb.toString());
        }
        return orderUserAmountSummary;
    }

    @Override
    public List<GrossMerchandiseVolumeVO> getGrossMerchandiseVolumeList(String yearMonth) {
        //初始化统计结果列表
        //云梦泽(得到A码数据)
        List<GrossMerchandiseVolumeVO> vosYmz = new ArrayList<>();
        extractedVolumeListYmz(yearMonth, OrderConstant.DATASOURCE_YMZ, vosYmz);
        //物采(得到26码数据)
        List<GrossMerchandiseVolumeVO> vosWc = new ArrayList<>();
        extractedVolumeListWc(yearMonth, OrderConstant.DATASOURCE_WC, vosWc);
        //查询所有编码映射
        List<CommodityBidding> commodityBiddingList = commodityBiddingMapper.selectList(Wrappers.<CommodityBidding>lambdaQuery()
                .select(
                        CommodityBidding::getMaterialDescription, CommodityBidding::getSupplierSku, CommodityBidding::getCnpcMaterialCode, CommodityBidding::getMaterialCode,
                        CommodityBidding::getMaterialDescriptionReplace, CommodityBidding::getCnpcMaterialCodeReplace
                )
                .isNotNull(CommodityBidding::getMaterialDescription)
                .isNotNull(CommodityBidding::getSupplierSku)
                .isNotNull(CommodityBidding::getCnpcMaterialCode)
        );
        //mdm cnpc码map
        Map<String, String> mapMdmCnpcCode = commodityBiddingList.stream().collect(Collectors.toMap(CommodityBidding::getMaterialCode, CommodityBidding::getCnpcMaterialCode, (existing, replacement) -> replacement));
        // sku cnpc码map
        Map<String, String> mapCnpcCode = commodityBiddingList.stream().collect(Collectors.toMap(CommodityBidding::getSupplierSku, CommodityBidding::getCnpcMaterialCode, (existing, replacement) -> replacement));
        Map<String, String> mapCnpcDesc = commodityBiddingList.stream().collect(Collectors.toMap(CommodityBidding::getCnpcMaterialCode, CommodityBidding::getMaterialDescription, (existing, replacement) -> replacement));
        //查询替换新编码的
        List<CommodityBidding> replaceList = commodityBiddingList.stream().filter(c -> CharSequenceUtil.isNotBlank(c.getCnpcMaterialCode())).collect(Collectors.toList());
        Map<String, String> cnpcMaterialCodeReplaceMap = replaceList.stream().collect(Collectors.toMap(CommodityBidding::getCnpcMaterialCode, CommodityBidding::getCnpcMaterialCodeReplace, (existing, replacement) -> replacement));
        //遍历匹配
        vosWc.forEach(w -> {
            w.setMaterialCode(mapMdmCnpcCode.get(w.getMaterialCode()));
            w.setMaterialDescription(mapCnpcDesc.get(w.getMaterialCode()));
            //26编码替换
            String cnpcMaterialCodeReplace = cnpcMaterialCodeReplaceMap.get(w.getMaterialCode());
            if (CharSequenceUtil.isNotBlank(cnpcMaterialCodeReplace)) {
                w.setMaterialCode(cnpcMaterialCodeReplace);
            }
        });
        vosYmz.forEach(w -> {
            w.setMaterialCode(mapCnpcCode.get(w.getMaterialCode()));
            w.setMaterialDescription(mapCnpcDesc.get(w.getMaterialCode()));
            //cnpc编码替换
            String cnpcMaterialCodeReplace = cnpcMaterialCodeReplaceMap.get(w.getMaterialCode());
            if (CharSequenceUtil.isNotBlank(cnpcMaterialCodeReplace)) {
                w.setMaterialCode(cnpcMaterialCodeReplace);
            }
        });
        vosYmz.addAll(vosWc);
        //合并数据
        return getGrossMerchandiseVolumeMerge(vosYmz);
    }

    @Override
    public GrossMerchandiseVolumeSumVO getGrossMerchandiseVolumePage(String yearMonth, Page page) {
        GrossMerchandiseVolumeSumVO vo = new GrossMerchandiseVolumeSumVO();
        List<GrossMerchandiseVolumeVO> list = getGrossMerchandiseVolumeList(yearMonth);
        //合计结果
        BigDecimal sum = list.stream().map(GrossMerchandiseVolumeVO::getSumVolume).filter(ObjectUtil::isNotNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal currentSum = list.stream().map(GrossMerchandiseVolumeVO::getCurrentVolume).filter(ObjectUtil::isNotNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setMerchandiseVolumeSum(sum);
        vo.setMerchandiseVolumeCurrentSum(currentSum);
        //假分页
        Page<GrossMerchandiseVolumeVO> resultPage = PageUtils.fakePage(list, page);
        vo.setResultPage(resultPage);
        return vo;
    }

    private static List<GrossMerchandiseVolumeVO> getGrossMerchandiseVolumeMerge(List<GrossMerchandiseVolumeVO> vosYmz) {
        // 用于存储合并后的数据，key为物资编码，value为合并后的VO对象
        Map<String, GrossMerchandiseVolumeVO> mergeMap = new HashMap<>(80000);
        // 遍历原始列表进行合并
        for (GrossMerchandiseVolumeVO vo : vosYmz) {
            String materialCode = vo.getMaterialCode();
            // 如果map中已存在该物资编码，进行金额累加
            if (mergeMap.containsKey(materialCode)) {
                GrossMerchandiseVolumeVO existVO = mergeMap.get(materialCode);
                // 累加上月交易额，注意空值处理
                if (vo.getCurrentVolume() != null) {
                    existVO.setCurrentVolume(
                            existVO.getCurrentVolume() == null ? vo.getCurrentVolume()
                                    : existVO.getCurrentVolume().add(vo.getCurrentVolume())
                    );
                }
                // 累加累计交易额，注意空值处理
                if (vo.getSumVolume() != null) {
                    existVO.setSumVolume(
                            existVO.getSumVolume() == null ? vo.getSumVolume()
                                    : existVO.getSumVolume().add(vo.getSumVolume())
                    );
                }
            } else {
                // 如果不存在，直接放入map（保留第一条数据的所有非金额字段）
                mergeMap.put(materialCode, vo);
            }
        }
        // 将map中的值转换为List返回
        return new ArrayList<>(mergeMap.values()).stream().sorted(Comparator.comparing(GrossMerchandiseVolumeVO::getMaterialCode, Comparator.nullsLast(String::compareTo))).collect(Collectors.toList());
    }

    @Override
    public List<GrossMerchandiseVolumeExcelVO> exportVolumeList(String yearMonth) {
        List<GrossMerchandiseVolumeVO> vos = getGrossMerchandiseVolumeList(yearMonth);
        List<GrossMerchandiseVolumeExcelVO> excelVos = new ArrayList<>();
        vos.forEach(vo -> {
            GrossMerchandiseVolumeExcelVO ev = new GrossMerchandiseVolumeExcelVO();
            BeanUtil.copyProperties(vo, ev);
            excelVos.add(ev);
        });
        return excelVos;
    }

    @Override
    public CnpcTransactionVolumeVO commodityTransactionVolume(CommodityTransactionVolumeQuery query) {
        CnpcTransactionVolumeVO result = new CnpcTransactionVolumeVO().setMerchandiseVolumeSum(BigDecimal.ZERO).setMerchandiseVolumeCurrentSum(BigDecimal.ZERO);
        if (ObjectUtils.isNull(query.getOrderConfirmationDateStart()) || ObjectUtils.isNull(query.getOrderConfirmationDateEnd())) {
            return result;
        }

        //1.查询对应的订单
        List<EsPurchaseOrder> queryTimeOrders = new ArrayList<>();
        List<EsPurchaseOrder> yearTotalOrders = new ArrayList<>();
        getOrders(query, queryTimeOrders, yearTotalOrders);

        // 2. 查询标品库，整理出 26码 与 CNPC码的对应关系
        Map<String, Map<String, String>> map = get26CodeAndCnpcCodeMap();
        Map<String, String> cnpcMap = map.get("cnpcMap");
        Map<String, String> materialDescriptionMap = map.get("materialDescriptionMap");

        // 3. 查询，整理出 供应商编码+三方商品编码 与 CNPC码的对应关系
        List<CnpcSupplierSkuDTO> cnpcSupplierSkuList = supplierMapper.queryCnpcSupplierSkuMap();
        Map<String, String> cnpcSupplierSkuMap = cnpcSupplierSkuList.stream().collect(Collectors.toMap(o ->
                        o.getSupplierCode() + "_" + o.getSupplierSku()
                , CnpcSupplierSkuDTO::getCnpcCode, (existing, replacement) -> existing));

        List<EsPurchaseOrder> noMatchOrders = new ArrayList<>();
        // 4.处理订单交易额
        Map<String, BigDecimal> transactionVolumeMap = handlerOrderTransactionVolume(noMatchOrders, queryTimeOrders, cnpcMap, cnpcSupplierSkuMap);

        List<EsPurchaseOrder> noYearMatchOrders = new ArrayList<>();
        // 5.构建结果集,考虑一下累计的订单
        Map<String, BigDecimal> yearTransactionVolumeMap = yearHandlerOrderTransactionVolume(noYearMatchOrders, yearTotalOrders, cnpcMap, cnpcSupplierSkuMap);
        List<CnpcTransactionVolumeVO.TransactionVolume> transactionVolumeList = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : yearTransactionVolumeMap.entrySet()) {
            String cnpcCode = entry.getKey();
            CnpcTransactionVolumeVO.TransactionVolume vo = new CnpcTransactionVolumeVO.TransactionVolume();
            vo.setCnpcCode(cnpcCode);
            //查询日期内金额
            BigDecimal amount = transactionVolumeMap.get(cnpcCode);
            vo.setAmount(amount == null ? BigDecimal.ZERO : amount.divide(new BigDecimal(10000), 2, RoundingMode.HALF_UP));
            //累计金额
            vo.setCumulativeAmount(entry.getValue() == null ? BigDecimal.ZERO : entry.getValue().divide(new BigDecimal(10000), 2, RoundingMode.HALF_UP));
            vo.setMaterialDescription(materialDescriptionMap.get(cnpcCode));
            transactionVolumeList.add(vo);
        }
        result.setTransactionVolumes(transactionVolumeList);
        result.setNoMatchOrders(noMatchOrders);
        result.setNoYearMatchOrders(noYearMatchOrders);
        return result;
    }

    public void getOrders(CommodityTransactionVolumeQuery query, List<EsPurchaseOrder> queryTimeOrders, List<EsPurchaseOrder> yearTotalOrders) {

        CommodityTransactionVolumeQuery allOrderQuery = new CommodityTransactionVolumeQuery();
        BeanUtil.copyProperties(query, allOrderQuery);
        // ============== 核心逻辑：判断跨年，确定【年内累计】的开始时间 ==============
        LocalDate yearFirstDay;
        LocalDate startDate = query.getOrderConfirmationDateStart();
        LocalDate endDate = query.getOrderConfirmationDateEnd();
        boolean isCrossYear = startDate.getYear() != endDate.getYear();
        if (isCrossYear) {
            // 跨年 → 取【结束日期当年的1月1日】
            yearFirstDay = endDate.with(TemporalAdjusters.firstDayOfYear());
            //因为时间区间跨年，所有开始查询时间用前端传入的【开始时间】
            allOrderQuery.setOrderConfirmationDateStart(startDate);
        } else {
            // 不跨年 → 取【开始日期当年的1月1日】
            yearFirstDay = startDate.with(TemporalAdjusters.firstDayOfYear());
            allOrderQuery.setOrderConfirmationDateStart(yearFirstDay);
        }
        // 查询所有的订单
        List<EsPurchaseOrder> allPurchaseOrders = findPurchaseOrder(allOrderQuery);

        // 3. 一次循环，同时筛选出：查询区间订单 + 年内累计订单
        for (EsPurchaseOrder order : allPurchaseOrders) {
            LocalDate orderDate = order.getOrderConfirmationDate().toLocalDate();
            // 1. 筛选【你查询时间范围内】的订单（当月/自定义区间）
            if (!orderDate.isBefore(startDate) && !orderDate.isAfter(endDate)) {
                queryTimeOrders.add(order);
            }

            // 2. 【年内累计】订单（就是 allPurchaseOrders 里符合的）
            if (!orderDate.isBefore(yearFirstDay) && !orderDate.isAfter(endDate)) {
                yearTotalOrders.add(order);
            }
        }
    }

    /**
     * 处理订单交易额
     *
     * @param noMatchOrders      未匹配上的订单
     * @param purchaseOrders     所有订单数据
     * @param cnpcMap            cnpc编码映射（26码）
     * @param cnpcSupplierSkuMap cnpc编码映射（供应商编码_第三方商品编码）
     */
    private Map<String, BigDecimal> handlerOrderTransactionVolume(List<EsPurchaseOrder> noMatchOrders, List<EsPurchaseOrder> purchaseOrders, Map<String, String> cnpcMap, Map<String, String> cnpcSupplierSkuMap) {
        Map<String, BigDecimal> transactionVolumeMap = new HashMap<>();
        for (EsPurchaseOrder purchaseOrder : purchaseOrders) {
            String materialCode = purchaseOrder.getMaterialCode();
            String supplierCode = purchaseOrder.getSupplierCode();
            String supplierSku = purchaseOrder.getSupplierSku();
            BigDecimal lineItemTotalPrice = purchaseOrder.getLineItemTotalPrice();
            if (StringUtils.isNotBlank(supplierCode) && StringUtils.isNotBlank(supplierSku)) {
                // 匹配第三方商品编码
                if (cnpcSupplierSkuMap.containsKey(supplierCode + "_" + supplierSku)) {
                    String cnpcCode = cnpcSupplierSkuMap.get(supplierCode + "_" + supplierSku);
                    transactionVolumeMap.put(cnpcCode, transactionVolumeMap.getOrDefault(cnpcCode, BigDecimal.ZERO).add(lineItemTotalPrice));
                } else {
                    // 加入到未匹配的订单里
                    noMatchOrders.add(purchaseOrder);
                }
            } else if (materialCode != null && materialCode.startsWith("26")) {
                // 匹配26码
                if (cnpcMap.containsKey(materialCode)) {
                    String cnpcCode = cnpcMap.get(materialCode);
                    transactionVolumeMap.put(cnpcCode, transactionVolumeMap.getOrDefault(cnpcCode, BigDecimal.ZERO).add(lineItemTotalPrice));
                } else {
                    // 加入到未匹配的订单里
                    noMatchOrders.add(purchaseOrder);
                }
            } else {
                // 加入到未匹配的订单里
                noMatchOrders.add(purchaseOrder);
            }
        }

        return transactionVolumeMap;
    }

    private Map<String, BigDecimal> yearHandlerOrderTransactionVolume(List<EsPurchaseOrder> noMatchOrders, List<EsPurchaseOrder> purchaseOrders, Map<String, String> cnpcMap, Map<String, String> cnpcSupplierSkuMap) {
        return handlerOrderTransactionVolume(noMatchOrders, purchaseOrders, cnpcMap, cnpcSupplierSkuMap);
    }


    private Map<String, Map<String, String>> get26CodeAndCnpcCodeMap() {
        Map<String, String> cnpcMap = new HashMap<>();
        Map<String, String> materialDescriptionMap = new HashMap<>();

        // 构建查询条件
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.size(10000);
        sourceBuilder.trackTotalHits(false); // 大数据量关闭总条数统计

        sourceBuilder.fetchSource(new String[]{"mdmCode", "cnpcProductCode", "prodInfoBrand", "prodInfoName", "prodInfoModel", "prodInfoSpecifications", "prodInfoColor", "prodInfoWeight", "prodInfoMaterial", "prodInfoPower", "prodInfoVoltage", "prodInfoCapacity", "prodInfoPackingSize", "prodInfoUnit"}, null);

        // ====================== 查询条件 ======================
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // cnpcProductCode 不为空
        boolQuery.filter(QueryBuilders.existsQuery("cnpcProductCode"));

        sourceBuilder.query(boolQuery);

        // 排序（必须）
        sourceBuilder.sort("_doc", SortOrder.ASC);

        SearchRequest request = new SearchRequest("cnpc_mdm_product");
        request.source(sourceBuilder);

        try {
            SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
            SearchHit[] hits = response.getHits().getHits();

            while (hits != null && hits.length > 0) {
                for (SearchHit hit : hits) {
                    Map<String, Object> sourceAsMap = hit.getSourceAsMap();
                    if (sourceAsMap.containsKey("mdmCode") && ((String) sourceAsMap.get("mdmCode")).startsWith("26")) {
                        cnpcMap.put(sourceAsMap.get("mdmCode").toString(), sourceAsMap.get("cnpcProductCode").toString());
                    }
                    // 品牌+商品名称+型号+产品规格+颜色+重量+材质+功率+电压+容量+包装规格+计量单位
                    String materialDescription = ProdInfoUtils.getProdInfoDescription(sourceAsMap);
                    materialDescriptionMap.put(sourceAsMap.get("cnpcProductCode").toString(), materialDescription);
                }

                // 下一页
                Object[] lastSortValues = hits[hits.length - 1].getSortValues();
                sourceBuilder.searchAfter(lastSortValues);
                response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
                hits = response.getHits().getHits();
            }

        } catch (IOException e) {
            log.error("ES查询cnpc_mdm_product失败", e);
        }

        Map<String, Map<String, String>> result = new HashMap<>();
        result.put("cnpcMap", cnpcMap);
        result.put("materialDescriptionMap", materialDescriptionMap);
        return result;
    }


    /**
     * 多线程按月查询 + 每个线程独立scroll
     * 500w数据 ≈ 3~5秒
     */
    public List<EsPurchaseOrder> findPurchaseOrder(CommodityTransactionVolumeQuery query) {
        // 1. 把时间范围拆分成【月份】列表
        List<MonthRange> monthRanges = splitDateIntoMonths(query.getOrderConfirmationDateStart(), query.getOrderConfirmationDateEnd());

        // 2. 定义线程池（按月查，线程数=月份数，非常安全）
        ExecutorService executor = new ThreadPoolExecutor(4, 8, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(20), new ThreadPoolExecutor.CallerRunsPolicy());

        List<Future<List<EsPurchaseOrder>>> futures = new ArrayList<>();

        // 3. 每个月提交一个线程
        for (MonthRange range : monthRanges) {
            futures.add(executor.submit(() -> {
                // 每个线程 独立 scroll 查询一个月数据
                return queryOneMonth(range, query);
            }));
        }

        // 4. 合并所有线程结果
        List<EsPurchaseOrder> result = new ArrayList<>();
        for (Future<List<EsPurchaseOrder>> future : futures) {
            try {
                result.addAll(future.get(1, TimeUnit.MINUTES));
            } catch (Exception e) {
                log.error("多线程查询失败", e);
                throw new ValidateCodeException("查询订单数据失败");
            }
        }
        executor.shutdown();
        return result;
    }

    // ====================== 核心：单个月 独立 scroll 查询 ======================
    private List<EsPurchaseOrder> queryOneMonth(MonthRange range, CommodityTransactionVolumeQuery query) {
        List<EsPurchaseOrder> list = new ArrayList<>();

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.size(5000);
        sourceBuilder.trackTotalHits(true);

        // ===================== 只查询需要的字段！！！ =====================
        sourceBuilder.fetchSource(new String[]{
                "purchaseOrderNo", "lineItemNo", "purchaseOrderStatus",
                "supplierCode", "supplierSku", "materialCode", "lineItemTotalPrice", "orderConfirmationDate", "materialDescription"
        }, null);

        // 条件：一个月范围 + 状态
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.filter(QueryBuilders.rangeQuery("orderConfirmationDate")
                .gte(range.getStart() + " 00:00:00")
                .lte(range.getEnd() + " 23:59:59")
                .format("yyyy-MM-dd HH:mm:ss"));

        List<String> statuses = query.getPurchaseOrderStatuses();
        if (!CollectionUtils.isEmpty(statuses)) {
            boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus", statuses));
        }
        //供应商编码
        String supplierCode = query.getSupplierCode();
        if (StringUtils.isNotBlank(supplierCode)) {
            boolQuery.filter(QueryBuilders.termQuery("supplierCode.keyword", supplierCode));
        }
        //物资描述
        String materialDescription = query.getMaterialDescription();
        if (StringUtils.isNotBlank(materialDescription)) {
            boolQuery.filter(QueryBuilders.matchPhraseQuery("materialDescription", materialDescription));
        }

        sourceBuilder.query(boolQuery);

        SearchRequest request = new SearchRequest("purchase_order");
        request.source(sourceBuilder);
        request.scroll(TimeValue.timeValueMinutes(2));

        try {
            SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
            String scrollId = response.getScrollId();
            SearchHit[] hits;

            while ((hits = response.getHits().getHits()).length > 0) {
                for (SearchHit hit : hits) {
                    EsPurchaseOrder order = JSON.parseObject(hit.getSourceAsString(), EsPurchaseOrder.class);
                    list.add(order);
                }

                SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                scrollRequest.scroll(TimeValue.timeValueMinutes(2));
                response = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
            }

            // 清理游标
            ClearScrollRequest clear = new ClearScrollRequest();
            clear.addScrollId(scrollId);
            restHighLevelClient.clearScroll(clear, RequestOptions.DEFAULT);

        } catch (Exception e) {
            log.error("单月查询异常: {} ~ {}", range.getStart(), range.getEnd(), e);
        }

        return list;
    }

    // ====================== 工具：把时间范围拆分成 月份 ======================
    private List<MonthRange> splitDateIntoMonths(LocalDate start, LocalDate end) {
        List<MonthRange> ranges = new ArrayList<>();
        LocalDate current = start;

        while (!current.isAfter(end)) {
            LocalDate monthEnd = current.with(TemporalAdjusters.lastDayOfMonth());
            if (monthEnd.isAfter(end)) {
                monthEnd = end;
            }
            ranges.add(new MonthRange(current, monthEnd));
            current = monthEnd.plusDays(1);
        }
        return ranges;
    }


    @Override
    public void exportGrossMerchandiseVolume(CommodityTransactionVolumeQuery query, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        CnpcTransactionVolumeVO commodityTransactionVolume = commodityTransactionVolume(query);
        //文件下载
        try (OutputStream outputStream = FileUtils.initDownload(req, resp, "mdm商品错误导入信息.xlsx");
             ExcelWriter excelWriter = EasyExcelFactory.write(outputStream)
                     .excelType(ExcelTypeEnum.XLSX)
                     .build()) {
            // ===================== Sheet 0：CNPC交易额 =====================
            WriteSheet sheet0 = EasyExcelFactory.writerSheet(0, "CNPC交易额")
                    .needHead(false)
                    .registerWriteHandler(new LegacyPetitionTemplateHandler(query.getOrderConfirmationDateStart() + "~" + query.getOrderConfirmationDateEnd() + "销售数据统计报表"))
                    .build();
            commodityTransactionVolume.getTransactionVolumes().add(0,null);
            commodityTransactionVolume.getTransactionVolumes().add(0,null);
            excelWriter.write(commodityTransactionVolume.getTransactionVolumes(), sheet0);

            // ===================== Sheet 1：查询时间未匹配订单 =====================
            WriteSheet sheet1 = EasyExcelFactory.writerSheet(1, query.getOrderConfirmationDateStart() + "-" + query.getOrderConfirmationDateEnd() + "未匹配订单")
                    .head(EsPurchaseOrder.class)
                    .build();
            excelWriter.write(commodityTransactionVolume.getNoMatchOrders(), sheet1);

            // ===================== Sheet 2：累计未匹配订单 =====================
            WriteSheet sheet2 = EasyExcelFactory.writerSheet(2, query.getOrderConfirmationDateEnd().getYear() + "累计未匹配订单")
                    .head(EsPurchaseOrder.class)
                    .build();
            excelWriter.write(commodityTransactionVolume.getNoYearMatchOrders(), sheet2);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    private void extractedVolumeListYmz(String yearMonth, String dataSource, List<GrossMerchandiseVolumeVO> vos) {
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = getGrossMerchandiseLambdaEsWrapperYmz(yearMonth, dataSource);
        //查询es
        SearchResponse searchResponse = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData = searchResponse.getAggregations().get("supplierSku" + "Terms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData).getBuckets();
        buckets.forEach(bucket -> {
            GrossMerchandiseVolumeVO vo = new GrossMerchandiseVolumeVO();
            //来源
            vo.setDataSource(dataSource);
            //物资描述
            vo.setMaterialCode(bucket.getKeyAsString());
            //合计金额
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
            ParsedSum parsedSum = (ParsedSum) aggregation;
            vo.setSumVolume(BigDecimal.valueOf(parsedSum.getValue()).setScale(2, RoundingMode.HALF_UP));
            vos.add(vo);
        });
        //查询上个月的统计
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapperLastMonth = getGrossMerchandiseLambdaEsWrapperYmz(yearMonth, dataSource);
        // 定义日期时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();
        //自定义日期范围
        if (CharSequenceUtil.isNotBlank(yearMonth)) {
            YearMonth startMonth = YearMonth.parse(yearMonth, INPUT_FORMATTER);
            now = startMonth.plusMonths(1).atDay(1).atStartOfDay();
        }
        // 获取上月的开始时间（上月第一天 00:00:00）
        LocalDateTime lastMonthStart = now.minusMonths(1).with(TemporalAdjusters.firstDayOfMonth()).withHour(0).withMinute(0).withSecond(0);
        // 获取上月的结束时间（上月最后一天 23:59:59）
        LocalDateTime lastMonthEnd = now.minusMonths(1).with(TemporalAdjusters.lastDayOfMonth()).withHour(23).withMinute(59).withSecond(59);
        wrapperLastMonth.ge(EsPurchaseOrder::getOrderCreationDate, lastMonthStart.format(formatter));
        wrapperLastMonth.le(EsPurchaseOrder::getOrderCreationDate, lastMonthEnd.format(formatter));
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapperLastMonth);
        Aggregation filteredDataLastMonth = searchResponse2.getAggregations().get("supplierSku" + "Terms");
        List<? extends Terms.Bucket> buckets2 = ((ParsedStringTerms) filteredDataLastMonth).getBuckets();
        //初始化统计结果列表
        Map<String, BigDecimal> mapLastMonth = buckets2.stream().collect(Collectors.toMap(MultiBucketsAggregation.Bucket::getKeyAsString, this::dealPriceSum));
        //遍历赋值上月统计数量
        vos.forEach(vo -> {
            vo.setCurrentVolume(BigDecimal.ZERO);
            BigDecimal b = mapLastMonth.get(vo.getMaterialCode());
            if (ObjectUtil.isNotNull(b)) {
                vo.setCurrentVolume(b);
            }
        });
    }

    private void extractedVolumeListWc(String yearMonth, String dataSource, List<GrossMerchandiseVolumeVO> vos) {
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = getGrossMerchandiseLambdaEsWrapperWc(yearMonth, dataSource);
        //查询es
        SearchResponse searchResponse = esPurchaseOrderMapper.search(wrapper);
        Aggregation filteredData = searchResponse.getAggregations().get("materialCode" + "Terms");
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData).getBuckets();
        buckets.forEach(bucket -> {
            GrossMerchandiseVolumeVO vo = new GrossMerchandiseVolumeVO();
            //来源
            vo.setDataSource(dataSource);
            //物资描述
            vo.setMaterialCode(bucket.getKeyAsString());
            //合计金额
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
            ParsedSum parsedSum = (ParsedSum) aggregation;
            vo.setSumVolume(BigDecimal.valueOf(parsedSum.getValue()).setScale(2, RoundingMode.HALF_UP));
            vos.add(vo);
        });
        //查询上个月的统计
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapperLastMonth = getGrossMerchandiseLambdaEsWrapperWc(yearMonth, dataSource);
        // 定义日期时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();
        //自定义日期范围
        if (CharSequenceUtil.isNotBlank(yearMonth)) {
            YearMonth startMonth = YearMonth.parse(yearMonth, INPUT_FORMATTER);
            now = startMonth.plusMonths(1).atDay(1).atStartOfDay();
        }
        // 获取上月的开始时间（上月第一天 00:00:00）
        LocalDateTime lastMonthStart = now.minusMonths(1).with(TemporalAdjusters.firstDayOfMonth()).withHour(0).withMinute(0).withSecond(0);
        // 获取上月的结束时间（上月最后一天 23:59:59）
        LocalDateTime lastMonthEnd = now.minusMonths(1).with(TemporalAdjusters.lastDayOfMonth()).withHour(23).withMinute(59).withSecond(59);
        wrapperLastMonth.ge(EsPurchaseOrder::getOrderCreationDate, lastMonthStart.format(formatter));
        wrapperLastMonth.le(EsPurchaseOrder::getOrderCreationDate, lastMonthEnd.format(formatter));
        //查询es
        SearchResponse searchResponse2 = esPurchaseOrderMapper.search(wrapperLastMonth);
        Aggregation filteredDataLastMonth = searchResponse2.getAggregations().get("materialCode" + "Terms");
        List<? extends Terms.Bucket> buckets2 = ((ParsedStringTerms) filteredDataLastMonth).getBuckets();
        //初始化统计结果列表
        Map<String, BigDecimal> mapLastMonth = buckets2.stream().collect(Collectors.toMap(MultiBucketsAggregation.Bucket::getKeyAsString, this::dealPriceSum));
        //遍历赋值上月统计数量
        vos.forEach(vo -> {
            vo.setCurrentVolume(BigDecimal.ZERO);
            BigDecimal b = mapLastMonth.get(vo.getMaterialCode());
            if (ObjectUtil.isNotNull(b)) {
                vo.setCurrentVolume(b);
            }
        });
    }

    /**
     * 取出es分组中的合计金额
     *
     * @param bucket 包
     * @return 金额
     */
    private BigDecimal dealPriceSum(Terms.Bucket bucket) {
        //合计金额
        Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
        Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
        ParsedSum parsedSum = (ParsedSum) aggregation;
        return BigDecimal.valueOf(parsedSum.getValue()).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 组装统计查询条件
     *
     * @return esWrapper
     */
    private static LambdaEsQueryWrapper<EsPurchaseOrder> getGrossMerchandiseLambdaEsWrapperYmz(String yearMonth, String dataSource) {
        //初始化查询构造器
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.eq(EsPurchaseOrder::getDataSource, dataSource);
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        if (CharSequenceUtil.isNotBlank(yearMonth)) {
            String yearMonthStr = convertMonthToTargetFormat(yearMonth);
            wrapper.le(EsPurchaseOrder::getOrderCreationDate, yearMonthStr);
        }
        wrapper.in(EsPurchaseOrder::getPurchaseOrderStatus, "待发货", "待收货", "待结算", "交易完成");
        //按照物资编码分组
        wrapper.size(300000)
                .groupBy("supplierSku")
                .sum(EsPurchaseOrder::getLineItemTotalPrice);
        return wrapper;
    }

    private static LambdaEsQueryWrapper<EsPurchaseOrder> getGrossMerchandiseLambdaEsWrapperWc(String yearMonth, String dataSource) {
        //初始化查询构造器
        LambdaEsQueryWrapper<EsPurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.eq(EsPurchaseOrder::getDataSource, dataSource);
        wrapper.ge(EsPurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        if (CharSequenceUtil.isNotBlank(yearMonth)) {
            String yearMonthStr = convertMonthToTargetFormat(yearMonth);
            wrapper.le(EsPurchaseOrder::getOrderCreationDate, yearMonthStr);
        }
        wrapper.in(EsPurchaseOrder::getPurchaseOrderStatus, "待发货", "待收货", "待结算", "交易完成");
        //按照物资编码分组
        wrapper.size(300000)
                .groupBy("materialCode")
                .sum(EsPurchaseOrder::getLineItemTotalPrice);
        return wrapper;
    }

    /**
     * 将截止月份（如2026-01）转换为前一年同月1日23:59:59的格式
     *
     * @param monthStr 输入的月份字符串，格式为yyyy-MM
     * @return 转换后的时间字符串，格式为yyyy-MM-dd HH:mm:ss
     */
    public static String convertMonthToTargetFormat(String monthStr) {
        // 解析输入的月份字符串为YearMonth对象
        YearMonth inputYearMonth = YearMonth.parse(monthStr, INPUT_FORMATTER);
        // 改为获取月份的最后一天
        LocalDateTime targetDateTime = inputYearMonth.atEndOfMonth() // 获取月份最后一天（LocalDate）
                .atTime(23, 59, 59);
        // 4. 格式化为指定字符串
        return targetDateTime.format(OUTPUT_FORMATTER);
    }

    /**
     * 将List<Supplier>转换为Map<String, str>，key为supplierName
     *
     * @param suppliers 源列表
     * @return 转换后的Map
     */
    public Map<String, String> convertToMap(List<Supplier> suppliers) {
        // 处理源列表为null的情况
        if (CollUtil.isEmpty(suppliers)) {
            return Collections.emptyMap();
        }

        return suppliers.stream()
                // 过滤supplier为null的元素
                .filter(Objects::nonNull)
                // 过滤supplierName为null的元素（避免null作为key，可选）
                .filter(supplier -> supplier.getSupplierName() != null)
                .collect(Collectors.toMap(
                        // key：supplierName
                        Supplier::getSupplierCode,
                        // value：Supplier对象本身
                        Supplier::getSupplierName,
                        // 重复key时的处理策略：保留第一个出现的对象
                        (existing, replacement) -> existing,
                        // 指定Map实现（可选，默认是HashMap）
                        HashMap::new
                ));
    }
}
