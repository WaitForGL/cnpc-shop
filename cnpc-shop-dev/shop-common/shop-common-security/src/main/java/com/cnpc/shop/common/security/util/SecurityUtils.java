package com.cnpc.shop.common.security.util;

import cn.hutool.core.util.StrUtil;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.security.service.CpmcCustomerUser;
import com.cnpc.shop.common.security.service.ShopUser;
import lombok.experimental.UtilityClass;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 安全工具类
 *
 * @author L.cm
 */
@UtilityClass
public class SecurityUtils {

	/**
	 * 获取Authentication
	 */
	public Authentication getAuthentication() {
		return SecurityContextHolder.getContext().getAuthentication();
	}

	/**
	 * 获取用户
	 * @param authentication
	 * @return shopUser
	 * <p>
	 */
	public ShopUser getUser(Authentication authentication) {
		Object principal = authentication.getPrincipal();
		if (principal instanceof ShopUser) {
			return (ShopUser) principal;
		}
		return null;
	}

	/**
	 * 获取用户
	 */
	public ShopUser getUser() {
		Authentication authentication = getAuthentication();
		return getUser(authentication);
	}

	/**
	 * 获取 客户
	 *
	 * @param authentication
	 * @return CpmcCustomerUser
	 * <p>
	 */
	public CpmcCustomerUser getCustomerUser(Authentication authentication) {
		Object principal = authentication.getPrincipal();

		if (principal instanceof CpmcCustomerUser) {
			return (CpmcCustomerUser) principal;
		}
		return null;
	}

	/**
	 * 获取 客户
	 */
	public CpmcCustomerUser getCustomerUser() {
		Authentication authentication = getAuthentication();
		return getCustomerUser(authentication);
	}

	/**
	 * 获取用户角色信息
	 * @return 角色集合
	 */
	public List<Integer> getRoles() {
		Authentication authentication = getAuthentication();
		Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

		List<Integer> roleIds = new ArrayList<>();
		authorities.stream().filter(granted -> StrUtil.startWith(granted.getAuthority(), SecurityConstants.ROLE))
				.forEach(granted -> {
					String id = StrUtil.removePrefix(granted.getAuthority(), SecurityConstants.ROLE);
					roleIds.add(Integer.parseInt(id));
				});
		return roleIds;
	}

}
