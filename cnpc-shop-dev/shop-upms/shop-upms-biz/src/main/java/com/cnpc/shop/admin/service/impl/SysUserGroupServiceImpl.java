package com.cnpc.shop.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.constant.UserGroupConstant;
import com.cnpc.shop.admin.api.dto.GroupDeptDTO;
import com.cnpc.shop.admin.api.dto.GroupUserDTO;
import com.cnpc.shop.admin.api.dto.UserGroupDTO;
import com.cnpc.shop.admin.api.dto.UserNumberDTO;
import com.cnpc.shop.admin.api.entity.SysMember;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.entity.SysUserGroup;
import com.cnpc.shop.admin.api.vo.DeptInfoVO;
import com.cnpc.shop.admin.api.vo.GroupVO;
import com.cnpc.shop.admin.api.vo.UserNumberVO;
import com.cnpc.shop.admin.mapper.SysMemberMapper;
import com.cnpc.shop.admin.mapper.SysUserGroupMapper;
import com.cnpc.shop.admin.mapper.SysUserMapper;
import com.cnpc.shop.admin.service.SysDeptService;
import com.cnpc.shop.admin.service.SysUserGroupService;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户组表
 *
 * @author yangmingquan
 * @date 2023-07-20 16:47:56
 */
@Service
@AllArgsConstructor
public class SysUserGroupServiceImpl extends ServiceImpl<SysUserGroupMapper, SysUserGroup> implements SysUserGroupService {

    /**
     * 用户组Mapper
     */
    private final SysUserGroupMapper sysUserGroupMapper;

    /**
     * 用户组成员mapper
     */
    private final SysMemberMapper sysMemberMapper;

    /**
     * 用户mapper
     */
    private final SysUserMapper sysUserMapper;

    /**
     * 部门Service(若此service调用用户组service则可能引起循环调用)
     */
    private final SysDeptService sysDeptService;

    /**
     * 查询可用用户组列表
     *
     * @param groupName 用户组名称
     * @return 用户组列表
     */
    @Override
    public List<SysUserGroup> availableList(String groupName) {
        //获得当前登录人信息
        ShopUser user = SecurityUtils.getUser();
        //获取全部用户组信息
        List<SysUserGroup> sysUserGroups = sysUserGroupMapper.selectList(Wrappers.<SysUserGroup>lambdaQuery()
                .like(StringUtils.isNotBlank(groupName), SysUserGroup::getGroupName, groupName));
        //创建可用用户组集合
        List<SysUserGroup> sysUserGroupList = new ArrayList<>();
        //sysMemberMapper查询所有用户组内用户
        List<SysMember> sysMemberList = sysMemberMapper.selectList(null);
        //创建map
        Map<String, List<SysMember>> map = new HashMap<>(16);
        //校验
        if (CollectionUtils.isNotEmpty(sysMemberList)) {
            map = sysMemberList.stream().collect(Collectors.groupingBy(SysMember::getSysUserGroupId));
        }
        Map<String, List<SysMember>> finalMap = map;
        sysUserGroups.forEach(sysUserGroup -> {
            //判断用户组可见范围(1所有成员不可见 2:所有成员可见3:组内成员可见4:指定成员可见)
            if (UserGroupConstant.VISIBLE.equals(sysUserGroup.getPublicScope())) {
                //全部成员可见
                sysUserGroupList.add(sysUserGroup);
            }
            //组内成员可见
            groupUserOrDept(user, sysUserGroupList, finalMap, sysUserGroup);
            //判断指定成员可见
            if (UserGroupConstant.SPECIFY_VISIBILITY.equals(sysUserGroup.getPublicScope()) && isContains(sysUserGroup, user)) {
                //指定成员可见
                sysUserGroupList.add(sysUserGroup);
            }
        });
        return sysUserGroupList;
    }

