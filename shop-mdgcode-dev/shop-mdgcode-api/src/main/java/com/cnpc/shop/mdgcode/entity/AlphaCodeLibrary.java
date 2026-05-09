package com.cnpc.shop.mdgcode.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * A码库
 *
 * @author yangmingquan
 * @date 2025-06-23 11:15:09
 */
@Data
@TableName("tb_alpha_code_library")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "A码库")
public class AlphaCodeLibrary extends Model<AlphaCodeLibrary> {

    private static final long serialVersionUID = 1L;

    /**
     * 删除标识
     */
    @TableLogic
    @ApiModelProperty(value="删除标识")
    private Integer delFlag;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value="乐观锁")
    private Integer revision;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建人")
    private String createdBy;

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
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE, update = "now()")
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * 联系人主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="联系人主键")
    private Long id;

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
     * A码
     */
    @ApiModelProperty(value="A码")
    private String alphaCode;

    /**
     * A码计量单位
     */
    @ApiModelProperty(value="A码计量单位")
    private String alphaUnit;

    /**
     * A码描述
     */
    @ApiModelProperty(value="A码描述")
    private String alphaDescription;

    /**
     * A码物料分类
     */
    @ApiModelProperty(value="A码物料分类")
    private String alphaMaterialType;

    /**
     * A码物料组
     */
    @ApiModelProperty(value="A码物料组")
    private String alphaMaterialGroup;

    /**
     * 跨工厂物料状态
     */
    @ApiModelProperty(value="跨工厂物料状态")
    private String crossFactoryStatus;

    /**
     * 是否冻结
     */
    @ApiModelProperty(value="是否冻结")
    private String whetherFreeze;
}
