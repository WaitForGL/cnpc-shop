package com.cnpc.shop.admin.api.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

/**
 * @author shichaochao
 * ClassName:QrCodeVO.java
 * date:2022-10-27 15:58
 * Description: 二维码vo
 */
@Setter
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class QrCodeVO implements Serializable {

    /**
     * 序列号
     */
    private static final long serialVersionUID = -6526271794646712985L;

    /**
     * 唯一码
     */
    @ApiModelProperty(value = "主键")
    private String id;

    /**
     * 状态 CREATED生成 SCANNED已扫码 SUCCESSFUL授权成功 CANCEL取消授权
     */
    @ApiModelProperty(value = "状态 CREATED生成 SCANNED已扫码 SUCCESSFUL授权成功 CANCEL取消授权")
    private String status;

    /**
     * 是否过期
     */
    @ApiModelProperty(value = "是否过期 true已过期 false未过期")
    private Boolean accountNonExpired;

    /**
     * 用户信息
     */
    @ApiModelProperty(value = "用户名,扫码授权成功后绑定用户信息")
    private String username;
}