    /**
     * 查询所有用户组
     *
     * @param groupName 用户组名称
     * @return 用户组
     */
    @Override
    public List<SysUserGroup> listUserGroup(String groupName) {
        //查询所有用户组
        return sysUserGroupMapper.selectList(Wrappers.<SysUserGroup>lambdaQuery()
                .like(StringUtils.isNotBlank(groupName), SysUserGroup::getGroupName, groupName)
                .orderByDesc(SysUserGroup::getCreatedTime)
        );
    }

    /**
     * 组内成员可见
     *
     * @param user             当前用户
     * @param sysUserGroupList 用户组集合
     * @param finalMap         用户集合
     * @param sysUserGroup     用户组
     */
    private void groupUserOrDept(ShopUser user, List<SysUserGroup> sysUserGroupList, Map<String, List<SysMember>> finalMap, SysUserGroup sysUserGroup) {
        //判断组内成员可见
        if (UserGroupConstant.GROUP_VISIBILITY.equals(sysUserGroup.getPublicScope())) {
            //获得用户组内用户
            List<SysMember> sysMembers = finalMap.get(sysUserGroup.getId());
            //判断非空
            if (CollectionUtils.isNotEmpty(sysMembers)) {
                //组内用户
                boolean flag = groupUser(user, sysUserGroupList, sysUserGroup, sysMembers);
                //组内部门
                groupDept(user, sysUserGroupList, sysUserGroup, sysMembers, flag);
            }
        }
    }

    /**
     * 判断当前用户部门是否在用户组内
     *
     * @param user             当前登录用户
     * @param sysUserGroupList 用户组集合
     * @param sysUserGroup     用户组
     * @param sysMembers       用户组内部门
     * @param flag             是否添加过当前遍历用户组
     */
    private void groupDept(ShopUser user, List<SysUserGroup> sysUserGroupList, SysUserGroup sysUserGroup, List<SysMember> sysMembers, boolean flag) {
        //获得用户组内部门
        List<SysMember> deptList = sysMembers.stream().filter(n -> UserGroupConstant.MEMBER_TYPE_DEPT.equals(n.getType())).collect(Collectors.toList());
        //校验不为空且
        if (CollectionUtils.isNotEmpty(deptList) && flag) {
            List<String> collect = deptList.stream().map(SysMember::getUserDeptId).collect(Collectors.toList());
            if (collect.contains(user.getDeptId().toString())) {
                sysUserGroupList.add(sysUserGroup);
            }
        }
    }

    /**
     * 判断当前用户是否在用户组内
     *
     * @param user             当前登录用户
     * @param sysUserGroupList 用户组集合
     * @param sysUserGroup     用户组
     * @param sysMembers       用户组内用户
     * @return 添加标识(false标识当前用户组已添加到可见用户组中无需重复添加)
     */
    private boolean groupUser(ShopUser user, List<SysUserGroup> sysUserGroupList, SysUserGroup sysUserGroup, List<SysMember> sysMembers) {
        //定义此用户组是否需要添加到集合
        boolean flag = true;
        //获得用户组内用户
        List<SysMember> userList = sysMembers.stream().filter(n -> UserGroupConstant.MEMBER_TYPE_USER.equals(n.getType())).collect(Collectors.toList());
        //校验
        if (CollectionUtils.isNotEmpty(userList)) {
            List<String> collect = userList.stream().map(SysMember::getUserName).collect(Collectors.toList());
            if (collect.contains(user.getUsername())) {
                sysUserGroupList.add(sysUserGroup);
                flag = false;
            }
        }
        return flag;
    }

