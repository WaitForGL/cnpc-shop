package com.cnpc.shop.admin.api.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * <p>
 * 部门管理
 * </p>
 *
 * @author shop
 * @since 2018-01-22
 */
@Data
@ApiModel(value = "部门")
@EqualsAndHashCode(callSuper = true)
public class SysDept extends Model<SysDept> {

	private static final long serialVersionUID = 1L;

	@TableId(value = "dept_id", type = IdType.AUTO)
	@ApiModelProperty(value = "部门id")
	private Integer deptId;

	/**
	 * 部门名称
	 */
	@NotBlank(message = "部门名称不能为空")
	@ApiModelProperty(value = "部门名称")
	private String name;

	/**
	 * 地区公司简称
	 */
	@ApiModelProperty(value = "地区公司简称")
	private String deptAbbreviationName;

    /**
     * 所属板块
     */
    @ApiModelProperty(value = "所属板块")
    private String platName;

	/**
	 * 排序
	 */
	@NotNull(message = "排序值不能为空")
	@ApiModelProperty(value = "排序值")
	private Integer sort;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;

	/**
	 * 修改时间
	 */
	@ApiModelProperty(value = "修改时间")
	private LocalDateTime updateTime;

	/**
	 * 父级部门id
	 */
	@ApiModelProperty(value = "父级部门id")
	private Integer parentId;

	/**
	 * 是否删除 1：已删除 0：正常
	 */
	@TableLogic
	@ApiModelProperty(value = "删除标记,1:已删除,0:正常")
	private String delFlag;

	/**
	 * 类型：1、总部；2、总部机关；3、机构分类；4、二级单位；5、地区公司；6、机关处室；7、部门小组
	 */
	@ApiModelProperty(value = "类型：1、总部；2、总部机关；3、机构分类；4、二级单位；5、地区公司；6、机关处室；7、部门小组")
	private String deptType;

	/**
	 * 租户id
	 */
	@ApiModelProperty(value = "租户id")
	private Integer tenantId;

	/**
	 * createBy
	 */
	@ApiModelProperty(value="createBy")
	@TableField(fill = FieldFill.INSERT)
	private String createdBy;

	/**
	 * 部门分类1:管理部门 2:业务部门3:所属单位
	 */
	@ApiModelProperty(value="部门分类1:管理部门 2:业务部门3:所属单位")
	private String deptSort;

}
