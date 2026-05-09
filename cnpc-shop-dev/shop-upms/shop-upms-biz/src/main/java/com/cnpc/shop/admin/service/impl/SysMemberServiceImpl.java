package com.cnpc.shop.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnpc.shop.admin.api.constant.UserGroupConstant;
import com.cnpc.shop.admin.api.dto.*;
import com.cnpc.shop.admin.api.entity.SysMember;
import com.cnpc.shop.admin.api.entity.SysUser;
import com.cnpc.shop.admin.api.entity.SysUserGroup;
import com.cnpc.shop.admin.api.vo.DeptInfoVO;
import com.cnpc.shop.admin.api.vo.GroupDeptOrUserVO;
import com.cnpc.shop.admin.api.vo.SysMemberVO;
import com.cnpc.shop.admin.mapper.SysMemberMapper;
import com.cnpc.shop.admin.mapper.SysUserGroupMapper;
import com.cnpc.shop.admin.mapper.SysUserMapper;
import com.cnpc.shop.admin.service.SysDeptService;
import com.cnpc.shop.admin.service.SysMemberService;
import com.cnpc.shop.admin.service.SysUserService;
import com.cnpc.shop.common.core.exception.ValidateCodeException;
import com.cnpc.shop.common.security.service.ShopUser;
import com.cnpc.shop.common.security.util.SecurityUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户组成员表
 *
 * @author yangmingquan
 * @date 2023-07-20 16:47:56
 */
@Service
@AllArgsConstructor
public class SysMemberServiceImpl extends ServiceImpl<SysMemberMapper, SysMember> implements SysMemberService {

    /**
     * 用户组Mapper
     */
    private final SysUserGroupMapper sysUserGroupMapper;

    /**
     * 用户组成员mapper
     */
    private final SysMemberMapper sysMemberMapper;

    /**
     * 部门Mapper
     */
    private final SysDeptService sysDeptService;

    /**
     *用户Service
     */
    private final SysUserService sysUserService;

    /**
     * 查询用户Mapper
     */
    private final SysUserMapper sysUserMapper;

    /**
     * 根据用户组id查询用户组内成员和部门
     * @param page              分页参数
     * @param sysMemberDTO      用户组DTO
     * @return                  分页后的数据
     */
    @Override
    public IPage<SysMember> getGroup(Page<SysMember> page, SysMemberDTO sysMemberDTO) {
        //根据id查询用户组信息
        SysUserGroup sysUserGroup = sysUserGroupMapper.selectById(sysMemberDTO.getId());
        //校验
        if (BeanUtil.isEmpty(sysUserGroup)){
            throw new ValidateCodeException("用户组不存在请刷新后重试!!!");
        }
        //获得当前租户
        Integer tenantId = SecurityUtils.getUser().getTenantId();
        //查询组内成员
        Page<SysMember> sysMemberPage = sysMemberMapper.selectPage(page, buildWrapper(sysMemberDTO));

        //获得部门信息
        if (CollectionUtils.isEmpty(sysMemberPage.getRecords())){
            return sysMemberPage;
        }
        //获得用户部门拼接
        String collect = sysMemberPage.getRecords().stream().map(SysMember::getUserDeptId).collect(Collectors.joining(","));
        //获得用户姓名拼接
        String userCollect = sysMemberPage.getRecords().stream().filter(n->n.getUserName()!=null).map(SysMember::getUserName).collect(Collectors.joining(","));
        //调用查询用户接口
        Map<String, SysUser> userMap = sysUserService.getUserByUsernames(userCollect, tenantId.toString());
        //调用查询部门信息接口
        Map<Integer, String> deptNameMap = sysDeptService.getDeptNameMap(collect, SecurityUtils.getUser().getTenantId().toString());
        //根据id分组
        return sysMemberPage.convert(n->{
            //部门名称
            String deptName = deptNameMap.get(Integer.parseInt(n.getUserDeptId()));
            //判断是否为多级部门
            if (deptName.contains(UserGroupConstant.ATTACHMENT_SEPARATOR)){
                //分割部门名称
                deptName=deptName.substring(deptName.lastIndexOf("|")+1);
                //设置承办部门名称
                n.setUserDeptName(deptName);
            }else {
                //设置承办部门名称
                n.setUserDeptName(deptName);
            }
            //判断类型为成员时设置成员姓名
            if (UserGroupConstant.MEMBER_TYPE_USER.equals(n.getType())) {
                //设置人员姓名
                SysUser sysUser = userMap.get(n.getUserName());
                n.setUserName(sysUser.getFullname());
            }
            return n;
        });
    }

    /**
     * 移除用户组内成员
     * @param ids    id集合
     * @return      Boolean
     */
    @Override
    public Boolean deleteUserOrUpdate(List<String> ids) {
        //批量删除
        sysMemberMapper.delete(Wrappers.<SysMember>lambdaQuery().in(SysMember::getId,ids));
        return Boolean.TRUE;
    }

