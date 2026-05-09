package com.cnpc.shop.mdgcode.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnpc.shop.common.data.datascope.ShopBaseMapper;
import com.cnpc.shop.mdgcode.entity.AlphaCodeLibrary;
import com.cnpc.shop.mdgcode.query.alphacode.AlphaCodeLibraryQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * A码库
 *
 * @author yangmingquan
 * @date 2025-06-23 11:17:15
 */
@Mapper
public interface AlphaCodeLibraryMapper extends ShopBaseMapper<AlphaCodeLibrary> {

    Page<AlphaCodeLibrary> getAlphaCodePage(Page<AlphaCodeLibrary> page, @Param("query") AlphaCodeLibraryQuery query);
}
