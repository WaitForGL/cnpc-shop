package com.cnpc.shop.standardcommodity.dto.productoperationaudit;

import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAddDTO;
import io.swagger.annotations.ApiModel;
import lombok.Getter;

import java.io.Serializable;

/**
 * 运营专员初审 界面审核通过 入参
 *
 * @author yangmingquan
 * @date 2024-12-09 18:35:52
 */
@ApiModel(value = "运营专员初审 界面审核通过 入参")
@Getter
public class PageApproveDTO extends NeedsRequestAddDTO implements Serializable {

//    @ApiModelProperty(value = "审核意见")
//    private String auditRemark;
//
//    @Override
//    public void setAuditRemark(String auditRemark) {
//        this.auditRemark = auditRemark;
//    }
}
