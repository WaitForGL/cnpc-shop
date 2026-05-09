package com.cnpc.shop.admin.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户设备表
 *
 * @author wuzhenyong
 * @date 2022-10-12 16:58:14
 */
@Data
@TableName("sys_user_device")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "用户设备表")
public class UserDevice extends Model<UserDevice> {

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
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * 用户名称
     */
    @ApiModelProperty(value="用户名称")
    private String userName;

    /**
     * 个推CID
     */
    @ApiModelProperty(value="个推CID")
    private String cid;

    /**
     * 设备品牌。如：apple、huawei
     */
    @ApiModelProperty(value="设备品牌。如：apple、huawei")
    private String deviceBrand;

    /**
     * 设备 id 。由 uni-app 框架生成并存储，清空 Storage 会导致改变
     */
    @ApiModelProperty(value="设备 id 。由 uni-app 框架生成并存储，清空 Storage 会导致改变")
    private String deviceId;

    /**
     * 设备型号
     */
    @ApiModelProperty(value="设备型号")
    private String deviceModel;

    /**
     * 设备类型phone、pad、pc
     */
    @ApiModelProperty(value="设备类型phone、pad、pc")
    private String deviceType;

    /**
     * 设备方向 竖屏 portrait、横屏 landscape
     */
    @ApiModelProperty(value="设备方向 竖屏 portrait、横屏 landscape")
    private String deviceOrientation;

    /**
     * 设备像素比
     */
    @ApiModelProperty(value="设备像素比")
    private String devicePixelRatio;

    /**
     * 操作系统及版本
     */
    @ApiModelProperty(value="操作系统及版本")
    private String appSystem;

    /**
     * 客户端平台	
     */
    @ApiModelProperty(value="客户端平台")
    private String platform;

    /**
     * 客户端平台
     */
    @ApiModelProperty(value="状态：0：正常，1：已退出")
    private Integer status;

}

