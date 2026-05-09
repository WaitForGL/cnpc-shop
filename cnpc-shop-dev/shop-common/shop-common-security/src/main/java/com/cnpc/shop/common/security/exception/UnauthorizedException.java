package com.cnpc.shop.common.security.exception;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.cnpc.shop.common.security.component.ShopAuth2ExceptionSerializer;
import org.springframework.http.HttpStatus;

/**
 * @author shop
 * @date 2018/7/8
 */
@JsonSerialize(using = ShopAuth2ExceptionSerializer.class)
public class UnauthorizedException extends ShopAuth2Exception {

	public UnauthorizedException(String msg, Throwable t) {
		super(msg);
	}

	@Override
	public String getOAuth2ErrorCode() {
		return "unauthorized";
	}

	@Override
	public int getHttpErrorCode() {
		return HttpStatus.UNAUTHORIZED.value();
	}

}
