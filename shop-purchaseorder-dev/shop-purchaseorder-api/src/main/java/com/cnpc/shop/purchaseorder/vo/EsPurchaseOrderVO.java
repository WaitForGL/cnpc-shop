package com.cnpc.shop.purchaseorder.vo;


import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.rely.FieldType;

@Data
public class EsPurchaseOrderVO {

    @ExcelProperty(value = "序号")
    private Integer sort;

    @ExcelProperty(value = "采购订单编号")
    private String purchaseOrderNo;

    @ExcelProperty(value = "采购订单状态")
    private String purchaseOrderStatus;

    @ExcelProperty(value = "供应商编码")
    private String supplierCode;

    @ExcelProperty(value = "第三方采购订单编号")
    private String orderNo;

    @ExcelProperty(value = "第三方采购订单状态")
    private String orderStatus;


}
