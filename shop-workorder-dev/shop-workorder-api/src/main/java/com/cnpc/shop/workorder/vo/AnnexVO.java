package com.cnpc.shop.workorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: AnnexVO
 * @Author: wangyangyang
 * @Data: 2025/4/22 9:10
 * @Version 1.0
 */
@Data
public class AnnexVO {

    /**
     * 附件url
     */
    @ApiModelProperty(value="拼接后附件url")
    private String annexUrl;

    /**
     * 附件名称
     */
    @ApiModelProperty(value="拼接后附件名称")
    private String annexName;

}
