package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.standardcommodity.entity.es.CnpcMdmProduct;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 商品导入发布批次商品关系
 *
 * @author yangmingquan
 * @date 2025-09-10 14:20:48
 */
@Data
@TableName("tb_product_import_publish_batch_map")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商品导入发布批次商品关系")
public class ProductImportPublishBatchMap extends Model<ProductImportPublishBatchMap> {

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
     * 导入发布批次号
     */
    @ApiModelProperty(value="导入发布批次号")
    private String importPublishBatchCode;

    /**
     * 导入发布批次名称
     */
    @ApiModelProperty(value="导入发布批次名称")
    private String importPublishBatchName;

    /**
     * es标准库id
     */
    @ApiModelProperty(value="es标准库id")
    private String mdmEsId;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * es标准库商品信息
     */
    @ApiModelProperty(value="es标准库商品信息")
    @TableField(exist = false)
    private CnpcMdmProduct mdmProduct;
}
