package com.cnpc.shop.purchaseorder.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.alibaba.excel.write.style.row.SimpleRowHeightStyleStrategy;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.entity.SysDictItem;
import com.cnpc.shop.admin.api.feign.RemoteDictService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.api.feign.RemoteCategoryService;
import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.purchaseorder.common.FileUtils;
import com.cnpc.shop.purchaseorder.constant.OrderConstant;
import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;
import com.cnpc.shop.purchaseorder.entity.CategoryMdm;
import com.cnpc.shop.purchaseorder.entity.EsOverduePurchaseOrder;
import com.cnpc.shop.purchaseorder.enums.WhetherEnum;
import com.cnpc.shop.purchaseorder.mapper.CategoryMdmMapper;
import com.cnpc.shop.purchaseorder.mapper.es.EsOverduePurchaseOrderMapper;
import com.cnpc.shop.purchaseorder.query.order.OrderMonthTransactionVolumeQuery;
import com.cnpc.shop.purchaseorder.query.order.OrderStatisticQuery;
import com.cnpc.shop.purchaseorder.query.order.OrderTransactionVolumeSortQuery;
import com.cnpc.shop.purchaseorder.service.OrderStatisticService;
import com.cnpc.shop.purchaseorder.vo.accountsddashboard.OrderAmountGoodsTypeVO;
import com.cnpc.shop.purchaseorder.vo.order.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.aggregations.Aggregation;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.BucketOrder;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval;
import org.elasticsearch.search.aggregations.bucket.histogram.Histogram;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.ParsedSum;
import org.elasticsearch.search.aggregations.metrics.Sum;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liu2Yuan
 * @date 2025/7/23 15:33
 * @description: 超时订单看板
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderStatisticServiceImpl implements OrderStatisticService {

    private final RemoteCategoryService remoteCategoryService;
    private final EsOverduePurchaseOrderMapper esOverduePurchaseOrderMapper;
    private final RemoteDictService remoteDictService;
    private final CategoryMdmMapper categoryMdmMapper;
    private final RestHighLevelClient restHighLevelClient;
    private final Executor orderStatisticsExecutor;
//    private static final String[] VALID_STATUS_ARR = new String[]{"交易完成", "待发货", "待收货", "待结算"};


    /**
     * 查询物资分类的交易额
     *
     * @param query 范围参数
     * @return
     */
    @Override
    public OrderAmountGoodsTypeVO getTransactionVolumeStatistics(OrderStatisticQuery query) {
        OrderAmountGoodsTypeVO result = new OrderAmountGoodsTypeVO();
        List<GoodsTypeAmountStaticVO> goodsTypeAmountList = new ArrayList<>();

        //1.查询物资分类金额
        OrderStatisticQuery allGoodsTypeAmountQuery = new OrderStatisticQuery();
        BeanUtil.copyProperties(query, allGoodsTypeAmountQuery);
        allGoodsTypeAmountQuery.setSupplierCodes(null);
        CompletableFuture<List<GoodsTypeAmountStaticVO>> allGoodsTypeAmountTask = CompletableFuture.supplyAsync(() -> getTransactionVolumeStatisticsLogic(allGoodsTypeAmountQuery), orderStatisticsExecutor);
        boolean querySupplier = Optional.ofNullable(query.getSupplierCodes())
                .filter(codes -> !codes.isEmpty())
                .map(codes -> {
                    //清除非空白字符
                    List<String> validList = codes.stream()
                            .filter(StringUtils::isNotBlank)
                            .collect(Collectors.toList());
                    query.setSupplierCodes(validList);
                    return !validList.isEmpty();
                }).orElse(false);
        if (querySupplier) {
            CompletableFuture<List<GoodsTypeAmountStaticVO>> simpleSupplierGoodsTypeAmountTask = CompletableFuture.supplyAsync(() -> getTransactionVolumeStatisticsLogic(query), orderStatisticsExecutor);
            // 等待前两个全部完成
            CompletableFuture.allOf(allGoodsTypeAmountTask, simpleSupplierGoodsTypeAmountTask).join();
            //全供应商物资分类金额
            List<GoodsTypeAmountStaticVO> allGoodsTypeAmountList = allGoodsTypeAmountTask.join();
            Map<String, GoodsTypeAmountStaticVO> allGoodsTypeAmountMap = allGoodsTypeAmountList.stream().collect(Collectors.toMap(GoodsTypeAmountStaticVO::getProdInfoGoodsType, Function.identity()));
            //单一供应商物资分类金额
            List<GoodsTypeAmountStaticVO> simpleSupplierGoodsTypeAmountList = simpleSupplierGoodsTypeAmountTask.join();
            for (GoodsTypeAmountStaticVO simpleSupplierGoodsTypeAmountStaticVO : simpleSupplierGoodsTypeAmountList) {
                //单一物资分类总值
                GoodsTypeAmountStaticVO simpleGoodsTypeAmountStaticVO = allGoodsTypeAmountMap.get(simpleSupplierGoodsTypeAmountStaticVO.getProdInfoGoodsType());
                if (null == simpleGoodsTypeAmountStaticVO) {
                    continue;
                }
                BigDecimal simpleGoodsTypeAmountTotal = simpleGoodsTypeAmountStaticVO.getTotalOrderAmount();
                //当前供应商单一物资分类总值
                BigDecimal supplierSimpleGoodsTypeAmountTotal = simpleSupplierGoodsTypeAmountStaticVO.getTotalOrderAmount();
                //计算单一供应商对全部供应商占比
                if (simpleGoodsTypeAmountTotal == null || simpleGoodsTypeAmountTotal.compareTo(BigDecimal.ZERO) == 0
                        || supplierSimpleGoodsTypeAmountTotal == null || supplierSimpleGoodsTypeAmountTotal.compareTo(BigDecimal.ZERO) == 0) {
                    simpleSupplierGoodsTypeAmountStaticVO.setProportion(BigDecimal.ZERO);
                } else {
                    simpleSupplierGoodsTypeAmountStaticVO.setProportion(supplierSimpleGoodsTypeAmountTotal.divide(simpleGoodsTypeAmountTotal, 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP));
                }
            }
            goodsTypeAmountList = simpleSupplierGoodsTypeAmountList;
        } else {
            goodsTypeAmountList = allGoodsTypeAmountTask.join();
        }
        //2.赋值
        result.setGoodsTypeAmountList(goodsTypeAmountList);
        result.setSummaryDesc(getSummaryDesc(goodsTypeAmountList, querySupplier));
        return result;
    }

    /**
     * 拼接返回值
     *
     * @param goodsTypeAmountList
     * @param querySupplier
     * @return
     */
    public String getSummaryDesc(List<GoodsTypeAmountStaticVO> goodsTypeAmountList, boolean querySupplier) {
        LinkedHashMap<String, List<GoodsTypeAmountStaticVO>> result = goodsTypeAmountList.stream().collect(Collectors.groupingBy(GoodsTypeAmountStaticVO::getStandardPackage,
                LinkedHashMap::new, Collectors.collectingAndThen(Collectors.toList(),
                        items -> items.stream()
                                .sorted(Comparator.comparing(GoodsTypeAmountStaticVO::getTotalOrderAmount).reversed()).collect(Collectors.toList()))));
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<GoodsTypeAmountStaticVO>> entry : result.entrySet()) {
            String standardPackage = entry.getKey();
            List<GoodsTypeAmountStaticVO> voList = entry.getValue();
            //拼接
            sb.append(standardPackage).append("：");
            for (GoodsTypeAmountStaticVO vo : voList) {
                if (querySupplier) {
                    sb.append(vo.getProdInfoGoodsType()).append("(").append(vo.getTotalOrderAmount()).append("万元，占比：").append(vo.getProportion()).append("%)，");
                } else {
                    sb.append(vo.getProdInfoGoodsType()).append("(").append(vo.getTotalOrderAmount()).append("万元)，");
                }
            }
            if (!voList.isEmpty()) {
                sb.setLength(sb.length() - 1);
            }
            sb.append("。");
        }
        return sb.toString();
    }


    /**
     * 查询物资分类的交易额
     *
     * @param query 范围参数
     * @return
     */
    public List<GoodsTypeAmountStaticVO> getTransactionVolumeStatisticsLogic(OrderStatisticQuery query) {

        //遍历组装统计信息
        Map<String, BigDecimal> materialCategoryCodeMap = new HashMap<>();
        getWcMaterialCategoryCodeStatistic(materialCategoryCodeMap, query);
        getYmzMaterialCategoryCodeStatistic(materialCategoryCodeMap, query);
        Map<String, CategoryMdm> categoryMdmMap = getAllCategoryMap();
        //物资分类金额
        Map<String, BigDecimal> categoryMdmMoneyMap = new HashMap<>();
        materialCategoryCodeMap.forEach((materialCategoryCode, lineItemTotalPriceSum) -> {
            CategoryMdm categoryMdm = categoryMdmMap.get(materialCategoryCode);
            if (categoryMdm == null) {
                return;
            }
            //计算物资分类的累计金额
            String prodInfoGoodsType = categoryMdm.getProdInfoGoodsType();
            if (StringUtils.isBlank(prodInfoGoodsType)) {
                return;
            }
            BigDecimal money = categoryMdmMoneyMap.get(prodInfoGoodsType);
            if (money == null) {
                money = lineItemTotalPriceSum;
            } else {
                money = money.add(lineItemTotalPriceSum);
            }
            categoryMdmMoneyMap.put(prodInfoGoodsType, money);
        });

        List<GoodsTypeAmountStaticVO> result = new ArrayList<>();
        Map<String, SysDictItem> goodsTypemMap = getDictGoodsTypemMap();
        goodsTypemMap.forEach((key, value) -> {
            GoodsTypeAmountStaticVO vo = new GoodsTypeAmountStaticVO();
            vo.setProdInfoGoodsType(key);
            BigDecimal amount = categoryMdmMoneyMap.get(key);
            if (amount == null) {
                amount = BigDecimal.ZERO;
            } else {
                amount = amount.divide(new BigDecimal(10000), 0, RoundingMode.HALF_UP);
            }
            vo.setTotalOrderAmount(amount);
            vo.setSort(value.getSort());
            vo.setStandardPackage(value.getRemarks());
            result.add(vo);
        });
        result.sort(Comparator.comparingInt(GoodsTypeAmountStaticVO::getSort));
        return result;
    }

    public LambdaEsQueryWrapper<EsOverduePurchaseOrder> dealTransactionVolumeStatisticsWrapper(OrderStatisticQuery query) {
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //订单数据范围
        wrapper.ge(EsOverduePurchaseOrder::getOrderCreationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        wrapper.ge(StringUtils.isNotBlank(query.getOrderCreationDateStart()), EsOverduePurchaseOrder::getOrderCreationDate, query.getOrderCreationDateStart());
        wrapper.le(StringUtils.isNotBlank(query.getOrderCreationDateEnd()), EsOverduePurchaseOrder::getOrderCreationDate, query.getOrderCreationDateEnd());
        //供应商编码
        if (query.getSupplierCodes() != null && !query.getSupplierCodes().isEmpty()) {
            wrapper.in(EsOverduePurchaseOrder::getSupplierCode, query.getSupplierCodes());
        }
        //确认日期筛选
        wrapper.ge(EsOverduePurchaseOrder::getOrderConfirmationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        wrapper.ge(StringUtils.isNotBlank(query.getOrderConfirmationDateStart()), EsOverduePurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart());
        wrapper.le(StringUtils.isNotBlank(query.getOrderConfirmationDateEnd()), EsOverduePurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateEnd());
        //状态
        wrapper.in(ObjectUtil.isNotEmpty(query.getPurchaseOrderStatuses()), EsOverduePurchaseOrder::getPurchaseOrderStatus, query.getPurchaseOrderStatuses());
//        wrapper.in(EsOverduePurchaseOrder::getPurchaseOrderStatus, Arrays.asList(VALID_STATUS_ARR));
        //依据订单分组
        wrapper.size(99999).groupBy(EsOverduePurchaseOrder::getMaterialCategoryCode);
        wrapper.eq(EsOverduePurchaseOrder::getDataSource, OrderConstant.DATASOURCE_WC);
        //对行项目求和
        wrapper.sum(EsOverduePurchaseOrder::getLineItemTotalPrice);
        return wrapper;
    }


    /**
     * 统计物彩2.0的订单的所有物资分类的交易额
     *
     * @param materialCategoryCodeMap
     * @param query
     */
    public void getWcMaterialCategoryCodeStatistic(Map<String, BigDecimal> materialCategoryCodeMap, OrderStatisticQuery query) {
        //时间范围内每日新增超时订单
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = dealTransactionVolumeStatisticsWrapper(query);
        //查询es
        SearchResponse searchResponse2 = esOverduePurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("materialCategoryCode" + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        for (Terms.Bucket bucket : buckets) {
            //订单数量
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
            ParsedSum parsedSum = (ParsedSum) aggregation;
            materialCategoryCodeMap.put(bucket.getKey().toString(), BigDecimal.valueOf(parsedSum.getValue()));
        }
    }

    public Map<String, Category> getCategoryMdgMap(Category queryCategory) {
        Map<String, Category> categoryMdgMap = new HashMap<>();
        List<Category> categoryList = remoteCategoryService.getCategoryList(queryCategory, SecurityConstants.FROM_IN).getData();
        if (CollectionUtils.isNotEmpty(categoryList)) {
            categoryMdgMap = categoryList.stream().collect(Collectors.toMap(Category::getCatCode, Function.identity()));
        }
        return categoryMdgMap;
    }

    /**
     * 统计云梦泽的订单的所有物资分类的交易额
     *
     * @param materialCategoryCodeMap
     * @param query
     */
    public void getYmzMaterialCategoryCodeStatistic(Map<String, BigDecimal> materialCategoryCodeMap, OrderStatisticQuery query) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(OverdueStatisticConstant.OVERDUE_ORDER_ES_NAME);
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        if (query.getSupplierCodes() != null && !query.getSupplierCodes().isEmpty()) {
            boolQuery.must(QueryBuilders.termsQuery("supplierCode.keyword", query.getSupplierCodes()));
        }

        if (ObjectUtil.isNotEmpty(query.getPurchaseOrderStatuses())) {
            boolQuery.must(QueryBuilders.termsQuery("purchaseOrderStatus", query.getPurchaseOrderStatuses()));
        }
        //确认时间（开始）
        if (null != query.getOrderConfirmationDateStart()) {
            boolQuery.must(QueryBuilders.rangeQuery("orderConfirmationDate").gte(query.getOrderConfirmationDateStart()).format("yyyy-MM-dd HH:mm:ss"));
        }
        //确认时间（结束）
        if (null != query.getOrderConfirmationDateEnd()) {
            boolQuery.must(QueryBuilders.rangeQuery("orderConfirmationDate").lte(query.getOrderConfirmationDateEnd()).format("yyyy-MM-dd HH:mm:ss"));
        }
        //创建时间（开始）
        if (null != query.getOrderCreationDateStart()) {
            boolQuery.must(QueryBuilders.rangeQuery("orderCreationDate").gte(query.getOrderCreationDateStart()).format("yyyy-MM-dd HH:mm:ss"));
        }
        //创建时间（结束）
        if (null != query.getOrderCreationDateEnd()) {
            boolQuery.must(QueryBuilders.rangeQuery("orderCreationDate").lte(query.getOrderCreationDateEnd()).format("yyyy-MM-dd HH:mm:ss"));
        }

        boolQuery.must(QueryBuilders.rangeQuery("orderCreationDate").gte(OverdueStatisticConstant.OVERDUE_START_TIME).format("yyyy-MM-dd HH:mm:ss"));
        boolQuery.must(QueryBuilders.rangeQuery("orderConfirmationDate").gte(OverdueStatisticConstant.OVERDUE_START_TIME).format("yyyy-MM-dd HH:mm:ss"));
        boolQuery.must(QueryBuilders.termsQuery("dataSource", OrderConstant.DATASOURCE_YMZ));
        //依据订单分组
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        String scriptSource = "doc['materialCode'].value != null && doc['materialCode'].value.length() >=9 ? doc['materialCode'].value.substring(0,9) : doc['materialCode'].value";
        Script script = new Script(ScriptType.INLINE, "painless", scriptSource, Collections.emptyMap());
        sourceBuilder.aggregation(
                AggregationBuilders.terms("materialCode_group")
                        // 分组脚本
                        .script(script)
                        .size(1000000)
                        .shardSize(1500000)
                        // 子聚合：对金额字段求和（别名"groupAmount"）
                        .subAggregation(AggregationBuilders.sum("groupAmount").field("lineItemTotalPrice"))
        );
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);
        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题数据查询失败，请刷新重试！");
        }
        // 获取mdg分类分组
        Terms materialCodeGroup = response.getAggregations().get("materialCode_group");
        for (Terms.Bucket bucket : materialCodeGroup.getBuckets()) {
            String mdgCode = bucket.getKeyAsString();
            // 3. 从当前桶中获取子聚合 "groupAmount"（金额合计）
            Sum groupAmountSum = bucket.getAggregations().get("groupAmount");
            // 提取金额值（double 类型，可转为 BigDecimal 避免精度问题）
            BigDecimal groupAmount = groupAmountSum == null ? BigDecimal.ZERO : BigDecimal.valueOf(groupAmountSum.getValue());
            materialCategoryCodeMap.put(mdgCode, groupAmount);
        }
    }

    public Map<String, CategoryMdm> getAllCategoryMap() {
        Map<String, CategoryMdm> result = new HashMap<>();
        //mdm分类
        CategoryMdm mdmQuery = new CategoryMdm();
        mdmQuery.setType("1");
        Map<String, CategoryMdm> getcategoryMdmMap = getcategoryMdmMap(mdmQuery);
        //mdg分类
        CategoryMdm mdgQuery = new CategoryMdm();
        mdgQuery.setCatLevel(4);
        mdgQuery.setEcommerceFlag(WhetherEnum.YES.getCode());
        Map<String, CategoryMdm> getCategoryMdgMap = getCategoryMdgMap(mdgQuery);
        //处理结果集
        result.putAll(getcategoryMdmMap);
        result.putAll(getCategoryMdgMap);
        return result;
    }


    public Map<String, CategoryMdm> getcategoryMdmMap(CategoryMdm query) {
        List<CategoryMdm> categoryMdmList = categoryMdmMapper.selectList(Wrappers.<CategoryMdm>lambdaQuery()
                .eq(StringUtils.isNotBlank(query.getProdInfoGoodsType()), CategoryMdm::getProdInfoGoodsType, query.getProdInfoGoodsType())
                .eq(StringUtils.isNotBlank(query.getType()), CategoryMdm::getType, query.getType())
        );
        return categoryMdmList.stream().collect(Collectors.toMap(CategoryMdm::getCatCode, Function.identity()));
    }

    public Map<String, CategoryMdm> getCategoryMdgMap(CategoryMdm query) {
        //查询需要的mdg分类
        Category queryCategory = new Category();
        queryCategory.setState(query.getState());
        queryCategory.setCatLevel(query.getCatLevel());
        queryCategory.setEcommerceFlag(query.getEcommerceFlag());
        List<Category> categoryList = getCategoryMdgList(queryCategory);

        //对结果集合进行转换
        Map<String, CategoryMdm> result = new HashMap<>();
        if (null != categoryList) {
            result = categoryList.stream().map(category -> {
                        CategoryMdm mdm = BeanUtil.copyProperties(category, CategoryMdm.class);
                        mdm.setProdInfoGoodsType(category.getMaterialClassification());
                        return mdm;
                    })
                    .collect(Collectors.toMap(
                            CategoryMdm::getCatCode,
                            Function.identity(),
                            // 重复key时保留旧的，不抛错
                            (oldValue, newValue) -> oldValue
                    ));
        }
        return result;
    }

    public List<Category> getCategoryMdgList(Category query) {
        return remoteCategoryService.getCategoryList(query, SecurityConstants.FROM_IN).getData();
    }


    /**
     * 字典map
     *
     * @return map
     */
    private Map<String, SysDictItem> getDictGoodsTypemMap() {
        List<SysDictItem> goodsTypeDictItem = remoteDictService.getDictByTypeFromIn(OverdueStatisticConstant.PROD_INFO_GOODS_TYPE_PURCHASE_DICT, SecurityConstants.FROM_IN).getData();
        if (CollUtil.isEmpty(goodsTypeDictItem)) {
            return new HashMap<>(4);
        }
        //转字典map
        return goodsTypeDictItem.stream().filter(d -> CharSequenceUtil.isNotBlank(d.getValue())).collect(Collectors.toMap(SysDictItem::getValue, Function.identity()));
    }


    /**
     * 查询排序后的（8位码）交易额
     *
     * @param query 范围参数
     * @return
     */
    @Override
    public GoodsTypeAmountPage getTransactionVolumeSort(OrderTransactionVolumeSortQuery query) {
        // 8位码
//        Map<String, CategoryMdm> categoryMdmMap = getcategoryMdmMapByType(query);
//        List<GoodsTypeAmountVO> amountList = getGoodsTypeAmountList(query, total, categoryMdmMap);
//        // mdg品类码
//        Map<String, Category> categoryMdgMap = getCategoryMdgMapByType(query);
//        List<String> prefixList = new ArrayList<>();
//        categoryMdgMap.forEach((k, v) -> prefixList.add(k));
//        // 直接处理有A码的
//        Map<String, BigDecimal> aCodeValueMap = esQueryByMaterialCodePrefixOnACode(query, prefixList);
//        // 查询标品库中26码对应的MDG品类MAP
//        Map<String, String> twoSixMdgCodeMap = esQueryTwoSixMdgCodeMap();
//        // 处理没有A码，只有26码的
//        List<String> twoSixList = new ArrayList<>();
//        twoSixMdgCodeMap.forEach((k, v) -> twoSixList.add(k));
//        Map<String, BigDecimal> noACodeValueMap = esQueryByMaterialCodePrefixOn26Code(query, twoSixList, twoSixMdgCodeMap);
//        -----------------------
        // ================== 并行执行 ==================
        CompletableFuture<Map<String, Category>> categoryFuture =
                CompletableFuture.supplyAsync(() -> getCategoryMdgMapByType(query));

        CompletableFuture<Map<String, String>> twoSixMdgFuture =
                CompletableFuture.supplyAsync(this::esQueryTwoSixMdgCodeMap);

        // 等待前两个全部完成
        CompletableFuture.allOf(categoryFuture, twoSixMdgFuture).join();
        Map<String, Category> categoryMdgMap = categoryFuture.join();
        Map<String, String> twoSixMdgCodeMap = twoSixMdgFuture.join();

        // 构建参数
        List<String> prefixList = new ArrayList<>();
        categoryMdgMap.forEach((k, v) -> prefixList.add(k));

        List<String> twoSixList = new ArrayList<>();
        twoSixMdgCodeMap.forEach((k, v) -> twoSixList.add(k));

        // ================== 并行执行 ==================
        CompletableFuture<Map<String, BigDecimal>> aCodeFuture =
                CompletableFuture.supplyAsync(() -> esQueryByMaterialCodePrefixOnACode(query, prefixList));

        CompletableFuture<Map<String, BigDecimal>> noACodeFuture =
                CompletableFuture.supplyAsync(() -> esQueryByMaterialCodePrefixOn26Code(query, twoSixList, twoSixMdgCodeMap));

        // 等待后两个全部完成
        CompletableFuture.allOf(aCodeFuture, noACodeFuture).join();
        Map<String, BigDecimal> aCodeValueMap = aCodeFuture.join();
        Map<String, BigDecimal> noACodeValueMap = noACodeFuture.join();

        // 根据aCodeValueMap、noACodeValueMap构建结果集
        com.cnpc.shop.purchaseorder.vo.TransactionVolumeVO volumeVO = buildAmountList(aCodeValueMap, noACodeValueMap, categoryMdgMap);

        List<GoodsTypeAmountVO> amountList = volumeVO.getAmountList();
        BigDecimal total = volumeVO.getTotal();

        long index = (query.getCurrent() - 1) * query.getSize();
        List<GoodsTypeAmountVO> subList = new ArrayList<>();
        if (index < amountList.size()) {
            subList = amountList.subList((int) index, Math.min((int) (index + query.getSize()), amountList.size()));
        }
        //返回结果集
        GoodsTypeAmountPage result = new GoodsTypeAmountPage();
        result.setCurrent(query.getCurrent());
        result.setSize(query.getSize());
        result.setTotal(amountList.size());
        result.setRecords(subList);
        result.setTotalOrderAmount(total.divide(new BigDecimal(10000), 2, RoundingMode.HALF_UP));
        return result;
    }

    private com.cnpc.shop.purchaseorder.vo.TransactionVolumeVO buildAmountList(Map<String, BigDecimal> aCodeValueMap, Map<String, BigDecimal> noACodeValueMap, Map<String, Category> categoryMdgMap) {
        com.cnpc.shop.purchaseorder.vo.TransactionVolumeVO resultVO = new com.cnpc.shop.purchaseorder.vo.TransactionVolumeVO();
        BigDecimal total = new BigDecimal(0);
        Set<String> keySet = new HashSet<>(aCodeValueMap.keySet());
        keySet.addAll(noACodeValueMap.keySet());
        // 排除调不在电商品类目录里的数据
        keySet.removeIf(key -> !categoryMdgMap.containsKey(key));
        List<GoodsTypeAmountVO> amountVOS = new ArrayList<>();
        for (String key : keySet) {
            BigDecimal value = new BigDecimal(0);
            if (aCodeValueMap.containsKey(key)) {
                if (ObjectUtils.isNotEmpty(aCodeValueMap.get(key))) {
                    value = value.add(aCodeValueMap.get(key));
                }
            }
            if (noACodeValueMap.containsKey(key)) {
                if (ObjectUtils.isNotEmpty(noACodeValueMap.get(key))) {
                    value = value.add(noACodeValueMap.get(key));
                }
            }
            if (value.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            total = total.add(value);
            GoodsTypeAmountVO vo = new GoodsTypeAmountVO();
            vo.setProdInfoGoodsTypeName(categoryMdgMap.get(key).getCatName());
            vo.setProdInfoGoodsTypeCode(key);
            vo.setTotalOrderAmount(value.divide(new BigDecimal(10000), 2, RoundingMode.HALF_UP));
            amountVOS.add(vo);
        }
        resultVO.setAmountList(amountVOS);
        resultVO.setTotal(total);
        return resultVO;
    }

    /**
     * 查询 订单信息中无A码有26码的，关联标准商品库查询26码对应的MDG品类编码，判断MDG品类编码的电商目录标识是否为是，如果为是则进行统计，否则不进行统计。关联不上标准商品库的数据不进行统计
     *
     * @param query
     * @param twoSixList
     * @param twoSixMdgCodeMap
     * @return
     */
    private Map<String, BigDecimal> esQueryByMaterialCodePrefixOn26Code(OrderTransactionVolumeSortQuery query, List<String> twoSixList, Map<String, String> twoSixMdgCodeMap) {
        Map<String, BigDecimal> resultMap = new HashMap<>();
        if (CollectionUtils.isEmpty(twoSixList)) {
            return resultMap;
        }
        int batchSize = 2000;

        // 分批处理
        for (int i = 0; i < twoSixList.size(); i += batchSize) {
            int end = Math.min(i + batchSize, twoSixList.size());
            List<String> batchList = twoSixList.subList(i, end);

            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.size(0);
            sourceBuilder.trackTotalHits(true);

            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

            // materialCode 不能为空
            boolQuery.must(QueryBuilders.existsQuery("materialCode"));

            boolQuery.must(QueryBuilders.termsQuery("materialCode", batchList));

            // 供应商名称
            if (query.getSupplierNames() != null && !query.getSupplierNames().isEmpty()) {
                boolQuery.must(QueryBuilders.termsQuery("supplierName", query.getSupplierNames()));
            }

            // 供应商编码
            if (query.getSupplierCodes() != null && !query.getSupplierCodes().isEmpty()) {
                boolQuery.must(QueryBuilders.termsQuery("supplierCode", query.getSupplierCodes()));
            }

            // 时间条件（保留原有逻辑）
            RangeQueryBuilder orderDate = QueryBuilders.rangeQuery("orderConfirmationDate")
                    .gte("2024-07-14 00:00:00")
                    .format("yyyy-MM-dd HH:mm:ss");
            boolQuery.must(orderDate);

            if (StringUtils.isNotBlank(query.getOrderConfirmationDateStart()) && StringUtils.isNotBlank(query.getOrderConfirmationDateEnd())) {
                RangeQueryBuilder dateRange = QueryBuilders.rangeQuery("orderConfirmationDate");
                if (StringUtils.isNotBlank(query.getOrderConfirmationDateStart())) {
                    dateRange.gte(query.getOrderConfirmationDateStart()).format("yyyy-MM-dd HH:mm:ss");
                }
                if (StringUtils.isNotBlank(query.getOrderConfirmationDateEnd())) {
                    dateRange.lte(query.getOrderConfirmationDateEnd()).format("yyyy-MM-dd HH:mm:ss");
                }
                boolQuery.must(dateRange);
            }

            // 订单状态
            if (CollectionUtils.isNotEmpty(query.getPurchaseOrderStatuses())) {
                boolQuery.must(QueryBuilders.termsQuery("purchaseOrderStatus", query.getPurchaseOrderStatuses()));
            }

            sourceBuilder.query(boolQuery);

            // ====================== 聚合修改 ======================
            // 现在：按 materialCode 精准分组（terms 聚合）
            TermsAggregationBuilder materialCodeGroup = AggregationBuilders.terms("materialCode_group")
                    .field("materialCode") // 必须是 keyword 类型
                    .size(batchSize)
                    .order(BucketOrder.key(true)); // 按key排序

            // 求和保持不变
            materialCodeGroup.subAggregation(AggregationBuilders.sum("totalAmount").field("lineItemTotalPrice"));
            sourceBuilder.aggregation(materialCodeGroup);

            // 执行查询
            SearchRequest request = new SearchRequest("overdue_purchase_order");
            request.source(sourceBuilder);
            SearchResponse response;
            try {
                response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
            } catch (IOException e) {
                log.error("查询es失败：", e);
                throw new ValidateCodeException("因网络原因查询数据失败，请重试！");
            }

            // 解析结果
            Terms terms = response.getAggregations().get("materialCode_group");
            for (Terms.Bucket bucket : terms.getBuckets()) {
                String materialCode = bucket.getKeyAsString();
                Sum sum = bucket.getAggregations().get("totalAmount");
                BigDecimal value = BigDecimal.valueOf(sum.getValue());
                if (value.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                resultMap.put(materialCode, resultMap.getOrDefault(materialCode, BigDecimal.ZERO).add(value));
            }
        }
        // 将 26码 替换成A码
        Map<String, BigDecimal> finalMap = new HashMap<>();
        for (Map.Entry<String, BigDecimal> entry : resultMap.entrySet()) {
            String twoSixCode = entry.getKey();
            BigDecimal amount = entry.getValue();
            // 获取映射后的A码
            String aCode = twoSixMdgCodeMap.get(twoSixCode);
            // 关联不上标准库跳过
            if (aCode == null || aCode.trim().isEmpty()) {
                continue;
            }
            // 同一个A码金额累加
            finalMap.put(aCode, finalMap.getOrDefault(aCode, BigDecimal.ZERO).add(amount));
        }
        return finalMap;
    }

//    private Map<String, String> esQueryTwoSixMdgCodeMap() {
//        Map<String, String> resultMap = new HashMap<>();
//
//        Scroll scroll = new Scroll(TimeValue.timeValueMinutes(5));
//
//        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
//        sourceBuilder.size(10000);
//        sourceBuilder.fetchSource(new String[]{"mdgCatCode", "mdmCode"}, null);
//        sourceBuilder.trackScores(false); // 禁用分数计算，极快提升速度
//
//        // ================== 使用filter 不计算相关性 ==================
//        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
//        boolQuery.filter(QueryBuilders.prefixQuery("mdmCode.keyword", "26"));
//
//        sourceBuilder.query(boolQuery);
//
//        SearchRequest searchRequest = new SearchRequest("cnpc_mdm_product");
//        searchRequest.source(sourceBuilder);
//        searchRequest.scroll(scroll);
//
//        try {
//            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
//            String scrollId = response.getScrollId();
//            SearchHit[] hits = response.getHits().getHits();
//
//            while (hits != null && hits.length > 0) {
//                for (SearchHit hit : hits) {
//                    Map<String, Object> source = hit.getSourceAsMap();
//                    String mdmCode = (String) source.get("mdmCode");
//                    String mdgCatCode = (String) source.get("mdgCatCode");
//
//                    // 空值安全
//                    if (mdmCode != null && mdgCatCode != null) {
//                        resultMap.put(mdmCode, mdgCatCode);
//                    }
//                }
//
//                // 下一页
//                SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
//                scrollRequest.scroll(scroll);
//                response = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
//
//                scrollId = response.getScrollId();
//                hits = response.getHits().getHits();
//            }
//
//            // 清理游标
//            ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
//            clearScrollRequest.addScrollId(scrollId);
//            restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
//
//        } catch (IOException e) {
//            log.error("查询ES失败", e);
//            throw new ValidateCodeException("查询数据失败，请重试！");
//        }
//
//        return resultMap;
//    }

    private Map<String, String> esQueryTwoSixMdgCodeMap() {
        Map<String, String> resultMap = new HashMap<>();

        final int BATCH_SIZE = 5000;    // 每批5000
        Object[] searchAfter = null;    // searchAfter 游标

        while (true) {
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.size(BATCH_SIZE);
            sourceBuilder.trackScores(false);
            sourceBuilder.fetchSource(new String[]{"mdgCatCode", "mdmCode"}, null);

            // ===================== 查询条件 =====================
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            boolQuery.filter(QueryBuilders.prefixQuery("mdmCode", "26"));
            boolQuery.filter(QueryBuilders.existsQuery("mdmCode"));
            sourceBuilder.query(boolQuery);

            // ===================== 排序 =====================
            sourceBuilder.sort("mdmCode", SortOrder.ASC);

            // ===================== searchAfter 游标翻页 =====================
            if (searchAfter != null) {
                sourceBuilder.searchAfter(searchAfter);
            }

            SearchRequest request = new SearchRequest("cnpc_mdm_product");
            request.source(sourceBuilder);

            try {
                SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
                SearchHit[] hits = response.getHits().getHits();

                if (hits == null || hits.length == 0) {
                    break;
                }

                // 读取数据
                for (SearchHit hit : hits) {
                    Map<String, Object> source = hit.getSourceAsMap();
                    if (source == null) {
                        continue;
                    }

                    String mdmCode = (String) source.get("mdmCode");
                    String mdgCatCode = (String) source.get("mdgCatCode");
                    if (mdmCode != null && mdgCatCode != null) {
                        resultMap.put(mdmCode, mdgCatCode);
                    }
                }

                // 获取下一页游标
                SearchHit lastHit = hits[hits.length - 1];
                searchAfter = lastHit.getSortValues();

            } catch (IOException e) {
                log.error("ES查询失败", e);
                throw new ValidateCodeException("查询失败，请重试！");
            }
        }

        return resultMap;
    }

    /**
     * es查询 订单信息中有A码则直接截取前九位为MDG品类编码，判断MDG品类编码的电商目录标识是否为是，如果为是则进行统计，否则不进行统计。
     *
     * @param query
     * @param prefixList
     * @return
     */
    private Map<String, BigDecimal> esQueryByMaterialCodePrefixOnACode(OrderTransactionVolumeSortQuery query, List<String> prefixList) {
        Map<String, BigDecimal> resultMap = new HashMap<>();
        if (CollectionUtils.isEmpty(prefixList)) {
            return resultMap;
        }

        int batchSize = 500;

        for (int i = 0; i < prefixList.size(); i += batchSize) {
            int end = Math.min(i + batchSize, prefixList.size());
            List<String> batchPrefixList = prefixList.subList(i, end);

            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.size(0);

            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

            BoolQueryBuilder prefixBoolQuery = QueryBuilders.boolQuery();
            for (String prefix : batchPrefixList) {
                prefixBoolQuery.should(QueryBuilders.prefixQuery("materialCode", prefix));
            }
            prefixBoolQuery.minimumShouldMatch(1);
            boolQuery.must(prefixBoolQuery);

            // 供应商条件
            if (CollectionUtils.isNotEmpty(query.getSupplierNames())) {
                boolQuery.filter(QueryBuilders.termsQuery("supplierName", query.getSupplierNames()));
            }
            if (CollectionUtils.isNotEmpty(query.getSupplierCodes())) {
                boolQuery.filter(QueryBuilders.termsQuery("supplierCode", query.getSupplierCodes()));
            }

            // 时间条件合并 + 改用 filter
            RangeQueryBuilder dateRange;
            if (StringUtils.isNotBlank(query.getOrderConfirmationDateStart()) || StringUtils.isNotBlank(query.getOrderConfirmationDateEnd())) {
                dateRange = QueryBuilders.rangeQuery("orderConfirmationDate")
                        .format("yyyy-MM-dd HH:mm:ss");
                if (StringUtils.isNotBlank(query.getOrderConfirmationDateStart())) {
                    dateRange.gte(query.getOrderConfirmationDateStart());
                }
                if (StringUtils.isNotBlank(query.getOrderConfirmationDateEnd())) {
                    dateRange.lte(query.getOrderConfirmationDateEnd());
                }
            } else {
                // 默认时间
                dateRange = QueryBuilders.rangeQuery("orderConfirmationDate")
                        .gte("2024-07-14 00:00:00")
                        .format("yyyy-MM-dd HH:mm:ss");
            }
            boolQuery.filter(dateRange);

            // 订单状态
            if (CollectionUtils.isNotEmpty(query.getPurchaseOrderStatuses())) {
                boolQuery.filter(QueryBuilders.termsQuery("purchaseOrderStatus", query.getPurchaseOrderStatuses()));
            }

            sourceBuilder.query(boolQuery);

            TermsAggregationBuilder materialTerms = AggregationBuilders.terms("prefix_group")
                    .field("materialCode")
                    .size(10000);

            // 子聚合：求和
            materialTerms.subAggregation(AggregationBuilders.sum("totalAmount").field("lineItemTotalPrice"));
            sourceBuilder.aggregation(materialTerms);

            // 执行查询
            SearchRequest request = new SearchRequest("overdue_purchase_order");
            request.source(sourceBuilder);

            try {
                SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
                Terms terms = response.getAggregations().get("prefix_group");

                // 解析结果（逻辑保持不变）
                for (Terms.Bucket bucket : terms.getBuckets()) {
                    String materialVal = bucket.getKeyAsString();
                    // 匹配当前批次的前缀
                    for (String prefix : batchPrefixList) {
                        if (materialVal.startsWith(prefix)) {
                            Sum sum = bucket.getAggregations().get("totalAmount");
                            BigDecimal value = BigDecimal.valueOf(sum.getValue());
                            if (value.compareTo(BigDecimal.ZERO) <= 0) {
                                continue;
                            }
                            resultMap.put(prefix, resultMap.getOrDefault(prefix, BigDecimal.ZERO).add(value));
                            break;
                        }
                    }
                }

            } catch (IOException e) {
                log.error("查询ES失败：", e);
                throw new ValidateCodeException("因网络原因查询数据失败，请重试！");
            }
        }
        return resultMap;
    }

    /**
     * 查询指定物资分类的 8位码
     *
     * @param query
     * @return
     */
    public Map<String, CategoryMdm> getcategoryMdmMapByType(OrderTransactionVolumeSortQuery query) {
        //查询要查询物资分类的8位码
        CategoryMdm categoryMdmQuery = new CategoryMdm();
        categoryMdmQuery.setProdInfoGoodsType(query.getProdInfoGoodsType());
        //查询mdm的分类
        categoryMdmQuery.setType("1");
        return getcategoryMdmMap(categoryMdmQuery);
    }

    /**
     * 查询指定物资分类的 mdg品类
     *
     * @param query
     * @return
     */
    public Map<String, Category> getCategoryMdgMapByType(OrderTransactionVolumeSortQuery query) {
        //查询要查询物资分类的mdg品类
        Category queryCategory = new Category();
        queryCategory.setState("1");
        queryCategory.setCatLevel(4);
        queryCategory.setEcommerceFlag("1");
        if (StringUtils.isNotBlank(query.getProdInfoGoodsType())) {
            queryCategory.setMaterialClassification(query.getProdInfoGoodsType());
        }

        return getCategoryMdgMap(queryCategory);
    }

    /**
     * 对8位码进行分组，查询每个8位码的交易额
     *
     * @param query
     * @param total
     * @param categoryMdmMap
     * @return
     */
    public List<GoodsTypeAmountVO> getGoodsTypeAmountList(OrderTransactionVolumeSortQuery query, BigDecimal total, Map<String, CategoryMdm> categoryMdmMap) {
        List<CategoryMdm> categoryMdmList = new ArrayList<>(categoryMdmMap.values());
        //时间范围内每日新增超时订单
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = dealTransactionVolumeSortWrapper(query, categoryMdmList);
        //查询es
        SearchResponse searchResponse2 = esOverduePurchaseOrderMapper.search(wrapper);
        Aggregation filteredData2 = searchResponse2.getAggregations().get("materialCategoryCode" + OverdueStatisticConstant.ES_TERMS);
        List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) filteredData2).getBuckets();
        //遍历组装统计信息

        List<GoodsTypeAmountVO> goodsTypeAmountList = new ArrayList<>();
        for (Terms.Bucket bucket : buckets) {
            GoodsTypeAmountVO vo = new GoodsTypeAmountVO();
            //物资分类编码
            vo.setProdInfoGoodsTypeCode(bucket.getKey().toString());
            //物资分类名称
            CategoryMdm categoryMdm = categoryMdmMap.get(bucket.getKey().toString());
            if (categoryMdm != null) {
                vo.setProdInfoGoodsTypeName(categoryMdm.getCatName());
            }
            //分类编码金额
            Map<String, Aggregation> aggregationMap = bucket.getAggregations().asMap();
            Aggregation aggregation = aggregationMap.get("lineItemTotalPriceSum");
            ParsedSum parsedSum = (ParsedSum) aggregation;
            BigDecimal lineItemTotalPriceSum = BigDecimal.valueOf(parsedSum.getValue());
            total = total.add(lineItemTotalPriceSum);
            vo.setTotalOrderAmount(lineItemTotalPriceSum.divide(new BigDecimal(10000), 2, RoundingMode.HALF_UP));
            goodsTypeAmountList.add(vo);
        }
        goodsTypeAmountList.sort(Comparator.comparing(GoodsTypeAmountVO::getTotalOrderAmount).reversed());
        return goodsTypeAmountList;
    }

    /**
     * 生成8位码 交易额排序的wrapper
     *
     * @param query
     * @param categoryMdmList
     * @return
     */
    public LambdaEsQueryWrapper<EsOverduePurchaseOrder> dealTransactionVolumeSortWrapper(OrderTransactionVolumeSortQuery query, List<CategoryMdm> categoryMdmList) {
        LambdaEsQueryWrapper<EsOverduePurchaseOrder> wrapper = new LambdaEsQueryWrapper<>();
        //供应商名称
        if (query.getSupplierNames() != null && !query.getSupplierNames().isEmpty()) {
            wrapper.in(EsOverduePurchaseOrder::getSupplierName, query.getSupplierNames());
        }
        //供应商编码
        if (query.getSupplierCodes() != null && !query.getSupplierCodes().isEmpty()) {
            wrapper.in(EsOverduePurchaseOrder::getSupplierCode, query.getSupplierCodes());
        }
        if (categoryMdmList != null && !categoryMdmList.isEmpty()) {
            wrapper.in(EsOverduePurchaseOrder::getMaterialCategoryCode, categoryMdmList.stream().map(CategoryMdm::getCatCode).collect(Collectors.toList()));
        }
        //确认日期筛选
        wrapper.ge(EsOverduePurchaseOrder::getOrderConfirmationDate, OverdueStatisticConstant.OVERDUE_START_TIME);
        wrapper.ge(StringUtils.isNotBlank(query.getOrderConfirmationDateStart()), EsOverduePurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateStart());
        wrapper.le(StringUtils.isNotBlank(query.getOrderConfirmationDateEnd()), EsOverduePurchaseOrder::getOrderConfirmationDate, query.getOrderConfirmationDateEnd());
        //状态
        wrapper.in(ObjectUtil.isNotEmpty(query.getPurchaseOrderStatuses()), EsOverduePurchaseOrder::getPurchaseOrderStatus, query.getPurchaseOrderStatuses());
//        wrapper.in(EsOverduePurchaseOrder::getPurchaseOrderStatus, Arrays.asList(VALID_STATUS_ARR));
        //根据超时日期与订单分组
        //依据订单分组
        wrapper.size(99999).groupBy(EsOverduePurchaseOrder::getMaterialCategoryCode);
        //对行项目求和
        wrapper.sum(EsOverduePurchaseOrder::getLineItemTotalPrice);
        return wrapper;
    }

    /**
     * 8位码交易排序后的物资编码名称
     *
     * @param req
     * @param resp
     * @param query
     * @throws IOException
     */
    @Override
    public void exportTransactionVolumeSort(HttpServletRequest req, HttpServletResponse resp, OrderTransactionVolumeSortQuery query) throws IOException {
        List<List<String>> dataList = exportTransactionVolumeData(query);
        List<List<String>> heads = new ArrayList<>();
        List<String> titleRow = dataList.get(0);
        heads.add(Collections.singletonList("排名"));
        for (String title : titleRow) {
            heads.add(Collections.singletonList(title));
        }
        dataList.remove(0);
        for (int i = 0; i < dataList.size(); i++) {
            List<String> row = dataList.get(i);
            row.add(0, "" + (i + 1));
        }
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

        OutputStream outputStream = FileUtils.initDownload(req, resp, "数据.xlsx");
        EasyExcelFactory.write(outputStream)
                .head(heads)
                .sheet("数据")
                .registerWriteHandler(horizontalCellStyleStrategy)
                .registerWriteHandler(heightStyle)
                .registerWriteHandler(widthStyle)
                .doWrite(dataList);
    }


    public List<List<String>> exportTransactionVolumeData(OrderTransactionVolumeSortQuery query) {
        BigDecimal total = BigDecimal.ZERO;
        Map<String, CategoryMdm> categoryMdmMap = getcategoryMdmMapByType(query);
        List<GoodsTypeAmountVO> amountList = getGoodsTypeAmountList(query, total, categoryMdmMap);
        //查询要导出的物资分类
        List<String> prodInfoGoodsTypeQueryList = new ArrayList<>();
        if (StringUtils.isBlank(query.getProdInfoGoodsType())) {
            prodInfoGoodsTypeQueryList = getDictGoodsTypemMap().values().stream()
                    .sorted(Comparator.comparing(SysDictItem::getSort))
                    .map(SysDictItem::getLabel)
                    .collect(Collectors.toList());
        } else {
            prodInfoGoodsTypeQueryList.add(query.getProdInfoGoodsType());
        }
        //对8位码进行处理，对所属的分类进行分组
        Map<String, List<GoodsTypeAmountVO>> groupedMap = new HashMap<>();
        for (GoodsTypeAmountVO vo : amountList) {
            // 使用getOrDefault避免多次获取同一个值
            CategoryMdm categoryMdm = categoryMdmMap.getOrDefault(vo.getProdInfoGoodsTypeCode(), null);
            if (categoryMdm != null) {
                String key = categoryMdm.getProdInfoGoodsType();
                // 简化列表创建和添加逻辑
                groupedMap.computeIfAbsent(key, k -> new ArrayList<>()).add(vo);
            }
        }
        //对分组的数据进行排序
        for (String prodInfoGoodsType : prodInfoGoodsTypeQueryList) {
            List<GoodsTypeAmountVO> goodsTypeAmountList = groupedMap.get(prodInfoGoodsType);
            goodsTypeAmountList.sort(Comparator.comparing(GoodsTypeAmountVO::getTotalOrderAmount).reversed());
        }
        //筛选每组数据的前十位
        List<List<String>> resultData = new ArrayList<>();
        resultData.add(prodInfoGoodsTypeQueryList);
        for (int i = 0; i < 10; i++) {
            List<String> row = new ArrayList<>(prodInfoGoodsTypeQueryList.size());
            for (String prodInfoGoodsType : prodInfoGoodsTypeQueryList) {
                // 使用Optional避免空指针，简化逻辑
                int finalI = i;
                String value = Optional.ofNullable(groupedMap.get(prodInfoGoodsType))
                        .filter(list -> list.size() > finalI)
                        .map(list -> list.get(finalI).getProdInfoGoodsTypeName())
                        .orElse("");
                row.add(value);
            }
            resultData.add(row);
        }
        return resultData;
    }

    /**
     * 累计交易额度统计
     *
     * @param query 范围参数
     * @return
     */
    @Override
    public List<MonthAmountVO> getMonthTransactionVolumeStatistics(OrderMonthTransactionVolumeQuery query) {
        //时间范围内订单
        List<MonthAmountVO> result = dealMonthTransactionVolumeStatisticsWrapper(query);
        result.sort(Comparator.comparingInt(MonthAmountVO::getYear).thenComparingInt(MonthAmountVO::getMonth));
        int cumulativeAmount = 0;
        for (int i = 0; i < result.size(); i++) {
            MonthAmountVO current = result.get(i);
            int currentMonthAmount = current.getCurrentMonthAmount() == null ? 0 : current.getCurrentMonthAmount();
            cumulativeAmount += currentMonthAmount;
            current.setCumulativeAmount(cumulativeAmount);
            if (i > 0) {
                MonthAmountVO before = result.get(i - 1);
                if (before.getCurrentMonthAmount() != null && before.getCurrentMonthAmount() != 0) {
                    BigDecimal rate = new BigDecimal(current.getCurrentMonthAmount())
                            .divide(new BigDecimal(before.getCurrentMonthAmount()), 6, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP)
                            .subtract(new BigDecimal(100));
                    current.setGrowthRate(rate);
                }
            }
        }
        return result;
    }

    public List<MonthAmountVO> dealMonthTransactionVolumeStatisticsWrapper(OrderMonthTransactionVolumeQuery query) {
        // 1. 创建搜索请求，指定索引
        SearchRequest searchRequest = new SearchRequest(OverdueStatisticConstant.OVERDUE_ORDER_ES_NAME);
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        if (StringUtils.isNotBlank(query.getSupplierNames())) {
            boolQuery.must(QueryBuilders.matchPhraseQuery("supplierName", query.getSupplierNames()));
        }

        if (query.getSupplierCodes() != null && !query.getSupplierCodes().isEmpty()) {
            boolQuery.must(QueryBuilders.termsQuery("supplierCode.keyword", query.getSupplierCodes()));
        }

        if (ObjectUtil.isNotEmpty(query.getPurchaseOrderStatuses())) {
            boolQuery.must(QueryBuilders.termsQuery("purchaseOrderStatus", query.getPurchaseOrderStatuses()));
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        //确认时间（开始）
        if (null != query.getOrderConfirmationDateStart()) {
            LocalDateTime orderConfirmationDateStart = LocalDateTime.of(query.getOrderConfirmationDateStart(), LocalTime.of(0, 0, 0));
            boolQuery.must(QueryBuilders.rangeQuery("orderConfirmationDate").gte(formatter.format(orderConfirmationDateStart)).format("yyyy-MM-dd HH:mm:ss"));
        }
        //确认时间（结束）
        if (null != query.getOrderConfirmationDateEnd()) {
            LocalDateTime orderConfirmationDateEnd = LocalDateTime.of(query.getOrderConfirmationDateEnd(), LocalTime.of(23, 59, 59));
            boolQuery.must(QueryBuilders.rangeQuery("orderConfirmationDate").lte(formatter.format(orderConfirmationDateEnd)).format("yyyy-MM-dd HH:mm:ss"));
        }
        //创建时间（开始）
        if (null != query.getOrderCreationDateStart()) {
            LocalDateTime orderCreationDateStart = LocalDateTime.of(query.getOrderCreationDateStart(), LocalTime.of(0, 0, 0));
            boolQuery.must(QueryBuilders.rangeQuery("orderCreationDate").gte(formatter.format(orderCreationDateStart)).format("yyyy-MM-dd HH:mm:ss"));
        }
        //创建时间（结束）
        if (null != query.getOrderCreationDateEnd()) {
            LocalDateTime orderCreationDateEnd = LocalDateTime.of(query.getOrderCreationDateEnd(), LocalTime.of(23, 59, 59));
            boolQuery.must(QueryBuilders.rangeQuery("orderCreationDate").lte(formatter.format(orderCreationDateEnd)).format("yyyy-MM-dd HH:mm:ss"));
        }
        if (StringUtils.isNotBlank(query.getPurchaseOrderNo())) {
            boolQuery.must(QueryBuilders.termQuery("purchaseOrderNo", query.getPurchaseOrderNo()));
        }
        //采购用户编码
        if (null != query.getRegionCompanyCodeList() && !query.getRegionCompanyCodeList().isEmpty()) {
            boolQuery.must(QueryBuilders.termsQuery("regionCompany.keyword", query.getRegionCompanyCodeList()));
        }

        boolQuery.must(QueryBuilders.rangeQuery("orderCreationDate").gte(OverdueStatisticConstant.OVERDUE_START_TIME).format("yyyy-MM-dd HH:mm:ss"));
        boolQuery.must(QueryBuilders.rangeQuery("orderConfirmationDate").gte(OverdueStatisticConstant.OVERDUE_START_TIME).format("yyyy-MM-dd HH:mm:ss"));

        // 3. 构建 ES 范围查询（添加到原有 boolQuery 中）
//        boolQuery.must(QueryBuilders.termsQuery("purchaseOrderStatus", Arrays.asList(VALID_STATUS_ARR)));
        //根据超时日期与订单分组
        //依据订单分组
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.aggregation(
                AggregationBuilders.dateHistogram("month_group")
                        // 按时间字段分组
                        .field("orderConfirmationDate")
                        // 分组间隔：月份（2.0.0支持该写法）
                        .calendarInterval(DateHistogramInterval.MONTH)
                        // 分组结果格式：年-月（如2025-01）
                        .format("yyyy-MM")
                        // 子聚合：对金额字段求和（别名"sum_amount"）
                        .subAggregation(AggregationBuilders.sum("currentMonthAmount").field("lineItemTotalPrice"))
        );
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);
        // 5. 执行查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题数据查询失败，请刷新重试！");
        }

        // 6. 解析聚合结果
        List<MonthAmountVO> result = getAllMonthAmount(query);
        // 获取供应商分组
        Histogram monthHistogram = response.getAggregations().get("month_group");
        for (Histogram.Bucket monthBucket : monthHistogram.getBuckets()) {
            String yearMonth = monthBucket.getKeyAsString();
            // 3. 从当前桶中获取子聚合 "currentMonthAmount"（金额合计）
            Sum currentMonthAmount = monthBucket.getAggregations().get("currentMonthAmount");
            // 提取金额值（double 类型，可转为 BigDecimal 避免精度问题）
            BigDecimal totalAmount = currentMonthAmount == null ? BigDecimal.ZERO : BigDecimal.valueOf(currentMonthAmount.getValue());
            for (MonthAmountVO monthAmountVO : result) {
                if (monthAmountVO.getYearAndMonth().equals(yearMonth)) {
                    monthAmountVO.setCurrentMonthAmount(totalAmount.divide(new BigDecimal(10000), 0, RoundingMode.HALF_UP).intValue());
                    break;
                }
            }
        }
        return result;
    }

    public List<MonthAmountVO> getAllMonthAmount(OrderMonthTransactionVolumeQuery query) {
        LocalDate startDate = null;
        LocalDate endDate = null;
        if (query.getOrderCreationDateStart() != null) {
            startDate = query.getOrderCreationDateStart();
        }
        if (query.getOrderConfirmationDateStart() != null) {
            if (startDate == null || query.getOrderConfirmationDateStart().isBefore(query.getOrderCreationDateStart())) {
                startDate = query.getOrderConfirmationDateStart();
            }
        }
        if (query.getOrderCreationDateEnd() != null) {
            endDate = query.getOrderCreationDateEnd();
        }
        if (query.getOrderConfirmationDateEnd() != null) {
            if (endDate == null || query.getOrderConfirmationDateEnd().isAfter(query.getOrderCreationDateEnd())) {
                endDate = query.getOrderConfirmationDateEnd();
            }
        }
        return getAllMonthAmount(startDate, endDate);
    }

    public List<MonthAmountVO> getAllMonthAmount(LocalDate startDate, LocalDate endDate) {
        int startYear;
        int startMonth;
        int endYear;
        int endMonth;
        if (null == startDate) {
            startYear = 2024;
            startMonth = 7;
        } else {
            startYear = startDate.getYear();
            startMonth = startDate.getMonthValue();
        }

        if (null == endDate) {
            endYear = LocalDate.now().getYear();
            endMonth = LocalDate.now().getMonthValue();
        } else {
            endYear = endDate.getYear();
            endMonth = endDate.getMonthValue();
        }
        //开始年份大于结束年份
        if (startYear > endYear) {
            return Collections.emptyList();
        }
        //同一年的不同月份
        else if (startYear == endYear) {
            if (startMonth > endMonth) {
                return Collections.emptyList();
            } else {
                return getAllMonth(startYear, startMonth, endMonth);
            }
        }
        //不同的年份
        else {
            List<MonthAmountVO> amountList = new ArrayList<>();
            List<MonthAmountVO> beforeYearAmountList = getAllMonth(startYear, startMonth, 12);
            List<MonthAmountVO> afterYearAmountList = getAllMonth(endYear, 1, endMonth);
            //相差超过一年
            if (endYear - startYear > 1) {
                for (int i = startYear + 1; i < endYear; i++) {
                    List<MonthAmountVO> yearAmountList = getAllMonth(i, 1, 12);
                    amountList.addAll(yearAmountList);
                }
            }
            amountList.addAll(beforeYearAmountList);
            amountList.addAll(afterYearAmountList);
            return amountList;
        }
    }


    public List<MonthAmountVO> getAllMonth(int year, int startMonth, int endMonth) {
        List<MonthAmountVO> result = new ArrayList<>();
        for (int i = startMonth; i <= endMonth; i++) {
            MonthAmountVO monthAmountVO = new MonthAmountVO();
            monthAmountVO.setYear(year);
            monthAmountVO.setMonth(i);
            monthAmountVO.setYearAndMonth(year + "-" + String.format("%02d", i));
            monthAmountVO.setCurrentMonthAmount(0);
            result.add(monthAmountVO);
        }
        return result;
    }

    /**
     * 累计交易额度统计导出
     *
     * @param req
     * @param resp
     * @param query
     * @throws IOException
     */
    @Override
    public void exportMonthTransactionVolumeStatistics(HttpServletRequest req, HttpServletResponse resp, OrderMonthTransactionVolumeQuery query) throws IOException {
        List<MonthAmountVO> result = getMonthTransactionVolumeStatistics(query);
        List<List<String>> heads = new ArrayList<>();
        heads.add(Collections.singletonList("日期"));
        heads.add(Collections.singletonList("月交易额(万)"));
        heads.add(Collections.singletonList("累计交易额(万)"));
        List<List<String>> dataList = new ArrayList<>();
        for (MonthAmountVO vo : result) {
            List<String> row = new ArrayList<>();
            row.add(vo.getYearAndMonth());
            row.add(vo.getCurrentMonthAmount() == null ? "0" : vo.getCurrentMonthAmount().toString());
            row.add(vo.getCumulativeAmount() == null ? "0" : vo.getCumulativeAmount().toString());
            dataList.add(row);
        }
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

        OutputStream outputStream = FileUtils.initDownload(req, resp, "数据.xlsx");
        EasyExcelFactory.write(outputStream)
                .head(heads)
                .sheet("数据")
                .registerWriteHandler(horizontalCellStyleStrategy)
                .registerWriteHandler(heightStyle)
                .registerWriteHandler(widthStyle)
                .doWrite(dataList);
    }
}
