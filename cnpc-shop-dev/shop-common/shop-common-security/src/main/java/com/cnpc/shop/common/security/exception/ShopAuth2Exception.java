package com.cnpc.shop.common.security.exception;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.cnpc.shop.common.security.component.ShopAuth2ExceptionSerializer;
import lombok.Getter;
import org.springframework.security.oauth2.common.exceptions.OAuth2Exception;

/**
 * @author shop
 * @date 2018/7/8 自定义OAuth2Exception
 */
@JsonSerialize(using = ShopAuth2ExceptionSerializer.class)
public class ShopAuth2Exception extends OAuth2Exception {

	@Getter
	private String errorCode;

	public ShopAuth2Exception(String msg) {
		super(msg);
	}

	public ShopAuth2Exception(String msg, Throwable t) {
		super(msg, t);
	}

	public ShopAuth2Exception(String msg, String errorCode) {
		super(msg);
		this.errorCode = errorCode;
	}
}