    /**
     * 通过id获得用户组部门集合
     * @param id    用户组id
     * @return      用户组部门集合
     */
    @Override
    public List<GroupDeptDTO> getGroupDeptList(String id) {

        //根据id查询用户组内部门信息
        List<SysMember> sysMemberList = sysMemberMapper.selectList(Wrappers.<SysMember>lambdaQuery()
                .eq(SysMember::getSysUserGroupId, id));
        //判断非空
        if (CollectionUtils.isEmpty(sysMemberList)){
            return new ArrayList<>();
        }
        //获得用户组部门集合去重
        List<String> userCollect = sysMemberList.stream().map(SysMember::getUserDeptId).distinct().collect(Collectors.toList());
        //获得部门id拼接
        String deptIds = sysMemberList.stream().map(SysMember::getUserDeptId).distinct().collect(Collectors.joining(","));
        //调用查询部门信息接口
        Map<Integer, String> deptNameMap = sysDeptService.getDeptNameMap(deptIds, SecurityUtils.getUser().getTenantId().toString());
        //创建返回值集合
        List<GroupDeptDTO> groupDeptList = new ArrayList<>();
        //遍历
        userCollect.forEach(n->{
            //创建实体接收部门信息
            GroupDeptDTO groupDept = new GroupDeptDTO();
            //获得部门信息
            String deptName = deptNameMap.get(Integer.parseInt(n));
            //判断是否为多级部门
            if (deptName.contains(UserGroupConstant.ATTACHMENT_SEPARATOR)){
                //分割部门名称
                deptName=deptName.substring(deptName.lastIndexOf("|")+1);
                //设置部门id
                groupDept.setDeptId(n);
                //设置部门名称
                groupDept.setDeptName(deptName);
            }else {
                //设置部门id
                groupDept.setDeptId(n);
                //设置部门名称
                groupDept.setDeptName(deptName);
            }
            //添加到集合中
            groupDeptList.add(groupDept);
        });
        return groupDeptList;
    }

    /**
     * 通过id查询用户组内成员信息
     * @param id  用户组id
     * @return R
     */
    @Override
    public SysMemberVO getSysMemberById(String id) {
        //根据用户组id查询用户
        List<SysMember> sysMemberList = sysMemberMapper.selectList(Wrappers.<SysMember>lambdaQuery()
                .eq(SysMember::getSysUserGroupId, id)
        );
        //非空检验
        if (CollectionUtils.isEmpty(sysMemberList)){
            //创建返回值集合
            SysMemberVO sysMemberVO = new SysMemberVO();
            //设置id
            sysMemberVO.setId(id);
            //返回
            return sysMemberVO;
        }
        //获得组内用户
        List<SysMember> userCollect = sysMemberList.stream().filter(n -> UserGroupConstant.MEMBER_TYPE_USER .equals(n.getType())).collect(Collectors.toList());
        //获得组内部门
        List<SysMember> deptCollect = sysMemberList.stream().filter(n -> UserGroupConstant.MEMBER_TYPE_DEPT .equals(n.getType())).collect(Collectors.toList());
        //创建返回实体
        SysMemberVO sysMemberVO = new SysMemberVO();
        //设置用户组id
        sysMemberVO.setId(id);
        //校验组内用户
        if (CollectionUtils.isNotEmpty(userCollect)){
            //获得用户名称拼接
            String userName = userCollect.stream().map(SysMember::getUserName).collect(Collectors.joining(","));
            //获得组内成员信息
            List<SysUser> usersByName = sysUserMapper.getUsersByName(userName, SecurityUtils.getUser().getTenantId());
            //设置组内成员
            sysMemberVO.setGroupUser(usersByName);
        }
        //校验组内部门
        if (CollectionUtils.isNotEmpty(deptCollect)){
            //获得部门名称拼接
            String deptIds = deptCollect.stream().map(SysMember::getUserDeptId).collect(Collectors.joining(","));
            //获得组内部门信息
            Map<Integer, String> deptNameMap = sysDeptService.getDeptNameMap(deptIds, SecurityUtils.getUser().getTenantId().toString());
            //非空校验
            if (CollectionUtils.isNotEmpty(deptNameMap)){
                //创建集合保存部门信息
                List<DeptInfoVO> groupDept = new ArrayList<>();
                //遍历map
                deptNameMap.forEach((deptId,deptName)->{
                    //创建部门信息VO
                    DeptInfoVO deptInfoVO = new DeptInfoVO();
                    //设置部门id
                    deptInfoVO.setDeptId(deptId.toString());
                    //判断是否为多级部门
                    if (deptName.contains(UserGroupConstant.ATTACHMENT_SEPARATOR)){
                        //分割部门名称
                        deptName=deptName.substring(deptName.lastIndexOf("|")+1);
                        //设置部门名称
                        deptInfoVO.setDeptName(deptName);
                    }else {
                        //设置部门名称
                        deptInfoVO.setDeptName(deptName);
                    }
                    //添加到集合中
                    groupDept.add(deptInfoVO);
                });
                //设置组内部门信息
                sysMemberVO.setGroupDept(groupDept);
            }

        }
        return sysMemberVO;
    }

