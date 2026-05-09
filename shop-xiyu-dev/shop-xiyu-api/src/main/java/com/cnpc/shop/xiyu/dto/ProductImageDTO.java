package com.cnpc.shop.xiyu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.rely.FieldType;

/**
 * 商品图片
 *
 * @author zjw
 * @date 2024-11-05 08:35:38
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductImageDTO {
    /**
     * sku编号
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String sku;
    /**
     * 图片路径 如3.3商品详情页面返回的图片地址一致。
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String path;

    /**
     * 是否主图 1：是 0：否
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String isPrimary;
}
