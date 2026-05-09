package com.cnpc.shop.mdgcode.entity.mapping;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 品类与8位码映射
 *
 * @author yangmingquan
 * @date 2024-11-14 09:56:41
 */
@Data
@TableName("tb_mdm_mdg_map")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "品类与8位码映射")
public class MdmMdgMap extends Model<MdmMdgMap> {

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
     * MDM品类编码
     */
    @ApiModelProperty(value="MDM分类编码")
    private String mdmCode;

    /**
     * MDM品类编码名称
     */
    @ApiModelProperty(value="MDM分类编码名称")
    private String mdmName;

    /**
     * MDG分类编码
     */
    @ApiModelProperty(value="MDG分类编码")
    private String mdgCode;

    /**
     * MDG分类编码名称
     */
    @ApiModelProperty(value="MDG分类编码名称")
    private String mdgName;
}
