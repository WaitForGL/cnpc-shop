package com.cnpc.shop.mdgcode.entity.mapping;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 需求审核员与MDM分类映射管理表
 *
 * @author yangmingquan
 * @date 2024-12-26 15:12:20
 */
@Data
@TableName("tb_user_mdm_map")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "电商运营专员与MDM分类映射管理表")
public class UserMdmMap extends Model<UserMdmMap> {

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
     * 需求审核员主键ID
     */
    @ApiModelProperty(value="电商运营专员主键ID")
    private Integer userId;

    /**
     * MDM品类编码
     */
    @ApiModelProperty(value="MDM品类编码")
    private String mdmCode;

    /**
     * MDM品类名称
     */
    @ApiModelProperty(value="MDM品类名称")
    private String mdmName;

    /**
     * username
     */
    @ApiModelProperty(value="username")
    private String username;

    /**
     * 姓名
     */
    @ApiModelProperty(value="姓名")
    private String fullname;

}
