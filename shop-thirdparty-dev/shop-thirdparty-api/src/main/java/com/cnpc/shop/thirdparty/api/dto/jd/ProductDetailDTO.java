package com.cnpc.shop.thirdparty.api.dto.jd;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 商品详情
 *
 * @author zjw
 * @date 2024-11-05 08:35:38
 */
@Data
@Accessors(chain = true)
public class ProductDetailDTO {
    // 商品基础信息
    /**
     * 商品sku
     */
    private String sku;
    /**
     * 商品名称
     */
    private String name;
    /**
     * 售卖单位
     */
    private String saleUnit;
    /**
     * 重量
     */
    private String weight;
    /**
     * 产地
     */
    private String productArea;
    /**
     * 包装清单
     */
    private String wareQD;
    /**
     * 主图
     */
    private String imagePath;
    /**
     * 规格型号Html
     */
    private String param;
    /**
     * 主站上下架状态 (1上架  0下架)
     */
    private String state;
    /**
     * 品牌名称
     */
    private String brandName;
    /**
     * 分类
     * 示例"670;729;4837"
     */
    private String category;
    /**
     * 商品详情页大字段
     */
    private String introduction;
    // 商品扩展字段
    /**
     * 移动端商品详情大字段
     */
    private String nappintroduction;
    /**
     * PC端商品详情大字段
     */
    private String nintroduction;
    /**
     * 微信小程序商品详情大字段，仅提供图片地址，需要客户添加显示逻辑
     */
    private String wxintroduction;
    /**
     * 获取客户侧分类编号，需要京东运营维护京东SKU与客户分类编号的映射
     */
    private String contractSkuExt;
    /**
     * 是否厂直商品
     */
    private String isFactoryShip;
    /**
     * 是否节能环保商品
     */
    private String isEnergySaving;
    /**
     * 京东侧税收分类编码
     */
    private String taxCode;
    /**
     * 商品最低起购量
     */
    private String LowestBuy;
    /**
     * 容量单位转换（例如：油品单位桶转升）
     */
    private String capacity;
    /**
     * 京东侧模拟SPU号
     */
    private String spuId;
    /**
     * SPU名称
     */
    private String pName;
    /**
     * 是否京东配送
     */
    private String isJDLogistics;
    /**
     * 商品税率
     */
    private String taxInfo;
    /**
     * 商品池扩展字段
     */
    private String contractSkuPoolExt;
    /**
     * 规格型号
     */
    private String seoModel;
    /**
     * 获取结构化商品属性数据(同京东官网样式)
     */
    private String paramDetailJson;
    /**
     * 转商详接口出参param为json格式(只解析原出参param)
     */
    private String paramJson;
    /**
     * 质保信息
     */
    private String wserve;
    /**
     * 是否自营
     */
    private String isSelf;
    /**
     * 商品介绍
     */
    private String categoryAttrs;
    /**
     * 颜色
     */
    private String color;
    /**
     * 尺码
     */
    private String size;
    /**
     * 尺寸描述：长
     */
    private String length;
    /**
     * 尺寸描述：宽
     */
    private String width;
    /**
     * 尺寸描述：高
     */
    private String height;
}