    /**
     * 校验当前用户是否可见用户组
     *
     * @param sysUserGroup 用户组信息
     * @param user         当前登录用户
     * @return 是否可见
     */
    private static boolean isContains(SysUserGroup sysUserGroup, ShopUser user) {
        //假设当前登录人员部门不在可见范围
        boolean deptContains = false;
        //判断可见部门是否为空
        String visibleDept = sysUserGroup.getVisibleDept();
        if (StringUtils.isNotBlank(visibleDept)) {
            //判断当前登录人员部门是否在可见范围
            deptContains = sysUserGroup.getVisibleDept().contains(user.getDeptId().toString());
        }
        //假设当前登录人员不在可见范围
        boolean userContains = false;
        //判断可见人员是否为空
        String visibleUser = sysUserGroup.getVisibleUser();
        if (StringUtils.isNotBlank(visibleUser)) {
            //判断当前登录人员是否在可见范围
            userContains = sysUserGroup.getVisibleUser().contains(user.getUsername());
        }
        return deptContains || userContains;
    }

    /**
     * 新增用户组
     *
     * @param userGroupDTO 用户组名称
     * @return Boolean
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveGroup(UserGroupDTO userGroupDTO) {
        //获得当前登录人
        ShopUser user = SecurityUtils.getUser();
        //查询用户组名称是否存在
        List<SysUserGroup> sysUserGroup = sysUserGroupMapper.selectList(Wrappers.<SysUserGroup>lambdaQuery().eq(SysUserGroup::getGroupName, userGroupDTO.getGroupName()));
        //检验用户组名称是是否存在
        if (CollectionUtils.isNotEmpty(sysUserGroup)) {
            throw new ValidateCodeException("用户组名称已存在!!!");
        }
        //创建实体
        SysUserGroup userGroup = new SysUserGroup();
        //设置创建人
        userGroup.setCreatedBy(user.getUsername());
        //设置创建时间
        userGroup.setCreatedTime(LocalDateTime.now());
        //设置租户
        userGroup.setTenantId(user.getTenantId());
        //设置部门
        userGroup.setDeptId(user.getDeptId());
        //设置用户组名称
        userGroup.setGroupName(userGroupDTO.getGroupName());
        //设置可见范围
        userGroup.setPublicScope(userGroupDTO.getPublicScope());
        //判断若为指定成员可见保存可见成员和部门
        if (UserGroupConstant.SPECIFY_VISIBILITY.equals(userGroupDTO.getPublicScope())) {
            //获得可见部门
            getAppointUserOrDept(userGroupDTO, userGroup);
        }
        //保存用户组
        sysUserGroupMapper.insert(userGroup);
        //创建用户组成员集合
        List<SysMember> sysMemberList = new ArrayList<>();
        //获得用户组人员
        getUserGroup(userGroupDTO, userGroup, sysMemberList, user);
        //获得用户组部门
        getUserDept(userGroupDTO, userGroup, sysMemberList, user);
        //不为空批量插入
        if (CollectionUtils.isNotEmpty(sysMemberList)) {
            sysMemberMapper.insertBatchSomeColumn(sysMemberList);
        }
        return Boolean.TRUE;
    }

    /**
     * 获得用户组人员
     *
     * @param userGroupDTO  用户组部门DTO
     * @param userGroup     用户组
     * @param sysMemberList 用户组成员集合
     */
    private void getUserGroup(UserGroupDTO userGroupDTO, SysUserGroup userGroup, List<SysMember> sysMemberList, ShopUser user) {
        //获得组内成员
        List<GroupUserDTO> sysUserList = userGroupDTO.getSysUserList();
        //校验
        if (CollectionUtils.isNotEmpty(sysUserList)) {
            //遍历
            sysUserList.forEach(n -> {
                //创建实体
                SysMember sysMember = new SysMember();
                //批量插入手动设置删除字段
                sysMember.setDelFlag(0);
                //批量插入手动设置乐观锁
                sysMember.setRevision(0);
                //设置名称
                sysMember.setUserName(n.getUserName());
                //设置创建人
                sysMember.setCreatedBy(user.getUsername());
                //设置创建时间
                sysMember.setCreatedTime(LocalDateTime.now());
                //设置部门
                sysMember.setDeptId(user.getDeptId());
                //设置租户
                sysMember.setTenantId(user.getTenantId());
                //设置部门
                sysMember.setUserDeptId(n.getDeptId());
                //设置类型
                sysMember.setType("1");
                //设置关联用户组id
                sysMember.setSysUserGroupId(userGroup.getId());
                //添加到集合中
                sysMemberList.add(sysMember);
            });
        }
    }

