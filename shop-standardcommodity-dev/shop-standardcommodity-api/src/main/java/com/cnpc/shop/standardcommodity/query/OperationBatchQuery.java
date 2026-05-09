package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gongzhenhuan
 * @date 2025-02-19
 */
@Data
public class OperationBatchQuery {

    /**
     * 批次序号
     */
    @ApiModelProperty(value="批次序号")
    private String batchCode;

    /**
     * 批次名称
     */
    @ApiModelProperty(value="批次名称")
    private String batchName;

    /**
     * 状态 :-1.未开始(等待组长单位发起评审)，0.进行中，1.已提交,2.已完成，3被驳回，4.评审结束(只有评审结束状态才能进行提交，否则不能提交)
     */
    @ApiModelProperty(value="-1.未开始(等待组长单位发起评审)，0.进行中，1.已提交,2.已完成，3被驳回，4.评审结束(只有评审结束状态才能进行提交，否则不能提交)")
    private String state;

    /**
     * 组长单位列表：待提报.0 已提报.1 武装部驳回.3
     * 管理小组列表：未评审.0 已评审.1
     */
    @ApiModelProperty(value="-1.未开始(等待组长单位发起评审)，0.进行中，1.已提交,2.已完成，3被驳回，4.评审结束(只有评审结束状态才能进行提交，否则不能提交)")
    private String listState;

    /**
     * 页面类型 0、运营机构业务员二次排重1、运营机构管理员提交基准定价2、组长单位待审核3、组长单位评审4、管理小组评审5、物装部
     */
    @ApiModelProperty(value = "页面类型 0、运营机构业务员二次排重 1、运营机构管理员提交基准定价 2、组长单位待审核 3、组长单位评审 4、管理小组评审 5、物装部")
    private String pageStatus;

}
