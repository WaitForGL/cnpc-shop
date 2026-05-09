package com.cnpc.shop.standardcommodity.query.alphacoderecord;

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
public class AlphaCodeRecordQuery {
    /**
     * 发起时间
     */
    @ApiModelProperty(value="发起时间")
    private LocalDateTime startTimeStart;
    /**
     * 发起时间
     */
    @ApiModelProperty(value="发起时间")
    private LocalDateTime startTimeEnd;

    /**
     * 返回时间
     */
    @ApiModelProperty(value="返回时间")
    private LocalDateTime endTimeStart;

    /**
     * 返回时间
     */
    @ApiModelProperty(value="返回时间")
    private LocalDateTime endTimeEnd;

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
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdBy;
}
