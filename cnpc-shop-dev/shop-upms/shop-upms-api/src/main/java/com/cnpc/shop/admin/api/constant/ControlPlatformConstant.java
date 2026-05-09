package com.cnpc.shop.admin.api.constant;

/**
 * @author shichaochao
 * ClassName:ControlPlatformConstant.java
 * date:2022-11-08 14:58
 * Description: 管控平台常量
 */
public interface ControlPlatformConstant {
    /**
     * 移动获取的用户单点登录信息
     * 加密字符串
     */
    String CLIENT_TOKEN_KEY = "ClientToken";

    /**
     * 系统标识key
     */
    String SYS_CODE_KEY = "SYS_CODE";

    /**
     * 管控平台登录url
     */
    String CONTROL_PLATFORM_LOGON_URL = "CONTROL_PLATFORM_LOGON_URL";

    /**
     * 管控平台sso接口url
     */
    String CONTROL_PLATFORM_SSO_URL = "CONTROL_PLATFORM_SSO_URL";

    /**
     * 登录参数 sysCode
     */
    String LOGON_PARAM_SYS_CODE = "SysCode";

    /**
     * 登录结果 xml path 用于解析请求结果
     */
    String LOGON_RESULT_XML_PATH = "/xml:string";

    /**
     * 登录结果token key
     */
    String LOGON_RESULT_TOKEN_KEY = "Token";

    /**
     * sso结果xml path 用于解析请求结果
     */
    String SSO_RESULT_TEL_XML_PATH="/xml:SSOAccount/xml:Tel";
}
