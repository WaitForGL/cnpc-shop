package com.cnpc.shop.mdgcode.dto.importparam;

import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  mdg编码分类导入
 * @date Created in 2024/11/18 15:25
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class CategoryImport {

    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 标包code
     */
    @Excel(name = "标包")
    private String standardPackage;

    /**
     * 物资分类
     */
    @Excel(name = "物资分类")
    private String materialClassification;

    /**
     * 物资分类编码
     */
    @Excel(name = "物资分类编码")
    private String materialClassificationCode;

    /**
     * 大类
     */
    @Excel(name="大类")
    private String topCatCode;

    /**
     * 大类名称
     */
    @Excel(name="大类名称")
    private String topCatName;

    /**
     * 中类
     */
    @Excel(name="中类")
    private String middleCatCode;

    /**
     * 中类名称
     */
    @Excel(name="中类名称")
    private String middleCatName;

    /**
     * 小类
     */
    @Excel(name="小类")
    private String subclassCatCode;

    /**
     * 小类名称
     */
    @Excel(name="小类名称")
    private String subclassCatName;

    /**
     * 品类编码
     */
    @Excel(name="品类编码")
    private String catCode;

    /**
     * 品类名称
     */
    @Excel(name="品类名称")
    private String catName;

    /**
     * 基本计量单位代码
     */
    @Excel(name="基本计量单位代码")
    private String unitCode;

    /**
     * 基本计量单位描述
     */
    @Excel(name="基本计量单位描述")
    private String unit;

    /**
     * 物料拼接规则
     */
    @Excel(name="物料拼接规则")
    private String categoryAttributeRules;

    /**
     * 特性1编码
     */
    @Excel(name="特性1编码")
    private String attrCode1;

    /**
     * 特性1名称
     */
    @Excel(name="特性1名称")
    private String attrName1;

    /**
     * 特性2编码
     */
    @Excel(name="特性2编码")
    private String attrCode2;

    /**
     * 特性2名称
     */
    @Excel(name="特性2名称")
    private String attrName2;

    /**
     * 特性3编码
     */
    @Excel(name="特性3编码")
    private String attrCode3;

    /**
     * 特性3名称
     */
    @Excel(name="特性3名称")
    private String attrName3;

    /**
     * 特性4编码
     */
    @Excel(name="特性4编码")
    private String attrCode4;

    /**
     * 特性4名称
     */
    @Excel(name="特性4名称")
    private String attrName4;

    /**
     * 特性5编码
     */
    @Excel(name="特性5编码")
    private String attrCode5;

    /**
     * 特性5名称
     */
    @Excel(name="特性5名称")
    private String attrName5;

    /**
     * 特性6编码
     */
    @Excel(name="特性6编码")
    private String attrCode6;

    /**
     * 特性6名称
     */
    @Excel(name="特性6名称")
    private String attrName6;

    /**
     * 特性7编码
     */
    @Excel(name="特性7编码")
    private String attrCode7;

    /**
     * 特性7名称
     */
    @Excel(name="特性7名称")
    private String attrName7;

    /**
     * 特性8编码
     */
    @Excel(name="特性8编码")
    private String attrCode8;

    /**
     * 特性8名称
     */
    @Excel(name="特性8名称")
    private String attrName8;

    /**
     * 特性9编码
     */
    @Excel(name="特性9编码")
    private String attrCode9;

    /**
     * 特性9名称
     */
    @Excel(name="特性9名称")
    private String attrName9;

    /**
     * 特性10编码
     */
    @Excel(name="特性10编码")
    private String attrCode10;

    /**
     * 特性10名称
     */
    @Excel(name="特性10名称")
    private String attrName10;

    /**
     * 特性11编码
     */
    @Excel(name="特性11编码")
    private String attrCode11;

    /**
     * 特性11名称
     */
    @Excel(name="特性11名称")
    private String attrName11;

    /**
     * 特性12编码
     */
    @Excel(name="特性12编码")
    private String attrCode12;

    /**
     * 特性12名称
     */
    @Excel(name="特性12名称")
    private String attrName12;

    /**
     * 特性13编码
     */
    @Excel(name="特性13编码")
    private String attrCode13;

    /**
     * 特性13名称
     */
    @Excel(name="特性13名称")
    private String attrName13;

    /**
     * 特性14编码
     */
    @Excel(name="特性14编码")
    private String attrCode14;

    /**
     * 特性14名称
     */
    @Excel(name="特性14名称")
    private String attrName14;

    /**
     * 特性15编码
     */
    @Excel(name="特性15编码")
    private String attrCode15;

    /**
     * 特性15名称
     */
    @Excel(name="特性15名称")
    private String attrName15;

    /**
     * 特性16编码
     */
    @Excel(name="特性16编码")
    private String attrCode16;

    /**
     * 特性16名称
     */
    @Excel(name="特性16名称")
    private String attrName16;

    /**
     * 特性17编码
     */
    @Excel(name="特性17编码")
    private String attrCode17;

    /**
     * 特性17名称
     */
    @Excel(name="特性17名称")
    private String attrName17;

    /**
     * 特性18编码
     */
    @Excel(name="特性18编码")
    private String attrCode18;

    /**
     * 特性18名称
     */
    @Excel(name="特性18名称")
    private String attrName18;

    /**
     * 特性19编码
     */
    @Excel(name="特性19编码")
    private String attrCode19;

    /**
     * 特性19名称
     */
    @Excel(name="特性19名称")
    private String attrName19;

    /**
     * 特性20编码
     */
    @Excel(name="特性20编码")
    private String attrCode20;

    /**
     * 特性20名称
     */
    @Excel(name="特性20名称")
    private String attrName20;
}
