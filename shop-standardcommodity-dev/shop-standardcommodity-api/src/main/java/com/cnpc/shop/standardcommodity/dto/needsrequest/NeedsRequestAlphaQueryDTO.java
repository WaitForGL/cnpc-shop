package com.cnpc.shop.standardcommodity.dto.needsrequest;

import com.cnpc.shop.standardcommodity.util.MyStringUtils;
import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * 需求填报员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-12-09 18:35:52
 */
@ApiModel(value = "需求填报员-采购申请表1")
@Getter
public class NeedsRequestAlphaQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ApiModelProperty(value = "id")
    @NotNull(message = "提报Id不能为空")
    private Long id;

    /**
     * 特征属性成员列表
     */
    @ApiModelProperty(value = "mdg-特征属性成员列表")
    @Size(min = 1, message = "特性值列表不能为空!")
    private List<AttributiveValueMember> mdgAttributiveValueMemberList;

    /**
     * mdg短描述
     */
    @ApiModelProperty(value = "mdg短描述")
    @NotNull(message = "mdg短描述不能为空")
    private String mdgShortDescription;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "mdg（A码）分类编码")
    @NotBlank(message = "mdg编码不能为空")
    private String mdgCatCode;

    /**
     * mdg（A码）主表ID
     */
    @ApiModelProperty(value = "mdg（A码）主表ID")
    private Long mdgCategoryId;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value = "mdg（A码）分类名称")
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位代码
     */
    @ApiModelProperty(value = "mdg（A码）基本计量单位代码")
    private String mdgUnitCode;

    /**
     * mdg（A码）基本计量单位描述
     */
    @ApiModelProperty(value = "mdg（A码）基本计量单位描述")
    private String mdgUnit;

    public void setId(Long id) {
        this.id = id;
    }

    public void setMdgAttributiveValueMemberList(List<AttributiveValueMember> mdgAttributiveValueMemberList) {
        this.mdgAttributiveValueMemberList = mdgAttributiveValueMemberList;
    }

    public void setMdgShortDescription(String mdgShortDescription) {
        if (null != mdgShortDescription) {
            this.mdgShortDescription = MyStringUtils.characterEscapeReplace(mdgShortDescription.trim());
        }
    }

    public void setMdgCatCode(String mdgCatCode) {
        this.mdgCatCode = mdgCatCode;
    }

    public void setMdgCategoryId(Long mdgCategoryId) {
        this.mdgCategoryId = mdgCategoryId;
    }

    public void setMdgCatName(String mdgCatName) {
        this.mdgCatName = mdgCatName;
    }

    public void setMdgUnitCode(String mdgUnitCode) {
        this.mdgUnitCode = mdgUnitCode;
    }

    public void setMdgUnit(String mdgUnit) {
        this.mdgUnit = mdgUnit;
    }
}
