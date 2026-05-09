package com.cnpc.shop.mdgcode.dto.importparam;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 商品品牌导入
 * @author gongzhenhuan
 * @date 2024-12-26 15:13:45
 */
@Getter
@Setter
@ToString
public class StandardBrandImport {
    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 品牌编码
     */
    @Excel(name="品牌编码")
    private String brandCode;

    /**
     * 品牌名称
     */
    @Excel(name="品牌名称")
    private String brandName;
}