    /**
     * 获得用户组部门
     *
     * @param userGroupDTO  用户组部门DTO
     * @param userGroup     用户组
     * @param sysMemberList 用户组成员集合
     */
    private void getUserDept(UserGroupDTO userGroupDTO, SysUserGroup userGroup, List<SysMember> sysMemberList, ShopUser user) {
        //获得组内部门
        List<GroupDeptDTO> sysDeptList = userGroupDTO.getSysDeptList();
        //校验
        if (CollectionUtils.isNotEmpty(sysDeptList)) {
            //遍历
            sysDeptList.forEach(n -> {
                //创建实体
                SysMember sysMember = new SysMember();
                //批量插入手动设置删除字段
                sysMember.setDelFlag(0);
                //批量插入手动设置乐观锁
                sysMember.setRevision(0);
                //设置创建人
                sysMember.setCreatedBy(user.getUsername());
                //设置创建时间
                sysMember.setCreatedTime(LocalDateTime.now());
                //设置部门
                sysMember.setDeptId(user.getDeptId());
                //设置租户
                sysMember.setTenantId(user.getTenantId());
                //设置部门
                sysMember.setUserDeptId(n.getDeptId());
                //设置类型
                sysMember.setType("2");
                //设置关联用户组id
                sysMember.setSysUserGroupId(userGroup.getId());
                //添加到集合中
                sysMemberList.add(sysMember);
            });
        }
    }

    /**
     * 编辑用户组
     *
     * @param userGroupDTO 用户组
     * @return Boolean
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateGroupById(UserGroupDTO userGroupDTO) {
        //根据id查询用户组信息
        SysUserGroup sysUserGroup = sysUserGroupMapper.selectById(userGroupDTO.getId());
        //校验
        if (BeanUtil.isEmpty(sysUserGroup)) {
            throw new ValidateCodeException(UserGroupConstant.GROUP_ABNORMAL);
        }
        //查询用户组名称是否重复
        List<SysUserGroup> sysUserGroupList = sysUserGroupMapper.selectList(Wrappers.<SysUserGroup>lambdaQuery()
                .eq(SysUserGroup::getGroupName, userGroupDTO.getGroupName())
                .ne(SysUserGroup::getId, userGroupDTO.getId())
        );
        if (CollectionUtils.isNotEmpty(sysUserGroupList)) {
            throw new ValidateCodeException("用户组名称已存在!!!");
        }
        //设置用户组名称
        sysUserGroup.setGroupName(userGroupDTO.getGroupName());
        //设置可见范围
        sysUserGroup.setPublicScope(userGroupDTO.getPublicScope());
        //设置修改时间
        sysUserGroup.setUpdatedTime(LocalDateTime.now());
        //设置修改人
        sysUserGroup.setUpdatedBy(SecurityUtils.getUser().getUsername());
        //判断若为指定成员可见保存可见成员和部门
        if (UserGroupConstant.SPECIFY_VISIBILITY.equals(userGroupDTO.getPublicScope())) {
            //获得可见成员和可见范围
            getAppointUserOrDept(userGroupDTO, sysUserGroup);
        } else {
            //设置可见部门和可见成员为空
            sysUserGroup.setVisibleDept(null);
            sysUserGroup.setVisibleUser(null);
        }
        //插入新数据
        sysUserGroupMapper.update(sysUserGroup, Wrappers.<SysUserGroup>lambdaUpdate()
                .set(SysUserGroup::getVisibleUser, sysUserGroup.getVisibleUser())
                .set(SysUserGroup::getGroupDept, sysUserGroup.getGroupDept())
                .eq(SysUserGroup::getId, sysUserGroup.getId()));
        return Boolean.TRUE;
    }

    /**
     * 获得指定部门和成员
     *
     * @param userGroupDTO 用户组DTO
     * @param sysUserGroup 用户组实体
     */
    private void getAppointUserOrDept(UserGroupDTO userGroupDTO, SysUserGroup sysUserGroup) {
        //获得可见部门
        List<GroupDeptDTO> groupDeptList = userGroupDTO.getGroupDeptList();
        if (CollectionUtils.isNotEmpty(groupDeptList)) {
            //获得可见部门id拼接
            String deptId = groupDeptList.stream().map(n -> String.valueOf(n.getDeptId())).collect(Collectors.joining(","));
            //设置可见部门id
            sysUserGroup.setVisibleDept(deptId);
        }
        //获得可见成员
        List<GroupUserDTO> groupUserList = userGroupDTO.getGroupUserList();
        if (CollectionUtils.isNotEmpty(groupUserList)) {
            //获得可见成员拼接
            String userName = groupUserList.stream().map(GroupUserDTO::getUserName).collect(Collectors.joining(","));
            //设置可见部门id
            sysUserGroup.setVisibleUser(userName);
        }
    }

