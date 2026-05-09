package com.cnpc.shop.thirdparty.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 *
 *
 * @author zhangchenb
 * @date 2024-12-05
 */
@Data
@Accessors(chain = true)
public class ProductVo{

    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private String id;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @ApiModelProperty(value="delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @ApiModelProperty(value="部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @ApiModelProperty(value="租户id",hidden=true)
    private Integer tenantId;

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
     * 数据来源
     */
    @ApiModelProperty(value="数据来源")
    private String source;

    /**
     * 商品状态：0:可提报,1:已入库,2.已拒绝, 3.商品失效(下架),4.正在审批，5.待发布
     */
    @ApiModelProperty(value="商品状态：0:可提报,1:已入库,2.已拒绝, 3.商品失效(下架),4.正在审批，5.待发布")
    private String state;
}
