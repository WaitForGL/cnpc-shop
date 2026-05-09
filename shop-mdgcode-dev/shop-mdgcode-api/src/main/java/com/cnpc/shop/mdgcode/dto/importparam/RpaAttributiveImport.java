package com.cnpc.shop.mdgcode.dto.importparam;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  rpa-mdg属性特征信息导入
 * @date Created in 2025/04/22 15:25
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class RpaAttributiveImport {

    @ExcelProperty(value = "分类编号")
    private String catCode;

    @ExcelProperty(value = "特征名称")
    private String attrCode;

    @ExcelProperty(value = "特性描述")
    private String attrName;

    /**
     * 属性值
     */
    @ExcelProperty(value="特征值")
    private String attrValue;

    /**
     * 属性值描述zh
     */
    @ExcelProperty(value="特性值文本")
    private String attrValueDescriptionZh;

    /**
     * 停用标识 0停用 1启用  excel中带X是停用，不在文件中也是停用
     */
    @ExcelProperty(value="停用标识")
    private String enable;

    /**
     * 属性值说明
     */
    @ExcelProperty(value="属性阈值说明")
    private String attrValueExplain;
}
