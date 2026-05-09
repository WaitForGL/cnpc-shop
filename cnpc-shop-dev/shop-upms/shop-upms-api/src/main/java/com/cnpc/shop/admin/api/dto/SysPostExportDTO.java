package com.cnpc.shop.admin.api.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.metadata.BaseRowModel;
import com.cnpc.shop.admin.api.converter.LocalDateTimeConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 岗位表
 *
 * @author yangmingquan
 * @date 2021-09-26 16:26:26
 */
@ToString
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SysPostExportDTO  extends BaseRowModel {


	/**
	 * 主键
	 */
	@ExcelIgnore
	@ApiModelProperty(value="主键")
	private String postId;

	/**
	 * 租户Id
	 */
	@ExcelIgnore
	@ApiModelProperty(value="租户Id")
	private Integer tenantId;

	/**
	 * 岗位编码
	 */
	@ApiModelProperty(value="岗位编码")
	@ExcelProperty(value = {"岗位编码"}, index = 0)
	private String postCode;

	/**
	 * 岗位名称
	 */
	@ApiModelProperty(value="岗位名称")
	@ExcelProperty(value = {"岗位名称"}, index = 1)
	private String postName;

	/**
	 * 岗位描述
	 */
	@ApiModelProperty(value="岗位描述")
	@ExcelProperty(value = {"岗位描述"}, index = 2)
	private String postDetails;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
	@ExcelProperty(value = {"创建人"}, index = 3)
    private String createdBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
	@ExcelProperty(value = {"创建时间"}, index = 4, converter = LocalDateTimeConverter.class)
    private LocalDateTime createdTime;







}
