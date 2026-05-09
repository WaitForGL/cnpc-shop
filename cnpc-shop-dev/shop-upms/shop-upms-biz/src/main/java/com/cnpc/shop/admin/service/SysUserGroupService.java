package com.cnpc.shop.admin.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.cnpc.shop.admin.api.dto.UserGroupDTO;
import com.cnpc.shop.admin.api.dto.UserNumberDTO;
import com.cnpc.shop.admin.api.entity.SysUserGroup;
import com.cnpc.shop.admin.api.vo.GroupVO;
import com.cnpc.shop.admin.api.vo.UserNumberVO;

import java.util.List;

/**
 * 用户组表
 *
 * @author yangmingquan
 * @date 2023-07-20 16:47:56
 */
public interface SysUserGroupService extends IService<SysUserGroup> {

    /**
     * 查询可用用户组列表
     * @param groupName     用户组名称
     * @return              用户组列表
     */
    List<SysUserGroup> availableList(String groupName);

    /**
     * 查询所有用户组
     * @param groupName     用户组名称
     * @return              用户组
     */
    List<SysUserGroup> listUserGroup(String groupName);

    /**
     * 新增用户组
     * @param userGroupDTO  用户组
     * @return              Boolean
     */
    Boolean saveGroup(UserGroupDTO userGroupDTO);

    /**
     * 编辑用户组
     * @param userGroupDTO  用户组
     * @return              Boolean
     */
    Boolean updateGroupById(UserGroupDTO userGroupDTO);

    /**
     * 删除用户组
     * @param id    用户组id
     * @return      Boolean
     */
    Boolean deleteGroupById(String id);

    /**
     * 根据用户组id差询用户组
     * @param id        用户组id
     * @return          用户组信息
     */
    GroupVO getGroupById(String id);

    /**
     * 通过ids查询用户组内用户人数
     * @param userNumberDTO 根据不同情况查询用户数DTO
     * @return R            用户人数
     */
    UserNumberVO getGroupUserNumByIds(UserNumberDTO userNumberDTO);
}
