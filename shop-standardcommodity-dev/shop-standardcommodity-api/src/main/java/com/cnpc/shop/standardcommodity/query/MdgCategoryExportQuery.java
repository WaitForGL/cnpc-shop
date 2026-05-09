package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author gongzhenhuan
 * @date 2025-2-22
 */
@Getter
@Setter
@ToString
public class MdgCategoryExportQuery {
    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value="mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * 导出数据id集合
     */
    @ApiModelProperty(value = "导出数据id集合")
    private List<Long> requestIds;
}
