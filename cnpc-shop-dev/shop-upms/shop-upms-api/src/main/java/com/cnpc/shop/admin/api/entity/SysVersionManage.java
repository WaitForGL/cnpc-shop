package com.cnpc.shop.admin.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 版本管理
 *
 * @author wuzhenyong
 * @date 2022-09-28 11:11:45
 */
@Data
@TableName("sys_version_manage")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "版本管理")
public class SysVersionManage extends Model<SysVersionManage> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value="主键")
    private String id;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人", hidden = true)
    private String createdBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value="更新人", hidden = true)
    private String updatedBy;

    /**
     * 版本序号
     */
    @ApiModelProperty(value="版本序号")
    private String versionSerialNumber;

    /**
     * 版本号
     */
    @ApiModelProperty(value="版本号")
    private String versionNumber;

    /**
     * 程序图标
     */
    @ApiModelProperty(value="程序图标")
    private String appIcon;

    /**
     * 更新内容
     */
    @ApiModelProperty(value="更新内容")
    private String content;

    /**
     * 发布时间
     */
    @ApiModelProperty(value="发布时间")
    private LocalDateTime publishingTime;

    /**
     * 发布系统：1.安卓，2.IOS
     */
    @ApiModelProperty(value="发布系统：1.安卓，2.IOS")
    private String publishingSystem;

    /**
     * 下载地址
     */
    @ApiModelProperty(value="下载地址")
    private String downloadUrl;

    /**
     * 强制更新：1.是，2.否
     */
    @ApiModelProperty(value="强制更新：1.是，2.否")
    private String forcedUpdating;

    /**
     * 逻辑删除
     */
    @ApiModelProperty(value="逻辑删除", hidden = true)
    @TableLogic
    private Integer delFlag;

    /**
     * 租户ID
     */
    @ApiModelProperty(value="租户ID",hidden=true)
    private Integer tenantId;

}
