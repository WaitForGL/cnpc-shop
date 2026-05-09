package com.cnpc.shop.thirdparty.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.mdgcode.api.feign.RemoteCategoryService;
import com.cnpc.shop.mdgcode.api.feign.mapping.RemoteProductCategoryMapService;
import com.cnpc.shop.mdgcode.dto.StandardCategoryDTO;
import com.cnpc.shop.thirdparty.api.constant.EsConstant;
import com.cnpc.shop.thirdparty.api.dto.SearchParamDTO;
import com.cnpc.shop.thirdparty.api.entity.EsThirdPartyProduct;
import com.cnpc.shop.thirdparty.api.enums.ProductStateEnum;
import com.cnpc.shop.thirdparty.api.vo.SearchProductVo;
import com.cnpc.shop.thirdparty.mapper.es.EsThirdPartyProductMapper;
import com.cnpc.shop.thirdparty.service.EsThirdPartyGoodsService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.dromara.easyes.core.biz.EsPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.*;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregation;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.filter.FilterAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.filter.ParsedFilter;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.ScriptSortBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.search.suggest.SuggestBuilder;
import org.elasticsearch.search.suggest.SuggestBuilders;
import org.elasticsearch.search.suggest.completion.CompletionSuggestion;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.util.*;

/**
 * @author yangmingquan
 * @date 2024-11-14 15:45:47
 */
@Service
@RequiredArgsConstructor
public class EsThirdPartyGoodsServiceImpl implements EsThirdPartyGoodsService {

    private final RestHighLevelClient restHighLevelClient;

    private final EsThirdPartyProductMapper esThirdPartyProductMapper;

    private final RemoteCategoryService remoteCategoryService;

    private final RemoteProductCategoryMapService remoteProductCategoryMapService;

    private final EsThirdPartyProductMapper esThirdPartyMapper;

    @Override
    public IPage<EsThirdPartyProduct> selectGoods(Page<EsThirdPartyProduct> page, EsThirdPartyProduct thirdPartyGoods) {
        LambdaEsQueryWrapper<EsThirdPartyProduct> wrapper = new LambdaEsQueryWrapper<>();
        wrapper.eq(EsThirdPartyProduct::getState, ProductStateEnum.STATE_NORMAL.getCode());

        //根据条件搜索查询
        if (StringUtils.isNotEmpty(thirdPartyGoods.getWareId())) {
            //商品编码
            wrapper.like(EsThirdPartyProduct::getWareId, thirdPartyGoods.getWareId());
        }
        if (StringUtils.isNotEmpty(thirdPartyGoods.getWareName())) {
            //商品名称
            wrapper.like(EsThirdPartyProduct::getWareName, thirdPartyGoods.getWareName());
        }
        if (StringUtils.isNotEmpty(thirdPartyGoods.getParam())) {
            //规格型号
            wrapper.like(EsThirdPartyProduct::getParam, thirdPartyGoods.getParam());
        }
        if (StringUtils.isNotEmpty(thirdPartyGoods.getCategory())) {
            //商品分类编码
            wrapper.like(EsThirdPartyProduct::getCategory, thirdPartyGoods.getCategory());
        }
        if (StringUtils.isNotEmpty(thirdPartyGoods.getBrandName())) {
            //品牌名称
            wrapper.like(EsThirdPartyProduct::getBrandName, thirdPartyGoods.getBrandName());
        }
        if (StringUtils.isNotEmpty(thirdPartyGoods.getSaleUnit())) {
            //记录单位
            wrapper.like(EsThirdPartyProduct::getSaleUnit, thirdPartyGoods.getSaleUnit());
        }
        if (StringUtils.isNotEmpty(thirdPartyGoods.getWareQd())) {
            //包装清单
            wrapper.like(EsThirdPartyProduct::getWareQd, thirdPartyGoods.getWareQd());
        }
        if (StringUtils.isNotEmpty(thirdPartyGoods.getSource())) {
            //所属平台
            wrapper.like(EsThirdPartyProduct::getSource, thirdPartyGoods.getSource());
        }
        //分页查询
        EsPageInfo<EsThirdPartyProduct> pageInfo =
                esThirdPartyMapper.pageQuery(wrapper, (int) page.getCurrent(), (int) page.getSize());
        IPage<EsThirdPartyProduct> thirdPartyGoodsIPage = new Page<>();
        //组装返回Ipage
        thirdPartyGoodsIPage.setCurrent(pageInfo.getPageNum());
        thirdPartyGoodsIPage.setSize(pageInfo.getSize());
        thirdPartyGoodsIPage.setTotal(pageInfo.getTotal());
        thirdPartyGoodsIPage.setRecords(pageInfo.getList());
        return thirdPartyGoodsIPage;
    }

