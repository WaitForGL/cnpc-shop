package com.cnpc.shop.xiyu.entity;

import com.cnpc.shop.xiyu.constant.EsConstant;
import com.cnpc.shop.xiyu.dto.ProductImageDTO;
import lombok.*;
import lombok.experimental.Accessors;
import org.dromara.easyes.annotation.*;
import org.dromara.easyes.annotation.rely.Analyzer;
import org.dromara.easyes.annotation.rely.FieldType;
import org.dromara.easyes.annotation.rely.IdType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 西域商品库 注意，需要使用语句手动创建索引：
 * PUT /xy_product_pool
 * {
 *   "settings": {
 *     "index": {
 *       "max_result_window": "10000",
 *       "number_of_shards": "6",
 *       "number_of_replicas": "1"
 *     }
 *   },
 *   "mappings": {
 *     "properties": {
 *       "isReturn": { "type": "keyword" },
 *       "imagePath": { "type": "keyword", "index": false, "doc_values": false },
 *       "wareNum": { "type": "keyword" },
 *       "source": { "type": "keyword" },
 *       "wareName": {
 *         "analyzer": "ik_max_word",
 *         "type": "text",
 *         "fields": {
 *           "keyword": {
 *             "ignore_above": 256,
 *             "type": "keyword"
 *           }
 *         }
 *       },
 *       "categoryName": {
 *         "analyzer": "ik_max_word",
 *         "type": "text",
 *         "fields": {
 *           "keyword": {
 *             "ignore_above": 256,
 *             "type": "keyword"
 *           }
 *         }
 *       },
 *       "saleUnit": {
 *         "analyzer": "ik_max_word",
 *         "type": "text",
 *         "fields": {
 *           "keyword": {
 *             "ignore_above": 256,
 *             "type": "keyword"
 *           }
 *         }
 *       },
 *       "moq": { "type": "keyword" },
 *       "mop": { "type": "keyword" },
 *       "productNameSuggest": { "type": "completion" },
 *       "productArea": {
 *         "analyzer": "ik_max_word",
 *         "type": "text",
 *         "fields": {
 *           "keyword": {
 *             "ignore_above": 256,
 *             "type": "keyword"
 *           }
 *         }
 *       },
 *       "price": {
 *         "scaling_factor": 100.0,
 *         "type": "scaled_float"
 *       },
 *       "createdTime": {
 *         "format": "yyyy-MM-dd HH:mm:ss",
 *         "type": "date"
 *       },
 *       "state": { "type": "keyword" },
 *       "seoModel": {
 *         "analyzer": "ik_max_word",
 *         "type": "text",
 *         "fields": {
 *           "keyword": {
 *             "ignore_above": 256,
 *             "type": "keyword"
 *           }
 *         }
 *       },
 *       "introduction": { "type": "text", "index": false, "doc_values": false },
 *       "updatedTime": {
 *         "format": "yyyy-MM-dd HH:mm:ss",
 *         "type": "date"
 *       },
 *       "brandName": {
 *         "analyzer": "ik_max_word",
 *         "type": "text",
 *         "fields": {
 *           "keyword": {
 *             "ignore_above": 256,
 *             "type": "keyword"
 *           }
 *         }
 *       },
 *       "wareId": { "type": "keyword" },
 *       "paramJson": {
 *         "analyzer": "ik_max_word",
 *         "type": "text",
 *         "fields": {
 *           "keyword": {
 *             "ignore_above": 256,
 *             "type": "keyword"
 *           }
 *         }
 *       },
 *       "showImages": {
 *         "type": "nested",
 *         "properties": {
 *           "path": { "type": "keyword", "index": false, "doc_values": false },
 *           "isPrimary": { "type": "keyword" },
 *           "sku": { "type": "keyword" }
 *         }
 *       },
 *       "weight": { "type": "keyword" },
 *       "ecPrice": {
 *         "scaling_factor": 100.0,
 *         "type": "scaled_float"
 *       },
 *       "tax": { "type": "integer" },
 *       "wareQd": { "type": "text", "index": false, "doc_values": false },
 *       "taxCode": { "type": "keyword" },
 *       "untaxedPrice": {
 *         "scaling_factor": 100.0,
 *         "type": "scaled_float"
 *       },
 *       "brandId": { "type": "keyword" },
 *       "spuId": { "type": "keyword" },
 *       "category": { "type": "keyword" },
 *       "brandPic": { "type": "keyword", "index": false, "doc_values": false },
 *       "wareType": { "type": "keyword" }
 *     }
 *   },
 *   "aliases": {
 *     "ee_default_alias": {
 *       "is_write_index": null
 *     }
 *   }
 * }
 *
 * @author zjw
 * @date 2026-03-26 13:45:47
 */
