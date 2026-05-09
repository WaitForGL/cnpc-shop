package com.cnpc.shop.mdgcode.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author gongzhenhuan
 * @date 2025-1-7 9:45
 */
@Setter
@Getter
@ToString
public class StandardBrandExportVO {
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
