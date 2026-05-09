package com.cnpc.shop.standardcommodity.dto.productoperationaudit;

import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestAddDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 需求填报-企业电商管理员审核表
 *
 * @author yangmingquan
 * @date 2024-11-15 10:22:23
 */
@Data
@ApiModel(value = "需求填报-企业电商管理员审核表")
public class MergeAuditDTO{

    /**
     * 商品信息
     */
    @ApiModelProperty(value = "商品信息")
    @NotNull(message = "商品信息不能为空!")
    @Valid
    private NeedsRequestAddDTO needsUpdateDTO;

    /**
     * 提报id集合
     */
    @ApiModelProperty(value = "被合并需求提报id集合")
    @NotNull(message = "被合并需求提报id集合不能为空!")
    @Size(min = 1,message = "最少选中一条")
    private List<Long> needsRequestIds;

    /**
     * id
     */
    @ApiModelProperty(value = "mainNeedsRequestId")
    @NotNull(message = "主数据id不能为空!")
    private Long mainNeedsRequestId;

//    /**
//     * 备注
//     */
//    @ApiModelProperty(value = "备注")
//    private String auditRemark;

//    public void setNeedsRequestIds(List<Long> needsRequestIds) {
//        this.needsRequestIds = needsRequestIds;
//    }
//
//    public void setMainNeedsRequestId(Long mainNeedsRequestId) {
//        this.mainNeedsRequestId = mainNeedsRequestId;
//    }

//    @Override
//    public void setAuditRemark(String auditRemark) {
//        this.auditRemark = auditRemark;
//    }
}
