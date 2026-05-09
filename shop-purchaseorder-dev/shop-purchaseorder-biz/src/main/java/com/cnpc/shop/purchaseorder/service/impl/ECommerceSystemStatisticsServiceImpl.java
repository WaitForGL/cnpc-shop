package com.cnpc.shop.purchaseorder.service.impl;

import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.purchaseorder.service.ECommerceSystemStatisticsService;
import com.cnpc.shop.purchaseorder.vo.statistic.ECSystemStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.histogram.Histogram;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 电商系统统计
 *
 * @author yangmingquan
 * @date 2025-06-18 08:36:38
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ECommerceSystemStatisticsServiceImpl implements ECommerceSystemStatisticsService {

    private final RestHighLevelClient restHighLevelClient;

    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public List<ECSystemStatisticsVO> thirdPartyProductPool(String type) {
        LocalDate today = LocalDate.now();
        List<ECSystemStatisticsVO> result = new ArrayList<>();
        Map<String, Long> stringLongMap;
        switch (type) {
            case "day":
                // 当前月的第一天（时间设为 00:00:00）
                String startDate = today.withDayOfMonth(1).atStartOfDay().format(dateTimeFormatter);
                // 当前月的最后一天（时间设为 23:59:59）
                String endDate = today.withDayOfMonth(today.lengthOfMonth())
                        .atTime(23, 59, 59).format(dateTimeFormatter);
                try {
                    stringLongMap = queryThirdPartyProductPoolOnDay(startDate, endDate);
                } catch (IOException e) {
                    throw new ValidateCodeException("因网络问题【第三方商品池】统计失败，请刷新重试！");
                }
                break;
            case "month":
                // 当前年的第一天 (1月1日)
                String firstDayOfYear = today.withDayOfYear(1).atStartOfDay().format(dateTimeFormatter);
                // 当前年的最后一天 (12月31日)
                String lastDayOfYear = today.withDayOfYear(today.lengthOfYear()).atTime(23, 59, 59).format(dateTimeFormatter);
                try {
                    stringLongMap = queryThirdPartyProductPoolOnMonth(firstDayOfYear, lastDayOfYear);
                } catch (IOException e) {
                    throw new ValidateCodeException("因网络问题【第三方商品池】统计失败，请刷新重试！");
                }
                break;
            case "year":
                try {
                    stringLongMap = queryThirdPartyProductPoolOnYear();
                } catch (IOException e) {
                    throw new ValidateCodeException("因网络问题【第三方商品池】统计失败，请刷新重试！");
                }
                break;
            default:
                throw new ValidateCodeException("统计第三方商品池类型有误！");
        }
        if (!ObjectUtils.isEmpty(stringLongMap)) {
            for (String key : stringLongMap.keySet()) {
                ECSystemStatisticsVO statisticsVO = new ECSystemStatisticsVO();
                statisticsVO.setTitle(key);
                statisticsVO.setValue(stringLongMap.get(key));
                result.add(statisticsVO);
            }
        }
        return result;
    }

    @Override
    public List<ECSystemStatisticsVO> rejectedProduct(String type) {
        LocalDate today = LocalDate.now();
        List<ECSystemStatisticsVO> result = new ArrayList<>();
        Map<String, Long> stringLongMap;
        switch (type) {
            case "day":
                // 当前月的第一天（时间设为 00:00:00）
                String startDate = today.withDayOfMonth(1).atStartOfDay().format(dateTimeFormatter);
                // 当前月的最后一天（时间设为 23:59:59）
                String endDate = today.withDayOfMonth(today.lengthOfMonth())
                        .atTime(23, 59, 59).format(dateTimeFormatter);
                try {
                    stringLongMap = queryRejectedProductOnDay(startDate, endDate);
                } catch (IOException e) {
                    throw new ValidateCodeException("因网络问题【限制商品库】统计失败，请刷新重试！");
                }
                break;
            case "month":
                // 当前年的第一天 (1月1日)
                String firstDayOfYear = today.withDayOfYear(1).atStartOfDay().format(dateTimeFormatter);
                // 当前年的最后一天 (12月31日)
                String lastDayOfYear = today.withDayOfYear(today.lengthOfYear()).atTime(23, 59, 59).format(dateTimeFormatter);
                try {
                    stringLongMap = queryRejectedProductOnMonth(firstDayOfYear, lastDayOfYear);
                } catch (IOException e) {
                    throw new ValidateCodeException("因网络问题【限制商品库】统计失败，请刷新重试！");
                }
                break;
            case "year":
                try {
                    stringLongMap = queryRejectedProductOnYear();
                } catch (IOException e) {
                    throw new ValidateCodeException("因网络问题【限制商品库】统计失败，请刷新重试！");
                }
                break;
            default:
                throw new ValidateCodeException("统计限制商品库类型有误！");
        }
        if (!ObjectUtils.isEmpty(stringLongMap)) {
            for (String key : stringLongMap.keySet()) {
                ECSystemStatisticsVO statisticsVO = new ECSystemStatisticsVO();
                statisticsVO.setTitle(key);
                statisticsVO.setValue(stringLongMap.get(key));
                result.add(statisticsVO);
            }
        }
        return result;
    }

    @Override
    public List<ECSystemStatisticsVO> cnpcMdmProduct(String type) {
        LocalDate today = LocalDate.now();
        List<ECSystemStatisticsVO> result = new ArrayList<>();
        Map<String, Long> stringLongMap;
        switch (type) {
            case "day":
                // 当前月的第一天（时间设为 00:00:00）
                String startDate = today.withDayOfMonth(1).atStartOfDay().format(dateTimeFormatter);
                // 当前月的最后一天（时间设为 23:59:59）
                String endDate = today.withDayOfMonth(today.lengthOfMonth())
                        .atTime(23, 59, 59).format(dateTimeFormatter);
                try {
                    stringLongMap = queryCnpcMdmProductOnDay(startDate, endDate);
                } catch (IOException e) {
                    throw new ValidateCodeException("因网络问题【商品库】统计失败，请刷新重试！");
                }
                break;
            case "month":
                // 当前年的第一天 (1月1日)
                String firstDayOfYear = today.withDayOfYear(1).atStartOfDay().format(dateTimeFormatter);
                // 当前年的最后一天 (12月31日)
                String lastDayOfYear = today.withDayOfYear(today.lengthOfYear()).atTime(23, 59, 59).format(dateTimeFormatter);
                try {
                    stringLongMap = queryCnpcMdmProductOnMonth(firstDayOfYear, lastDayOfYear);
                } catch (IOException e) {
                    throw new ValidateCodeException("因网络问题【商品库】统计失败，请刷新重试！");
                }
                break;
            case "year":
                try {
                    stringLongMap = queryCnpcMdmProductOnYear();
                } catch (IOException e) {
                    throw new ValidateCodeException("因网络问题【商品库】统计失败，请刷新重试！");
                }
                break;
            default:
                throw new ValidateCodeException("统计限制商品库类型有误！");
        }
        if (!ObjectUtils.isEmpty(stringLongMap)) {
            for (String key : stringLongMap.keySet()) {
                ECSystemStatisticsVO statisticsVO = new ECSystemStatisticsVO();
                statisticsVO.setTitle(key);
                statisticsVO.setValue(stringLongMap.get(key));
                result.add(statisticsVO);
            }
        }
        return result;
    }

    @Override
    public List<ECSystemStatisticsVO> totalQuantity() {
        List<ECSystemStatisticsVO> result = new ArrayList<>();
        Long count1;
        Long count2;
        Long count3;
        try {
            count1 = queryThirdPartyProductPoolCount();
            count2 = queryRejectedProductCount();
            count3 = queryCnpcMdmProductCount();
        } catch (IOException e) {
            throw new ValidateCodeException("因网络问题统计失败，请刷新重试！");
        }
        ECSystemStatisticsVO statisticsVO1 = new ECSystemStatisticsVO();
        statisticsVO1.setTitle("第三方商品池");
        statisticsVO1.setValue(count1);
        ECSystemStatisticsVO statisticsVO2 = new ECSystemStatisticsVO();
        statisticsVO2.setTitle("限制标准库");
        statisticsVO2.setValue(count2);
        ECSystemStatisticsVO statisticsVO3 = new ECSystemStatisticsVO();
        statisticsVO3.setTitle("商品库");
        statisticsVO3.setValue(count3);
        result.add(statisticsVO1);
        result.add(statisticsVO2);
        result.add(statisticsVO3);
        return result;
    }

    /**
     * 限制标准库总数
     * @return
     */
    private Long queryRejectedProductCount() throws IOException {
        // 创建计数请求，指定索引
        CountRequest countRequest = new CountRequest("rejected_product");
        // 执行计数请求
        CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        // 返回总条数
        return countResponse.getCount();
    }

    /**
     * 第三方商品池总数
     * @return
     */
    private Long queryThirdPartyProductPoolCount() throws IOException {
        // 创建计数请求，指定索引
        CountRequest countRequest = new CountRequest("third_party_product_pool");
        // 执行计数请求
        CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        // 返回总条数
        return countResponse.getCount();
    }

    /**
     * MDM标准商品库总数
     * @return
     */
    private Long queryCnpcMdmProductCount() throws IOException {
        // 创建计数请求，指定索引
        CountRequest countRequest = new CountRequest("cnpc_mdm_product");
        // 执行计数请求
        CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        // 返回总条数
        return countResponse.getCount();
    }

    /**
     * 统计每日新增
     * @param startDate
     * @param endDate
     * @return
     * @throws IOException
     */
    public Map<String, Long> queryThirdPartyProductPoolOnDay(String startDate, String endDate) throws IOException {
        /**
         * 查询es第三方商品池每日新增
         * POST /third_party_product_pool/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. createdTime 在当前月内
         *         {
         *           "range": {
         *             "createdTime": {
         *               "gte": "2025-07-01 00:00:00",  // 替换为当前月第一天（如2025-08-01）
         *               "lte": "2025-07-31 23:59:59",  // 替换为当前月最后一天
         *               "format": "yyyy-MM-dd HH:mm:ss"
         *             }
         *           }
         *         },
         *         // 2. whetherShelf = '1'
         *         {
         *           "term": {
         *             "whetherShelf": {
         *               "value": "1"
         *             }
         *           }
         *         },
         *         // 3. price 不为空
         *         {
         *           "exists": {
         *             "field": "price"
         *           }
         *         },
         *         // 4. state = '1'
         *         {
         *           "term": {
         *             "state": {
         *               "value": "1"
         *             }
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_day": {  // 按createdTime的天数分组
         *       "date_histogram": {
         *         "field": "createdTime",
         *         "calendar_interval": "day",  // 按天聚合
         *         "format": "yyyy-MM-dd HH:mm:ss",  // 日期格式（如2025-08-07）
         *         "min_doc_count": 0  // 包含无数据的天数（计数为0）
         *       }
         *     }
         *   }
         * }
         */

        // 1. 创建搜索请求
        SearchRequest searchRequest = new SearchRequest("third_party_product_pool");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.1 添加createdTime日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("createdTime")
                .gte(startDate)
                .lte(endDate)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 2.2 添加whetherShelf = '1'条件
        boolQuery.filter(QueryBuilders.termQuery("whetherShelf", "1"));

        // 2.3 添加price不为空条件
        boolQuery.filter(QueryBuilders.existsQuery("price"));

        // 2.4 添加state = '1'条件
        boolQuery.filter(QueryBuilders.termQuery("state", "1"));

        // 3. 构建按天聚合
        sourceBuilder.aggregation(AggregationBuilders.dateHistogram("group_by_day")
                .field("createdTime")
                .calendarInterval(org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval.DAY)
                .format("yyyy-MM-dd")
                .minDocCount(0));

        // 4. 不返回原始文档
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 6. 解析聚合结果
        Map<String, Long> dailyStats = new TreeMap<>(); // 自动按日期排序

        // 转换为LocalDate以便计算天数
        LocalDate startDateOnly = LocalDate.parse(startDate, dateTimeFormatter);
        LocalDate endDateOnly = LocalDate.parse(endDate, dateTimeFormatter);

        // 计算两个日期之间的天数
        long daysBetween = ChronoUnit.DAYS.between(startDateOnly, endDateOnly) + 1;

        // 填充每一天的日期作为key，初始value为0
        for (int i = 0; i < daysBetween; i++) {
            LocalDate currentDate = startDateOnly.plusDays(i);
            if (currentDate.isAfter(LocalDate.now())) {
                break;
            }

            String dateKey = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            dailyStats.put(dateKey, 0L);
        }


        Histogram dayHistogram = response.getAggregations().get("group_by_day");
        for (Histogram.Bucket bucket : dayHistogram.getBuckets()) {
            String date = bucket.getKeyAsString(); // 格式：yyyy-MM-dd HH:mm:ss
            long count = bucket.getDocCount();     // 当天的记录数
            dailyStats.put(date, count);
        }

        return dailyStats;
    }

    /**
     * 统计每月新增
     * @param startDate
     * @param endDate
     * @return
     * @throws IOException
     */
    public Map<String, Long> queryThirdPartyProductPoolOnMonth(String startDate, String endDate) throws IOException {
        /**
         * 查询es第三方商品池每月新增
         * POST /third_party_product_pool/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. createdTime 在当前年内
         *         {
         *           "range": {
         *             "createdTime": {
         *               "gte": "2025-01-01 00:00:00",  // 当前年第一天
         *               "lte": "2025-12-31 23:59:59",  // 当前年最后一天
         *               "format": "yyyy-MM-dd HH:mm:ss"
         *             }
         *           }
         *         },
         *         // 2. whetherShelf = '1'
         *         {
         *           "term": {
         *             "whetherShelf": "1"
         *           }
         *         },
         *         // 3. price 不为空
         *         {
         *           "exists": {
         *             "field": "price"
         *           }
         *         },
         *         // 4. state = '1'
         *         {
         *           "term": {
         *             "state": "1"
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_month": {  // 按createdTime的月份分组
         *       "date_histogram": {
         *         "field": "createdTime",
         *         "calendar_interval": "month",  // 按月聚合
         *         "format": "yyyy-MM",  // 月份格式（如2025-01）
         *         "min_doc_count": 0  // 包含无数据的月份（计数为0）
         *       }
         *     }
         *   }
         * }
         */

        // 1. 创建搜索请求
        SearchRequest searchRequest = new SearchRequest("third_party_product_pool");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.1 添加createdTime日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("createdTime")
                .gte(startDate)
                .lte(endDate)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 2.2 添加whetherShelf = '1'条件
        boolQuery.filter(QueryBuilders.termQuery("whetherShelf", "1"));

        // 2.3 添加price不为空条件
        boolQuery.filter(QueryBuilders.existsQuery("price"));

        // 2.4 添加state = '1'条件
        boolQuery.filter(QueryBuilders.termQuery("state", "1"));

        // 3. 构建按月聚合
        sourceBuilder.aggregation(AggregationBuilders.dateHistogram("group_by_month")
                .field("createdTime")
                .calendarInterval(org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval.MONTH)
                .format("yyyy-MM")  // 月份格式
                .minDocCount(0)  // 包含无数据的月份
                );

        // 5. 不返回原始文档
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 6. 执行查询
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 7. 解析聚合结果
        Map<String, Long> monthlyStats = new TreeMap<>();  // 自动按月份排序
        LocalDate now = LocalDate.now();
        for (int i = 1; i <= 12; i++) {
            int value = now.getMonth().getValue();
            if (i > value) {
                break;
            }
            monthlyStats.put(now.getYear() + "-" + String.format("%02d", i), 0L);
        }

        Histogram monthHistogram = response.getAggregations().get("group_by_month");
        for (Histogram.Bucket bucket : monthHistogram.getBuckets()) {
            String month = bucket.getKeyAsString();  // 格式：yyyy-MM
            long count = bucket.getDocCount();       // 当月数量
            monthlyStats.put(month, count);
        }

        return monthlyStats;
    }

    /**
     * 统计每年的数量
     * @return
     * @throws IOException
     */
    private Map<String, Long> queryThirdPartyProductPoolOnYear() throws IOException {
        /**
         * 统计每年的数量
         * POST /third_party_product_pool/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. whetherShelf = '1'
         *         {
         *           "term": {
         *             "whetherShelf": "1"
         *           }
         *         },
         *         // 2. price 不为空
         *         {
         *           "exists": {
         *             "field": "price"
         *           }
         *         },
         *         // 3. state = '1'
         *         {
         *           "term": {
         *             "state": "1"
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_year": {  // 按createdTime的年份分组
         *       "date_histogram": {
         *         "field": "createdTime",
         *         "calendar_interval": "year",  // 按年聚合
         *         "format": "yyyy",  // 年份格式（如2023）
         *         "min_doc_count": 0  // 包含无数据的年份（计数为0）
         *       }
         *     }
         *   }
         * }
         */
        // 1. 创建搜索请求
        SearchRequest searchRequest = new SearchRequest("third_party_product_pool");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.1 whetherShelf = '1'
        boolQuery.filter(QueryBuilders.termQuery("whetherShelf", "1"));

        // 2.2 price 不为空
        boolQuery.filter(QueryBuilders.existsQuery("price"));

        // 2.3 state = '1'
        boolQuery.filter(QueryBuilders.termQuery("state", "1"));

        // 3. 构建按年聚合
        sourceBuilder.aggregation(AggregationBuilders.dateHistogram("group_by_year")
                .field("createdTime")
                .calendarInterval(org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval.YEAR)
                .format("yyyy")  // 年份格式
                .minDocCount(0));  // 包含无数据的年份

        // 4. 不返回原始文档
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 6. 解析聚合结果
        Map<String, Long> yearlyStats = new TreeMap<>();  // 自动按年份排序

        Histogram yearHistogram = response.getAggregations().get("group_by_year");
        for (Histogram.Bucket bucket : yearHistogram.getBuckets()) {
            String year = bucket.getKeyAsString();  // 格式：yyyy
            long count = bucket.getDocCount();      // 当年数量
            yearlyStats.put(year, count);
        }

        return yearlyStats;
    }

    /**
     * 统计拒绝商品池每日新增
     * @param startDate
     * @param endDate
     * @return
     * @throws IOException
     */
    public Map<String, Long> queryRejectedProductOnDay(String startDate, String endDate) throws IOException {
        /**
         * 查询拒绝商品池每日新增
         * POST /rejected_product/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. createdTime 在当前月内
         *         {
         *           "range": {
         *             "createdTime": {
         *               "gte": "2025-07-01 00:00:00",  // 替换为当前月第一天（如2025-08-01）
         *               "lte": "2025-07-31 23:59:59",  // 替换为当前月最后一天
         *               "format": "yyyy-MM-dd HH:mm:ss"
         *             }
         *           }
         *         },
         *         // 2. state = '1'
         *         {
         *           "term": {
         *             "state": {
         *               "value": "1"
         *             }
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_day": {  // 按createdTime的天数分组
         *       "date_histogram": {
         *         "field": "createdTime",
         *         "calendar_interval": "day",  // 按天聚合
         *         "format": "yyyy-MM-dd HH:mm:ss",  // 日期格式（如2025-08-07）
         *         "min_doc_count": 0  // 包含无数据的天数（计数为0）
         *       }
         *     }
         *   }
         * }
         */

        // 1. 创建搜索请求
        SearchRequest searchRequest = new SearchRequest("rejected_product");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.1 添加createdTime日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("createdTime")
                .gte(startDate)
                .lte(endDate)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 2.2 添加state = '1'条件
        boolQuery.filter(QueryBuilders.termQuery("state", "1"));

        // 3. 构建按天聚合
        sourceBuilder.aggregation(AggregationBuilders.dateHistogram("group_by_day")
                .field("createdTime")
                .calendarInterval(org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval.DAY)
                .format("yyyy-MM-dd HH:mm:ss")
                .minDocCount(0));

        // 4. 不返回原始文档
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 6. 解析聚合结果
        Map<String, Long> dailyStats = new TreeMap<>(); // 自动按日期排序

        // 转换为LocalDate以便计算天数
        LocalDate startDateOnly = LocalDate.parse(startDate, dateTimeFormatter);
        LocalDate endDateOnly = LocalDate.parse(endDate, dateTimeFormatter);

        // 计算两个日期之间的天数
        long daysBetween = ChronoUnit.DAYS.between(startDateOnly, endDateOnly) + 1;

        // 填充每一天的日期作为key，初始value为0
        for (int i = 0; i < daysBetween; i++) {
            LocalDate currentDate = startDateOnly.plusDays(i);
            if (currentDate.isAfter(LocalDate.now())) {
                continue;
            }

            String dateKey = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            dailyStats.put(dateKey, 0L);
        }

        Histogram dayHistogram = response.getAggregations().get("group_by_day");
        for (Histogram.Bucket bucket : dayHistogram.getBuckets()) {
            String date = bucket.getKeyAsString(); // 格式：yyyy-MM-dd HH:mm:ss
            long count = bucket.getDocCount();     // 当天的记录数
            dailyStats.put(date, count);
        }

        return dailyStats;
    }

    /**
     * 统计拒绝商品库每月新增
     * @param startDate
     * @param endDate
     * @return
     * @throws IOException
     */
    public Map<String, Long> queryRejectedProductOnMonth(String startDate, String endDate) throws IOException {
        /**
         * 查询拒绝商品库每月新增
         * POST /rejected_product/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. createdTime 在当前年内
         *         {
         *           "range": {
         *             "createdTime": {
         *               "gte": "2025-01-01 00:00:00",  // 当前年第一天
         *               "lte": "2025-12-31 23:59:59",  // 当前年最后一天
         *               "format": "yyyy-MM-dd HH:mm:ss"
         *             }
         *           }
         *         },
         *         // 2. state = '1'
         *         {
         *           "term": {
         *             "state": "1"
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_month": {  // 按createdTime的月份分组
         *       "date_histogram": {
         *         "field": "createdTime",
         *         "calendar_interval": "month",  // 按月聚合
         *         "format": "yyyy-MM",  // 月份格式（如2025-01）
         *         "min_doc_count": 0  // 包含无数据的月份（计数为0）
         *       }
         *     }
         *   }
         * }
         */

        // 1. 创建搜索请求
        SearchRequest searchRequest = new SearchRequest("rejected_product");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.1 添加createdTime日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("createdTime")
                .gte(startDate)
                .lte(endDate)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 2.2 添加state = '1'条件
        boolQuery.filter(QueryBuilders.termQuery("state", "1"));

        // 3. 构建按月聚合
        sourceBuilder.aggregation(AggregationBuilders.dateHistogram("group_by_month")
                .field("createdTime")
                .calendarInterval(org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval.MONTH)
                .format("yyyy-MM")  // 月份格式
                .minDocCount(0)  // 包含无数据的月份
        );

        // 5. 不返回原始文档
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 6. 执行查询
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 7. 解析聚合结果
        Map<String, Long> monthlyStats = new TreeMap<>();  // 自动按月份排序
        LocalDate now = LocalDate.now();
        for (int i = 1; i <= 12; i++) {
            int value = now.getMonth().getValue();
            if (i > value) {
                break;
            }
            monthlyStats.put(now.getYear() + "-" + String.format("%02d", i), 0L);
        }

        Histogram monthHistogram = response.getAggregations().get("group_by_month");
        for (Histogram.Bucket bucket : monthHistogram.getBuckets()) {
            String month = bucket.getKeyAsString();  // 格式：yyyy-MM
            long count = bucket.getDocCount();       // 当月数量
            monthlyStats.put(month, count);
        }

        return monthlyStats;
    }

    /**
     * 统计拒绝商品库每年的数量
     * @return
     * @throws IOException
     */
    private Map<String, Long> queryRejectedProductOnYear() throws IOException {
        /**
         * 统计拒绝商品库每年的数量
         * POST /rejected_product/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. state = '1'
         *         {
         *           "term": {
         *             "state": "1"
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_year": {  // 按createdTime的年份分组
         *       "date_histogram": {
         *         "field": "createdTime",
         *         "calendar_interval": "year",  // 按年聚合
         *         "format": "yyyy",  // 年份格式（如2023）
         *         "min_doc_count": 0  // 包含无数据的年份（计数为0）
         *       }
         *     }
         *   }
         * }
         */
        // 1. 创建搜索请求
        SearchRequest searchRequest = new SearchRequest("rejected_product");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.1 state = '1'
        boolQuery.filter(QueryBuilders.termQuery("state", "1"));

        // 3. 构建按年聚合
        sourceBuilder.aggregation(AggregationBuilders.dateHistogram("group_by_year")
                .field("createdTime")
                .calendarInterval(org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval.YEAR)
                .format("yyyy")  // 年份格式
                .minDocCount(0));  // 包含无数据的年份

        // 4. 不返回原始文档
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 6. 解析聚合结果
        Map<String, Long> yearlyStats = new TreeMap<>();  // 自动按年份排序

        Histogram yearHistogram = response.getAggregations().get("group_by_year");
        for (Histogram.Bucket bucket : yearHistogram.getBuckets()) {
            String year = bucket.getKeyAsString();  // 格式：yyyy
            long count = bucket.getDocCount();      // 当年数量
            yearlyStats.put(year, count);
        }

        return yearlyStats;
    }

    /**
     * 统计MDM商品库每日新增
     * @param startDate
     * @param endDate
     * @return
     * @throws IOException
     */
    public Map<String, Long> queryCnpcMdmProductOnDay(String startDate, String endDate) throws IOException {
        /**
         * 查询MDM商品库每日新增
         * POST /cnpc_mdm_product/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. createdTime 在当前月内
         *         {
         *           "range": {
         *             "createdTime": {
         *               "gte": "2025-07-01 00:00:00",  // 替换为当前月第一天（如2025-08-01）
         *               "lte": "2025-07-31 23:59:59",  // 替换为当前月最后一天
         *               "format": "yyyy-MM-dd HH:mm:ss"
         *             }
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_day": {  // 按createdTime的天数分组
         *       "date_histogram": {
         *         "field": "createdTime",
         *         "calendar_interval": "day",  // 按天聚合
         *         "format": "yyyy-MM-dd HH:mm:ss",  // 日期格式（如2025-08-07）
         *         "min_doc_count": 0  // 包含无数据的天数（计数为0）
         *       }
         *     }
         *   }
         * }
         */

        // 1. 创建搜索请求
        SearchRequest searchRequest = new SearchRequest("cnpc_mdm_product");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.1 添加createdTime日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("createdTime")
                .gte(startDate)
                .lte(endDate)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 3. 构建按天聚合
        sourceBuilder.aggregation(AggregationBuilders.dateHistogram("group_by_day")
                .field("createdTime")
                .calendarInterval(org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval.DAY)
                .format("yyyy-MM-dd HH:mm:ss")
                .minDocCount(0));

        // 4. 不返回原始文档
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 6. 解析聚合结果
        Map<String, Long> dailyStats = new TreeMap<>(); // 自动按日期排序

        // 转换为LocalDate以便计算天数
        LocalDate startDateOnly = LocalDate.parse(startDate, dateTimeFormatter);
        LocalDate endDateOnly = LocalDate.parse(endDate, dateTimeFormatter);

        // 计算两个日期之间的天数
        long daysBetween = ChronoUnit.DAYS.between(startDateOnly, endDateOnly) + 1;

        // 填充每一天的日期作为key，初始value为0
        for (int i = 0; i < daysBetween; i++) {
            LocalDate currentDate = startDateOnly.plusDays(i);
            if (currentDate.isAfter(LocalDate.now())) {
                continue;
            }

            String dateKey = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            dailyStats.put(dateKey, 0L);
        }

        Histogram dayHistogram = response.getAggregations().get("group_by_day");
        for (Histogram.Bucket bucket : dayHistogram.getBuckets()) {
            String date = bucket.getKeyAsString(); // 格式：yyyy-MM-dd HH:mm:ss
            long count = bucket.getDocCount();     // 当天的记录数
            dailyStats.put(date, count);
        }

        return dailyStats;
    }

    /**
     * 统计MDM商品库每月新增
     * @param startDate
     * @param endDate
     * @return
     * @throws IOException
     */
    public Map<String, Long> queryCnpcMdmProductOnMonth(String startDate, String endDate) throws IOException {
        /**
         * 查询MDM商品库每月新增
         * POST /cnpc_mdm_product/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "query": {
         *     "bool": {
         *       "filter": [
         *         // 1. createdTime 在当前年内
         *         {
         *           "range": {
         *             "createdTime": {
         *               "gte": "2025-01-01 00:00:00",  // 当前年第一天
         *               "lte": "2025-12-31 23:59:59",  // 当前年最后一天
         *               "format": "yyyy-MM-dd HH:mm:ss"
         *             }
         *           }
         *         }
         *       ]
         *     }
         *   },
         *   "aggs": {
         *     "group_by_month": {  // 按createdTime的月份分组
         *       "date_histogram": {
         *         "field": "createdTime",
         *         "calendar_interval": "month",  // 按月聚合
         *         "format": "yyyy-MM",  // 月份格式（如2025-01）
         *         "min_doc_count": 0  // 包含无数据的月份（计数为0）
         *       }
         *     }
         *   }
         * }
         */

        // 1. 创建搜索请求
        SearchRequest searchRequest = new SearchRequest("cnpc_mdm_product");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 2.1 添加createdTime日期范围条件
        boolQuery.filter(QueryBuilders.rangeQuery("createdTime")
                .gte(startDate)
                .lte(endDate)
                .format("yyyy-MM-dd HH:mm:ss"));

        // 3. 构建按月聚合
        sourceBuilder.aggregation(AggregationBuilders.dateHistogram("group_by_month")
                .field("createdTime")
                .calendarInterval(org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval.MONTH)
                .format("yyyy-MM")  // 月份格式
                .minDocCount(0)  // 包含无数据的月份
        );

        // 5. 不返回原始文档
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 6. 执行查询
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 7. 解析聚合结果
        Map<String, Long> monthlyStats = new TreeMap<>();  // 自动按月份排序
        LocalDate now = LocalDate.now();
        for (int i = 1; i <= 12; i++) {
            int value = now.getMonth().getValue();
            if (i > value) {
                break;
            }
            monthlyStats.put(now.getYear() + "-" + String.format("%02d", i), 0L);
        }

        Histogram monthHistogram = response.getAggregations().get("group_by_month");
        for (Histogram.Bucket bucket : monthHistogram.getBuckets()) {
            String month = bucket.getKeyAsString();  // 格式：yyyy-MM
            long count = bucket.getDocCount();       // 当月数量
            monthlyStats.put(month, count);
        }

        return monthlyStats;
    }

    /**
     * 统计MDM商品库每年的数量
     * @return
     * @throws IOException
     */
    private Map<String, Long> queryCnpcMdmProductOnYear() throws IOException {
        /**
         * 统计MDM商品库每年的数量
         * POST /cnpc_mdm_product/_search
         * {
         *   "size": 0,  // 不返回原始文档，仅返回聚合结果
         *   "aggs": {
         *     "group_by_year": {  // 按createdTime的年份分组
         *       "date_histogram": {
         *         "field": "createdTime",
         *         "calendar_interval": "year",  // 按年聚合
         *         "format": "yyyy",  // 年份格式（如2023）
         *         "min_doc_count": 0  // 包含无数据的年份（计数为0）
         *       }
         *     }
         *   }
         * }
         */
        // 1. 创建搜索请求
        SearchRequest searchRequest = new SearchRequest("cnpc_mdm_product");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        // 2. 构建查询条件
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 3. 构建按年聚合
        sourceBuilder.aggregation(AggregationBuilders.dateHistogram("group_by_year")
                .field("createdTime")
                .calendarInterval(org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval.YEAR)
                .format("yyyy")  // 年份格式
                .minDocCount(0));  // 包含无数据的年份

        // 4. 不返回原始文档
        sourceBuilder.size(0);
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        // 5. 执行查询
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 6. 解析聚合结果
        Map<String, Long> yearlyStats = new TreeMap<>();  // 自动按年份排序

        Histogram yearHistogram = response.getAggregations().get("group_by_year");
        for (Histogram.Bucket bucket : yearHistogram.getBuckets()) {
            String year = bucket.getKeyAsString();  // 格式：yyyy
            long count = bucket.getDocCount();      // 当年数量
            yearlyStats.put(year, count);
        }

        return yearlyStats;
    }
}