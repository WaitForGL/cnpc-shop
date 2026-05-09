package com.cnpc.shop.standardcommodity.service.impl;

import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.standardcommodity.dto.EsCombinationField;
import com.cnpc.shop.standardcommodity.service.EsCommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.elasticsearch.search.Scroll;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class EsCommonQueryServiceImpl implements EsCommonQueryService {

    public final RestHighLevelClient restHighLevelClient;

    @Override
    public List<List<EsCombinationField>> queryMultiFieldCombinationExists(String esIndex, List<List<EsCombinationField>> fieldsList) {
        if (StringUtils.isBlank(esIndex)) {
            throw new ValidateCodeException("索引不能为空！");
        }
//        {
//            "size": 0,
//                "query": {
//            "bool": {
//                "should": [
//                {
//                    "bool": {
//                    "must": [
//                    {
//                        "term": {
//                        "batchCode.keyword": "第一批"
//                    }
//                    },
//                    {
//                        "term": {
//                        "prodInfoColor.keyword": "白色"
//                    }
//                    }
//                        ]
//                }
//                },
//                {
//                    "bool": {
//                    "must": [
//                    {
//                        "term": {
//                        "batchCode.keyword": "第一批"
//                    }
//                    },
//                    {
//                        "term": {
//                        "prodInfoColor.keyword": "冷白"
//                    }
//                    }
//                        ]
//                }
//                }
//            ]
//            }
//        },
//            "aggs": {
//            "ware_category_agg": {
//                "terms": {
//                    "script": "doc
//                            [
//                            'batchCode.keyword'
//                            ]
//                            .value + '_' + doc
//                            [
//                            'prodInfoColor.keyword'
//                            ]
//                            .value",
//                    "size": 10
//                }
//            }
//        }
//        }
        // 构建字段名称List
        List<String> fieldNames = buildFieldsName(fieldsList.get(0));

        // 创建搜索请求对象
        SearchRequest searchRequest = new SearchRequest(esIndex);

        // 构建查询源
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(0);

        // 构建 bool 查询
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // 字段map映射
        Map<String, List<EsCombinationField>> fieldsMap = new HashMap<>(fieldsList.size());
        // 为null值的字段
        Set<String> mustNotFields = new HashSet<>();

        // 添加 should 子句，遍历多条创建多个or关系
        for (List<EsCombinationField> combinationFields : fieldsList) {
            // 构建es查询条件
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            for (EsCombinationField combinationField : combinationFields) {
                // .must(QueryBuilders.termQuery("batchCode.keyword", "第一批"))
                if (combinationField.getWhetherMatch()) {
                    // 参与匹配的字段进行匹配
                    if (null == combinationField.getFieldValue()) {
                        mustNotFields.add(combinationField.getFieldName());
                        boolQueryBuilder.must(QueryBuilders.boolQuery().mustNot(QueryBuilders.existsQuery(combinationField.getFieldName())));
                    } else {
                        if (combinationField.getWhetherKeyword()) {
                            boolQueryBuilder.must(QueryBuilders.termQuery(combinationField.getFieldName() + ".keyword", combinationField.getFieldValue()));
                        } else {
                            boolQueryBuilder.must(QueryBuilders.termQuery(combinationField.getFieldName(), combinationField.getFieldValue()));
                        }
                    }
                }
            }
            boolQuery.should(boolQueryBuilder);
            // 值拼接后作为key，构建返回map对象映射，方便查询结果匹配后方法返回
            String key = buildFieldsMapKey(combinationFields, fieldNames);
            fieldsMap.put(key, combinationFields);
        }

        searchSourceBuilder.query(boolQuery);
        // 构建聚合
        StringBuilder scriptCode = new StringBuilder();
        // 构建聚合查询脚本
        fieldNames.stream().filter(o -> !mustNotFields.contains(o)).forEach(fieldName -> {
            // doc['batchCode.keyword'].value + '_' + doc['prodInfoColor.keyword'].value
            scriptCode.append("doc['").append(fieldName).append("'].value").append(" + '_' + ");
        });
        if (scriptCode.length() > 0) {
            scriptCode.delete(scriptCode.length() - 9, scriptCode.length());
        }

        Script script = new Script(ScriptType.INLINE, "painless",
                scriptCode.toString(),
                Collections.emptyMap());
        TermsAggregationBuilder aggregationBuilder = AggregationBuilders
                .terms("custom_agg_name")
                .script(script)
                .size(10);


        searchSourceBuilder.aggregation(aggregationBuilder);

        // 设置搜索请求的源
        searchRequest.source(searchSourceBuilder);

        // 执行搜索请求
        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ValidateCodeException("连接es网络请求失败！");
        }

        // 处理响应结果
        return handleResponse(searchResponse, fieldsMap);
    }


    /**
     * 滚动查询数据，适用于一次查询大批量数据
     *
     * @param esIndex             索引名
     * @param searchSourceBuilder 构建查询条件 new SearchSourceBuilder();
     *                            需要查找的字段 sourceBuilder.fetchSource(String [], null);
     *                            每次滚动的长度 sourceBuilder.size(SIZE);
     *                            加入排序字段 sourceBuilder.sort(orderField, order);
     * @param minute              游标有效期，根据业务数据情况合理设置
     * @param size                每次数据量大小，默认2000
     * @return
     * @throws IOException
     */
    @Override
    public List<SearchHit> scrollQuery(String esIndex, SearchSourceBuilder searchSourceBuilder, int minute, int size) throws IOException {
        size = ObjectUtils.isEmpty(size) ? 2000 : size;
        List<String> scrollIdList = new ArrayList<>();
        List<SearchHit> result = new ArrayList<>();
        // 创建SearchRequest对象，指定索引名称
        SearchRequest searchRequest = new SearchRequest(esIndex);
        // 设置查询条件
        if (ObjectUtils.isEmpty(searchSourceBuilder)) {
            searchSourceBuilder = new SearchSourceBuilder();
        }
        searchSourceBuilder.size(size);
        searchRequest.source(searchSourceBuilder);
        // 启用滚动查询，设置滚动有效期，设置滚动有效期默认为5分钟，根据时期业务情况设置
        Scroll scroll = new Scroll(TimeValue.timeValueMillis(ObjectUtils.isEmpty(minute) ? 5 : minute));
        searchRequest.scroll(scroll);
        // 执行首次搜索，获取初始响应和滚动ID
        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        String scrollId = searchResponse.getScrollId();
        SearchHit[] hits = searchResponse.getHits().getHits();
        scrollIdList.add(scrollId);
        // 循环获取数据
        try {
            //滚动查询将SearchHit封装到result中
            while (ArrayUtils.isNotEmpty(hits)) {
                result.addAll(Arrays.asList(hits));
                if (hits.length < size) {
                    break;
                }
                //继续滚动，根据上一个游标，得到这次开始查询位置
                SearchScrollRequest searchScrollRequest = new SearchScrollRequest(scrollId);
                searchScrollRequest.scroll(scroll);
                //得到结果
                SearchResponse searchScrollResponse = restHighLevelClient.scroll(searchScrollRequest, RequestOptions.DEFAULT);
                //定位游标
                scrollId = searchScrollResponse.getScrollId();
                hits = searchScrollResponse.getHits().getHits();
                scrollIdList.add(scrollId);
            }
        } finally {
            //清理scroll,释放资源
            ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
            clearScrollRequest.setScrollIds(scrollIdList);
            restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
        }
        return result;
    }

    private String buildFieldsMapKey(List<EsCombinationField> combinationFields, List<String> fieldNames) {
        StringBuilder fieldValues = new StringBuilder();
        for (String fieldName : fieldNames) {
            for (EsCombinationField combinationField : combinationFields) {
                String fieldFieldName = combinationField.getWhetherKeyword() ? combinationField.getFieldName() + ".keyword" : combinationField.getFieldName();
                if (fieldName.equals(fieldFieldName)) {
                    fieldValues.append(combinationField.getFieldValue()).append("_");
                }
            }
        }
        if (fieldValues.length() > 0) {
            fieldValues.deleteCharAt(fieldValues.length() - 1);
        }
        return fieldValues.toString();
    }

    private List<String> buildFieldsName(List<EsCombinationField> fieldsList) {
        List<String> result = new ArrayList<>();
        for (EsCombinationField field : fieldsList) {
            if (field.getWhetherMatch()) {
                result.add(field.getWhetherKeyword() ? field.getFieldName() + ".keyword" : field.getFieldName());
            }
        }
        return result;
    }

    private List<List<EsCombinationField>> handleResponse(SearchResponse searchResponse, Map<String, List<EsCombinationField>> fieldsMap) {
        List<List<EsCombinationField>> result = new ArrayList<>();
        // 获取聚合结果
        ParsedStringTerms customAggName = searchResponse.getAggregations().get("custom_agg_name");

        if (customAggName != null) {
            for (Terms.Bucket bucket : customAggName.getBuckets()) {
                if (fieldsMap.containsKey(bucket.getKeyAsString())) {
                    result.add(fieldsMap.get(bucket.getKeyAsString()));
                }
            }
        }
        return result;
    }
}
