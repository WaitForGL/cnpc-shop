package com.cnpc.shop.admin.api.constant;

public enum EnumUtils {



	// 岗位编号前缀
	TITLE_GW("GW", "岗位编号前缀"),


	/**
	 * 单位级别（0=租户级别；1=部门级别）
	 */
	DEPTLEVEL0("0", "租户级别"),
	DEPTLEVEL1("1", "部门级别"),

	USER_DEVICE_NORMAL("0", "正常"),
	USER_DEVICE_LOGOUT("1", "已退出"),
	;
	EnumUtils(String code, String value) {
		this.code = code;
		this.value = value;
	}

	private String code;

	private String value;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}
