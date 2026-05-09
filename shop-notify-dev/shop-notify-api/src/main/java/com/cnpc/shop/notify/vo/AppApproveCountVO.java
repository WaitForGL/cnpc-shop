package com.cnpc.shop.notify.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author shichaochao
 * ClassName:AppApproveCountVO.java
 * date:2022-10-22 15:42
 * Description: app代办,已办，抄送，我发起等相关计数VO
 */
@Setter
@Getter
@ToString
public class AppApproveCountVO {

    /**
     * 待办数
     */
    @ApiModelProperty("待办数")
    private Integer todoCount;

    /**
     * 已办数
     */
    @ApiModelProperty("已办数")
    private Long doneCount;

    /**
     * 抄送数
     */
    @ApiModelProperty("抄送数")
    private Integer carbonCopyCount;

    /**
     * 我发起数
     */
    @ApiModelProperty("我发起数")
    private Integer myInitiatedCount;

    /**
     * 我发起数
     */
    @ApiModelProperty("创建时间")
    private String applyDate;


}
