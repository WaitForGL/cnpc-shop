package com.cnpc.shop.standardcommodity.dto.needsrequest;

import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 *
 * @author yangmingquan
 * @date 2024-12-09 18:35:52
 */
@Data
public class MdgShortDescriptionDTO implements Serializable {
    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "mdg（A码）分类编码")
    @NotNull(message = "mdg分类不能为空！")
    private String mdgCatCode;

    /**
     * 特征属性成员列表
     */
    @ApiModelProperty(value = "mdg-特征属性成员列表")
    @Size(min = 1,message = "特征值列表不能为空！")
    private List<AttributiveValueMember> mdgAttributiveValueMemberList;
}