    @Override
    public SearchProductVo search(SearchParamDTO searchParam) {
        SearchProductVo result = new SearchProductVo();
        // 分类处理
        StandardCategoryDTO categoryDTO = searchParam.getCategoryDTO();
        // 品牌处理
        List<String> brandNames = searchParam.getBrandNames();
        // 分页查询商品数据
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        // 构建bool查询
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 设置查询条件
//        {
//            "query": {
//            "bool": {
//                "must": [
//                {
//                    "multi_match": {
//                    "query": "墨盒",
//                            "fields": [
//                    "wareName^2",
//                            "brandName^1"
//                        ],
//                    "type": "best_fields"
//                }
//                },
//                {
//                    "terms": {
//                    "brandName.keyword": [
//                    "得印","惠普（HP）"
//                        ]
//                }
//                }
//            ]
//            }
//        },
//            "sort": [
//        {
//            "_score": {
//                "order": "desc"
//            }
//        },
//        {
//            "_script": {
//                "type": "number",
//                "script": {
//                    "lang": "painless",
//                    "source": "doc['state'].value == 1 ? 0 : 1"
//                },
//                "order": "asc"
//            }
//        }
//        }
        // 只展示状态是正常
        boolQueryBuilder.must(QueryBuilders.termQuery("state", ProductStateEnum.STATE_NORMAL.getCode()));
        // 是否京东自营
        if (StringUtils.isNotBlank(searchParam.getIsSelf())) {
            if ("1".equals(searchParam.getIsSelf())) { // 京东自营
                boolQueryBuilder.must(QueryBuilders.termQuery("isSelf", "1"));
            } else if ("0".equals(searchParam.getIsSelf())) { // 非京东自营
                boolQueryBuilder.must(QueryBuilders.termQuery("isSelf", "0"));
            }
        }
        // 品类过滤
        if (ObjectUtils.isNotEmpty(categoryDTO) && StringUtils.isNotBlank(categoryDTO.getCatCode())) {
            List<String> thirdPartyCategoryList = remoteProductCategoryMapService.queryThirdPartyCategoryMapping(categoryDTO, SecurityConstants.FROM_IN).getData();
            if (null != thirdPartyCategoryList) {
                boolQueryBuilder.must(QueryBuilders.termsQuery("category.keyword", thirdPartyCategoryList));
            }
        }
        if (!CollectionUtils.isEmpty(brandNames)) {
            // 品牌过滤 构建terms查询
            TermsQueryBuilder termsQueryBuilder2 = QueryBuilders.termsQuery("brandName.keyword", brandNames);
            boolQueryBuilder.must(termsQueryBuilder2);
        }
        if (StringUtils.isNotBlank(searchParam.getKeyword())) {
            // 关键字匹配查询 构建MultiMatchQueryBuilder
            MultiMatchQueryBuilder multiMatchQueryBuilder = QueryBuilders.multiMatchQuery(searchParam.getKeyword(), "brandName", "categoryName", "pName", "paramJson")
                    .field("wareName", 2)
                    .field("wareId", 3)
                    .type(MultiMatchQueryBuilder.Type.BEST_FIELDS);
            boolQueryBuilder.must(multiMatchQueryBuilder);
        }
        searchSourceBuilder.query(boolQueryBuilder);
        // 获取匹配的文档总数
        searchSourceBuilder.trackTotalHits(Boolean.TRUE);
        // 每页大小
        searchSourceBuilder.size(ObjectUtils.isEmpty(searchParam.getPageSize()) ? 20 : searchParam.getPageSize());
        // 设置排序
        searchSourceBuilder.sort("_score", SortOrder.DESC);
        Map<String, Object> params = new HashMap<>();
        Script script = new Script(ScriptType.INLINE, "painless", "doc['state'].value == 1 ? 0 : 1", params);
        ScriptSortBuilder scriptSortBuilder = SortBuilders.scriptSort(script, ScriptSortBuilder.ScriptSortType.NUMBER);
        scriptSortBuilder.order(SortOrder.ASC);
        searchSourceBuilder.sort(scriptSortBuilder);
        searchSourceBuilder.sort("createdTime", SortOrder.ASC);
        searchSourceBuilder.sort("_id", SortOrder.ASC);
        // 设置search after参数
        if (!CollectionUtils.isEmpty(searchParam.getOffset())) {
            searchParam.getOffset().set(2, Long.parseLong((String) searchParam.getOffset().get(2)));
            searchSourceBuilder.searchAfter(searchParam.getOffset().toArray());
        }
        // 执行分页查询
        SearchResponse searchResponse;
        SearchRequest searchRequest = new SearchRequest(EsConstant.INDEX_THIRD_PARTY_PRODUCT);
        try {
            searchRequest.source(searchSourceBuilder);
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            e.printStackTrace();
            throw new ValidateCodeException("因网络问题获取失败，请重试！");
        }
        SearchHits searchHits = searchResponse.getHits();
        result.setTotal(searchHits.getTotalHits().value);
        SearchHit[] hits = searchHits.getHits();
        if (null == hits || hits.length == 0) {
            // 无数据
            result.setProduct(new ArrayList<>());
        } else {
            List<EsThirdPartyProduct> resultProducts = new ArrayList<>();
            for (SearchHit searchHit : searchHits) {
                String sourceAsString = searchHit.getSourceAsString();
                EsThirdPartyProduct esThirdPartyProduct = JSONObject.parseObject(sourceAsString, EsThirdPartyProduct.class);
                esThirdPartyProduct.setId(searchHit.getId());
                esThirdPartyProduct.setSort(Arrays.asList(searchHit.getSortValues()));
//            esThirdPartyProduct.setScore(ObjectUtils.isEmpty(searchHit.getScore()) ? BigDecimal.ZERO : BigDecimal.valueOf(searchHit.getScore()));
                resultProducts.add(esThirdPartyProduct);
            }
            result.setProduct(resultProducts);
        }
        // 处理品牌
        if (CollectionUtils.isEmpty(searchParam.getBrandNames())) {
            List<String> resultBrandNames = new ArrayList<>();
            // 聚合查询所有品牌数据
//                    {
//                            "size": 0,
//                    "query": {
//                "bool": {
//                    "must": [
//                    {
//                        "terms": {
//                        "category.keyword": [
//                        "6196;6198;6212",
//                                "652;829;854",
//                                "670;686;826"
//                        ],
//                        "boost": 1
//                    }
//                    }
//            ],
//                    "adjust_pure_negative": true,
//                            "boost": 1
//                }
//            },
//            "aggregations": {
//                "brand_names": {
//                    "terms": {
//                        "field": "brandName.keyword",
//                                "size": 200,
//                                "min_doc_count": 1,
//                                "shard_min_doc_count": 0,
//                                "show_term_doc_count_error": false,
//                                "order": [
//                        {
//                            "_count": "desc"
//                        },
//                        {
//                            "_key": "asc"
//                        }
//                ]
//                    }
//                }
//            }
//        }
            SearchSourceBuilder brandsSearchSourceBuilder = new SearchSourceBuilder();
            // 构建bool查询
            brandsSearchSourceBuilder.size(0);
            brandsSearchSourceBuilder.query(boolQueryBuilder);

            FilterAggregationBuilder filteredDataAgg = AggregationBuilders.filter("filtered_data", boolQueryBuilder);
            TermsAggregationBuilder termsAggregationBuilder = AggregationBuilders
                    .terms("brand_names")
                    .field("brandName.keyword")
                    .size(200);

            filteredDataAgg.subAggregation(termsAggregationBuilder);
            brandsSearchSourceBuilder.aggregation(filteredDataAgg);
            // 创建SearchRequest并指定要查询的索引
            searchRequest.source(brandsSearchSourceBuilder);
            try {
                searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                e.printStackTrace();
                throw new ValidateCodeException("因网络问题获取失败，请重试！");
            }
            Aggregation filteredData = searchResponse.getAggregations().get("filtered_data");
            Aggregation aggregation = ((ParsedFilter) filteredData).getAggregations().get("brand_names");
            List<? extends Terms.Bucket> buckets = ((ParsedStringTerms) aggregation).getBuckets();
            for (Terms.Bucket bucket : buckets) {
                resultBrandNames.add(bucket.getKey().toString());
            }
            result.setBrandNames(resultBrandNames);
        } else {
            result.setBrandNames(searchParam.getBrandNames());
        }
        // 处理分类，如果存在分类则查询当前分类的下一层级分类列表/不存在则返回顶层分类列表
        List<StandardCategoryDTO> categoryDTOList;
        if (ObjectUtils.isNotEmpty(categoryDTO)) {
            categoryDTOList = remoteCategoryService.queryNextLevelCategory(categoryDTO, SecurityConstants.FROM_IN).getData();
        } else {
            StandardCategoryDTO dto = new StandardCategoryDTO();
            dto.setCatType("mdg");
            categoryDTOList = remoteCategoryService.queryNextLevelCategory(dto, SecurityConstants.FROM_IN).getData();
        }
        // 如果是最下级，则显示所选分类本身
        if (CollectionUtils.isEmpty(categoryDTOList)) {
            categoryDTOList.add(categoryDTO);
        }
        result.setCategoryNames(categoryDTOList);
        return result;
    }

