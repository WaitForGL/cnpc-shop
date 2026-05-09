package com.cnpc.shop.standardcommodity.vo.needsrequest;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: NeedRequestMergedVO
 * @Author: wangyangyang
 * @Data: 2025/2/20 10:10
 * @Version 1.0
 */
@Data
public class NeedRequestMergedVO {

    /**
     * 最终提报ID
     */
    @ApiModelProperty(value = "最终提报ID")
    private String ainNeedRequestId;


    /**
     * 所有被合并ID链
     */
    @ApiModelProperty(value = "所有被合并ID链")
    private String allChainsAreMerged;
}
