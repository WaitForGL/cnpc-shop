package com.cnpc.shop.common.security.exception;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.cnpc.shop.common.security.component.ShopAuth2ExceptionSerializer;
import org.springframework.http.HttpStatus;

/**
 * @author shop
 * @date 2018/7/8
 */
@JsonSerialize(using = ShopAuth2ExceptionSerializer.class)
public class ForbiddenException extends ShopAuth2Exception {

	public ForbiddenException(String msg) {
		super(msg);
	}

	public ForbiddenException(String msg, Throwable t) {
		super(msg, t);
	}

	@Override
	public String getOAuth2ErrorCode() {
		return "access_denied";
	}

	@Override
	public int getHttpErrorCode() {
		return HttpStatus.FORBIDDEN.value();
	}

}
