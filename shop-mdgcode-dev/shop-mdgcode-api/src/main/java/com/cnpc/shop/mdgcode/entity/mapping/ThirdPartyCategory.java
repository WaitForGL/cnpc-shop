package com.cnpc.shop.mdgcode.entity.mapping;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 第三方商品分类管理表
 *
 * @author yangmingquan
 * @date 2024-12-24 08:32:23
 */
@Data
@TableName("tb_third_party_category")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "第三方商品分类管理表")
public class ThirdPartyCategory extends Model<ThirdPartyCategory> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 创建人
     */
    @TableField(exist = false)
    @ApiModelProperty(value="创建人姓名")
    private String createdByName;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 更新人
     */
    @TableField(exist = false)
    @ApiModelProperty(value="创建人姓名")
    private String updatedByName;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE, update = "now()")
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value="delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="租户id",hidden=true)
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value="乐观锁")
    private Integer revision;

    /**
     * 父分类编码
     */
    @ApiModelProperty(value="父分类编码")
    private String parentCode;

    /**
     * 第三方分类id(695)
     */
    @ApiModelProperty(value="第三方分类id(695)")
    private String thirdPartyCatId;

    /**
     * 第三方分类名称
     */
    @ApiModelProperty(value="第三方分类名称")
    private String thirdPartyCatName;

    /**
     * 第三方分类(670;686;695)
     */
    @ApiModelProperty(value="第三方分类(670;686;695)")
    private String thirdPartyCategory;

    /**
     * 第三方分类名称
     */
    @ApiModelProperty(value="第三方分类名称")
    private String thirdPartyCategoryName;

    /**
     * 数据来源
     */
    @ApiModelProperty(value="数据来源")
    private String source;

    /**
     * 分类层级数
     */
    @ApiModelProperty(value="分类层级数")
    private Integer catLevel;

    /**
     * 是否是叶子节点(0 不是, 1 是)
     */
    @ApiModelProperty(value="是否是叶子节点(0 不是, 1 是)")
    private String isLeaf;

    /**
     * 状态(1:有效，0:无效)
     */
    @ApiModelProperty(value="状态(1:有效，0:无效)")
    private String state;

}
