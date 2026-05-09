package com.cnpc.shop.common.security.exception;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.cnpc.shop.common.security.component.ShopAuth2ExceptionSerializer;
import org.springframework.http.HttpStatus;

/**
 * @author shop
 * @date 2018/7/8
 */
@JsonSerialize(using = ShopAuth2ExceptionSerializer.class)
public class ServerErrorException extends ShopAuth2Exception {

	public ServerErrorException(String msg, Throwable t) {
		super(msg);
	}

	@Override
	public String getOAuth2ErrorCode() {
		return "server_error";
	}

	@Override
	public int getHttpErrorCode() {
		return HttpStatus.INTERNAL_SERVER_ERROR.value();
	}

}