    /**
     * 删除用户组
     *
     * @param id 用户组id
     * @return Boolean
     */
    @Override
    public Boolean deleteGroupById(String id) {
        //根据id查询用户组信息
        SysUserGroup sysUserGroup = sysUserGroupMapper.selectById(id);
        //校验
        if (BeanUtil.isEmpty(sysUserGroup)) {
            throw new ValidateCodeException("用户组不存在请刷新后重试!!!");
        }
        //根据用户组id查询用户组内成员信息信息
        List<SysMember> sysMembers = sysMemberMapper.selectList(Wrappers.<SysMember>lambdaQuery().eq(SysMember::getSysUserGroupId, id));
        if (CollectionUtils.isNotEmpty(sysMembers)) {
            throw new ValidateCodeException("该用户组下存在成员,不可删除!!!");
        }
        //删除用户组
        sysUserGroupMapper.deleteById(id);
        return Boolean.TRUE;
    }

    /**
     * 根据用户组id差询用户组
     *
     * @param id 用户组id
     * @return 用户组信息
     */
    @Override
    public GroupVO getGroupById(String id) {

        //根据id查询用户组信息
        SysUserGroup sysUserGroup = sysUserGroupMapper.selectById(id);
        //校验
        if (BeanUtil.isEmpty(sysUserGroup)) {
            throw new ValidateCodeException("用户组不存在请刷新后重试!!!");
        }
        //创建返回值
        GroupVO groupVO = new GroupVO();
        //设置用户组id
        groupVO.setId(sysUserGroup.getId());
        //设置用户组名称
        groupVO.setGroupName(sysUserGroup.getGroupName());
        //设置公开范围
        groupVO.setPublicScope(sysUserGroup.getPublicScope());
        //可见范围为指定成员可见是回显可见成员和部门
        if (UserGroupConstant.SPECIFY_VISIBILITY.equals(sysUserGroup.getPublicScope())) {
            //获得可见成员
            String visibleUser = sysUserGroup.getVisibleUser();
            //校验不为空时回显
            if (StringUtils.isNotBlank(visibleUser)) {
                //获得可见成员
                List<SysUser> usersByName = sysUserMapper.getUsersByName(visibleUser, SecurityUtils.getUser().getTenantId());
                //设置可见成员
                groupVO.setVisualUser(usersByName);
            }
            //获得可见部门
            String visibleDept = sysUserGroup.getVisibleDept();
            //校验不为空时回显
            if (StringUtils.isNotBlank(visibleDept)) {
                //获得部门信息
                List<DeptInfoVO> appraiseDeptInfoList = sysDeptService.getAppraiseDeptInfoList(visibleDept);
                //设置可见部门
                groupVO.setVisualDept(appraiseDeptInfoList);
            }
        }
        return groupVO;
    }

