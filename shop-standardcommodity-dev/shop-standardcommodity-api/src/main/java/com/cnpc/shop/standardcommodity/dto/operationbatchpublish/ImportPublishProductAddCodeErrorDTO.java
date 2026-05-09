package com.cnpc.shop.standardcommodity.dto.operationbatchpublish;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2yuan
 * @description  企业联系人导入错误信息DTO
 * @date Created in 2024/1/23 14:21
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class ImportPublishProductAddCodeErrorDTO {

	@ApiModelProperty(value = "错误信息列表")
	private List<ImportPublishProductAddCodeError> errorList;
}