@Data
@RequiredArgsConstructor
@EqualsAndHashCode
@Accessors(chain = true)
@IndexName(value = EsConstant.INDEX_XY_PARTY_PRODUCT)
@Settings(shardsNum = 6, replicasNum = 1)
public class EsXyProduct {

    /**
     * id
     */
    @IndexId(type = IdType.NONE)
    private String id;

    /**
     * 创建时间
     */
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedTime;

    /**
     * 商品id(sku)
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String wareId;

    /**
     * 商品名称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD)
    private String wareName;

    /**
     * spuId(spu)
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String spuId;

//    /**
//     * 规格型号
//     */
//    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD)
//    private String param;

    /**
     * 规格型号json
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD)
    private String paramJson;

    /**
     * 商品分类编码(652;829;854)
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String category;

    /**
     * 商品分类名称(计算机及电子信息产品;计算机附属设备;输入设备;卡片阅读机)
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD)
    private String categoryName;

    /**
     * 商品主图
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String imagePath;

    /**
     * 品牌id
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String brandId;

    /**
     * 品牌名称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD)
    private String brandName;

    /**
     * 品牌图片路径
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String brandPic;

    /**
     * 销售单位
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD)
    private String saleUnit;

    /**
     * 包装清单
     */
    @IndexField(fieldType = FieldType.TEXT)
    private String wareQd;

    /**
     * 价格
     */
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal price;

    /**
     * 西域含税价格
     */
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal ecPrice;

    /**
     * 协议未税价格
     */
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal untaxedPrice;

    /**
     * 税率（百分制）
     */
    @IndexField(fieldType = FieldType.INTEGER)
    private Integer tax;

    /**
     * 数据来源
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String source;

    /**
     * 是否允许退换货 0为可退换货1：不允许退换货
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String isReturn;

    /**
     * 销售单位和使用单位的数量关系 例：1个1只
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String wareNum;

    /**
     * 最小起订量
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String moq;

    /**
     * 最小追加量
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String mop;

    /**
     * 商品类型 (1:普通商品 2:成品油 3:危化品)
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String wareType;

    /**
     * 商品状态：-1.已删除, 0.商品不可用(已失效),1:正常 todo 将上下架状态加进来
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String state;

    /**
     * 重量
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String weight;

    /**
     * 产地
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD)
    private String productArea;

    /**
     * 商品详情页大字段
     */
    @IndexField(fieldType = FieldType.TEXT)
    private String introduction;

    /**
     * 税收编码
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String taxCode;

    /**
     * 规格型号/mfgSku制造商型号
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD)
    private String seoModel;

    /**
     * 商品展示图
     */
    @IndexField(fieldType = FieldType.NESTED, nestedClass = ProductImageDTO.class)
    private List<ProductImageDTO> showImages;

    /**
     * 排序
     */
    @IndexField(exist = false)
    private List<Object> sort;

    /**
     * 得分
     */
    @Score
    private Float score;

    /**
     * 商品名称联想词，请使用语句手动创建索引，注解中分词器不生效
     */
    @IndexField(fieldType = FieldType.COMPLETION, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD)
    private String productNameSuggest;

    public void setWareName(String wareName) {
        this.productNameSuggest = wareName;
        this.wareName = wareName;
    }

    public void setState(String state) {
        this.state = state;
        if (!"1".equals(state)) {
            this.productNameSuggest = "";
        }
    }
}