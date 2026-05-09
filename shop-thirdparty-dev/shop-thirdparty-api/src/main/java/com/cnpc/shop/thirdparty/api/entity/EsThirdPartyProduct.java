package com.cnpc.shop.thirdparty.api.entity;

import com.cnpc.shop.thirdparty.api.constant.EsConstant;
import com.cnpc.shop.thirdparty.api.dto.jd.ProductImageDTO;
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
 * 第三方商品库 注意，需要使用语句手动创建索引
 *
 * @author yangmingquan
 * @date 2024-11-14 15:45:47
 */
@Getter
@RequiredArgsConstructor
@ToString
@EqualsAndHashCode
@Accessors(chain = true)
@IndexName(value = EsConstant.INDEX_THIRD_PARTY_PRODUCT)
@Settings(shardsNum = 6, replicasNum = 1)
public class EsThirdPartyProduct {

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
     * 商品id
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String wareId;

    /**
     * 商品名称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String wareName;

    /**
     * 规格型号
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String param;

    /**
     * 规格型号json
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String paramJson;

    /**
     * 商品分类编码(652;829;854)
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String category;

    /**
     * 商品分类名称(计算机及电子信息产品;计算机附属设备;输入设备;卡片阅读机)
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String categoryName;

    /**
     * 商品主图
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String imagePath;

    /**
     * 品牌名称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String brandName;

    /**
     * 计量单位
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String saleUnit;

    /**
     * 包装清单
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String wareQd;

    /**
     * 是否上架:1.上架 0.下架
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String whetherShelf;

    /**
     * 价格
     */
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal price;

    /**
     * 数据来源
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String source;

    /**
     * 商品状态：-1.已删除, 0.商品不可用(已失效),1:正常
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String state;

    /**
     * 重量
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String weight;

    /**
     * 产地
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String productArea;

    /**
     * 商品详情页大字段
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String introduction;

    /**
     * 移动端商品详情大字段
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String nappintroduction;

    /**
     * PC端商品详情大字段
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String nintroduction;

    /**
     * 微信小程序商品详情大字段，仅提供图片地址，需要客户添加显示逻辑
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String wxintroduction;

    /**
     * 获取客户侧分类编号，需要京东运营维护京东SKU与客户分类编号的映射
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String contractSkuExt;

    /**
     * 是否厂直商品
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String isFactoryShip;

    /**
     * 是否节能环保商品
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String isEnergySaving;

    /**
     * 京东侧税收分类编码
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String taxCode;

    /**
     * 商品最低起购量
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String lowestBuy;

    /**
     * 容量单位转换（例如：油品单位桶转升）
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String capacity;

    /**
     * 京东侧模拟SPU号
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String spuId;

    /**
     * SPU名称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String pName;

    /**
     * 是否京东配送
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String isJDLogistics;

    /**
     * 商品税率
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String taxInfo;

    /**
     * 商品池扩展字段
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String contractSkuPoolExt;

    /**
     * 规格型号
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String seoModel;

    /**
     * 获取结构化商品属性数据(同京东官网样式)
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String paramDetailJson;

    /**
     * 质保信息
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String wserve;

    /**
     * 是否自营
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String isSelf;

    /**
     * 商品介绍
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String categoryAttrs;

    /**
     * 颜色
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String color;

    /**
     * 尺码
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String size;

    /**
     * 尺寸描述：长
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String length;

    /**
     * 尺寸描述：宽
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String width;

    /**
     * 尺寸描述：高
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String height;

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

    public void setId(String id) {
        this.id = id;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }

    public void setWareId(String wareId) {
        this.wareId = wareId;
    }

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

    public void setParam(String param) {
        this.param = param;
    }

    public void setParamJson(String paramJson) {
        this.paramJson = paramJson;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public void setSaleUnit(String saleUnit) {
        this.saleUnit = saleUnit;
    }

    public void setWareQd(String wareQd) {
        this.wareQd = wareQd;
    }

    public void setWhetherShelf(String whetherShelf) {
        this.whetherShelf = whetherShelf;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public void setProductArea(String productArea) {
        this.productArea = productArea;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public void setNappintroduction(String nappintroduction) {
        this.nappintroduction = nappintroduction;
    }

    public void setNintroduction(String nintroduction) {
        this.nintroduction = nintroduction;
    }

    public void setWxintroduction(String wxintroduction) {
        this.wxintroduction = wxintroduction;
    }

    public void setContractSkuExt(String contractSkuExt) {
        this.contractSkuExt = contractSkuExt;
    }

    public void setIsFactoryShip(String isFactoryShip) {
        this.isFactoryShip = isFactoryShip;
    }

    public void setIsEnergySaving(String isEnergySaving) {
        this.isEnergySaving = isEnergySaving;
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public void setLowestBuy(String lowestBuy) {
        this.lowestBuy = lowestBuy;
    }

    public void setCapacity(String capacity) {
        this.capacity = capacity;
    }

    public void setSpuId(String spuId) {
        this.spuId = spuId;
    }

    public void setpName(String pName) {
        this.pName = pName;
    }

    public void setIsJDLogistics(String isJDLogistics) {
        this.isJDLogistics = isJDLogistics;
    }

    public void setTaxInfo(String taxInfo) {
        this.taxInfo = taxInfo;
    }

    public void setContractSkuPoolExt(String contractSkuPoolExt) {
        this.contractSkuPoolExt = contractSkuPoolExt;
    }

    public void setSeoModel(String seoModel) {
        this.seoModel = seoModel;
    }

    public void setParamDetailJson(String paramDetailJson) {
        this.paramDetailJson = paramDetailJson;
    }

    public void setWserve(String wserve) {
        this.wserve = wserve;
    }

    public void setIsSelf(String isSelf) {
        this.isSelf = isSelf;
    }

    public void setCategoryAttrs(String categoryAttrs) {
        this.categoryAttrs = categoryAttrs;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public void setLength(String length) {
        this.length = length;
    }

    public void setWidth(String width) {
        this.width = width;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public void setShowImages(List<ProductImageDTO> showImages) {
        this.showImages = showImages;
    }

    public void setSort(List<Object> sort) {
        this.sort = sort;
    }

    public void setScore(Float score) {
        this.score = score;
    }

    public void setProductNameSuggest(String productNameSuggest) {
        this.productNameSuggest = productNameSuggest;
    }
}