    @Override
    public List<String> searchSuggestion(String keyword) {
//        {
//            "suggest": {
//                "suggestWords": {
//                    "text": "绘威",
//                    "completion": {
//                        "field": "productNameSuggest",
//                        "size": 2,
//                        "skip_duplicates": true
//                    }
//                }
//            }
//        }
        List<String> result = new ArrayList<>();
        SearchRequest request = new SearchRequest(EsConstant.INDEX_THIRD_PARTY_PRODUCT);
        //构造联想查询的条件
        request.source().suggest(new SuggestBuilder()
                .addSuggestion("suggestWords",
                        SuggestBuilders
                                .completionSuggestion("productNameSuggest")
                                .skipDuplicates(true)
                                .size(10)
                                .prefix(keyword)));

        //开始查询
        SearchResponse response;
        try {
            response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            e.printStackTrace();
            // 失败不需要报错，返回空即可。
            return result;
        }
        //解析结果
        CompletionSuggestion suggestWords = response.getSuggest().getSuggestion("suggestWords");
        List<CompletionSuggestion.Entry.Option> options = suggestWords.getOptions();
        if (options != null && options.size() > 0) {
            for (CompletionSuggestion.Entry.Option option : options) {
                String string = option.getText().string();
                result.add(string);
            }
        }
        return result;
    }

