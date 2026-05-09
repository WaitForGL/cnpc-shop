package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.Null;
import java.util.List;

/**
 * 采购申请表
 *
 * @author yangmingquan
 * @date 2024-11-14 16:13:22
 */
@Getter
@Setter
@ToString
public class NeedsRequestSimpleQuery {

    /**
     * 需求评审批次列表
     */
    @ApiModelProperty(value="需求评审批次列表")
    List<String> evaluationBatchCodes;

    /**
     * 编码信息补充标识 0未完成 1已完成
     */
    @ApiModelProperty(value = "编码信息补充标识 0未完成 1已完成")
    private String encodingFlag;

    /**
     * 查询的审核状态
     */
    @ApiModelProperty(value = "查询的审核状态")
    private List<String> eqStatuses;

    /**
     * 暂不上架标记：0正常 1暂不上架
     */
    @ApiModelProperty(value = "暂不上架标记：0正常 1暂不上架")
    private String temporarilyNotShelf;


//    /**
//     * 评审通过状态【0.处理中，1.通过，2.存疑，3.驳回后再次提交待处理】
//     */
//    @ApiModelProperty(value = "评审通过状态【0.处理中，1.通过，2.存疑，3.驳回后再次提交待处理】")
//    private String evaluationState;
}
