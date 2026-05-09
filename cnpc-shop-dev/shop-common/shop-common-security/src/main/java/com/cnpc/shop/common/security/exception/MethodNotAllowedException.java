package com.cnpc.shop.common.security.exception;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.cnpc.shop.common.security.component.ShopAuth2ExceptionSerializer;
import org.springframework.http.HttpStatus;

/**
 * @author shop
 * @date 2018/7/8
 */
@JsonSerialize(using = ShopAuth2ExceptionSerializer.class)
public class MethodNotAllowedException extends ShopAuth2Exception {

	public MethodNotAllowedException(String msg, Throwable t) {
		super(msg);
	}

	@Override
	public String getOAuth2ErrorCode() {
		return "method_not_allowed";
	}

	@Override
	public int getHttpErrorCode() {
		return HttpStatus.METHOD_NOT_ALLOWED.value();
	}

}
