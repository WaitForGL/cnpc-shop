package com.cnpc.shop.standardcommodity.vo;

import com.cnpc.shop.standardcommodity.entity.NeedsRequestAlphaCodeRecord;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  rpa查询业务的流水记录表
 * @date Created in 2024/12/5 15:15
 * @modified by ***
 */
@Data
public class RpaWaterRecordVO implements Serializable {

    @ApiModelProperty("标识:0抓取中 1抓取成功 2抓取为空 3抓取失败")
    private String status;

    @ApiModelProperty("A码")
    private String alphaCode;

    @ApiModelProperty("流水List")
    private List<NeedsRequestAlphaCodeRecord> recordList;

}
