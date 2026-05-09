package com.cnpc.shop.common.security.component;

import com.cnpc.shop.common.security.exception.ShopAuth2Exception;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.cnpc.shop.common.core.constant.CommonConstants;
import lombok.SneakyThrows;

/**
 * @author shop
 * @date 2018/11/16
 * <p>
 * OAuth2 异常格式化
 */
public class ShopAuth2ExceptionSerializer extends StdSerializer<ShopAuth2Exception> {

	public ShopAuth2ExceptionSerializer() {
		super(ShopAuth2Exception.class);
	}

	@Override
	@SneakyThrows
	public void serialize(ShopAuth2Exception value, JsonGenerator gen, SerializerProvider provider) {
		gen.writeStartObject();
		gen.writeObjectField("code", CommonConstants.FAIL);
		gen.writeStringField("msg", value.getMessage());
		gen.writeStringField("data", value.getErrorCode());
		gen.writeEndObject();
	}

}
