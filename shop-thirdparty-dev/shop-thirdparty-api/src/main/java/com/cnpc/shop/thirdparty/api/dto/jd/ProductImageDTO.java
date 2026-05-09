package com.cnpc.shop.thirdparty.api.dto.jd;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.rely.Analyzer;
import org.dromara.easyes.annotation.rely.FieldType;

import java.time.LocalDateTime;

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
    private String skuId;
    /**
     * 图片路径 如3.3商品详情页面返回的图片地址一致。
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String path;
    /**
     * 创建日期
     */
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime created;
    /**
     * 更新时间
     */
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime modified;
    /**
     * 0:不可用;1:可用
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String yn;
    /**
     * 是否主图 1：是 0：否
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String isPrimary;
    /**
     * 排序
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String orderSort;
    /**
     * 位置
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String position;
    /**
     * 类型（0方图  1长图【服装】）
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String type;
    /**
     * 特征
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String features;
}
