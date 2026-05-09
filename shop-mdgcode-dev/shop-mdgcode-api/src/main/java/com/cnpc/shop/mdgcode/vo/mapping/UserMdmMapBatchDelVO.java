package com.cnpc.shop.mdgcode.vo.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author gongzhenhuan
 */
@Data
public class UserMdmMapBatchDelVO {

    /**
     * 需求审核员主键ID
     */
    @ApiModelProperty(value="电商运营专员主键ID")
    private Integer userId;

    /**
     * 要删除的分类编号
     */
    @ApiModelProperty(value="要删除的分类编号")
    private List<String> catCodeList;


}
