

package com.cnpc.shop.common.core.constant;

/**
 * @author shop
 * @date 2017-12-18
 */
public interface SecurityConstants {

    /**
     * 启动时是否检查Inner注解安全性
     */
    boolean INNER_CHECK = true;

    /**
     * 刷新
     */
    String REFRESH_TOKEN = "refresh_token";

    /**
     * 验证码有效期
     */
    int CODE_TIME = 60;

    /**
     * 验证码长度
     */
    String CODE_SIZE = "4";

    /**
     * 角色前缀
     */
    String ROLE = "ROLE_";

    /**
     * 前缀
     */
    String PIGX_PREFIX = "shop_";


    /**
     * token 转化结果时候用，区分不同的 user 对象
     */
    String DETAILS_USER_TOKEN_ROUTER = "userTokenRouter";

    /**
     * 默认通用的
     */
    String DETAILS_USER_TOKEN_ROUTER_OFFICE = "shop";

    /**
     * 客户  使用
     */
    String DETAILS_USER_TOKEN_ROUTER_CPMCCUSTOMER = "cpmccustomer";

    /**
     * token 相关前缀
     */
    String TOKEN_PREFIX = "token:";

    /**
     * oauth 相关前缀
     */
    String OAUTH_PREFIX = "oauth:";

    /**
     * 授权码模式code key 前缀
     */
    String OAUTH_CODE_PREFIX = "oauth:code:";

    /**
     * 项目的license
     */
    String PIGX_LICENSE = "made by shop";

    /**
     * 内部
     */
    String FROM_IN = "Y";

    /**
     * 标志
     */
    String FROM = "from";

    /**
     * OAUTH URL
     */
    String OAUTH_TOKEN_URL = "/oauth/token";

    /**
     * 手机号登录URL
     */
    String SMS_TOKEN_URL = "/mobile/token/sms";

    /**
     * 二维码登录URL
     */
    String QR_CODE_TOKEN_URL = "/mobile/qrcode/token";

    /**
     * 管控平台登录URL
     */
    String CONTROL_PLATFORM_TOKEN_URL = "/mobile/controlPlatform/token";

    /**
     * 社交登录URL
     */
    String SOCIAL_TOKEN_URL = "/mobile/token/social";

    /**
     * 自定义登录URL
     */
    String MOBILE_TOKEN_URL = "/mobile/token/*";

    /**
     * 微信获取OPENID
     */
    String WX_AUTHORIZATION_CODE_URL = "https://api.weixin.qq.com/sns/oauth2/access_token"
            + "?appid=%s&secret=%s&code=%s&grant_type=authorization_code";

    /**
     * 微信小程序OPENID
     */
    String MINI_APP_AUTHORIZATION_CODE_URL = "https://api.weixin.qq.com/sns/jscode2session"
            + "?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    /**
     * 微信小程序订阅消息发送
     */
    String MINI_APP_SEND_MESSAGE_URL = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send" + "?access_token=%s";

    /**
     * 获取小程序Token
     */
    String MINI_APP_TOKE_URL = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential"
            + "&appid=%s&secret=%s";

    /**
     * 码云获取token
     */
    String GITEE_AUTHORIZATION_CODE_URL = "https://gitee.com/oauth/token?grant_type="
            + "authorization_code&code=%S&client_id=%s&redirect_uri=" + "%s&client_secret=%s";

    /**
     * 开源中国获取token
     */
    String OSC_AUTHORIZATION_CODE_URL = "https://www.oschina.net/action/openapi/token";

    /**
     * 码云获取用户信息
     */
    String GITEE_USER_INFO_URL = "https://gitee.com/api/v5/user?access_token=%s";

    /**
     * 开源中国用户信息
     */
    String OSC_USER_INFO_URL = "https://www.oschina.net/action/openapi/user?access_token=%s&dataType=json";

    /**
     * {bcrypt} 加密的特征码
     */
    String BCRYPT = "{bcrypt}";

    /**
     * sys_oauth_client_details 表的字段，不包括client_id、client_secret
     */
    String CLIENT_FIELDS = "client_id, CONCAT('{noop}',client_secret) as client_secret, resource_ids, scope, "
            + "authorized_grant_types, web_server_redirect_uri, authorities, access_token_validity, "
            + "refresh_token_validity, additional_information, autoapprove";

    /**
     * JdbcClientDetailsService 查询语句
     */
    String BASE_FIND_STATEMENT = "select " + CLIENT_FIELDS + " from sys_oauth_client_details";

    /**
     * 按条件client_id 查询
     */
    String DEFAULT_SELECT_STATEMENT = BASE_FIND_STATEMENT + " where client_id = ? and del_flag = 0 and tenant_id = %s";

    /**
     * 资源服务器默认bean名称
     */
    String RESOURCE_SERVER_CONFIGURER = "resourceServerConfigurerAdapter";

    /**
     * 客户端模式
     */
    String CLIENT_CREDENTIALS = "client_credentials";

    /**
     * 用户ID字段
     */
    String DETAILS_USER_ID = "id";

    /**
     * 用户账号
     */
    String DETAILS_USERNAME = "username";

    /**
     * 用户账号 s
     */
    String DETAILS_USERNAMES = "userName";

    /**
     * 用户基本信息
     */
    String DETAILS_USER = "user_info";

    /**
     * 用户姓名
     */
    String DETAILS_FULLNAME = "fullname";

    /**
     * 用户邮箱
     */
    String DETAILS_EMAIL = "email";

    /**
     * 用户邮箱
     */
    String DETAILS_ZTBNAME = "ztbName";

    /**
     * 性别
     */
    String DETAILS_SEX = "sex";

    /**
     * 用户员工编号
     */
    String DETAILS_USERNUMBER = "usernumber";

    /**
     * 用户电子签名
     */
    String DETAILS_SIGNAVATAR = "signAvatar";

    /**
     * 用户名phone
     */
    String DETAILS_PHONE = "phone";

    /**
     * 公司编码
     */
    String DETAILS_COMPANY_CODE = "companyCode";

    /**
     * 公司名称
     */
    String DETAILS_COMPANY_NAME = "companyName";

    /**
     * 是否重置密码
     */
    String DETAILS_PW = "pw";

    /**
     * 头像
     */
    String DETAILS_AVATAR = "avatar";

    /**
     * 用户部门字段
     */
    String DETAILS_DEPT_ID = "deptId";

    /**
     * 租户ID 字段
     */
    String DETAILS_TENANT_ID = "tenantId";

    /**
     * 协议字段
     */
    String DETAILS_LICENSE = "license";

    /**
     * 激活字段 兼容外围系统接入
     */
    String ACTIVE = "active";

    /**
     * AES 加密
     */
    String AES = "aes";

}
