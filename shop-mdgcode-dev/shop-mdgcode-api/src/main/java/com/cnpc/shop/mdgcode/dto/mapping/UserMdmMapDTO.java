package com.cnpc.shop.mdgcode.dto.mapping;

import com.cnpc.shop.mdgcode.entity.mapping.UserMdmMap;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * 电商运营专员与8位码分类映射dto
 * @author gongzhenhuan
 * @date 2024-12-26 15:13:45
 */
@Getter
@Setter
@ToString
public class UserMdmMapDTO {

    /**
     * 需求审核员主键ID
     */
    @ApiModelProperty(value="电商运营专员主键ID")
    private Integer userId;

    /**
     * username
     */
    @ApiModelProperty(value="username")
    private String username;

    /**
     * 姓名
     */
    @ApiModelProperty(value="姓名")
    private String fullname;

    /**
     * 对应的MDM分类列表
     */
    List<UserMdmMap> userMdmMapList;
}
