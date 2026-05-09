package com.cnpc.shop.mdgcode.dto.mapping;

import com.cnpc.shop.mdgcode.entity.mapping.MdmMdgMap;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * 8位码分类与a码分类映射dto
 * @author gongzhenhuan
 * @date 2024-12-26 15:13:45
 */
@Getter
@Setter
@ToString
public class MdmMdgMapDTO {

    /**
     * MDM品类编码名称
     */
    @ApiModelProperty(value="MDM品类编码名称")
    private String mdmCode;

    /**
     * MDM品类编码名称
     */
    @ApiModelProperty(value="MDM品类编码名称")
    private String mdmName;

    /**
     * 对应的MDG分类列表
     */
    @ApiModelProperty(value = "对应的MDG分类列表")
    List<MdmMdgMap> mdmMdgMapDetailList;
}
