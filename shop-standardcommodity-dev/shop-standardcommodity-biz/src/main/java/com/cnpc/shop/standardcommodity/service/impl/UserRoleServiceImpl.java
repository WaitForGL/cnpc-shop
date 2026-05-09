package com.cnpc.shop.standardcommodity.service.impl;

import com.cnpc.shop.admin.api.entity.SysRole;
import com.cnpc.shop.admin.api.feign.RemoteRoleService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.security.util.SecurityUtils;
import com.cnpc.shop.standardcommodity.service.UserRoleService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 获取用户角色
 *
 * @author yangmingquan
 * @date 2025-06-10 16:27:50
 */
@Service
@AllArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

    private final RemoteRoleService remoteRoleService;

    @Override
    public List<String> getRoleCodes() {
        //获取角色id列表
        List<Integer> roleIds = SecurityUtils.getRoles();
        //获取角色列表
        List<SysRole> roles = remoteRoleService.getRoleListByIds(roleIds, SecurityConstants.FROM_IN).getData();
        //角色编码集
        return roles.stream().map(SysRole::getRoleCode).collect(Collectors.toList());
    }

}
