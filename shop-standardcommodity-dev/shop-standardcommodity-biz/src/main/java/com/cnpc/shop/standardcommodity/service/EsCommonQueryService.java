package com.cnpc.shop.standardcommodity.service;

import com.cnpc.shop.standardcommodity.dto.EsCombinationField;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.IOException;
import java.util.List;

/**
 * es通用查询
 */
public interface EsCommonQueryService {
    /**
     * 查询es存在的多字段组合
     *
     * @param esIndex    es索引
     * @param fieldsList 字段List
     * @return 存在的字段List
     */
    List<List<EsCombinationField>> queryMultiFieldCombinationExists(String esIndex, List<List<EsCombinationField>> fieldsList);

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
    List<SearchHit> scrollQuery(String esIndex, SearchSourceBuilder searchSourceBuilder, int minute, int size) throws IOException;
}
