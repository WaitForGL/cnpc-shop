package com.cnpc.shop.mdgcode.vo.alphacode;

import com.cnpc.shop.mdgcode.entity.Category;
import com.cnpc.shop.mdgcode.vo.AttributiveValueMember;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/12/22 8:38
 * @description: A码特性描述VO
 */
@Getter
@Setter
@ToString
public class AlphaCodeAttrValueVO {

    @ApiModelProperty(value = "mdg分类信息")
    private Category category;

    @ApiModelProperty(value = "特征值成员列表")
    private List<AttributiveValueMember> attributiveValueMembers;
}
