package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 第三方商品关联信息
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Data
@TableName("tb_needs_request_third_product")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "第三方商品关联信息")
public class NeedsRequestThirdProduct extends Model<NeedsRequestThirdProduct> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value = "delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "租户id", hidden = true)
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @ApiModelProperty(value = "乐观锁")
    @Version
    private Integer revision;


    /**
     * 需求申请表id
     */
    @ApiModelProperty(value="需求申请表id")
    private Long needsRequestId;

    /**
     * 第三方商品主表id
     */
    @ApiModelProperty(value="第三方商品主表id")
    private String thirdPartyProductId;

    /**
     * 商品id
     */
    @ApiModelProperty(value="商品id")
    private String wareId;

    /**
     * 商品名称
     */
    @ApiModelProperty(value="商品名称")
    private String wareName;

    /**
     * 规格型号
     */
    @ApiModelProperty(value="规格型号")
    private String param;

    /**
     * 规格型号json
     */
    @ApiModelProperty(value="规格型号json")
    private String paramJson;

    /**
     * 商品分类编码(652;829;854)
     */
    @ApiModelProperty(value="商品分类编码(652;829;854)")
    private String category;

    /**
     * 商品分类名称(计算机及电子信息产品;计算机附属设备;输入设备;卡片阅读机)
     */
    @ApiModelProperty(value="商品分类名称(计算机及电子信息产品;计算机附属设备;输入设备;卡片阅读机)")
    private String categoryName;

    /**
     * 商品主图
     */
    @ApiModelProperty(value="商品主图")
    private String imagePath;

    /**
     * 品牌名称
     */
    @ApiModelProperty(value="品牌名称")
    private String brandName;

    /**
     * 计量单位
     */
    @ApiModelProperty(value="计量单位")
    private String saleUnit;

    /**
     * 包装清单
     */
    @ApiModelProperty(value="包装清单")
    private String wareQd;

    /**
     * 是否上架:1.上架 0.下架
     */
    @ApiModelProperty(value="是否上架:1.上架 0.下架")
    private String whetherShelf;

    /**
     * 价格
     */
    @ApiModelProperty(value="价格")
    private BigDecimal price;

    /**
     * 数据来源
     */
    @ApiModelProperty(value="数据来源")
    private String source;

    /**
     * 商品状态：0.商品不可用(已失效),1:正常
     */
    @ApiModelProperty(value="商品状态：0.商品不可用(已失效),1:正常")
    private String state;

    /**
     * 重量
     */
    @ApiModelProperty(value="重量")
    private String weight;

    /**
     * 产地
     */
    @ApiModelProperty(value="产地")
    private String productArea;

    /**
     * 商品详情页大字段
     */
    @ApiModelProperty(value="商品详情页大字段")
    private String introduction;

    /**
     * 移动端商品详情大字段
     */
    @ApiModelProperty(value="移动端商品详情大字段")
    private String nappintroduction;

    /**
     * pc端商品详情大字段
     */
    @ApiModelProperty(value="pc端商品详情大字段")
    private String nintroduction;

    /**
     * 微信小程序商品详情大字段，仅提供图片地址，需要客户添加显示逻辑
     */
    @ApiModelProperty(value="微信小程序商品详情大字段，仅提供图片地址，需要客户添加显示逻辑")
    private String wxintroduction;

    /**
     * 获取客户侧分类编号，需要京东运营维护京东sku与客户分类编号的映射
     */
    @ApiModelProperty(value="获取客户侧分类编号，需要京东运营维护京东sku与客户分类编号的映射")
    private String contractSkuExt;

    /**
     * 是否厂直商品
     */
    @ApiModelProperty(value="是否厂直商品")
    private String isFactoryShip;

    /**
     * 是否节能环保商品
     */
    @ApiModelProperty(value="是否节能环保商品")
    private String isEnergySaving;

    /**
     * 京东侧税收分类编码
     */
    @ApiModelProperty(value="京东侧税收分类编码")
    private String taxCode;

    /**
     * 商品最低起购量
     */
    @ApiModelProperty(value="商品最低起购量")
    private String lowestBuy;

    /**
     * 容量单位转换（例如：油品单位桶转升）
     */
    @ApiModelProperty(value="容量单位转换（例如：油品单位桶转升）")
    private String capacity;

    /**
     * 京东侧模拟spu号
     */
    @ApiModelProperty(value="京东侧模拟spu号")
    private String spuId;

    /**
     * spu名称
     */
    @ApiModelProperty(value="spu名称")
    private String pName;

    /**
     * 是否京东配送
     */
    @ApiModelProperty(value="是否京东配送")
    private String isJDLogistics;

    /**
     * 商品税率
     */
    @ApiModelProperty(value="商品税率")
    private String taxInfo;

    /**
     * 商品池扩展字段
     */
    @ApiModelProperty(value="商品池扩展字段")
    private String contractSkuPoolExt;

    /**
     * 规格型号
     */
    @ApiModelProperty(value="规格型号")
    private String seoModel;

    /**
     * 获取结构化商品属性数据(同京东官网样式)
     */
    @ApiModelProperty(value="获取结构化商品属性数据(同京东官网样式)")
    private String paramDetailJson;

    /**
     * 质保信息
     */
    @ApiModelProperty(value="质保信息")
    private String wserve;

    /**
     * 是否自营
     */
    @ApiModelProperty(value="是否自营")
    private String isSelf;

    /**
     * 商品介绍
     */
    @ApiModelProperty(value="商品介绍")
    private String categoryAttrs;

    /**
     * 颜色
     */
    @ApiModelProperty(value="颜色")
    private String color;

    /**
     * 尺码
     */
    @ApiModelProperty(value="尺码")
    private String size;

    /**
     * 尺寸描述：长
     */
    @ApiModelProperty(value="尺寸描述：长")
    private String length;

    /**
     * 尺寸描述：宽
     */
    @ApiModelProperty(value="尺寸描述：宽")
    private String width;

    /**
     * 尺寸描述：高
     */
    @ApiModelProperty(value="尺寸描述：高")
    private String height;

    /**
     * 商品展示图
     */
    @ApiModelProperty(value="商品展示图")
    private String showImages;

    /**
     * 拒绝原因
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "拒绝原因")
    private String auditRemark;

    /**
     * 提报单号
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "提报单号")
    private String purchaseRecord;

}
