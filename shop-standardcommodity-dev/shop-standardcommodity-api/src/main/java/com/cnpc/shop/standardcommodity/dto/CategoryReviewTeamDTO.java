package com.cnpc.shop.standardcommodity.dto;


import com.cnpc.shop.standardcommodity.entity.CategoryReviewTeamMdgCat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CategoryReviewTeamDTO {
    /**
     * id
     */
    @ApiModelProperty(value="id")
    private Long id;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * 审核组名称
     */
    @ApiModelProperty(value="审核组名称")
    private String teamName;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

    /**
     * 创建人中文
     */
    @ApiModelProperty(value="创建人中文")
    private String createdFullName;

    /**
     * 分类编码
     */
    @ApiModelProperty(value="分类编码")
    private String mdgTopCatCodes;

    /**
     * 审核用户层级
     */
    @ApiModelProperty(value="审核用户层级")
    private List<CategoryReviewTeamUserLevelDTO> categoryReviewTeamUsersLevel;

    /**
     * MDG物料分类
     */
    @ApiModelProperty(value="MDG物料分类")
    private List<CategoryReviewTeamMdgCat> categoryReviewTeamMdgCats;
}
