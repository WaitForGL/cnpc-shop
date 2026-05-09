package com.cnpc.shop.mdgcode.dto.alphacode;

import com.cnpc.shop.mdgcode.util.MyStringUtils;
import com.cnpc.shop.mdgcode.vo.AttributiveValueMember;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * A码库
 *
 * @author yangmingquan
 * @date 2025-06-23 11:15:09
 */
@Getter
@ApiModel(value = "A码库")
public class AlphaCodeLibraryAddDTO {
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * A码
     */
    @ApiModelProperty(value = "A码")
    @NotBlank(message = "A码不能为空!")
    private String alphaCode;

    /**
     * A码计量单位
     */
    @ApiModelProperty(value = "A码计量单位")
    @NotBlank(message = "A码计量单位不能为空!")
    private String alphaUnit;

//    /**
//     * A码描述
//     */
//    @ApiModelProperty(value = "A码描述")
//    @NotBlank(message = "A码描述不能为空!")
//    private String alphaDescription;

    /**
     * A码物料分类
     */
    @ApiModelProperty(value = "A码物料分类")
    @NotBlank(message = "A码物料分类不能为空!")
    private String alphaMaterialType;

    /**
     * A码物料组
     */
    @ApiModelProperty(value = "A码物料组")
    @NotBlank(message = "A码物料组不能为空!")
    private String alphaMaterialGroup;

    /**
     * 特征属性成员列表
     */
    @ApiModelProperty(value = "mdg-特征属性成员列表")
    @Size(min = 1,message = "mdg特性值未选择")
    private List<AttributiveValueMember> mdgAttributiveValueMemberList;

    /**
     * 跨工厂物料状态
     */
    @ApiModelProperty(value = "跨工厂物料状态")
    private String crossFactoryStatus;

    public void setAlphaMaterialGroup(String alphaMaterialGroup) {
        this.alphaMaterialGroup = MyStringUtils.characterEscapeReplace(alphaMaterialGroup);
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setAlphaCode(String alphaCode) {
        this.alphaCode = MyStringUtils.characterEscapeReplace(alphaCode);
    }

    public void setAlphaUnit(String alphaUnit) {
        this.alphaUnit = alphaUnit;
    }

//    public void setAlphaDescription(String alphaDescription) {
//        this.alphaDescription = MyStringUtils.characterEscapeReplace(alphaDescription);
//    }

    public void setAlphaMaterialType(String alphaMaterialType) {
        this.alphaMaterialType = alphaMaterialType;
    }

    public void setCrossFactoryStatus(String crossFactoryStatus) {
        this.crossFactoryStatus = crossFactoryStatus;
    }

    public void setMdgAttributiveValueMemberList(List<AttributiveValueMember> mdgAttributiveValueMemberList) {
        this.mdgAttributiveValueMemberList = mdgAttributiveValueMemberList;
    }
}
