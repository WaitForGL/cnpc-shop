package com.cnpc.shop.mdgcode.query.alphacode;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.License;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class AlphaCodeLibraryQuery {

    /**
     * A码
     */
    @ApiModelProperty(value = "A码")
    private String alphaCode;

    /**
     * A码计量单位
     */
    @ApiModelProperty(value = "A码计量单位")
    private String alphaUnit;

    /**
     * A码描述
     */
    @ApiModelProperty(value = "A码描述")
    private String alphaDescription;

    /**
     * A码物料分类
     */
    @ApiModelProperty(value = "A码物料分类")
    private String alphaMaterialType;

    /**
     * A码物料组
     */
    @ApiModelProperty(value = "A码物料组")
    private String alphaMaterialGroup;

    /**
     * A码物料组集合
     */
    @ApiModelProperty(value = "A码物料组集合")
    private List<String> alphaMaterialGroups;

    /**
     * 需要导出的指定mdg父类型
     */
    @ApiModelProperty(value = "需要导出的指定mdg父类型")
    private String mdgParentCode;

    /**
     * 跨工厂物料状态
     */
    @ApiModelProperty(value = "跨工厂物料状态")
    private String crossFactoryStatus;

}
