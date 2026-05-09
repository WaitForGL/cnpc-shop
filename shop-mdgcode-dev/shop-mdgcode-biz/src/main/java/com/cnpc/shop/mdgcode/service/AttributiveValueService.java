package com.cnpc.shop.mdgcode.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.mdgcode.dto.AttributiveValueDTO;
import com.cnpc.shop.mdgcode.dto.importparam.AttributiveValueImport;
import com.cnpc.shop.mdgcode.entity.AttributiveValue;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * 属性特征
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
public interface AttributiveValueService extends IService<AttributiveValue> {

    /**
     * 特征值导入
     * @param inputStream 导入文件流
     */
    void importAttributiveValue(InputStream inputStream);

    /**
     * 保存特征值数据
     * @param importList excel列表
     */
    void saveImportData(List<AttributiveValueImport> importList);

    /**
     * 获取特性值分组map
     * @param attrCodes 特征编码
     * @return map
     */
    Map<String,List<AttributiveValue>> getAttrValueMap(List<String> attrCodes);

    Page<AttributiveValue> getPage(Page<AttributiveValue> page, AttributiveValueDTO dto);
}
