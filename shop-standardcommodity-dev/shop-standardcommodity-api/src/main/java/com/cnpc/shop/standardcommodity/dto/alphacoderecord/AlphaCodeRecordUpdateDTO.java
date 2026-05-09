package com.cnpc.shop.standardcommodity.dto.alphacoderecord;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * rpa系统A码查询记录表
 *
 * @author yangmingquan
 * @date 2025-06-25 16:51:15
 */
@Data
@ApiModel(value = "rpa系统A码查询记录表")
public class AlphaCodeRecordUpdateDTO {
    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 返回时间
     */
    @ApiModelProperty(value="返回时间")
    private LocalDateTime endTime;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * A码值
     */
    @ApiModelProperty(value="A码值")
    private String alphaCode;

    /**
     * 标识:0抓取中 1抓取成功 2抓取为空 3抓取失败
     */
    @ApiModelProperty(value="标识:0抓取中 1抓取成功 2抓取为空 3抓取失败")
    private String status;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

    /**
     * 通行密钥
     */
    @ApiModelProperty(value="通行密钥")
    private String passKey;
}
