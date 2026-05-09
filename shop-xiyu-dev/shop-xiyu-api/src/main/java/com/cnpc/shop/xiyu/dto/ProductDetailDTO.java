package com.cnpc.shop.xiyu.dto;

import lombok.Data;

import java.util.List;

/**
 * 西域-5.2.3 商品详细信息 DTO
 */
@Data
public class ProductDetailDTO {
    // 商品编号
    private String sku;
    // SKU类型 (1:普通商品 2:成品油 3:危化品)
    private String skuType;
    // 重量
    private String weight;
    // 主图地址
    private String imagePath;
    // 品牌id
    private String brandId;
    // 品牌中文名称
    private String brandName;
    // 品牌图片
    private String brandPic;
    // 商品名称
    private String name;
    // 条形码
    private String upc;
    // 销售单位
    private String saleUnit;
    // 类目（一二三四级）
    private List<String> category;
    // 最小起订量
    private String moq;
    // 最小追加量
    private String mop;
    // 制造商型号
    private String mfgSku;
    // 货期（天）
    private Integer deliveryTime;
    // 是否允许退换货 0允许 1不允许
    private String isReturn;
    // 商品描述 HTML
    private String introduction;
    // 包装信息 HTML
    private String wareQD;
    // 规格属性 todo
    private String param;
    // 使用单位
    private String settleUnit;
    // 销售/使用单位关系
    private String wareNum;
    // 税收分类编码
    private String taxCode;
    // 客户物料编码
    private String materialCode;
    // spu
    private String spu;
    // 产地
    private String productArea;
    // -----------------------------  以下均不使用
//    private String state;
//    private String type;
//    private String convParam;
//    private String convUnit;
//    private String stock;
//    private String largePicUrlList;
//    private String mediumPicUrlList;
//    private String smallPicUrlList;
//    private String price;
//    private String ecPrice;
//    private String nakedPrice;
//    private String nakedMarketPrice;
//    private String molecule;
//    private String denominator;
//    private String multipleNum;
//    private String invname;
//    private String group;
//    private String warrantyPeriod;
//    private String shippingType;
}