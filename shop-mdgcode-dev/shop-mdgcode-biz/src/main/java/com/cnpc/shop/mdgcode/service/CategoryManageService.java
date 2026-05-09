package com.cnpc.shop.mdgcode.service;

import com.cnpc.shop.mdgcode.dto.importparam.AttributiveValueImport;
import com.cnpc.shop.mdgcode.dto.importparam.CategoryEcSignExportVO;
import com.cnpc.shop.mdgcode.query.CategoryExportQuery;

import java.io.InputStream;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/6/24 14:20
 * @description: 品类扩展业务
 */
public interface CategoryManageService {

    /**
     * 品类导出列表
     * @param query  查询条件
     * @return 品类列表
     */
    List<CategoryEcSignExportVO> exportExcelList(CategoryExportQuery query);

    /**
     * 维护非生产性物资标识
     * @param inputStream 流
     */
    Boolean editNonProductiveCategory(InputStream inputStream);

    /**
     * 维护非生产性物资标识列表
     * @param list 列表
     * @return boolean
     */
    Boolean editNonProductiveList(List<CategoryEcSignExportVO> list);

    /**
     * 获取特性值列表
     * @param catCode 品类编码
     * @return list
     */
    List<AttributiveValueImport> getValueExcelList(String catCode);
}
