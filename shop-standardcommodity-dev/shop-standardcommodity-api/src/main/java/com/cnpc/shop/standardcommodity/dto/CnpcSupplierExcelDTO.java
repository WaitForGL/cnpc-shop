package com.cnpc.shop.standardcommodity.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 *
 * @author wq
 * @date 2025-12-23
 */
@Data
public class CnpcSupplierExcelDTO {
    // 映射Excel第一列「CNPC编码」
    @ExcelProperty(value = "CNPC编码", index = 0)
    private String cnpcCode;

    // 映射各供应商列（列名与Excel完全一致）
    @ExcelProperty(value = "欧菲斯集团股份有限公司")
    private String ofsSku;

    @ExcelProperty(value = "得力集团有限公司")
    private String dlSku;

    @ExcelProperty(value = "科力普科技集团股份有限公司")
    private String klpSku;

    @ExcelProperty(value = "史泰博(上海)有限公司")
    private String stbSku;

    @ExcelProperty(value = "深圳齐心集团股份有限公司")
    private String qxSku;

    @ExcelProperty(value = "北京京东世纪信息技术有限公司")
    private String jdSku;

    @ExcelProperty(value = "诚和致远科技集团有限公司")
    private String chzySku;

    @ExcelProperty(value = "华油阳光(北京)商贸有限责任公司")
    private String hyygSku;

    @ExcelProperty(value = "鑫方盛数智科技股份有限公司")
    private String xfsSku;

    @ExcelProperty(value = "中石油昆仑好客有限公司")
    private String klhkSku;

    @ExcelProperty(value = "领先未来科技集团有限公司")
    private String lxwlSku;

    @ExcelProperty(value = "西域智慧供应链(上海)股份公司")
    private String xyzhSku;
}
