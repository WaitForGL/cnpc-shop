package com.cnpc.shop.workorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.validation.annotation.Validated;

/**
 * @title: AnnexDTO
 * @Author: liu2Yuan
 * @Data: 2023/5/25 16:55
 * @Version 1.0
 */
@Getter
@Setter
@ToString
@Validated
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnexDTO {

	/**
	 * 附件url
	 */
	@ApiModelProperty(value="附件url")
	private String annexUrl;

	/**
	 * 附件名称
	 */
	@ApiModelProperty(value="附件名称")
	private String annexName;
}
