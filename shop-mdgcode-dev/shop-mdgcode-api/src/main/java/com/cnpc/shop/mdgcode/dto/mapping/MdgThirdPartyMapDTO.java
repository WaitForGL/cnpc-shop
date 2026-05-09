package com.cnpc.shop.mdgcode.dto.mapping;

import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyMdgMap;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class MdgThirdPartyMapDTO {
    /**
     * 第三方分类id(695)
     */
    @ApiModelProperty(value="第三方分类id(695)")
    private String thirdPartyCatId;

    /**
     * 第三方分类名称
     */
    @ApiModelProperty(value="第三方分类名称")
    private String thirdPartyCatName;

    /**
     * 第三方分类(670;686;695)
     */
    @ApiModelProperty(value="第三方分类(670;686;695)")
    private String thirdPartyCategory;

    /**
     * 第三方分类名称
     */
    @ApiModelProperty(value="第三方分类名称")
    private String thirdPartyCategoryName;

    /**
     * 来源
     */
    @ApiModelProperty(value="来源")
    private String source;

    /**
     * 对应的第三方商品分类列表
     */
    @ApiModelProperty(value = "对应的商品分类列表")
    List<ThirdPartyMdgMap> thirdPartyMdgMapDetailList;
}
