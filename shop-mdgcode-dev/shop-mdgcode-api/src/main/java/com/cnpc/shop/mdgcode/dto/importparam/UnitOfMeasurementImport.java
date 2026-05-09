package com.cnpc.shop.mdgcode.dto.importparam;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 计量单位导入
 * @author gongzhenhuan
 * @date 2024-12-26 15:13:45
 */
@Getter
@Setter
@ToString
public class UnitOfMeasurementImport {
    /**
     * 计量单位
     */
    @Excel(name="计量单位")
    private String unitOfMeasurement;

    /**
     * 计量单位描述
     */
    @Excel(name="计量单位概述")
    private String unitOfMeasurementDescription;
}
