package com.cnpc.shop.common.security.service;

import lombok.Getter;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.SpringSecurityCoreVersion;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

/**
 * @author yangmingquan
 * @ClassName CpmcCustomerUser.java
 * @date 2021/1/4
 * @Description 扩展客户
 */
public class CpmcCustomerUser extends User {

    private static final long serialVersionUID = SpringSecurityCoreVersion.SERIAL_VERSION_UID;

    /**
     * token 转化结果时候用，区分不同的 user 对象
     */
    @Getter
    private String userTokenRouter = "customer";

    /**
     * 用户ID
     */
    @Getter
    private String id;

    /**
     * 手机号
     */
    @Getter
    private String phone;

    /**
     * 姓名
     */
    @Getter
    private String userName;

    /**
     * 邮箱
     */
    @Getter
    private String email;

    /**
     * 头像
     */
    @Getter
    private String avatar;

    /**
     * 电子招投标中文名称
     */
    @Getter
    private String ztbName;

    /**
     * 性别
     */
    @Getter
    private String sex;

    /**
     * 公司编码
     */
    @Getter
    private String companyCode;

    /**
     * 公司名称
     */
    @Getter
    private String companyName;

    /**
     * 是否重置密码
     */
    @Getter
    private String pw;


    /**
     * Construct the <code>User</code> with the details required by
     * {@link DaoAuthenticationProvider}.
     *
     * @param id                    用户ID
     * @param userName              the username presented to the
     *                              <code>DaoAuthenticationProvider</code>
     * @param password              the password that should be presented to the
     *                              <code>DaoAuthenticationProvider</code>
     * @param enabled               set to <code>true</code> if the user is enabled
     * @param accountNonExpired     set to <code>true</code> if the account has not expired
     * @param credentialsNonExpired set to <code>true</code> if the credentials have not
     *                              expired
     * @param accountNonLocked      set to <code>true</code> if the account is not locked
     * @param authorities           the authorities that should be granted to the caller if they
     *                              presented the correct username and password and the user is enabled. Not null.
     * @throws IllegalArgumentException if a <code>null</code> value was passed either as
     *                                  a parameter or as an element in the <code>GrantedAuthority</code> collection
     */
    public CpmcCustomerUser(String id,
                          String phone,
                          String avatar,
                          String userName,
                          String password,
                          String email,
                          String ztbName,
                          String sex,
                          String companyCode,
                          String companyName,
                          String pw,
                          boolean enabled,
                          boolean accountNonExpired,
                          boolean credentialsNonExpired,
                          boolean accountNonLocked,
                          Collection<? extends GrantedAuthority> authorities) {
        super(userName, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
        this.id = id;
        this.phone = phone;
        this.avatar = avatar;
        this.userName = userName;
        this.email = email;
        this.ztbName = ztbName;
        this.sex = sex;
        this.companyCode = companyCode;
        this.companyName = companyName;
        this.pw = pw;
    }

}
