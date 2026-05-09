package com.cnpc.shop.standardcommodity.vo.needsrequestlog;

import com.cnpc.shop.standardcommodity.entity.AuditReferencePrice;
import com.cnpc.shop.standardcommodity.entity.ReferencePriceEditLog;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;


/**
 * 变更记录实体类，用于存储各类变更相关的信息
 */
@Getter
@Setter
public class RequestEditInfoVO {
    /**
     * 变更日期，记录变更操作发生的时间，使用Java 8的LocalDateTime类型来表示日期和时间信息
     */
    @ApiModelProperty("审核变更时间")
    private LocalDateTime editDate;

    /**
     * 变更类型，其取值有特定含义，例如：0.电商采购专员 1.电商采购管理员，2.电商运营专员，实际应用中可根据具体业务规则拓展更多类型选项
     */
    @ApiModelProperty("变更类型:0.电商采购专员 1.电商采购管理员，2.电商运营专员")
    private String editType;

    /**
     * 变更人的姓名，用于明确是哪位用户执行了此次变更操作
     */
    @ApiModelProperty("变更人的姓名")
    private String editUserFullName;

    /**
     * 变更后字段值，记录对应字段在变更操作之后的具体值
     */
    @ApiModelProperty("变更后字段值")
    private List<RequestEditListVO> requestEditList;

    /**
     * 定价链接列表
     */
    @ApiModelProperty("定价链接列表")
    private List<ReferencePriceEditLog> auditReferencePrices;
}