    /**
     * 通过ids查询用户组内用户人数
     *
     * @param userNumberDTO 根据不同情况查询用户数DTO
     * @return R            用户人数
     */
    @Override
    public UserNumberVO getGroupUserNumByIds(UserNumberDTO userNumberDTO) {

        //创建返回值
        UserNumberVO userNumberVO = new UserNumberVO();
        //创建集合存储用户信息
        List<SysUser> sysUsers = new ArrayList<>();
        //判断类型
        if (UserGroupConstant.TYPE_OF_OWNERSHIP_USER_GROUP.equals(userNumberDTO.getType())) {
            //判断ids是否为空
            if (StringUtils.isBlank(userNumberDTO.getIds())) {
                return null;
            }
            //分割用户组ids
            List<String> list = Arrays.asList(userNumberDTO.getIds().split(","));
            //去重
            List<String> groupIds = list.stream().distinct().collect(Collectors.toList());
            //根据id查询用户组信息
            List<SysMember> sysMemberList = sysMemberMapper.selectList(Wrappers.<SysMember>lambdaQuery()
                    //添加用户组id
                    .in(SysMember::getSysUserGroupId, groupIds)
            );
            //获得用户组内用户
            List<SysMember> sysMembers = sysMemberList.stream().filter(n -> n.getType().equals(UserGroupConstant.MEMBER_TYPE_USER)).collect(Collectors.toList());
            //校验用户组内是否有用户
            if (CollectionUtils.isNotEmpty(sysMembers)) {
                //获得所有用户
                List<String> collect = sysMembers.stream().map(SysMember::getUserName).distinct().collect(Collectors.toList());
                //根据用户姓名查询用户信息
                List<SysUser> sysUsersByUserName = sysUserMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                        //添加用户姓名
                        .in(SysUser::getUsername, collect)
                );
                //添加到集合中
                sysUsers.addAll(sysUsersByUserName);
            }
            //获得部门信息
            List<SysMember> deptMessage = sysMemberList.stream().filter(n -> n.getType().equals(UserGroupConstant.MEMBER_TYPE_DEPT)).collect(Collectors.toList());
            //判断用户组内无部门
            if (CollectionUtils.isNotEmpty(deptMessage)) {
                //获得所有部门id
                List<String> deptList = deptMessage.stream().map(SysMember::getUserDeptId).distinct().collect(Collectors.toList());
                //根据部门id获得所有人数
                List<SysUser> sysUsersDept = sysUserMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                        //添加部门条件
                        .in(SysUser::getDeptId, deptList)
                        //排序
                        .orderByAsc(SysUser::getCreateTime)
                );
                //添加到集合中
                sysUsers.addAll(sysUsersDept);
            }
        }
        //判断类型
        if (UserGroupConstant.TYPE_OF_OWNERSHIP_DEPT.equals(userNumberDTO.getType())) {
            //判断ids是否为空
            if (StringUtils.isBlank(userNumberDTO.getIds())) {
                return null;
            }
            //分割部门ids
            List<String> list = Arrays.asList(userNumberDTO.getIds().split(","));
            //去重
            List<String> dept = list.stream().distinct().collect(Collectors.toList());
            //根据部门id获得所有人数
            List<SysUser> sysUsersDept = sysUserMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                    //添加部门条件
                    .in(SysUser::getDeptId, dept)
            );
            //添加到集合中
            sysUsers.addAll(sysUsersDept);
        }
        //去除重复用户
        sysUsers=sysUsers.stream().distinct().collect(Collectors.toList());
        //设置人数
        userNumberVO.setUserNum(sysUsers.size());
        //设置人员
        userNumberVO.setSysUserList(sysUsers);
        //返回
        return userNumberVO;
    }

}