    @Override
    public EsThirdPartyProduct getById(String id) {
        return esThirdPartyProductMapper.selectById(id);
    }

    @Override
    public List<EsThirdPartyProduct> similarProductSearch(String wareName, String excludedWareId) {
//        GET /third_party_product_pool/_search
//        {
//            "query": {
//            "bool": {
//                "must": [
//                {
//                    "match": {
//                    "wareName": "丰稚 铝扁条 6061合金铝排"
//                }
//                }
//            ],
//                "must_not": [
//                {
//                    "terms": {
//                    "wareId": [
//                    "100041791242"
//                        ]
//                }
//                }
//            ]
//            }
//        }
//        }
        List<EsThirdPartyProduct> result = new ArrayList<>(3);
        // 构建布尔查询
        BoolQueryBuilder boolQuery = new BoolQueryBuilder();
        // 添加 must 子句：根据商品名称搜索
        boolQuery.must(new MatchQueryBuilder("wareName", wareName));
        // 添加 must_not 子句：排除指定 sku
        boolQuery.mustNot(new TermsQueryBuilder("wareId", excludedWareId));
        // 构建搜索源
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQuery);
        // 设置返回结果的数量
        searchSourceBuilder.size(3);
        // 构建搜索请求
        SearchRequest searchRequest = new SearchRequest(EsConstant.INDEX_THIRD_PARTY_PRODUCT);
        searchRequest.source(searchSourceBuilder);
        // 执行搜索请求
        SearchResponse response;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            e.printStackTrace();
            // 失败不需要报错，返回空即可。
            return result;
        }
        SearchHits searchHits = response.getHits();
        SearchHit[] hits = searchHits.getHits();
        if (null != hits) {
            for (SearchHit hit : searchHits) {
                // 获取每个文档的源数据
                String sourceAsString = hit.getSourceAsString();
                EsThirdPartyProduct esThirdPartyProduct = JSONObject.parseObject(sourceAsString, EsThirdPartyProduct.class);
                esThirdPartyProduct.setId(hit.getId());
                result.add(esThirdPartyProduct);
            }
        }
        return result;
    }
}