    /**
     * 新增用户组成员
     * @param saveSysMemberDTO 用户组成员DTO
     * @return                  Boolean
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveGroupUserOrDept(SaveSysMemberDTO saveSysMemberDTO) {
        //根据id查询用户组信息
        SysUserGroup sysUserGroup = sysUserGroupMapper.selectById(saveSysMemberDTO.getId());
        //校验
        if (BeanUtil.isEmpty(sysUserGroup)){
            throw new ValidateCodeException("用户组不存在请刷新后重试!!!");
        }
        //获得当前用户
        ShopUser user = SecurityUtils.getUser();
        //先删除原有用户组内成员
        sysMemberMapper.delete(Wrappers.<SysMember>lambdaQuery()
                .eq(SysMember::getSysUserGroupId,saveSysMemberDTO.getId()));
        //创建用户组成员集合
        List<SysMember> sysMemberList = new ArrayList<>();
        //获得用户组部门
        getUserDept(saveSysMemberDTO, sysUserGroup, sysMemberList, user);
        //获得用户组人员
        getUserGroup(saveSysMemberDTO, sysUserGroup, sysMemberList, user);
        //不为空批量插入
        if (CollectionUtils.isNotEmpty(sysMemberList)) {
            sysMemberMapper.insertBatchSomeColumn(sysMemberList);
        }

        return Boolean.TRUE;
    }

    /**
     * 统计用户组内部门人数和部门数
     * @param id    用户组id
     * @return      组内部门人数和部门数
     */
    @Override
    public GroupDeptOrUserVO statisticsDeptOrUser(String id) {
        //统计用户组人数
        Integer userCount = sysMemberMapper.selectCount(Wrappers.<SysMember>lambdaQuery()
                //添加条件
                .eq(SysMember::getSysUserGroupId, id)
                //类型
                .eq(SysMember::getType, UserGroupConstant.MEMBER_TYPE_USER)
        );
        //统计用户组部门数
        Integer deptCount = sysMemberMapper.selectCount(Wrappers.<SysMember>lambdaQuery()
                //添加条件
                .eq(SysMember::getSysUserGroupId, id)
                //类型
                .eq(SysMember::getType, UserGroupConstant.MEMBER_TYPE_DEPT)
        );
        //创建返回值
        GroupDeptOrUserVO groupDeptOrUserVO = new GroupDeptOrUserVO();
        //设置部门数
        groupDeptOrUserVO.setDeptCount(deptCount);
        //设置人数
        groupDeptOrUserVO.setUserCount(userCount);
        return groupDeptOrUserVO;
    }

    /**
     * 获得用户组人员
     *
     * @param userGroupDTO  用户组部门DTO
     * @param userGroup     用户组
     * @param sysMemberList 用户组成员集合
     */
    private void getUserGroup(SaveSysMemberDTO userGroupDTO, SysUserGroup userGroup, List<SysMember> sysMemberList, ShopUser user) {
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
                //设置用户真实名称
                sysMember.setFullName(n.getFullName());
                //设置创建人
                sysMember.setCreatedBy(user.getUsername());
                //设置类型
                sysMember.setType("1");
                //设置创建时间
                sysMember.setCreatedTime(LocalDateTime.now());
                //设置部门
                sysMember.setDeptId(user.getDeptId());
                //设置租户
                sysMember.setTenantId(user.getTenantId());
                //设置部门
                sysMember.setUserDeptId(n.getDeptId());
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
    private void getUserDept(SaveSysMemberDTO userGroupDTO, SysUserGroup userGroup, List<SysMember> sysMemberList, ShopUser user) {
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
                //设置租户
                sysMember.setTenantId(user.getTenantId());
                //设置创建时间
                sysMember.setCreatedTime(LocalDateTime.now());
                //设置部门
                sysMember.setDeptId(user.getDeptId());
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
     * 构建查询参数
     * @param sysMemberDTO  用户组DTO
     * @return              查询参数
     */
    private LambdaQueryWrapper<SysMember> buildWrapper(SysMemberDTO sysMemberDTO) {
        //初始化查询构造器
        LambdaQueryWrapper<SysMember> wrapper = new LambdaQueryWrapper<>();
        //添加参数
        wrapper.eq(SysMember::getSysUserGroupId,sysMemberDTO.getId());
        //添加用户名称
        wrapper.like(StringUtils.isNotBlank(sysMemberDTO.getUserName()), SysMember::getFullName,sysMemberDTO.getUserName());
        //添加部门条件
        wrapper.in(CollectionUtils.isNotEmpty(sysMemberDTO.getDeptList()), SysMember::getUserDeptId,sysMemberDTO.getDeptList());
        return wrapper;
    }
}
