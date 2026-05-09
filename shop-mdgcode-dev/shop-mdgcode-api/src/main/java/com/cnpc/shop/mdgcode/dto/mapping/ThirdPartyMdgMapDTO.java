package com.cnpc.shop.mdgcode.dto.mapping;

import com.cnpc.shop.mdgcode.entity.mapping.ThirdPartyMdgMap;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * 第三方分类与a码分类映射dto
 * @author gongzhenhuan
 * @date 2024-12-26 15:13:45
 */
@Getter
@Setter
@ToString
public class ThirdPartyMdgMapDTO {
    /**
            * MDG分类编码
     */
    @ApiModelProperty(value="MDG分类编码")
    private String mdgCode;

    /**
     * MDG分类编码名称
     */
    @ApiModelProperty(value="MDG分类编码名称")
    private String mdgName;

    /**
     * 对应的第三方商品分类列表
     */
    @ApiModelProperty(value = "对应的商品分类列表")
    List<ThirdPartyMdgMap> thirdPartyMdgMapDetailList;
}
