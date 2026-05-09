package com.cnpc.shop.mdgcode.dto.importparam;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

/**
 * @author gongzhenhuan
 */
@Data
public class MaterialClassificationImport {

    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 品类编码
     */
    @Excel(name="品类编码")
    private String catCode;

    /**
     * 物资分类
     */
    @Excel(name = "物资分类")
    private String materialClassification;
}
