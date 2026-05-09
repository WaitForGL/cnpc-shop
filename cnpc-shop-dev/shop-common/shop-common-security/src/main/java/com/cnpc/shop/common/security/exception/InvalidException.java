package com.cnpc.shop.common.security.exception;

import com.cnpc.shop.common.security.component.ShopAuth2ExceptionSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

/**
 * @author shop
 * @date 2018/7/8
 */
@JsonSerialize(using = ShopAuth2ExceptionSerializer.class)
public class InvalidException extends ShopAuth2Exception {

	public InvalidException(String msg, Throwable t) {
		super(msg);
	}

	@Override
	public String getOAuth2ErrorCode() {
		return "invalid_exception";
	}

	@Override
	public int getHttpErrorCode() {
		return 426;
	}

}
